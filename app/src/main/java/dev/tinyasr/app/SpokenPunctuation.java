// SPDX-License-Identifier: GPL-3.0-or-later
package dev.tinyasr.app;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Offline formatting for keyboard and live dictation. Never rewrites text in the editor. */
final class SpokenPunctuation {
    static final int OFF=0, DIRECT=1, PREFIX=2;
    private static final Map<String,String> EL=new HashMap<>(), EN=new HashMap<>();
    private static final Pattern TOKENS=Pattern.compile(
        "(?i)(?:(?:https?://|www\\.)\\S+|[\\p{L}\\p{M}\\d_+.-]+@[\\p{L}\\p{M}\\d_.-]+|"+
        "[\\p{L}\\d_-]+(?:\\.[\\p{L}\\d_-]+)+(?:[/?#]\\S*)?)|[\\p{L}\\p{M}\\d_]+");
    private static final Pattern MARKS=Pattern.compile("\\p{M}+");
    private static final Pattern GAP=Pattern.compile("[ \\t,.:;?!·…–-]+");
    private static final Pattern QUESTION=Pattern.compile("[?](?=$|\\s|[»”\"…)\\]])");
    private static final String PUNCT=".,!?;:·…·";
    static {
        add(".", "τελεία", "period|full stop");
        add(",", "κόμμα", "comma");
        add("!", "θαυμαστικό", "exclamation mark|exclamation point");
        add(":", "άνω κάτω τελεία|άνω κάτω τελείες|άνω και κάτω τελεία|άνω και κάτω τελείες|διπλή τελεία", "colon");
        add("…", "αποσιωπητικά|τρεις τελείες", "ellipsis|three dots");
        add("—", "παύλα", "dash|em dash");
        add("(", "άνοιγμα παρένθεσης|ανοιχτή παρένθεση|ανοικτή παρένθεση", "open parenthesis|open parentheses|open bracket");
        add(")", "κλείσιμο παρένθεσης|κλειστή παρένθεση", "close parenthesis|close parentheses|close bracket");
        add("\n", "νέα γραμμή|καινούργια γραμμή|αλλαγή γραμμής", "new line|next line");
        add("\n\n", "νέα παράγραφος|καινούργια παράγραφος|αλλαγή παραγράφου", "new paragraph");
        add(";", "ερωτηματικό", "semicolon|semi colon");
        add("·", "άνω τελεία", "");
        add("?", "", "question mark");
        add("«", "άνοιγμα εισαγωγικών|ανοίγουν εισαγωγικά|ανοιχτά εισαγωγικά", "");
        add("»", "κλείσιμο εισαγωγικών|κλείνουν εισαγωγικά|κλειστά εισαγωγικά", "");
        add("“", "", "open quote|open quotes");
        add("”", "", "close quote|close quotes|end quote");
    }
    private static String key(String s) {
        return MARKS.matcher(Normalizer.normalize(s.toLowerCase(Locale.ROOT),Normalizer.Form.NFD))
                .replaceAll("").replace('ς','σ');
    }
    private static void add(String symbol, String el, String en) {
        for (String phrase:el.split("\\|")) if (!phrase.isEmpty()) EL.put(key(phrase),symbol);
        for (String phrase:en.split("\\|")) if (!phrase.isEmpty()) EN.put(key(phrase),symbol);
    }
    private static final class Word {
        final int start,end;
        final String normalized;
        Word(Matcher m) { start=m.start(); end=m.end(); normalized=key(m.group()); }
    }
    private static boolean horizontal(char c) { return c==' ' || c=='\t'; }
    private static char last(StringBuilder out) { return out.length()==0 ? 0 : out.charAt(out.length()-1); }
    private static void trim(StringBuilder out) {
        while(horizontal(last(out))) out.setLength(out.length()-1);
    }
    private static void space(StringBuilder out) {
        char c=last(out);
        if(c!=0 && !Character.isWhitespace(c) && "([{«“".indexOf(c)<0) out.append(' ');
    }
    private static boolean greekWord(String w) {
        for(int i=0;i<w.length();i++) if(w.charAt(i)>='\u0370' && w.charAt(i)<='\u03ff') return true;
        return false;
    }
    static final class Live {
        private final int language, mode, numbers;

        Live(String tag, int mode) { this(tag, mode, SpokenNumbers.ORIGINAL); }

