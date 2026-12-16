package ru.astronika.website;

import ru.astronika.linotype.web.Css;

/** Approved drawing-sheet theme. All rules are assembled by Linotype. */
final class BlueprintTheme {
    static Css stylesheet() {
        var css = new Css();
        css.rule(":root",
            "--bg", "#eeede5",
            "--ink", "#283c42",
            "--muted", "#506365",
            "--line", "#b6c3c0",
            "--grid", "rgba(55,95,95,.055)",
            "--accent", "#93411f",
            "--panel", "#e5e8df",
            "color-scheme", "light");
        css.rule(":root[data-theme=dark]",
            "--bg", "#14191f",
            "--ink", "#d5dedf",
            "--muted", "#a2b3b5",
            "--line", "#3a5257",
            "--grid", "rgba(90,170,160,.055)",
            "--accent", "#ff8a4c",
            "--panel", "#1b2529",
            "color-scheme", "dark");
        css.rule(":root[data-theme=blue]",
            "--bg", "#203e51",
            "--ink", "#e0e9e9",
            "--muted", "#b7cdd7",
            "--line", "#557689",
            "--grid", "rgba(170,210,220,.065)",
            "--accent", "#ffb071",
            "--panel", "#294a5c",
            "color-scheme", "dark");
        css.rule("*",
            "box-sizing", "border-box");
        css.rule("body",
            "margin", "0",
            "background", "var(--bg)",
            "color", "var(--ink)",
            "font", "16px/1.6 \"PT Sans\",Arial,sans-serif",
            "background-image", "linear-gradient(var(--grid) 1px,transparent 1px),linear-gradient(90deg,var(--grid) 1px,transparent 1px)",
            "background-size", "20px 20px");
        css.rule(".wrap",
            "max-width", "1040px",
            "margin", "auto",
            "padding", "0 24px");
        css.rule("a",
            "color", "inherit",
            "text-decoration", "none");
        css.rule("a:hover",
            "text-decoration", "underline",
            "text-underline-offset", "4px");
        css.rule("button",
            "font", "inherit",
            "color", "inherit",
            "cursor", "pointer");
        css.rule("a:focus-visible,button:focus-visible",
            "outline", "2px solid var(--accent)",
            "outline-offset", "4px");
        css.rule(".skip",
            "position", "absolute",
            "left", "8px",
            "top", "-100px",
            "background", "var(--bg)",
            "padding", "8px",
            "z-index", "5");
        css.rule(".skip:focus",
            "top", "8px");
        css.rule("small",
            "font", "11px/1.5 \"PT Mono\",monospace",
            "letter-spacing", "1px",
            "color", "var(--muted)");
        css.rule("header",
            "display", "flex",
            "align-items", "center",
            "gap", "12px",
            "padding", "24px 6px 16px");
        css.rule(".brand",
            "display", "flex",
            "align-items", "center",
            "gap", "12px");
        css.rule(".brand-logo",
            "width", "44px",
            "height", "44px");
        css.rule(".brand strong",
            "display", "block",
            "font-size", "23px",
            "letter-spacing", "3px",
            "line-height", "1.2");
        css.rule(".brand small",
            "display", "block",
            "font-size", "10px");
        css.rule(".themes",
            "margin-left", "auto",
            "display", "flex",
            "gap", "8px");
        css.rule(".themes button",
            "width", "28px",
            "height", "32px",
            "border", "0",
            "background", "transparent",
            "position", "relative",
            "padding", "0");
        css.rule(".themes button:before",
            "content", "\"\"",
            "position", "absolute",
            "inset", "7px 5px",
            "background", "#eeede5",
            "border", "1px solid #718183");
        css.rule(".themes button[data-theme=dark]:before",
            "background", "#14191f");
        css.rule(".themes button[data-theme=blue]:before",
            "background", "#203e51");
        css.rule(".themes button[aria-pressed=true]:after",
            "content", "\"\"",
            "position", "absolute",
            "bottom", "0",
            "left", "5px",
            "right", "5px",
            "height", "2px",
            "background", "var(--accent)");
        css.rule("nav",
            "display", "flex",
            "gap", "28px",
            "flex-wrap", "wrap",
            "border-bottom", "1px solid var(--line)",
            "padding", "0 6px");
        css.rule("nav a",
            "padding", "10px 0",
            "border-bottom", "2px solid transparent");
        css.rule("nav a[aria-current=page]",
            "border-color", "var(--accent)");
        css.rule(".sheet",
            "margin", "22px 0",
            "border", "1px solid var(--line)",
            "padding", "clamp(20px,4vw,48px)",
            "position", "relative");
        css.rule(".sheet:before,.sheet:after",
            "content", "\"+\"",
            "font", "19px monospace",
            "position", "absolute",
            "color", "var(--muted)",
            "background", "var(--bg)",
            "line-height", "12px");
        css.rule(".sheet:before",
            "left", "-6px",
            "top", "-6px");
        css.rule(".sheet:after",
            "right", "-6px",
            "bottom", "-6px");
        css.rule("h1",
            "font-size", "clamp(34px,6vw,65px)",
            "font-weight", "500",
            "line-height", "1.04",
            "letter-spacing", "-1.6px",
            "margin", "12px 0 16px");
        css.rule("h2",
            "font-size", "25px",
            "font-weight", "500",
            "margin", "0");
        css.rule("h3",
            "font-size", "19px",
            "margin", "0",
            "font-weight", "600");
        css.rule("p",
            "color", "var(--muted)",
            "margin", "8px 0 15px");
        css.rule(".intro",
            "display", "grid",
            "grid-template-columns", "1.5fr 1fr",
            "gap", "30px",
            "align-items", "center",
            "border-bottom", "1px solid var(--line)",
            "padding-bottom", "30px");
        css.rule(".intro p",
            "max-width", "440px");
        css.rule(".under",
            "border-bottom", "1px solid var(--accent)",
            "padding-bottom", "4px");
        css.rule("figure",
            "margin", "0",
            "max-width", "285px",
            "justify-self", "center");
        css.rule("figure img",
            "width", "100%",
            "display", "block");
        css.rule("figcaption",
            "font", "10px monospace",
            "color", "var(--muted)",
            "letter-spacing", "1px");
        css.rule(".section-heading",
            "display", "flex",
            "align-items", "baseline",
            "justify-content", "space-between",
            "gap", "12px",
            "margin", "26px 0 8px");
        css.rule(".product",
            "display", "grid",
            "grid-template-columns", "45px 1fr auto",
            "align-items", "center",
            "gap", "15px",
            "border-bottom", "1px solid var(--line)",
            "padding", "15px 0");
        css.rule(".product p",
            "font-size", "14px",
            "margin", "2px 0");
        css.rule(".status",
            "color", "var(--accent)",
            "letter-spacing", ".3px");
        css.rule(".more",
            "font-size", "13px",
            "white-space", "nowrap");
        css.rule(".stamp",
            "display", "grid",
            "grid-template-columns", "1fr 1.5fr",
            "border-top", "1px solid var(--line)",
            "margin-top", "32px",
            "font-size", "13px");
        css.rule(".stamp>div",
            "display", "grid",
            "padding", "12px 0",
            "align-content", "start");
        css.rule(".stamp>div+div",
            "border-left", "1px solid var(--line)",
            "padding-left", "16px");
        css.rule(".spec",
            "margin", "28px 0");
        css.rule(".spec div",
            "display", "grid",
            "grid-template-columns", "1fr 1.5fr",
            "border-bottom", "1px solid var(--line)",
            "padding", "12px 0",
            "gap", "15px");
        css.rule(".spec dt",
            "color", "var(--muted)");
        css.rule(".spec dd",
            "margin", "0");
        css.rule("footer",
            "display", "flex",
            "align-items", "center",
            "justify-content", "space-between",
            "padding", "0 6px 26px",
            "font-size", "13px");
        css.media("(max-width:520px)", m -> {
            m.rule("body",
                "font-size", "15px");
            m.rule(".wrap",
                "padding", "0 12px");
            m.rule("header",
                "padding", "16px 2px 12px",
                "gap", "4px");
            m.rule(".brand",
                "gap", "7px");
            m.rule(".brand-logo",
                "width", "32px",
                "height", "32px");
            m.rule(".brand strong",
                "font-size", "17px",
                "letter-spacing", "2px");
            m.rule(".brand small",
                "font-size", "8px",
                "letter-spacing", ".3px");
            m.rule(".themes",
                "gap", "0");
            m.rule(".themes button",
                "width", "23px");
            m.rule("nav",
                "gap", "16px",
                "padding", "0 2px",
                "font-size", "13px");
            m.rule(".sheet",
                "margin", "14px 0",
                "padding", "16px");
            m.rule(".intro",
                "grid-template-columns", "minmax(0,1.3fr) minmax(0,.8fr)",
                "gap", "10px",
                "padding-bottom", "22px");
            m.rule(".intro h1",
                "font-size", "clamp(27px,7vw,37px)");
            m.rule(".intro p",
                "font-size", "13px");
            m.rule("figcaption",
                "font-size", "8px");
            m.rule(".product",
                "grid-template-columns", "30px minmax(0,1fr) auto",
                "gap", "8px");
            m.rule(".product h3",
                "font-size", "17px");
            m.rule(".product p",
                "font-size", "12px");
            m.rule(".more",
                "font-size", "11px");
            m.rule(".section-heading h2",
                "font-size", "21px");
            m.rule(".section-heading small",
                "white-space", "nowrap");
            m.rule(".stamp",
                "font-size", "11px");
            m.rule(".stamp small",
                "font-size", "9px");
            m.rule(".spec",
                "font-size", "13px");
        });
        css.media("(max-width:350px)", m -> {
            m.rule(".intro",
                "grid-template-columns", "1fr");
            m.rule("figure",
                "max-width", "150px");
            m.rule(".brand small",
                "display", "none");
            m.rule(".product",
                "grid-template-columns", "26px 1fr");
            m.rule(".more",
                "grid-column", "2");
            m.rule(".stamp",
                "grid-template-columns", "1fr");
            m.rule(".stamp>div+div",
                "border-left", "0",
                "border-top", "1px solid var(--line)",
                "padding-left", "0");
        });
        css.rule(".brand-logo", "flex-shrink", "0");
        css.rule(".product-description", "max-width", "720px");
        css.rule(".body-links", "display", "flex", "gap", "18px", "flex-wrap", "wrap", "margin-top", "18px");
        css.rule(".body-links a, .doc-link", "text-decoration", "underline", "text-underline-offset", "4px");
        css.rule(".doc-section", "margin-top", "26px");
        css.rule(".doc-section li", "margin-bottom", "8px");
        css.rule("pre", "white-space", "pre-wrap", "overflow-wrap", "anywhere", "background", "var(--panel)", "padding", "16px", "font-size", "13px");
        css.rule(".theme-label", "position", "absolute", "width", "1px", "height", "1px", "overflow", "hidden", "clip-path", "inset(50%)");
        css.rule(".themes button", "min-height", "32px");
        css.rule(".product h3 a", "overflow-wrap", "anywhere");
        css.rule(".product > div", "min-width", "0");
        css.rule(".footer-links", "display", "flex", "gap", "16px", "flex-wrap", "wrap");
        css.rule("figure img", "height", "auto");
        css.rule(".diagram-dark, .diagram-blue", "display", "none");
        css.rule(":root[data-theme=dark] .diagram-paper, :root[data-theme=blue] .diagram-paper", "display", "none");
        css.rule(":root[data-theme=dark] .diagram-dark, :root[data-theme=blue] .diagram-blue", "display", "block", "filter", "none");
        css.media("(max-width: 420px)", m -> {
            m.rule("header", "flex-wrap", "wrap");
            m.rule(".themes button", "width", "32px");
            m.rule(".footer-links", "gap", "10px");
        });
        return css;
    }
}
