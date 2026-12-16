package ru.astronika.linotype.client;
/** Client API recognized by the prototype compiler, not a JVM DOM implementation. */
public final class Browser {
    private Browser() {}
    public static void text(String id, String value) { throw new UnsupportedOperationException("Browser API executes in the exported client"); }
    public static void setTheme(String storageKey, String value) { throw new UnsupportedOperationException("Browser API executes in the exported client"); }
    public static void restoreTheme(String storageKey, String fallback) { throw new UnsupportedOperationException("Browser API executes in the exported client"); }
}
