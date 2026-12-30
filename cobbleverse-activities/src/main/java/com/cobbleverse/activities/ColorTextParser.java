package com.cobbleverse.activities;

import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_5250;
import net.minecraft.class_5251;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 100% Server-side rich text parser for Vanilla Anvil renaming & /doiten command.
 * Supports:
 * - Legacy '&' colors: &0-&9, &a-&f
 * - Legacy '&' formats: &l (bold), &o (italic), &n (underline), &m (strikethrough), &k (obfuscated), &r (reset), && (literal &)
 * - 16M Hex colors: &#RRGGBB or <#RRGGBB>
 * - Smooth multi-stop RGB gradients: <#RRGGBB:#RRGGBB[:#RRGGBB...]>text</g> or <gradient:#RRGGBB:#RRGGBB>text</gradient>
 *   (auto-closes at end of string if closing tag is omitted — ideal for the 50-char Vanilla Anvil box!)
 * - Automatically sets italic=false by default unless &o is explicitly toggled on.
 */
public final class ColorTextParser {
    private static final Pattern HEX_TAG_OR_GRADIENT = Pattern.compile(
        "(?i)<(?:gradient:)?(#[0-9a-f]{6}(?::#[0-9a-f]{6})*)>"
    );
    private static final Pattern CLOSE_GRADIENT = Pattern.compile("(?i)</(?:g|gradient)>");

    private ColorTextParser() {}

