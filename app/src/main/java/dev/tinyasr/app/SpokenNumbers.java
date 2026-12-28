// SPDX-License-Identifier: GPL-3.0-or-later
package dev.tinyasr.app;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Local formatting of standalone cardinals, after spoken punctuation. */
final class SpokenNumbers {
    static final int ORIGINAL = 0, DIGITS = 1, WORDS = 2;
    private static final String[][] SMALL = {
        "zero one two three four five six seven eight nine ten eleven twelve thirteen fourteen fifteen sixteen seventeen eighteen nineteen".split(" "),
        "μηδέν ένα δύο τρία τέσσερα πέντε έξι επτά οκτώ εννέα δέκα έντεκα δώδεκα δεκατρία δεκατέσσερα δεκαπέντε δεκαέξι δεκαεπτά δεκαοκτώ δεκαεννέα".split(" ")
    };
    private static final String[][] TENS = {
        "_ _ twenty thirty forty fifty sixty seventy eighty ninety".split(" "),
        "_ _ είκοσι τριάντα σαράντα πενήντα εξήντα εβδομήντα ογδόντα ενενήντα".split(" ")
    };
    private static final String[] HUNDREDS =
        "_ εκατό διακόσια τριακόσια τετρακόσια πεντακόσια εξακόσια επτακόσια οκτακόσια εννιακόσια".split(" ");
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern TOKEN = Pattern.compile(
        "(?i)(?:https?://|www\\.)\\S+|[\\p{L}\\p{M}0-9._+%-]+@[\\p{L}0-9.-]+"
        + "|[\\p{L}0-9_-]+(?:\\.[\\p{L}0-9_-]+)+(?:[/?#]\\S*)?"
        + "|[0-9]+(?:[,:/][0-9]+)+|[\\p{L}\\p{M}0-9_]+");
    private static final Pattern JOIN = Pattern.compile("[ \\t-]+");
    private static final Pattern GREEK = Pattern.compile("[\u0370-\u03ff]");
    private static final Pattern INTEGER = Pattern.compile("0|[1-9][0-9]{0,2}");
    private static final Map<String,Integer> EL = new HashMap<>(), EN = new HashMap<>();

    private static String key(String word) {
        return MARKS.matcher(Normalizer.normalize(word.toLowerCase(Locale.ROOT), Normalizer.Form.NFD))
                .replaceAll("").replace('ς','σ');
    }

    private static String spell(int n, int lang) {
        if (n < 20) return SMALL[lang][n];
        if (n < 100) return TENS[lang][n/10] + (n%10 == 0 ? "" : (lang == 1 ? " " : "-") + SMALL[lang][n%10]);
        String high = lang == 1 ? HUNDREDS[n/100] : SMALL[0][n/100] + " hundred";
        if (n%100 == 0) return high;
        return high + (lang == 1 && n < 200 ? "ν " : " ") + spell(n%100,lang);
    }

    static {
        for (int n=0; n<1000; n++) {
            EL.put(key(spell(n,1)), n);
            EN.put(spell(n,0).replace('-', ' '), n);
            if (n>100 && n<200) EL.put(key("εκατό " + spell(n%100,1)), n);
        }
    }

    private static String alias(String word) {
        switch (word) {
            case "δυο": return "δυο";
            case "τρεισ": return "τρια";
            case "τεσσερισ": return "τεσσερα";
            case "εφτα": return "επτα";
            case "οχτω": return "οκτω";
            case "εννια": return "εννεα";
            case "δεκαεφτα": return "δεκαεπτα";
            case "δεκαοχτω": return "δεκαοκτω";
            case "δεκαεννια": return "δεκαεννεα";
            default: return word;
        }
    }
    private static final class Token {
        final int start, end;
        final String text, normalized;
        Token(Matcher m) {
            start=m.start(); end=m.end(); text=m.group(); normalized=alias(key(text));
        }
    }

    static String format(String input, int lang, int mode) {
        if (input == null || (mode != DIGITS && mode != WORDS) || lang<0 || lang>2) return input;
        int target = lang==2 ? (GREEK.matcher(input).find() ? 1 : 0) : lang;
        ArrayList<Token> tokens = new ArrayList<>();
        Matcher matcher = TOKEN.matcher(input);
        while (matcher.find()) tokens.add(new Token(matcher));
        int cursor = 0;
        StringBuilder out = new StringBuilder();
        for (int i=0; i<tokens.size(); i++) {
            Token t = tokens.get(i);
            String replacement = null;
            int last=i;
            if (mode == WORDS) {
                if (!INTEGER.matcher(t.text).matches()) continue;
                replacement=spell(Integer.parseInt(t.text),target);
                int p=t.start-1;
                while (p>=0 && (input.charAt(p)==' ' || input.charAt(p)=='\t')) p--;
                if (p<0 || ".!?;\n".indexOf(input.charAt(p))>=0)
                    replacement=Character.toUpperCase(replacement.charAt(0))+replacement.substring(1);
            } else {
                Map<String,Integer> dict=(lang==2 ? GREEK.matcher(t.text).find() : lang==1) ? EL : EN;
                if (!dict.containsKey(t.normalized) && !"εκατον".equals(t.normalized)) continue;
                String phrase="";
                for (int k=i; k<tokens.size() && k<i+5; k++) {
                    Token current=tokens.get(k);
                    if (k>i && !JOIN.matcher(input.substring(tokens.get(k-1).end,current.start)).matches()) break;
                    if (dict==EN && phrase.endsWith(" hundred") && current.normalized.equals("and")) continue;
                    phrase+=(k==i ? "" : " ")+current.normalized;
                    Integer value=dict.get(phrase);
                    if (value!=null) { last=k; replacement=value.toString(); }
                }
            }
            if (replacement==null) continue;
            out.append(input,cursor,t.start).append(replacement);
            cursor=tokens.get(last).end;
            i=last;
        }
        return cursor==0 ? input : out.append(input,cursor,input.length()).toString();
    }
}
