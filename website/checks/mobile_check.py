"""Verify the actual generated mobile site over HTTP, using Chromium touch emulation."""
from functools import partial
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from threading import Thread
from playwright.sync_api import sync_playwright

root = Path(__file__).resolve().parents[1] / "build/site"
pages = sorted(root.rglob("*.html"))
assert len(pages) == 16, len(pages)
server = ThreadingHTTPServer(("127.0.0.1", 0), partial(SimpleHTTPRequestHandler, directory=root))
Thread(target=server.serve_forever, daemon=True).start()
base = f"http://127.0.0.1:{server.server_port}/"
try:
    with sync_playwright() as pw:
        browser = pw.chromium.launch()
        for width in (320, 360, 390, 430, 600):
            context = browser.new_context(viewport={"width": width, "height": 844}, is_mobile=True, has_touch=True, device_scale_factor=2)
            page = context.new_page()
            errors = []
            page.on("pageerror", lambda error: errors.append(str(error)))
            for path in pages:
                url = base + path.relative_to(root).as_posix()
                response = page.goto(url, wait_until="load")
                assert response and response.ok, url
                page.evaluate("document.fonts.ready")
                assert page.locator("main h1").is_visible(), url
                assert page.evaluate("document.documentElement.scrollWidth <= document.documentElement.clientWidth + 1"), (width, url, page.evaluate("document.documentElement.scrollWidth"))
                assert page.evaluate("Math.abs(window.innerWidth - document.documentElement.clientWidth) <= 1"), (width,url)
                assert page.locator("nav a").count() == 5, url
                for target in page.locator("nav a, .themes button").all():
                    box = target.bounding_box()
                    assert box and box["height"] >= 43.5 and box["width"] >= 43.5, (url, width, box)
            page.goto(base + "about/index.html")
            page.get_by_role("button", name="Синька").tap()
            assert page.locator("html").get_attribute("data-theme") == "blue"
            diagram = page.locator("#technology")
            core = diagram.locator("[data-node=core]")
            core.tap()
            assert core.get_attribute("aria-pressed") == "true"
            diagram.get_by_role("button", name="Несколько").tap()
            diagram.locator("[data-node=atlas]").tap()
            assert core.get_attribute("aria-pressed") == "true"
            assert diagram.locator("[data-node=atlas]").get_attribute("aria-pressed") == "true"
            diagram.get_by_role("button", name="Увеличить схему").tap()
            assert diagram.locator(".diagram-scale").inner_text() == "125%"
            page.goto(base + "creator/index.html")
            assert page.locator("html").get_attribute("data-theme") == "blue"
            assert not errors, errors
            context.close()
            print(f"PASS: {width}px, {len(pages)} pages, touch navigation, themes, graph")
        browser.close()
finally:
    server.shutdown()
    server.server_close()
