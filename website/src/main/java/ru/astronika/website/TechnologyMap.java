package ru.astronika.website;

import ru.astronika.linotype.web.*;
import java.util.List;

final class TechnologyMap {
    private static final ConnectionDiagram MAP = new ConnectionDiagram("technology",720,380,
        List.of(
            new ConnectionDiagram.Node("core","Ядро Орбита",12,12,164,50,"Ядро существующей Орбиты. Выделение переиспользуемых компонентов для других программ планируется.",""),
            new ConnectionDiagram.Node("linotype","Линотип",278,12,164,50,"Генерирует действующий сайт. Студия планируется.",Website.pageUrl("../products/linotype/")),
            new ConnectionDiagram.Node("irkut","Иркут",544,12,164,50,"Самостоятельный язык. Сейчас не используется другими продуктами Астроники.",Website.pageUrl("../products/irkut/")),
            new ConnectionDiagram.Node("orbita","Орбита",12,125,164,50,"Использует собственное ядро; его компоненты станут основой будущего Атласа.",Website.pageUrl("../products/orbita/")),
            new ConnectionDiagram.Node("atlas","Атлас",190,125,164,50,"Планируется на основе файловых компонентов Орбиты.",Website.pageUrl("../products/atlas/")),
            new ConnectionDiagram.Node("site","Сайт Астроники",366,125,164,50,"Работает на Линотипе.",Website.pageUrl("../")),
            new ConnectionDiagram.Node("studio","Линотип: Студия",544,125,164,50,"Будущая визуальная среда разработки.",""),
            new ConnectionDiagram.Node("rakurs","Ракурс",12,230,164,50,"Самостоятельный браузер; поддержка Линотипа не является обязательной зависимостью.",Website.pageUrl("../products/rakurs/")),
            new ConnectionDiagram.Node("photon","Фотон",190,230,164,50,"Будущий мессенджер.",Website.pageUrl("../products/photon/")),
            new ConnectionDiagram.Node("resonance","Резонанс",366,230,164,50,"Будущий медиаплеер.",Website.pageUrl("../products/resonance/")),
            new ConnectionDiagram.Node("quasar","Квазар",544,230,164,50,"Будущий локальный ИИ.",Website.pageUrl("../products/quasar/")),
            new ConnectionDiagram.Node("transit","Транзит",12,315,164,50,"Будущий VPN-клиент.",Website.pageUrl("../products/transit/"))
        ),List.of(
            new ConnectionDiagram.Edge("core","orbita",false,List.of(new ConnectionDiagram.Point(94,62),new ConnectionDiagram.Point(94,125))),
            new ConnectionDiagram.Edge("core","atlas",true,List.of(new ConnectionDiagram.Point(94,62),new ConnectionDiagram.Point(94,96),new ConnectionDiagram.Point(272,96),new ConnectionDiagram.Point(272,125))),
            new ConnectionDiagram.Edge("linotype","site",false,List.of(new ConnectionDiagram.Point(360,62),new ConnectionDiagram.Point(360,85),new ConnectionDiagram.Point(448,85),new ConnectionDiagram.Point(448,125))),
            new ConnectionDiagram.Edge("linotype","studio",true,List.of(new ConnectionDiagram.Point(360,62),new ConnectionDiagram.Point(360,74),new ConnectionDiagram.Point(626,74),new ConnectionDiagram.Point(626,125)))
        ));
    static Element render(){return MAP.render();}
    static void styles(Css css){MAP.styles(css);}
}
