package ru.astronika.website;

import ru.astronika.linotype.web.*;
import java.util.List;
import static ru.astronika.linotype.web.Element.*;

/** Technical sketches, not approved replacement logos. */
final class ProductDrawings {
    static Element figure(String slug,String base){
        return illustration(group(DrawingAssets.PALETTES.stream().map(p->image(base+"assets/sketch-"+slug+"-"+p.name()+".svg","Условное обозначение продукта")
            .cssClass("diagram-"+p.name()).attr("width","180").attr("height","180")).toArray(Element[]::new)),illustrationCaption("РИС. 01 — УСЛОВНОЕ ОБОЗНАЧЕНИЕ"));
    }
    static void install(Website site,List<String> slugs){
        for(String slug:slugs)for(var p:DrawingAssets.PALETTES)site.asset("sketch-"+slug+"-"+p.name()+".svg",draw(slug,p).bytes());
    }
    private static SvgDrawing draw(String slug,DrawingAssets.Palette p){
        String ink=p.ink(),accent=p.accent();
        var d=DrawingAssets.guide(p).text(80,10,"130",ink,7);
        switch(slug){
            case "orbita" -> d.circle(90,90,32,ink,2.4,"none").ellipse(90,90,61,23,-40,ink,2)
                .path("M90 70V110M70 90H110",ink,1,"none")
                .path("M137 28Q141 44 156 48Q141 52 137 68Q133 52 118 48Q133 44 137 28Z","none",0,accent);
            case "irkut" -> d.path("M70 58L39 90L70 122M110 58L141 90L110 122",ink,3,"none")
                .line(103,46,77,134,accent,3,"none");
            case "linotype" -> d.rectangle(50,38,80,104,ink,2,"none")
                .path("M62 55H118M62 67H118M62 79H118M62 91H84M62 103H84M62 115H84M62 128H118",ink,1.4,"none")
                .rectangle(96,90,22,25,accent,2,"none");
            case "atlas" -> d.path("M39 61H78L90 73H141V125H39Z",ink,2.3,"none")
                .path("M56 93H122M56 105H104",accent,1.8,"none");
            case "photon" -> d.path("M45 115V52H135V108H76L45 130Z",ink,2,"none")
                .path("M58 84H74L83 67L96 101L106 84H122",accent,2,"none");
            case "rakurs" -> d.circle(90,90,47,ink,2,"none").path("M90 49L111 90L90 131L69 90Z",accent,2,"none")
                .path("M45 90H67M113 90H135M90 35V43M90 137V145",ink,1.2,"none");
            case "resonance" -> d.rectangle(39,51,102,78,ink,2,"none")
                .path("M47 90H61L73 68L88 113L104 69L119 90H133",accent,2,"none");
            case "quasar" -> d.circle(90,90,23,ink,2,"none").ellipse(90,90,60,24,45,ink,1.6).ellipse(90,90,60,24,-45,ink,1.6)
                .path("M90 70Q94 86 110 90Q94 94 90 110Q86 94 70 90Q86 86 90 70Z","none",0,accent);
            case "transit" -> d.path("M47 53H107L132 75L107 97H47M133 127H73L48 105",ink,2,"none")
                .path("M119 64L132 75L119 86M61 94L48 105L61 116",accent,2.4,"none");
            default -> throw new IllegalArgumentException("Unknown sketch: "+slug);
        }
        return d;
    }
}