        Live(String tag, int mode, int numbers) {
            this.numbers = numbers;
            String base = tag.split("[-_]", 2)[0];
            language = "el".equalsIgnoreCase(base) ? 1 : "en".equalsIgnoreCase(base) ? 0
                    : "auto".equalsIgnoreCase(base) ? 2 : -1;
            this.mode = mode;
        }

        String render(String committed, String partial) {
            String raw = committed;
            if (partial != null && !partial.isEmpty()) {
                raw = committed.isEmpty() ? partial : committed + " " + partial;
            }
            return language < 0 ? raw : format(raw, language, mode, numbers);
        }
    }

    static String format(String input, int language, int mode, int numbers) {
        String text = format(input, language, mode);
        return numbers == SpokenNumbers.ORIGINAL ? text : SpokenNumbers.format(text, language, numbers);
    }

    static String format(String input,int language,int mode) {
        if(input==null) return null;
        String s=language==1 ? QUESTION.matcher(input).replaceAll(";") : input;
        if(mode!=DIRECT && mode!=PREFIX) return s;
        ArrayList<Word> words=new ArrayList<>();
        Matcher m=TOKENS.matcher(s);
        while(m.find()) words.add(new Word(m));
        StringBuilder out=new StringBuilder();
        int cursor=0;
        boolean capitalize=false, changed=false;
        for(int i=0;i<words.size();i++) {
            Word first=words.get(i);
            boolean greek=language==1 || (language==2 && greekWord(first.normalized));
            Map<String,String> dictionary=greek?EL:EN;
            int k=i;
            if(mode==PREFIX) {
                if(!first.normalized.equals(greek?"συμβολο":"symbol")) continue;
                k++;
            }
            String phrase="",symbol=null;
            int end=-1;
            for(int t=k;t<words.size() && t<k+4;t++) {
                Word w=words.get(t);
                if(t>i && !GAP.matcher(s.substring(words.get(t-1).end,w.start)).matches()) break;
                // The adjective τέλεια and the noun τελεία have different stress.
                if(mode==DIRECT && t==i && s.substring(w.start,w.end).equalsIgnoreCase("τέλεια")) break;
                phrase+=(t==k?"":" ")+w.normalized;
                String candidate=dictionary.get(phrase);
                if(candidate!=null){symbol=candidate;end=t;}
            }
            if(symbol==null) continue;
            String part=s.substring(cursor,first.start);
            if(!changed) out.append(part);
            else if(appendWords(out,part,capitalize)) capitalize=false;
            trim(out);
            boolean mark=PUNCT.indexOf(symbol.charAt(0))>=0;
            if(mark) {
                while(PUNCT.indexOf(last(out))>=0) out.setLength(out.length()-1);
                trim(out);
                capitalize=".!?".contains(symbol) || (greek && ";".equals(symbol));
            } else if(symbol.startsWith("\n")) {
                capitalize=true;
            } else if("«“(—".contains(symbol)) {
                space(out);
            }
            if(!("»”)".contains(symbol) && last(out)==symbol.charAt(0))) out.append(symbol);
            cursor=words.get(end).end;
            while(cursor<s.length() && horizontal(s.charAt(cursor))) cursor++;
            // Ignore punctuation automatically attached to the spoken command.
            if(!"»”)".contains(symbol)) {
                while(cursor<s.length() && PUNCT.indexOf(s.charAt(cursor))>=0) cursor++;
            }
            changed=true;
            i=end;
        }
        if(!changed) return s;
        appendWords(out,s.substring(cursor),capitalize);
        return out.toString();
    }
    private static boolean appendWords(StringBuilder out,String part,boolean cap) {
        int start=0;
        while(start<part.length() && horizontal(part.charAt(start))) start++;
        if(start==part.length()) return false;
        if((PUNCT+"»”)]}\n").indexOf(part.charAt(start))<0) space(out);
        for(int i=start;i<part.length();i++){
            char c=part.charAt(i);
            if(cap && Character.isLetterOrDigit(c)){
                cap=false;
                if(!part.regionMatches(true,i,"https://",0,8) && !part.regionMatches(true,i,"http://",0,7)
                        && !part.regionMatches(true,i,"www.",0,4)) c=Character.toUpperCase(c);
            }
            out.append(c);
        }
        return true;
    }
}
