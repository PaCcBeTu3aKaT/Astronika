"""Render exported bytes in Chromium without network navigation. Uses a storage double only when origin storage is unavailable."""
from pathlib import Path
from urllib.parse import urlsplit, unquote
import base64, mimetypes, sys, os
from bs4 import BeautifulSoup
from playwright.sync_api import sync_playwright

root = Path(__file__).resolve().parents[1] / 'build/site'
preview_dir = Path(sys.argv[1]) if len(sys.argv)>1 else None
pages = sorted(root.rglob('*.html'))
assert len(pages)==16
links=0
for path in pages:
    soup=BeautifulSoup(path.read_text(), 'html.parser')
    assert len(soup.select('h1'))==1, path
    ids=[n['id'] for n in soup.select('[id]')]; assert len(ids)==len(set(ids)),path
    for n in soup.select('[href], [src]'):
        raw=n.get('href', n.get('src')); url=urlsplit(raw)
        if url.scheme: continue
        target=(path.parent/unquote(url.path)).resolve() if url.path else path
        assert target.is_relative_to(root) and target.is_file(), (path,raw)
        if url.fragment:
            assert BeautifulSoup(target.read_text(),'html.parser').find(id=url.fragment), (path,raw)
        links+=1
print(f'PASS: {len(pages)} HTML pages, {links} internal links/assets/fragments')
with sync_playwright() as p:
    b=p.chromium.launch(executable_path=os.environ.get('CHROMIUM_PATH') or ('/usr/bin/chromium' if Path('/usr/bin/chromium').exists() else None), args=['--no-sandbox'])
    pg=b.new_page(viewport={'width':1200,'height':1000}, device_scale_factor=1)
    pg.set_default_timeout(4000)
    errors=[]; pg.on('pageerror',lambda e: errors.append(str(e)))
    # About:blank has no usable persistent origin in this environment. Keep the
    # actual exported scripts intact, substituting only the unavailable storage.
    pg.evaluate("""() => { const data=new Map(); Object.defineProperty(window,'localStorage',{configurable:true,value:{getItem:k=>data.get(k)??null,setItem:(k,v)=>data.set(k,String(v))}}); }""")
    def load(path):
        soup=BeautifulSoup(path.read_text(),'html.parser')
        scripts=[];styles=[]
        for n in soup.select('script[src]'):
            scripts.append((path.parent/n['src']).resolve().read_text());n.decompose()
        for n in soup.select('link[rel=stylesheet]'):
            styles.append((path.parent/n['href']).resolve().read_text());n.decompose()
        for n in soup.select('img[src]'):
            file=(path.parent/n['src']).resolve();n['src']='data:'+mimetypes.guess_type(file)[0]+';base64,'+base64.b64encode(file.read_bytes()).decode()
        for n in soup.select('link[rel=icon]'):n.decompose()
        pg.set_content(str(soup),wait_until='load')
        for css in styles: pg.add_style_tag(content=css)
        for js in scripts: pg.add_script_tag(content=js)
        assert pg.locator('h1').is_visible(),path
    def screenshot(name):
        if preview_dir:
            preview_dir.mkdir(parents=True,exist_ok=True)
            pg.screenshot(path=str(preview_dir/name),full_page=True,animations='disabled')
    load(root/'index.html'); assert pg.locator('html').get_attribute('data-theme')=='paper'; screenshot('astronika-desktop-preview.png')
    for theme,name in [('dark','Графит'),('blue','Синька'),('paper','Бумага')]:
        pg.get_by_role('button',name=name).click();assert pg.locator('html').get_attribute('data-theme')==theme
        assert pg.get_by_role('button',name=name).get_attribute('aria-pressed')=='true'
        assert pg.locator('button[aria-pressed=true]').count()==1
        if theme=='dark':screenshot('astronika-dark-preview.png')
        if theme=='blue':screenshot('astronika-blue-preview.png')
        load(root/'products/index.html');assert pg.locator('html').get_attribute('data-theme')==theme
        load(root/'index.html')
    print('PASS: all themes, aria-pressed, preference restoration using storage double')
    load(root/'about/index.html')
    diagram=pg.locator('#technology')
    core=diagram.locator('[data-node=core]'); irkut=diagram.locator('[data-node=irkut]')
    core.click();assert core.get_attribute('aria-pressed')=='true'
    irkut.click(modifiers=['Shift']);assert irkut.get_attribute('aria-pressed')=='true' and core.get_attribute('aria-pressed')=='true'
    core.click(modifiers=['Shift']);assert core.get_attribute('aria-pressed')=='false'
    irkut.press('Escape');assert diagram.locator('.diagram-node.selected').count()==0
    diagram.get_by_role('button',name='Увеличить схему').click()
    assert diagram.locator('.diagram-scale').inner_text()=='125%'
    diagram.get_by_role('button',name='Сбросить масштаб').click()
    assert diagram.locator('.diagram-scale').inner_text()=='100%'
    print('PASS: multiple diagram selection, Escape and zoom')
    for width in [320,390,768,1200]:
        pg.set_viewport_size({'width':width,'height':850})
        for path in pages:
            load(path);assert pg.evaluate('document.documentElement.scrollWidth <= innerWidth'),(path,width,pg.evaluate('document.documentElement.scrollWidth'))
            assert pg.locator('main').is_visible()
        print(f'PASS: {len(pages)} pages at {width}px, no horizontal overflow')
    pg.set_viewport_size({'width':390,'height':844});load(root/'index.html');pg.get_by_role('button',name='Синька').click();screenshot('astronika-mobile-preview.png')
    assert not errors,errors
    b.close()
