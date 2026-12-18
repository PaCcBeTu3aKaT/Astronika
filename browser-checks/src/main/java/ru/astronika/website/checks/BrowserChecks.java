package ru.astronika.website.checks;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.*;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.*;
import java.nio.file.*;
import java.util.*;

/** Regression tests of the generated website, served over an actual local HTTP origin. */
public final class BrowserChecks {
    private static final Map<String, String> MIME = Map.of(
        "html", "text/html; charset=UTF-8", "css", "text/css; charset=UTF-8",
        "js", "text/javascript; charset=UTF-8", "svg", "image/svg+xml",
        "ttf", "font/ttf", "txt", "text/plain; charset=UTF-8");
    private final Path root;
    private final Path previews;
    private final List<Path> pages;
    private URI base;

    private BrowserChecks(Path root, Path previews) throws IOException {
        this.root = root.toRealPath();
        this.previews = previews;
        try (var files = Files.walk(this.root)) {
            pages = files.filter(Files::isRegularFile)
                .filter(p -> p.toString().endsWith(".html")).sorted().toList();
        }
        require(pages.size() == 16, "Expected 16 pages, got " + pages.size());
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 1 || args.length > 2) throw new IllegalArgumentException("Expected site directory [preview directory]");
        new BrowserChecks(Path.of(args[0]), args.length == 2 ? Path.of(args[1]) : null).run();
    }

    private void run() throws IOException {
        var server = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0);
        server.createContext("/", exchange -> {
            try (exchange) {
                String path = exchange.getRequestURI().getPath();
                Path file = root.resolve(path.substring(1)).normalize();
                if (Files.isDirectory(file)) file = file.resolve("index.html");
                if (!file.startsWith(root) || !Files.isRegularFile(file) || !file.toRealPath().startsWith(root)) {
                    exchange.sendResponseHeaders(404, -1);
                    return;
                }
                String name = file.getFileName().toString();
                String ext = name.substring(name.lastIndexOf('.') + 1);
                exchange.getResponseHeaders().set("Content-Type", MIME.getOrDefault(ext, "application/octet-stream"));
                exchange.sendResponseHeaders(200, Files.size(file));
                try (var out = exchange.getResponseBody()) { Files.copy(file, out); }
            }
        });
        server.start();
        base = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/");
        try (var playwright = Playwright.create()) {
            var options = new BrowserType.LaunchOptions();
            String chromium = System.getenv("CHROMIUM_PATH");
            if (chromium != null && !chromium.isBlank()) options.setExecutablePath(Path.of(chromium));
            try (var browser = playwright.chromium().launch(options)) {
                desktop(browser);
                for (int width : new int[]{320, 360, 390, 430, 600}) mobile(browser, width);
            }
        } finally { server.stop(0); }
    }

    private void open(Page page, String relative) {
        String url = base.resolve(relative).toString();
        Response response = page.navigate(url);
        require(response != null && response.ok(), "Failed to load " + url);
        page.evaluate("document.fonts.ready");
        require(page.locator("main h1").isVisible(), "Missing visible heading: " + url);
    }

    private String relative(Path path) {
        return root.relativize(path).toString().replace(java.io.File.separatorChar, '/');
    }

    private void verifyLinks(Page page) {
        // Parse the actual DOM and validate local files/fragments independently of navigation.
        int links = 0;
        Map<Path, Set<String>> ids = new HashMap<>();
        record Link(Path source, URI target) {}
        List<Link> targets = new ArrayList<>();
        for (Path path : pages) {
            open(page, relative(path));
            require(page.locator("h1").count() == 1, "Expected one h1: " + path);
            Set<String> pageIds = new HashSet<>();
            for (Locator node : page.locator("[id]").all()) {
                require(pageIds.add(node.getAttribute("id")), "Duplicate ID: " + path);
            }
            ids.put(path, pageIds);
            for (Locator node : page.locator("[href], [src]").all()) {
                String raw = node.getAttribute("href");
                if (raw == null) raw = node.getAttribute("src");
                URI uri = URI.create(raw);
                if (uri.isAbsolute() || uri.getRawAuthority() != null) continue;
                targets.add(new Link(path, uri));
            }
        }
        for (Link link : targets) {
            URI uri = link.target();
            String path = uri.getPath();
            Path target = path == null || path.isEmpty() ? link.source() :
                (path.startsWith("/") ? root.resolve(path.substring(1)) : link.source().getParent().resolve(path)).normalize();
            if (Files.isDirectory(target)) target = target.resolve("index.html");
            require(target.startsWith(root) && Files.isRegularFile(target), "Broken local resource: " + link);
            if (uri.getFragment() != null && !uri.getFragment().isEmpty()) {
                require(ids.getOrDefault(target, Set.of()).contains(uri.getFragment()), "Broken fragment: " + link);
            }
            links++;
        }
        System.out.printf("PASS: %d pages, %d internal links/assets/fragments%n", pages.size(), links);
    }

    private void desktop(Browser browser) throws IOException {
        try (var context = browser.newContext(new Browser.NewContextOptions().setViewportSize(1200, 1000))) {
            Page page = context.newPage();
            List<String> errors = new ArrayList<>();
            page.onPageError(errors::add);
            verifyLinks(page);
            open(page, "index.html");
            require("paper".equals(page.locator("html").getAttribute("data-theme")), "Default theme");
            screenshot(page, "astronika-desktop-preview.png");
            for (String[] theme : new String[][]{{"dark", "Графит"}, {"blue", "Синька"}, {"paper", "Бумага"}}) {
                button(page, theme[1]).click();
                require(theme[0].equals(page.locator("html").getAttribute("data-theme")), "Theme " + theme[0]);
                require("true".equals(button(page, theme[1]).getAttribute("aria-pressed")), "Theme aria-pressed");
                require(page.locator("button[aria-pressed=true]").count() == 1, "Exclusive theme selection");
                if (!theme[0].equals("paper")) screenshot(page, "astronika-" + theme[0] + "-preview.png");
                open(page, "products/index.html");
                require(theme[0].equals(page.locator("html").getAttribute("data-theme")), "Persisted theme");
                open(page, "index.html");
            }
            open(page, "about/index.html");
            Locator diagram = page.locator("#technology");
            Locator core = diagram.locator("[data-node=core]");
            Locator irkut = diagram.locator("[data-node=irkut]");
            core.click();
            require(pressed(core), "Select core");
            var shift = new Locator.ClickOptions().setModifiers(List.of(KeyboardModifier.SHIFT));
            irkut.click(shift);
            require(pressed(irkut) && pressed(core), "Multiple selection");
            core.click(shift);
            require(!pressed(core), "Deselect core");
            irkut.press("Escape");
            require(diagram.locator(".diagram-node.selected").count() == 0, "Escape clears selection");
            diagram.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Увеличить схему")).click();
            require("125%".equals(diagram.locator(".diagram-scale").innerText()), "Zoom in");
            diagram.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Сбросить масштаб")).click();
            require("100%".equals(diagram.locator(".diagram-scale").innerText()), "Reset zoom");
            for (int width : new int[]{320, 390, 768, 1200}) {
                page.setViewportSize(width, 850);
                for (Path path : pages) {
                    open(page, relative(path));
                    require(Boolean.TRUE.equals(page.evaluate("document.documentElement.scrollWidth <= innerWidth")), "Overflow: " + width + " " + path);
                    require(page.locator("main").isVisible(), "Main visible: " + path);
                }
                System.out.printf("PASS: desktop %dpx, %d pages%n", width, pages.size());
            }
            page.setViewportSize(390, 844);
            open(page, "index.html");
            button(page, "Синька").click();
            screenshot(page, "astronika-mobile-preview.png");
            require(errors.isEmpty(), "Desktop browser errors: " + errors);
        }
    }

    private void mobile(Browser browser, int width) {
        try (var context = browser.newContext(new Browser.NewContextOptions().setViewportSize(width, 844)
                 .setIsMobile(true).setHasTouch(true).setDeviceScaleFactor(2))) {
            var page = context.newPage();
            List<String> errors = new ArrayList<>();
            page.onPageError(errors::add);
            for (Path path : pages) {
                open(page, relative(path));
                require(Boolean.TRUE.equals(page.evaluate("document.documentElement.scrollWidth <= document.documentElement.clientWidth + 1")), "Mobile overflow: " + width + " " + path);
                require(Boolean.TRUE.equals(page.evaluate("Math.abs(window.innerWidth - document.documentElement.clientWidth) <= 1")), "Mobile viewport: " + path);
                require(page.locator("nav a").count() == 5, "Navigation: " + path);
                for (Locator target : page.locator("nav a, .themes button").all()) {
                    var box = target.boundingBox();
                    require(box != null && box.height >= 43.5 && box.width >= 43.5, "Small touch target: " + width + " " + path);
                }
            }
            open(page, "about/index.html");
            button(page, "Синька").tap();
            require("blue".equals(page.locator("html").getAttribute("data-theme")), "Mobile theme");
            Locator diagram = page.locator("#technology");
            Locator core = diagram.locator("[data-node=core]");
            core.tap();
            require(pressed(core), "Touch selection");
            diagram.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Несколько")).tap();
            Locator atlas = diagram.locator("[data-node=atlas]");
            atlas.tap();
            require(pressed(core) && pressed(atlas), "Touch multiple selection");
            diagram.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Увеличить схему")).tap();
            require("125%".equals(diagram.locator(".diagram-scale").innerText()), "Touch zoom");
            open(page, "creator/index.html");
            require("blue".equals(page.locator("html").getAttribute("data-theme")), "Persisted mobile theme");
            require(errors.isEmpty(), "Mobile browser errors: " + errors);
            System.out.printf("PASS: mobile %dpx, %d pages, touch navigation, themes, graph%n", width, pages.size());
        }
    }

    private static Locator button(Page page, String name) {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(name));
    }
    private static boolean pressed(Locator locator) {
        return "true".equals(locator.getAttribute("aria-pressed"));
    }
    private void screenshot(Page page, String name) throws IOException {
        if (previews == null) return;
        Files.createDirectories(previews);
        page.screenshot(new Page.ScreenshotOptions().setPath(previews.resolve(name))
            .setFullPage(true).setAnimations(ScreenshotAnimations.DISABLED));
    }
    private static void require(boolean condition, String details) {
        if (!condition) throw new AssertionError(details);
    }
}
