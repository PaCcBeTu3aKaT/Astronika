package ru.astronika.linotype.web;

import java.util.*;
import static ru.astronika.linotype.web.Element.*;

/** A reusable, keyboard-accessible diagram with CSS-generated orthogonal connections. */
public final class ConnectionDiagram {
    public record Point(int x,int y) {}
    public record Node(String id,String label,int x,int y,int width,int height,String description,String url) {}
    public record Edge(String from,String to,boolean planned,List<Point> points) {}
    private final String id;
    private final int width,height;
    private final List<Node> nodes;
    private final List<Edge> edges;
    public ConnectionDiagram(String id,int width,int height,List<Node> nodes,List<Edge> edges){
        this.id=id;this.width=width;this.height=height;this.nodes=List.copyOf(nodes);this.edges=List.copyOf(edges);
        if(!id.matches("[a-z][a-z0-9-]*")||width<=0||height<=0)throw new IllegalArgumentException("Invalid diagram");
        var keys=new HashSet<String>();
        for(var n:nodes) if(!n.id.matches("[a-z][a-z0-9-]*")||!keys.add(n.id)||n.x<0||n.y<0||n.width<=0||n.height<=0||n.x+n.width>width||n.y+n.height>height)throw new IllegalArgumentException("Invalid node");
        for(var e:edges) if(!keys.contains(e.from)||!keys.contains(e.to)||e.points.size()<2)throw new IllegalArgumentException("Invalid edge");
    }
    private String key(Node n){return id+"-"+n.id;}
    private String line(int i,int j){return id+"-edge-"+i+"-"+j;}
    private static String pct(double n,double whole){return String.format(Locale.ROOT,"%.5f%%",100*n/whole);}
    public Element render(){
        var items=new ArrayList<Element>();
        for(int i=0;i<edges.size();i++)for(int j=1;j<edges.get(i).points.size();j++)items.add(span("").cssClass("connection "+line(i,j)).attr("aria-hidden","true"));
        for(var n:nodes)items.add(link(n.label,"#"+key(n)).id(key(n)).cssClass("diagram-node"));
        var details=new ArrayList<Element>();
        details.add(paragraph("Выберите узел, чтобы увидеть его назначение и связи.").cssClass("diagram-hint"));
        for(var n:nodes)details.add(group(subheading(n.label),paragraph(n.description),n.url.isEmpty()?group():textGroup(link("Подробнее",n.url).cssClass("doc-link"))).cssClass("diagram-detail detail-"+n.id));
        return group(group(group(items.toArray(Element[]::new)).cssClass("diagram-canvas")).cssClass("diagram-scroll"),paragraph("Сплошная линия — реализованная связь. Пунктир — планируемая."),group(details.toArray(Element[]::new)),textGroup(link("Показать всю схему","#"+id).cssClass("doc-link"))).id(id).cssClass("connection-diagram");
    }
    public void styles(Css css){
        String root="#"+id;
        css.rule(root+" .diagram-scroll","overflow-x","auto");
        css.rule(root+" .diagram-canvas","position","relative","min-width","540px","aspect-ratio",width+" / "+height);
        css.rule(root+" .diagram-node","position","absolute","display","grid","place-items","center","text-align","center","border","1px solid var(--line)","background","var(--bg)","padding","4px","font-size","13px","z-index","1","transition","opacity 180ms ease,border-color 180ms ease");
        css.rule(root+" .connection","position","absolute","height","0","border-top","1px solid var(--muted)","transform-origin","left center","transition","opacity 180ms ease");
        css.rule(root+" .diagram-detail","display","none");
        for(var n:nodes)css.rule("#"+key(n),"left",pct(n.x,width),"top",pct(n.y,height),"width",pct(n.width,width),"height",pct(n.height,height));
        for(int i=0;i<edges.size();i++){
            var e=edges.get(i);
            for(int j=1;j<e.points.size();j++){
                var a=e.points.get(j-1);var b=e.points.get(j);
                double dx=b.x-a.x,dy=b.y-a.y;
                css.rule(root+" ."+line(i,j),"left",pct(a.x,width),"top",pct(a.y,height),"width",pct(Math.hypot(dx,dy),width),"transform","rotate("+Math.toDegrees(Math.atan2(dy,dx))+"deg)","border-top-style",e.planned?"dashed":"solid");
            }
        }
        for(var n:nodes){
            String selected=root+":has(#"+key(n)+":target)";
            css.rule(selected+" .diagram-node,"+selected+" .connection","opacity",".28");
            css.rule(selected+" #"+key(n),"opacity","1","border-color","var(--accent)","color","var(--accent)");
            css.rule(selected+" .diagram-hint","display","none");
            css.rule(selected+" .detail-"+n.id,"display","block");
            for(int i=0;i<edges.size();i++){
                var e=edges.get(i);
                if(!e.from.equals(n.id)&&!e.to.equals(n.id))continue;
                String other=e.from.equals(n.id)?e.to:e.from;
                css.rule(selected+" #"+id+"-"+other,"opacity","1");
                for(int j=1;j<e.points.size();j++)css.rule(selected+" ."+line(i,j),"opacity","1","border-top-color","var(--accent)");
            }
        }
    }
}
