package ru.astronika.website;

import ru.astronika.linotype.web.*;
import java.nio.file.Path;
import java.util.*;
import java.io.IOException;
import static ru.astronika.linotype.web.Element.*;
import static ru.astronika.linotype.web.Website.pageUrl;

/** Astronika is a Java-authored site; HTML, CSS and JS are build outputs. */
public final class Main {
    private record Product(String number, String slug, String name, String description, String status, String technology, String source, String details, List<String> directions) {}
    private static final String GH = "https://github.com/PaCcBeTu3aKaT";
    private static final List<Product> PRODUCTS = List.of(
        new Product("01", "orbita", "Орбита", "Универсальная рабочая среда", "В разработке", "Java / JavaFX", GH + "/Journal-Workspace", "Рабочее пространство для файлов, документов, учебных материалов и расширений. Файловые компоненты Орбиты в дальнейшем станут основой Атласа.", List.of("Управление файлами и рабочими пространствами", "Работа с учебными материалами", "Настройки интерфейса и расширения")),
        new Product("02", "irkut", "Иркут", "Язык программирования", "В разработке", "Java", GH + "/Irkut", "Самостоятельный язык программирования и инструментарий разработки. Развивается отдельно от прикладных продуктов.", List.of("Компилятор и средства разработки", "Языковые и вычислительные библиотеки")),
        new Product("03", "atlas", "Атлас", "Файловый менеджер", "Концепция", "Java / Kotlin, Orbita Core", "", "Отдельный файловый менеджер на базе файловых компонентов Орбиты. Планируются настольная и Android-версии.", List.of("Вкладки и операции с файлами", "Архивы и сетевые хранилища", "Адаптация под Android")),
        new Product("04", "photon", "Фотон", "Мессенджер", "Концепция", "Java / Kotlin", "", "Самостоятельный мессенджер для повседневной переписки и звонков.", List.of("Сообщения, голосовые записи и видеосообщения", "Стикеры и локальное хранение медиа", "Голосовые и видеозвонки")),
        new Product("05", "rakurs", "Ракурс", "Веб-браузер", "Концепция", "Java / готовый движок", "", "Лёгкий браузер с перспективой собственного движка и подключаемых языковых сред исполнения. Совместимость с обычным вебом остаётся основой.", List.of("Сменные браузерные движки", "Расширения браузера", "Экспериментальное прямое исполнение Java и сторонних языков в будущем")),
        new Product("06", "resonance", "Резонанс", "Медиаплеер", "Концепция", "Java / Kotlin", "", "Медиаплеер с самостоятельным интерфейсом и возможностью настройки.", List.of("Локальные медиафайлы", "Библиотека и плейлисты", "Визуализация звука")),
        new Product("07", "quasar", "Квазар", "Локальный учебный ИИ", "Концепция", "Java", "", "Учебный помощник с приоритетом локальной работы, без обязательной подписки и облачного сервера.", List.of("Школьные дисциплины", "Локальное исполнение модели", "Работа с изображениями в перспективе")),
        new Product("08", "transit", "Транзит", "VPN-клиент", "Концепция", "Groovy / Kotlin", "", "Самостоятельный клиент для подключения к совместимым VPN-сервисам.", List.of("Настольная и мобильная версии", "Профили подключения", "Управление настройками")),
        new Product("09", "linotype", "Линотип", "Java-движок веб-приложений", "Рабочий прототип", "Java 27", "", "Линотип генерирует этот сайт из Java. Уже поддерживается ограниченная компиляция клиентского Java-кода. В перспективе — интерактивная графика и визуальная среда разработки Studio.", List.of("Генерация HTML, CSS и JavaScript из Java", "Многостраничные сайты и переиспользуемые компоненты", "В перспективе: 2D, 3D, Studio и дополнительные форматы экспорта"))
    );
    private static final List<Product> ACTIVE=List.of(PRODUCTS.get(0),PRODUCTS.get(1),PRODUCTS.get(8));
    private static final List<Product> LAB=PRODUCTS.subList(2,8);
    private static Element small(String value) {return compactText(value);}
    private static Element themeButton(String name,String value,String handler,boolean active) {
        return button("").attr("data-theme",value).attr("aria-label",name).attr("title",name).attr("aria-pressed",Boolean.toString(active)).onClick(handler);
    }
    private static Element header(String base) {
        return banner(linkGroup(pageUrl(base),image(base+"assets/logo.svg","").cssClass("brand-logo").attr("width","44").attr("height","44"),inlineGroup(emphasis("АСТРОНИКА"),small("ПРОГРАММНЫЕ ТЕХНОЛОГИИ"))).cssClass("brand"),
            group(themeButton("Бумага","paper","paper",true),themeButton("Графит","dark","graphite",false),themeButton("Синька","blue","blueprint",false),span("").cssClass("theme-indicator").attr("aria-hidden","true")).cssClass("themes").attr("role","group").attr("aria-label","Тема оформления"));
    }
    private static Element nav(String active,String base) {
        String[][] links={{"home","","Главная"},{"products","products","Продукты"},{"docs","docs","Документация"},{"about","about","Об Астронике"},{"creator","creator","О создателе"}};
        var children=new ArrayList<Element>();
        for(int i=0;i<links.length;i++) {
            var l=links[i]; var a=link(l[2],pageUrl(base+l[1]));
            children.add((l[0].equals(active)?linkGroup(pageUrl(base+l[1]),span(l[2]),span("").cssClass("nav-indicator").attr("aria-hidden","true")).attr("aria-current","page"):a).attr("data-route-order",Integer.toString(i)));
        }
        return navigation(children.toArray(Element[]::new)).attr("aria-label","Основная навигация");
    }
    private static Element stamp(String sheet,String title,String base) {
        int number=sheet.startsWith("ИЗДЕЛИЕ ")?8+Integer.parseInt(sheet.substring(8)):sheet.equals("ЛИСТ 03.09")?8:Integer.parseInt(sheet.substring(5));
        String count=String.format(Locale.ROOT,"ЛИСТ %02d / %02d",number,8+PRODUCTS.size());
        return group(group(small("РАЗРАБОТЧИК"),emphasis("АСТРОНИКА"),span("2026")),
            group(small("АСТ. WEB. 001"),emphasis(title),small(count+" / РЕД. 0.4.0"),
                link("Сформировано Линотипом",pageUrl(base+"products/linotype/")).cssClass("stamp-engine"))).cssClass("stamp");
    }
    private static Page page(String title,String active,String sheet,String base,Element... body) {
        var content=new ArrayList<>(Arrays.asList(body));content.add(stamp(sheet,title,base));
        return new Page(title+" — Астроника","ru",group(link("К содержанию","#main").cssClass("skip"),header(base),nav(active,base),Element.main(content.toArray(Element[]::new)).id("main").cssClass("sheet"),pageFooter(small("ASTRONIKA / 2026"),group(link("Настройки",pageUrl(base+"settings/")),link("Обратная связь",pageUrl(base+"feedback/")),link("GitHub ↗",GH)).cssClass("footer-links"))).cssClass("wrap"));
    }
    private static Element rows(List<Product> products,String base) {
        return group(products.stream().map(p->{String url=pageUrl(base+"products/"+p.slug);return article(compactGroup(span("АСТ"),lineBreak(),span(p.number)).cssClass("index"),group(subsectionTitle(link(p.name,url)),paragraph(p.description),small(p.status).cssClass("status")),link("Подробнее ↗",url).cssClass("more").attr("aria-label","Подробнее: "+p.name)).cssClass("product");}).toArray(Element[]::new));
    }
    private static Element sectionTitle(String name,String number) {return group(subheading(name),small(number)).cssClass("section-heading");}
    private static Element diagram(String base) {
        return illustration(DrawingAssets.emblem(base),illustrationCaption("РИС. 01 — ЭМБЛЕМА"));
    }
    private static Page home() {
        return page("Главная","home","ЛИСТ 01","",section(group(small("ОБЩИЙ КАТАЛОГ / 2026"),titleGroup(span("Программы"),lineBreak(),span("Астроники")),paragraph("Рабочие инструменты, прикладное ПО и собственные технологии разработки."),link("Перейти к каталогу ↘",pageUrl("products/")).cssClass("under")),diagram("")).cssClass("intro"),sectionTitle("Основные проекты","01 / 02 / 09"),rows(ACTIVE,""),sectionTitle("Лаборатория","03 — 08"),paragraph("Проекты на стадии исследования и проектирования."),rows(LAB.subList(0,3),""),textGroup(link("Все проекты →",pageUrl("products/"))));
    }
    private static Element spec(String label,String value) {return group(term(label),definition(value));}
    private static Page product(Product p, ReleaseCatalog releases) {
        String base="../../";var links=new ArrayList<Element>();
        if(!p.source.isEmpty()) {links.add(link("Исходный код на GitHub ↗",p.source));links.add(link("Релизы на GitHub ↗",p.source+"/releases"));}
        else links.add(paragraph("Публичный репозиторий пока не подключён."));
        if(p.slug.equals("linotype")) links.add(link("Документация Линотипа",pageUrl(base+"docs/linotype/")));
        return page(p.name,"products","ИЗДЕЛИЕ "+p.number,base,link("← Каталог",pageUrl(base+"products/")),section(group(textGroup(small("АСТ."+p.number+".000 / ПАСПОРТ ПРОДУКТА")),heading(p.name),paragraph(p.description)),ProductDrawings.figure(p.slug,base)).cssClass("intro product-intro"),paragraph(p.details).cssClass("product-description"),termList(spec("Технологии / направление",p.technology),spec("Состояние",p.status),spec("Загрузки",p.source.isEmpty()?"Публикация не подключена":"Список версий на GitHub")).cssClass("spec"),group(links.toArray(Element[]::new)).cssClass("body-links"),p.source.isEmpty()?group():releaseSection(p,releases),section(subheading(p.slug.equals("linotype")?"Возможности и планы":"Направления развития"),list(p.directions.stream().map(s->listItem(s)).toArray(Element[]::new))).cssClass("doc-section"));
    }
    private static Element releaseSection(Product p,ReleaseCatalog catalog) {
        var entry=catalog.find(p.slug,p.source);var release=entry.release();
        var content=new ArrayList<Element>();content.add(subheading("Последний опубликованный выпуск"));
        if(release!=null) {
            content.add(textGroup(link(release.version()+(release.prerelease()?" (предварительный выпуск)":"")+" ↗",release.url()).cssClass("doc-link")));
            if(release.assets().isEmpty()) content.add(paragraph("В выпуске нет отдельных файлов для скачивания."));
            else { var primary=release.assets().stream().filter(a->!a.name().endsWith(".sha256")&&!a.name().endsWith(".sig")).findFirst(); primary.ifPresent(a->content.add(textGroup(link("Скачать "+release.version(),a.url()).cssClass("action")))); content.add(list(release.assets().stream().map(a->listItem(link(a.name(),a.url()).cssClass("doc-link"))).toArray(Element[]::new))); }
        } else {
            String message=switch(entry.state()){case "empty"->"Репозиторий не вернул опубликованных выпусков.";case "unavailable"->"Не удалось обновить сведения о выпусках.";default->"Локальная сборка без синхронизации выпусков.";};
            content.add(paragraph(message));
        }
        content.add(textGroup(link("Все выпуски на GitHub ↗",p.source+"/releases").cssClass("doc-link")));
        return section(content.toArray(Element[]::new)).cssClass("doc-section");
    }
    private static Page about() {
        return page("Об Астронике","about","ЛИСТ 04","../",small("РАЗДЕЛ 04 / ОБЩИЕ СВЕДЕНИЯ"),heading("Астроника"),
            paragraph("Астроника — независимый проект разработки программного обеспечения, созданный в 2026 году."),
            paragraph("Мы разрабатываем самостоятельные приложения и инструменты, которые можно использовать без обязательной привязки к другим продуктам."),
            sectionTitle("Принципы разработки","01"),
            list(listItem("Самостоятельность продуктов и необязательные интеграции."),listItem("Удобство, настраиваемость и уважение к выбору пользователя."),listItem("Последовательное развитие и поддержка существующих программ.")),
            sectionTitle("Технологическая схема","02"),TechnologyMap.render(),
            textGroup(link("О создателе Астроники",pageUrl("../creator/")).cssClass("doc-link")));
    }
    private static Page creator() {
        return page("О создателе","creator","ЛИСТ 05","../",small("РАЗДЕЛ 05 / СВЕДЕНИЯ О РАЗРАБОТЧИКЕ"),heading("О создателе"),
            subheading("PaCcBeTu3aKaT"),paragraph("Создатель и независимый разработчик Астроники."),
            paragraph("Основное направление — Java и технологии JVM, прикладные программы и инструменты разработки."),
            sectionTitle("Проекты","01"),rows(ACTIVE,"../"),
            sectionTitle("Связь","02"),textGroup(link("GitHub ↗",GH).cssClass("doc-link")),textGroup(link("Написать создателю",pageUrl("../feedback/")).cssClass("doc-link")));
    }
    private static Element field(String name,String title,boolean multiline) {
        return group(label(title,name),multiline?textArea(name,4000):textInput(name,150)).cssClass("form-field");
    }
    private static Page feedback() {
        return page("Обратная связь","","ЛИСТ 06","../",small("РАЗДЕЛ 06 / ОБРАЩЕНИЯ"),heading("Обратная связь"),
            paragraph("Сообщите об ошибке, предложите улучшение или напишите создателю Астроники."),
            mailForm("feedback-form","georgekitaev.studio@gmail.com",
                group(label("Продукт","product"),selectField("product","Астроника","Орбита","Иркут","Линотип","Атлас","Ракурс","Фотон","Резонанс","Квазар","Транзит","Другое")).cssClass("form-field"),group(label("Тип обращения","kind"),selectField("kind","Предложение","Ошибка","Вопрос","Сотрудничество")).cssClass("form-field"),field("subject","Тема обращения",false),field("message","Сообщение",true),submitButton("Подготовить письмо").cssClass("action")),
            paragraph("Откроется почтовое приложение с заполненным письмом. Отправьте его самостоятельно. Сайт не хранит текст обращения на сервере."),
            textGroup(mailLink("georgekitaev.studio@gmail.com","georgekitaev.studio@gmail.com").cssClass("doc-link")));
    }
    private static Element choice(String key,String title,String... options) {
        var items=new ArrayList<Element>();
        for(int i=0;i<options.length;i+=3) items.add(button(options[i+1]).attr("data-pref",key).attr("data-value",options[i]).attr("aria-pressed","false").onClick(options[i+2]));
        return group(subheading(title),group(items.toArray(Element[]::new)).cssClass("choices")).cssClass("doc-section");
    }
    private static Page settings() {
        return page("Настройки","","ЛИСТ 07","../",small("РАЗДЕЛ 07 / ОФОРМЛЕНИЕ"),heading("Настройки"),
            paragraph("Настройки сохраняются в этом браузере."),
            choice("grid","Фоновая сетка","off","Без сетки","gridOff","normal","Мягкая","gridNormal","strong","Выраженная","gridStrong"),
            choice("scale","Размер текста","small","Меньше","scaleSmall","normal","Обычный","scaleNormal","large","Крупнее","scaleLarge"),
            choice("motion","Анимации","on","Включены","motionOn","off","Выключены","motionOff"),
            paragraph("Системная настройка уменьшенного движения также учитывается."));
    }
    public static void main(String[] args) throws IOException {
        if(args.length<2 || args.length>3) throw new IllegalArgumentException("Usage: Main <output-directory> <client-source> [release-snapshot]");
        var releases=ReleaseCatalog.load(args.length==3?Path.of(args[2]):null);
        var site = new Website(BlueprintTheme.stylesheet(), Path.of(args[1]), "logo.svg", "paper", "initialize", "Астроника — каталог независимых программных продуктов");
        site.addPage("",home());
        site.addPage("products",page("Продукты","products","ЛИСТ 02","../",small("РАЗДЕЛ 02 / НОМЕНКЛАТУРА"),heading("Продукты"),sectionTitle("Основные проекты","01 / 02 / 09"),rows(ACTIVE,"../"),sectionTitle("Лаборатория","03 — 08"),rows(LAB,"../")));
        site.addPage("docs",page("Документация","docs","ЛИСТ 03","../",small("РАЗДЕЛ 03 / ДОКУМЕНТАЦИЯ"),heading("Техническая библиотека"),paragraph("Руководства и исходные материалы. Документация пополняется по мере разработки."),sectionTitle("Доступные материалы","09"),textGroup(link("Линотип — начало работы",pageUrl("linotype/")).cssClass("doc-link")),sectionTitle("Репозитории","01 / 02"),rows(ACTIVE.subList(0,2),"../")));
        site.addPage("docs/linotype",page("Линотип — начало работы","docs","ЛИСТ 03.09","../../",link("← Документация",pageUrl("../")),heading("Линотип: начало работы"),paragraph("Сайт создаётся Java-программой. Структура, стили и клиентские обработчики преобразуются в стандартные файлы браузера."),sectionTitle("Сборка","01"),paragraph("Для сборки исходников требуется JDK 27 и Gradle Wrapper. Посетителю сайта Java не нужна."),codeBlock(inlineCode("./gradlew test :website:generateSite\n")),paragraph("Результат: website/build/site/. Для тестирования тем и переходов рекомендуем локальный HTTP-сервер."),sectionTitle("Ограничения","02"),paragraph("Клиентский компилятор поддерживает ограниченное подмножество Java. Полный Java API, Studio и графические движки ещё не реализованы.")));
        site.addPage("about",about());
        site.addPage("creator",creator());
        site.addPage("feedback",feedback());
        site.addPage("settings",settings());
        for(var p:PRODUCTS)site.addPage("products/"+p.slug,product(p,releases));
        for(String name:List.of("logo.svg","diagram.svg","diagram-dark.svg","diagram-blue.svg","fonts/PTSans-Regular.ttf","fonts/PTSans-Bold.ttf","fonts/PTSans-Italic.ttf","fonts/PTSans-BoldItalic.ttf","fonts/OFL-PTSans.txt")) {
            try(var in=Main.class.getResourceAsStream("/assets/"+name)){if(in==null)throw new IOException("Missing asset: "+name);site.asset(name,in.readAllBytes());}
        }
        DrawingAssets.install(site);
        ProductDrawings.install(site,PRODUCTS.stream().map(Product::slug).toList());
        site.build(Path.of(args[0]));
    }
}
