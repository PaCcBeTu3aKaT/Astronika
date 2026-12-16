package ru.astronika.website;

import ru.astronika.linotype.web.*;
import java.util.List;
import static ru.astronika.linotype.web.Element.*;

final class DrawingAssets {
    record Palette(String name,String ink,String guide,String accent) {}
    static final List<Palette> PALETTES=List.of(new Palette("paper","#303D3F","#8E9C94","#A8542D"),new Palette("dark","#CED1C8","#536061","#DD8951"),new Palette("blue","#D1DCD9","#7092A3","#F2AC75"));
    static String name(String key,Palette p,int layer){return key+"-"+p.name+"-"+layer+".svg";}
    static SvgDrawing guide(Palette p) {
        return new SvgDrawing(180,180).rectangle(25,25,130,130,p.guide,.65,"3 3")
            .line(90,5,90,175,p.guide,.7,"8 3 2 3").line(8,90,172,90,p.guide,.7,"8 3 2 3")
            .line(25,25,25,9,p.guide,.65,"none").line(155,25,155,9,p.guide,.65,"none")
            .line(25,14,155,14,p.guide,.65,"none").line(20,19,30,9,p.guide,.65,"none")
            .line(150,19,160,9,p.guide,.65,"none");
    }
    static void install(Website site){
        for(var p:PALETTES) {
            var construction=guide(p).path("M155 90L170 50H178M44 125L19 170H3",p.guide,.6,"none");
            var outline=new SvgDrawing(180,180).circle(90,90,62,p.ink,3,"89 8.4").ellipse(90,90,34,62,45,p.ink,1.2).ellipse(90,90,34,62,-45,p.ink,1.2);
            var star=new SvgDrawing(180,180).path("M90 59Q96 84 121 90Q96 96 90 121Q84 96 59 90Q84 84 90 59Z","none",0,p.accent);
            var notation=new SvgDrawing(180,180).text(81,11,"130",p.ink,7).text(151,46,"А.01",p.ink,7);
            var layers=List.of(construction,outline,star,notation);
            for(int i=0;i<layers.size();i++)site.asset(name("emblem",p,i),layers.get(i).bytes());
        }
    }
    static Element emblem(String base){
        return group(PALETTES.stream().map(p->group(group(java.util.stream.IntStream.range(0,4)
            .mapToObj(i->image(base+"assets/"+name("emblem",p,i),"").cssClass("drawing-layer layer-"+i).attr("width","180").attr("height","180"))
            .toArray(Element[]::new)).cssClass("drawing-stack")).cssClass("diagram-"+p.name)).toArray(Element[]::new))
            .attr("role","img").attr("aria-label","Чертёж эмблемы Астроники");
    }
}
