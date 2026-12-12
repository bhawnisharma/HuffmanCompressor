package lab;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;

/**
 * Abstract class + concrete subclasses = runtime polymorphism.
 * Also uses StringBuilder, StringTokenizer, wrapper classes and string methods.
 */
public final class Analyzers {

    private Analyzers() { }

    public abstract static class BaseAnalyzer implements TextAnalyzer {
        private final String name;

        protected BaseAnalyzer(String name) {
            this.name = name;
        }

        @Override
        public String name() { return name; }

        @Override
        public String analyze(String text) {
            return compute(text == null ? "" : text);
        }

        protected abstract String compute(String text);
    }

    public static class VowelAnalyzer extends BaseAnalyzer {
        public VowelAnalyzer() { super("Vowels"); }

        @Override
        protected String compute(String text) {
            int vowels = 0, letters = 0;
            for (char c : text.toLowerCase().toCharArray()) {
                if (Character.isLetter(c)) {
                    letters++;
                    if ("aeiou".indexOf(c) >= 0) vowels++;
                }
            }
            return vowels + " vowels, " + (letters - vowels) + " consonants";
        }
    }

    public static class WordAnalyzer extends BaseAnalyzer {
        public WordAnalyzer() { super("Words"); }

        @Override
        protected String compute(String text) {
            StringTokenizer st = new StringTokenizer(text, " \t\n\r,.;:!?");
            int words = st.countTokens();
            String longest = "";
            while (st.hasMoreTokens()) {
                String w = st.nextToken();
                if (w.length() > longest.length()) longest = w;
            }
            return words + " words, longest: " + (longest.isEmpty() ? "-" : longest);
        }
    }

    public static class EntropyAnalyzer extends BaseAnalyzer {
        public EntropyAnalyzer() { super("Entropy"); }

        @Override
        protected String compute(String text) {
            if (text.isEmpty()) return "0 bits/char";
            Map<Character, Integer> freq = new HashMap<>();
            for (char c : text.toCharArray()) freq.merge(c, 1, Integer::sum);
            double h = 0;
            for (int f : freq.values()) {
                double p = (double) f / text.length();
                h -= p * (Math.log(p) / Math.log(2));
            }
            return String.format("%.3f bits/char (Huffman cannot beat this)", h);
        }
    }

    public static class PalindromeAnalyzer extends BaseAnalyzer {
        public PalindromeAnalyzer() { super("Palindrome"); }

        @Override
        protected String compute(String text) {
            StringBuilder clean = new StringBuilder();
            for (char c : text.toCharArray()) {
                if (Character.isLetterOrDigit(c)) clean.append(Character.toLowerCase(c));
            }
            String forward = clean.toString();
            String backward = clean.reverse().toString();
            return forward.equals(backward) && !forward.isEmpty()
                    ? "Yes, reads the same backwards" : "No";
        }
    }

    /** Returns all analyzers through the interface type (polymorphism). */
    public static List<TextAnalyzer> all() {
        List<TextAnalyzer> list = new ArrayList<>();
        list.add(new VowelAnalyzer());
        list.add(new WordAnalyzer());
        list.add(new EntropyAnalyzer());
        list.add(new PalindromeAnalyzer());
        return list;
    }
}
