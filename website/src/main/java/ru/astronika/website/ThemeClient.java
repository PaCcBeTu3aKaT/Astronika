package ru.astronika.website;
import ru.astronika.linotype.client.Browser;

/** Client Java compiled by Linotype, no handwritten JavaScript. */
public final class ThemeClient {
    public static void initialize() { Browser.restoreTheme("astronika-theme", "paper"); Browser.restorePreference("grid","normal"); Browser.restorePreference("scale","normal"); Browser.restorePreference("motion","on"); Browser.enableMailForm("feedback-form","georgekitaev.studio@gmail.com"); Browser.enablePageMotion("nav a[data-route-order]","data-route-order"); }
    public static void paper() { Browser.setTheme("astronika-theme", "paper"); }
    public static void graphite() { Browser.setTheme("astronika-theme", "dark"); }
    public static void blueprint() { Browser.setTheme("astronika-theme", "blue"); }
    public static void gridOff(){Browser.setPreference("grid","off");}
    public static void gridNormal(){Browser.setPreference("grid","normal");}
    public static void gridStrong(){Browser.setPreference("grid","strong");}
    public static void scaleSmall(){Browser.setPreference("scale","small");}
    public static void scaleNormal(){Browser.setPreference("scale","normal");}
    public static void scaleLarge(){Browser.setPreference("scale","large");}
    public static void motionOn(){Browser.setPreference("motion","on");}
    public static void motionOff(){Browser.setPreference("motion","off");}
}
