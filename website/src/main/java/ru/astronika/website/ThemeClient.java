package ru.astronika.website;
import ru.astronika.linotype.client.Browser;

/** Client Java compiled by Linotype, no handwritten JavaScript. */
public final class ThemeClient {
    public static void initialize() { Browser.restoreTheme("astronika-theme", "paper"); }
    public static void paper() { Browser.setTheme("astronika-theme", "paper"); }
    public static void graphite() { Browser.setTheme("astronika-theme", "dark"); }
    public static void blueprint() { Browser.setTheme("astronika-theme", "blue"); }
}