    /**
     * Returns true ONLY if the input actually contains a valid color/format/hex/gradient token.
     * Ordinary text like "Tom & Jerry" returns false so Vanilla Anvil behavior stays 100% untouched.
     */
    public static boolean hasFormatCodes(String raw) {
        if (raw == null || raw.isEmpty()) return false;
        int len = raw.length();
        for (int i = 0; i < len - 1; i++) {
            char c = raw.charAt(i);
            if (c == '&') {
                char next = raw.charAt(i + 1);
                if (next == '#' && i + 7 < len && isHex6(raw, i + 2)) {
                    return true;
                }
                if (isLegacyCode(next) || next == '&') {
                    return true;
                }
            } else if (c == '<') {
                Matcher m = HEX_TAG_OR_GRADIENT.matcher(raw);
                if (m.find(i) && m.start() == i) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Parses raw text with &, &#RRGGBB, <#RRGGBB>, and gradient tags into a styled Minecraft MutableComponent.
     * Defaults italic=false so renamed items look crisp instead of slanted vanilla italic.
     */
    public static class_5250 parse(String raw) {
        if (raw == null || raw.isEmpty()) {
            return class_2561.method_43470("").method_10862(defaultStyle());
        }

        class_5250 root = class_2561.method_43470("").method_10862(defaultStyle());
        StyleState st = new StyleState();
        StringBuilder buf = new StringBuilder();

        int i = 0;
        int len = raw.length();
        while (i < len) {
            char c = raw.charAt(i);

            // 1. Check gradient or single hex tag: <#RRGGBB> or <#RRGGBB:#RRGGBB...>text</g>
            if (c == '<') {
                Matcher gm = HEX_TAG_OR_GRADIENT.matcher(raw);
                if (gm.find(i) && gm.start() == i) {
                    String colorListStr = gm.group(1);
                    int tagEnd = gm.end();
                    String[] hexParts = colorListStr.split(":");
                    if (hexParts.length == 1) {
                        // Single <#RRGGBB> hex color
                        flush(root, buf, st);
                        int rgb = Integer.parseInt(hexParts[0].substring(1), 16);
                        st.setColor(rgb);
                        i = tagEnd;
                        continue;
                    } else {
                        // Multi-stop gradient! Find optional closing </g> or </gradient>, else run to end of string
                        flush(root, buf, st);
                        int[] stops = new int[hexParts.length];
                        for (int k = 0; k < hexParts.length; k++) {
                            stops[k] = Integer.parseInt(hexParts[k].substring(1), 16);
                        }
                        Matcher cm = CLOSE_GRADIENT.matcher(raw);
                        int contentEnd;
                        int nextIdx;
                        if (cm.find(tagEnd)) {
                            contentEnd = cm.start();
                            nextIdx = cm.end();
                        } else {
                            contentEnd = len;
                            nextIdx = len;
                        }
                        String inner = raw.substring(tagEnd, contentEnd);
                        appendGradient(root, inner, stops, st);
                        i = nextIdx;
                        continue;
                    }
                }
                // Swallow stray closing tags gracefully
                Matcher cm = CLOSE_GRADIENT.matcher(raw);
                if (cm.find(i) && cm.start() == i) {
                    i = cm.end();
                    continue;
                }
            }

            // 2. Check '&' codes: &&, &#RRGGBB, &0-&f, &l/&o/&n/&m/&k/&r
            if (c == '&' && i + 1 < len) {
                char next = raw.charAt(i + 1);
                if (next == '&') {
                    buf.append('&');
                    i += 2;
                    continue;
                }
                if (next == '#' && i + 7 < len && isHex6(raw, i + 2)) {
                    flush(root, buf, st);
                    int rgb = Integer.parseInt(raw.substring(i + 2, i + 8), 16);
                    st.setColor(rgb);
                    i += 8;
                    continue;
                }
                if (isLegacyCode(next)) {
                    flush(root, buf, st);
                    st.applyLegacy(Character.toLowerCase(next));
                    i += 2;
                    continue;
                }
            }

            buf.append(c);
            i++;
        }

        flush(root, buf, st);
        return root;
    }

    private static void appendGradient(class_5250 root, String inner, int[] stops, StyleState baseState) {
        if (inner == null || inner.isEmpty()) return;

        // First collect visible code points & their active format flags (allowing &l/&o/&n/&m/&k inside gradient!)
        List<Integer> codePoints = new ArrayList<>();
        List<StyleState> styles = new ArrayList<>();
        StyleState cur = baseState.copy();

        int i = 0;
        int len = inner.length();
        while (i < len) {
            char c = inner.charAt(i);
            if (c == '&' && i + 1 < len) {
                char next = inner.charAt(i + 1);
                if (next == '&') {
                    codePoints.add((int) '&');
                    styles.add(cur.copy());
                    i += 2;
                    continue;
                }
                char low = Character.toLowerCase(next);
                if (low == 'l' || low == 'o' || low == 'n' || low == 'm' || low == 'k' || low == 'r') {
                    cur.applyLegacy(low);
                    i += 2;
                    continue;
                }
            }
            int cp = inner.codePointAt(i);
            codePoints.add(cp);
            styles.add(cur.copy());
            i += Character.charCount(cp);
        }

        int n = codePoints.size();
        if (n == 0) return;

        for (int idx = 0; idx < n; idx++) {
            float t = (n == 1) ? 0.0f : (float) idx / (float) (n - 1);
            int rgb = sampleGradient(stops, t);
            StyleState charStyle = styles.get(idx);
            charStyle.rgb = rgb;
            String ch = new String(Character.toChars(codePoints.get(idx)));
            root.method_10852(class_2561.method_43470(ch).method_10862(charStyle.toMinecraftStyle()));
        }
    }

    private static int sampleGradient(int[] stops, float t) {
        if (stops.length == 1) return stops[0];
        float clamped = Math.max(0.0f, Math.min(1.0f, t));
        float scaled = clamped * (stops.length - 1);
        int seg = Math.min(stops.length - 2, (int) Math.floor(scaled));
        float localT = scaled - seg;

        int c1 = stops[seg];
        int c2 = stops[seg + 1];
        int r = Math.round(((c1 >> 16) & 0xFF) + (((c2 >> 16) & 0xFF) - ((c1 >> 16) & 0xFF)) * localT);
        int g = Math.round(((c1 >> 8) & 0xFF) + (((c2 >> 8) & 0xFF) - ((c1 >> 8) & 0xFF)) * localT);
        int b = Math.round((c1 & 0xFF) + ((c2 & 0xFF) - (c1 & 0xFF)) * localT);
        return ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    private static void flush(class_5250 root, StringBuilder buf, StyleState st) {
        if (buf.isEmpty()) return;
        root.method_10852(class_2561.method_43470(buf.toString()).method_10862(st.toMinecraftStyle()));
        buf.setLength(0);
    }

    private static class_2583 defaultStyle() {
        return class_2583.field_24360.method_10978(false);
    }

    private static boolean isHex6(String s, int start) {
        if (start + 6 > s.length()) return false;
        for (int i = 0; i < 6; i++) {
            char c = s.charAt(start + i);
            boolean ok = (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
            if (!ok) return false;
        }
        return true;
    }

    private static boolean isLegacyCode(char c) {
        char low = Character.toLowerCase(c);
        return (low >= '0' && low <= '9')
            || (low >= 'a' && low <= 'f')
            || low == 'k' || low == 'l' || low == 'm' || low == 'n' || low == 'o' || low == 'r';
    }

    private static int legacyColorRgb(char code) {
        return switch (code) {
            case '0' -> 0x000000;
            case '1' -> 0x0000AA;
            case '2' -> 0x00AA00;
            case '3' -> 0x00AAAA;
            case '4' -> 0xAA0000;
            case '5' -> 0xAA00AA;
            case '6' -> 0xFFAA00;
            case '7' -> 0xAAAAAA;
            case '8' -> 0x555555;
            case '9' -> 0x5555FF;
            case 'a' -> 0x55FF55;
            case 'b' -> 0x55FFFF;
            case 'c' -> 0xFF5555;
            case 'd' -> 0xFF55FF;
            case 'e' -> 0xFFFF55;
            case 'f' -> 0xFFFFFF;
            default -> -1;
        };
    }

    private static final class StyleState {
        Integer rgb = null; // null = inherit white/default
        boolean bold = false;
        boolean italic = false;
        boolean underlined = false;
        boolean strikethrough = false;
        boolean obfuscated = false;

        void setColor(int colorRgb) {
            this.rgb = colorRgb;
            this.bold = false;
            this.italic = false;
            this.underlined = false;
            this.strikethrough = false;
            this.obfuscated = false;
        }

        void reset() {
            this.rgb = null;
            this.bold = false;
            this.italic = false;
            this.underlined = false;
            this.strikethrough = false;
            this.obfuscated = false;
        }

        void applyLegacy(char low) {
            int col = legacyColorRgb(low);
            if (col >= 0) {
                setColor(col);
                return;
            }
            switch (low) {
                case 'l' -> this.bold = true;
                case 'o' -> this.italic = true;
                case 'n' -> this.underlined = true;
                case 'm' -> this.strikethrough = true;
                case 'k' -> this.obfuscated = true;
                case 'r' -> reset();
                default -> {}
            }
        }

        StyleState copy() {
            StyleState s = new StyleState();
            s.rgb = this.rgb;
            s.bold = this.bold;
            s.italic = this.italic;
            s.underlined = this.underlined;
            s.strikethrough = this.strikethrough;
            s.obfuscated = this.obfuscated;
            return s;
        }

        class_2583 toMinecraftStyle() {
            class_2583 st = class_2583.field_24360.method_10978(this.italic);
            if (this.rgb != null) {
                st = st.method_27703(class_5251.method_27717(this.rgb));
            }
            if (this.bold) st = st.method_10982(Boolean.TRUE);
            if (this.underlined) st = st.method_30938(Boolean.TRUE);
            if (this.strikethrough) st = st.method_36140(Boolean.TRUE);
            if (this.obfuscated) st = st.method_36141(Boolean.TRUE);
            return st;
        }
    }
}
