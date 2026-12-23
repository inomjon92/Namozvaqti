package uz.namozvaqti.app;

import android.content.Context;

/**
 * O'zbek lotin yozuvidan kirill yozuviga o'girish. Ilovadagi barcha matnlar lotinda yoziladi
 * va foydalanuvchi kirillni tanlagan bo'lsa, ekranga chiqishdan oldin shu yerda o'giriladi.
 */
public final class Tr {

    private static volatile boolean cyrillic;

    private Tr() {}

    public static void init(Context ctx) {
        cyrillic = new Prefs(ctx).cyrillic();
    }

    public static boolean isCyrillic() { return cyrillic; }

    /** Ekranga chiqadigan har bir matn shu orqali o'tadi. */
    public static String t(String s) {
        return cyrillic ? toCyrillic(s) : s;
    }

    private static boolean isApostrophe(char c) {
        return c == '\'' || c == '\u2019' || c == '\u02BB' || c == '\u02BC' || c == '`' || c == '\u2018';
    }

    private static boolean isLatinLetter(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

    private static boolean isVowel(char c) {
        return "aeiouAEIOU".indexOf(c) >= 0;
    }

    public static String toCyrillic(String s) {
        if (s == null) return null;
        StringBuilder out = new StringBuilder(s.length());
        int n = s.length();
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            if (!isLatinLetter(c)) {
                // Harflar orasidagi tutuq belgisi: ma'no -> маъно.
                if (isApostrophe(c) && i > 0 && i + 1 < n && isLatinLetter(s.charAt(i - 1)) && isLatinLetter(s.charAt(i + 1))) {
                    out.append(Character.isUpperCase(s.charAt(i - 1)) && Character.isUpperCase(s.charAt(i + 1)) ? 'Ъ' : 'ъ');
                } else {
                    out.append(c);
                }
                continue;
            }
            boolean up = Character.isUpperCase(c);
            char lc = Character.toLowerCase(c);
            char next = i + 1 < n ? s.charAt(i + 1) : 0;
            char nextLc = Character.toLowerCase(next);
            // Butun so'z katta harflarda bo'lsa (HOZIR), ikki harfli tovushlar ham katta yoziladi.
            boolean nextUp = next != 0 && Character.isUpperCase(next);
            boolean prevLetter = i > 0 && isLatinLetter(s.charAt(i - 1));
            String r;
            int skip = 0;
            if ((lc == 'o' || lc == 'g') && next != 0 && isApostrophe(next)) {
                r = lc == 'o' ? "ў" : "ғ";
                skip = 1;
            } else if (lc == 's' && nextLc == 'h') {
                r = "ш";
                skip = 1;
            } else if (lc == 'c' && nextLc == 'h') {
                r = "ч";
                skip = 1;
            } else if (lc == 'y' && (nextLc == 'o' || nextLc == 'u' || nextLc == 'a' || nextLc == 'e')
                    && !(nextLc == 'o' && i + 2 < n && isApostrophe(s.charAt(i + 2)))) {
                if (nextLc == 'o') r = "ё";
                else if (nextLc == 'u') r = "ю";
                else if (nextLc == 'a') r = "я";
                else r = "е";
                skip = 1;
            } else {
                switch (lc) {
                    case 'a': r = "а"; break;
                    case 'b': r = "б"; break;
                    case 'c': r = "с"; break;
                    case 'd': r = "д"; break;
                    case 'e': r = (!prevLetter || isVowel(s.charAt(i - 1))) ? "э" : "е"; break;
                    case 'f': r = "ф"; break;
                    case 'g': r = "г"; break;
                    case 'h': r = "ҳ"; break;
                    case 'i': r = "и"; break;
                    case 'j': r = "ж"; break;
                    case 'k': r = "к"; break;
                    case 'l': r = "л"; break;
                    case 'm': r = "м"; break;
                    case 'n': r = "н"; break;
                    case 'o': r = "о"; break;
                    case 'p': r = "п"; break;
                    case 'q': r = "қ"; break;
                    case 'r': r = "р"; break;
                    case 's': r = "с"; break;
                    case 't': r = "т"; break;
                    case 'u': r = "у"; break;
                    case 'v': r = "в"; break;
                    case 'w': r = "в"; break;
                    case 'x': r = "х"; break;
                    case 'y': r = "й"; break;
                    case 'z': r = "з"; break;
                    default: r = String.valueOf(c); break;
                }
            }
            if (up) {
                boolean allCaps = skip == 0 ? (nextUp || (i > 0 && Character.isUpperCase(s.charAt(i - 1)) && !nextIsLower(s, i + 1)))
                        : nextUp;
                r = r.toUpperCase();
                if (!allCaps && r.length() > 1) r = r.charAt(0) + r.substring(1).toLowerCase();
            }
            out.append(r);
            i += skip;
        }
        return out.toString();
    }

    private static boolean nextIsLower(String s, int i) {
        return i < s.length() && Character.isLowerCase(s.charAt(i));
    }
}
