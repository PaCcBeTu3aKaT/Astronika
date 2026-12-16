package ru.astronika.website;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.net.URI;

/** Optional build-time snapshot; no GitHub credentials or live API calls reach visitors. */
final class ReleaseCatalog {
    record Asset(String name,String url) {}
    record Release(String version,String url,boolean prerelease,List<Asset> assets) {}
    record Entry(String state,Release release) {}
    private final Properties data;
    private ReleaseCatalog(Properties data) {this.data=data;}
    static ReleaseCatalog load(Path path) throws IOException {
        var props=new Properties();
        if(path!=null && Files.isRegularFile(path)) try(var in=Files.newBufferedReader(path)){props.load(in);}
        return new ReleaseCatalog(props);
    }
    Entry find(String slug,String repository) {
        String state=data.getProperty(slug+".state","offline");
        if(!state.equals("published")) return new Entry(state.equals("empty")?"empty":state.equals("unavailable")?"unavailable":"offline",null);
        String version=data.getProperty(slug+".version","");String url=data.getProperty(slug+".url","");
        if(version.isBlank() || !allowed(url,repository+"/releases/tag/")) return new Entry("unavailable",null);
        List<Asset> assets=new ArrayList<>();
        int count;
        try {count=Integer.parseInt(data.getProperty(slug+".assets","0"));} catch(NumberFormatException e){count=0;}
        for(int i=0;i<Math.min(count,100);i++) {
            String name=data.getProperty(slug+".asset."+i+".name","");String download=data.getProperty(slug+".asset."+i+".url","");
            if(!name.isBlank() && allowed(download,repository+"/releases/download/")) assets.add(new Asset(name,download));
        }
        return new Entry("published",new Release(version,url,Boolean.parseBoolean(data.getProperty(slug+".prerelease","false")),List.copyOf(assets)));
    }
    private static boolean allowed(String url,String prefix) {
        if(!url.startsWith(prefix) || url.length()==prefix.length() || url.chars().anyMatch(c->c<=32 || c==127) || url.contains("\\")) return false;
        try {var u=URI.create(url);return "https".equals(u.getScheme()) && "github.com".equals(u.getHost()) && u.getUserInfo()==null && u.getPort()==-1 && u.getFragment()==null && u.normalize().equals(u);} catch(IllegalArgumentException e){return false;}
    }
}
