package lib;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A dictionary-based spell checker that provides word suggestions and auto-correction.
 * <p>
 * Uses Levenshtein edit distance to find close matches for misspelled words.
 * Contains a dictionary of ~500 common English words including chatbot-relevant terminology.
 * </p>
 *
 * @author AI-Chatbot Project
 * @version 1.0
 */
public class SpellChecker {

    /** The set of known correctly-spelled English words. */
    private final Set<String> dictionary;

    /**
     * Constructs a SpellChecker and initializes the dictionary with common English words.
     */
    public SpellChecker() {
        dictionary = new HashSet<>();
        initializeDictionary();
    }

    /**
     * Populates the dictionary with ~500 common English words, including
     * chatbot-relevant terms, common verbs, nouns, adjectives, and adverbs.
     */
    private void initializeDictionary() {
        String[] words = {
            // Greetings and social
            "hello", "hi", "hey", "greetings", "goodbye", "bye", "thanks", "thank",
            "please", "sorry", "welcome", "yes", "no", "okay", "ok", "sure", "right",

            // Chatbot / AI terms
            "chatbot", "artificial", "intelligence", "machine", "learning", "natural",
            "language", "processing", "algorithm", "data", "model", "train", "training",
            "neural", "network", "program", "computer", "software", "hardware",
            "question", "answer", "response", "search", "calculate", "history", "clear",
            "joke", "weather", "time", "date", "name", "feature", "capability",
            "robot", "assistant", "virtual", "digital", "automated", "automation",
            "deep", "prediction", "classification", "regression", "cluster",
            "dataset", "database", "server", "client", "api", "interface",
            "token", "parse", "parser", "syntax", "semantic", "grammar",
            "input", "output", "process", "system", "application", "user",

            // Common verbs
            "is", "am", "are", "was", "were", "be", "been", "being",
            "have", "has", "had", "do", "does", "did", "will", "would",
            "shall", "should", "may", "might", "must", "can", "could",
            "go", "going", "gone", "went", "come", "coming", "came",
            "get", "getting", "got", "give", "giving", "gave", "given",
            "take", "taking", "took", "taken", "make", "making", "made",
            "know", "knowing", "knew", "known", "think", "thinking", "thought",
            "say", "saying", "said", "tell", "telling", "told",
            "find", "finding", "found", "want", "wanting", "wanted",
            "use", "using", "used", "try", "trying", "tried",
            "ask", "asking", "asked", "need", "needing", "needed",
            "feel", "feeling", "felt", "become", "becoming", "became",
            "leave", "leaving", "left", "put", "putting",
            "mean", "meaning", "meant", "keep", "keeping", "kept",
            "let", "begin", "beginning", "began", "begun",
            "show", "showing", "showed", "shown",
            "hear", "hearing", "heard", "play", "playing", "played",
            "run", "running", "ran", "move", "moving", "moved",
            "live", "living", "lived", "believe", "believing", "believed",
            "hold", "holding", "held", "bring", "bringing", "brought",
            "happen", "happening", "happened", "write", "writing", "wrote", "written",
            "provide", "providing", "provided", "sit", "sitting", "sat",
            "stand", "standing", "stood", "lose", "losing", "lost",
            "pay", "paying", "paid", "meet", "meeting", "met",
            "include", "including", "included", "continue", "continuing", "continued",
            "set", "setting", "learn", "change", "changing", "changed",
            "lead", "leading", "led", "understand", "understanding", "understood",
            "watch", "watching", "watched", "follow", "following", "followed",
            "stop", "stopping", "stopped", "create", "creating", "created",
            "speak", "speaking", "spoke", "spoken", "read", "reading",
            "allow", "allowing", "allowed", "add", "adding", "added",
            "spend", "spending", "spent", "grow", "growing", "grew", "grown",
            "open", "opening", "opened", "walk", "walking", "walked",
            "win", "winning", "won", "offer", "offering", "offered",
            "remember", "remembering", "remembered",
            "start", "starting", "started", "help", "helping", "helped",
            "talk", "talking", "talked", "turn", "turning", "turned",
            "look", "looking", "looked", "like", "liking", "liked",
            "work", "working", "worked", "fix", "fixing", "fixed",
            "build", "building", "built", "send", "sending", "sent",
            "receive", "receiving", "received",

            // Common nouns
            "people", "person", "man", "woman", "child", "children",
            "world", "life", "day", "year", "way", "thing", "place",
            "case", "week", "company", "group", "problem", "fact",
            "hand", "part", "eye", "home", "head", "body",
            "word", "family", "student", "school", "country", "story",
            "point", "side", "house", "number", "night", "area",
            "water", "money", "room", "mother", "father", "power",
            "book", "city", "business", "game", "team", "line",
            "end", "member", "law", "car", "door", "art",
            "information", "result", "idea", "study", "job", "friend",
            "state", "reason", "service", "report", "mind", "food",
            "month", "morning", "level", "office", "hour", "minute",
            "second", "type", "class", "list", "page", "file",
            "code", "error", "bug", "test", "version", "project",
            "message", "email", "phone", "web", "site", "website",
            "browser", "internet", "click", "button", "link", "image",
            "video", "text", "document", "table", "form", "field",

            // Common adjectives
            "good", "great", "new", "old", "big", "small", "large",
            "long", "little", "young", "important", "different", "real",
            "high", "low", "public", "available", "able", "right",
            "best", "better", "worse", "worst", "fast", "quick",
            "happy", "sad", "angry", "beautiful", "ugly", "nice",
            "easy", "hard", "difficult", "simple", "complex",
            "free", "full", "empty", "true", "false",
            "strong", "weak", "safe", "dangerous", "clean", "dirty",
            "hot", "cold", "warm", "cool", "bright", "dark",
            "smart", "clever", "stupid", "funny", "serious",
            "helpful", "useful", "useless", "possible", "impossible",
            "correct", "incorrect", "wrong", "perfect", "excellent",
            "wonderful", "amazing", "awesome", "terrible", "horrible",
            "awful", "fantastic", "superb", "outstanding", "brilliant",
            "impressive", "remarkable", "boring", "interesting", "exciting",

            // Common adverbs
            "very", "really", "also", "just", "only", "still",
            "already", "always", "never", "often", "sometimes", "usually",
            "here", "there", "now", "then", "today", "tomorrow",
            "yesterday", "again", "too", "well", "much", "more",
            "most", "less", "least", "quite", "rather", "enough",
            "almost", "perhaps", "probably", "certainly", "definitely",
            "actually", "especially", "exactly", "simply", "quickly",
            "slowly", "carefully", "easily", "hardly", "nearly",

            // Pronouns and determiners
            "i", "me", "my", "mine", "we", "us", "our", "ours",
            "you", "your", "yours", "he", "him", "his",
            "she", "her", "hers", "it", "its", "they", "them",
            "their", "theirs", "this", "that", "these", "those",
            "what", "which", "who", "whom", "whose",
            "a", "an", "the", "some", "any", "every", "each",
            "all", "both", "few", "many", "much", "several",

            // Prepositions and conjunctions
            "in", "on", "at", "to", "for", "with", "from",
            "by", "about", "between", "through", "during", "before",
            "after", "above", "below", "up", "down", "into", "out",
            "over", "under", "and", "but", "or", "nor", "so", "yet",
            "because", "although", "while", "if", "when", "where",
            "how", "why", "not", "than",

            // Additional chatbot context words
            "explain", "elaborate", "describe", "define", "compare",
            "suggest", "recommend", "prefer", "opinion", "option",
            "generate", "convert", "translate", "summarize", "analyze",
            "configure", "install", "update", "upgrade", "download",
            "upload", "save", "load", "delete", "remove", "reset",
            "enable", "disable", "activate", "deactivate",
            "password", "username", "login", "logout", "account",
            "setting", "preference", "notification", "alert", "warning",
            "success", "failure", "complete", "incomplete", "progress",
            "status", "available", "unavailable", "online", "offline"
        };

        for (String word : words) {
            dictionary.add(word.toLowerCase());
        }
    }

    /**
     * Computes the Levenshtein (edit) distance between two strings using
     * dynamic programming. The edit distance is the minimum number of
     * single-character insertions, deletions, or substitutions required
     * to transform one string into the other.
     *
     * @param a the first string
     * @param b the second string
     * @return the edit distance between the two strings
     */
    public int levenshteinDistance(String a, String b) {
        if (a == null) a = "";
        if (b == null) b = "";

        int lenA = a.length();
        int lenB = b.length();

        // dp[i][j] = edit distance between a[0..i-1] and b[0..j-1]
        int[][] dp = new int[lenA + 1][lenB + 1];

        // Base cases
        for (int i = 0; i <= lenA; i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= lenB; j++) {
            dp[0][j] = j;
        }

        // Fill the table
        for (int i = 1; i <= lenA; i++) {
            for (int j = 1; j <= lenB; j++) {
                int cost = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                dp[i][j] = Math.min(
                    Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                );
            }
        }

        return dp[lenA][lenB];
    }

    /**
     * Suggests dictionary words that are close to the given word based on
     * Levenshtein edit distance. Returns words within edit distance 1-2,
     * sorted by distance (ascending) then alphabetically.
     *
     * @param word           the potentially misspelled word
     * @param maxSuggestions the maximum number of suggestions to return
     * @return a list of suggested corrections
     */
    public List<String> suggest(String word, int maxSuggestions) {
        if (word == null || word.isEmpty()) {
            return Collections.emptyList();
        }

        String lowerWord = word.toLowerCase();
        List<String[]> candidates = new ArrayList<>(); // [word, distance]

        for (String dictWord : dictionary) {
            // Quick length filter: skip if length difference > 2
            if (Math.abs(dictWord.length() - lowerWord.length()) > 2) {
                continue;
            }

            int distance = levenshteinDistance(lowerWord, dictWord);
            if (distance >= 1 && distance <= 2) {
                candidates.add(new String[]{dictWord, String.valueOf(distance)});
            }
        }

        // Sort by distance, then alphabetically
        candidates.sort((c1, c2) -> {
            int dist1 = Integer.parseInt(c1[1]);
            int dist2 = Integer.parseInt(c2[1]);
            if (dist1 != dist2) {
                return Integer.compare(dist1, dist2);
            }
            return c1[0].compareTo(c2[0]);
        });

        List<String> results = new ArrayList<>();
        for (int i = 0; i < Math.min(maxSuggestions, candidates.size()); i++) {
            results.add(candidates.get(i)[0]);
        }

        return results;
    }

    /**
     * Suggests up to 3 dictionary words that are close to the given word.
     *
     * @param word the potentially misspelled word
     * @return a list of up to 3 suggested corrections
     */
    public List<String> suggest(String word) {
        return suggest(word, 3);
    }

    /**
     * Corrects the text by replacing misspelled words with dictionary matches.
     * <p>
     * For each token not found in the dictionary (and longer than 2 characters),
     * finds the closest dictionary word within edit distance 1. Preserves the
     * original token if no close match is found.
     * </p>
     *
     * @param text the text to correct
     * @return the corrected text
     */
    public String correctText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return text;
        }

        String[] tokens = text.split("\\s+");
        StringBuilder corrected = new StringBuilder();

        for (int i = 0; i < tokens.length; i++) {
            if (i > 0) {
                corrected.append(" ");
            }

            String token = tokens[i];
            String lowerToken = token.toLowerCase().replaceAll("[^a-zA-Z']", "");

            // Skip short tokens or tokens already in dictionary
            if (lowerToken.length() <= 2 || dictionary.contains(lowerToken)) {
                corrected.append(token);
                continue;
            }

            // Find closest match at edit distance 1 only
            String bestMatch = null;
            int bestDistance = Integer.MAX_VALUE;

            for (String dictWord : dictionary) {
                if (Math.abs(dictWord.length() - lowerToken.length()) > 1) {
                    continue;
                }
                int distance = levenshteinDistance(lowerToken, dictWord);
                if (distance == 1 && (bestMatch == null || dictWord.compareTo(bestMatch) < 0)) {
                    bestMatch = dictWord;
                    bestDistance = distance;
                }
            }

            if (bestMatch != null) {
                corrected.append(bestMatch);
            } else {
                corrected.append(token);
            }
        }

        return corrected.toString();
    }

    /**
     * Checks whether the given word (case-insensitive) is in the dictionary.
     *
     * @param word the word to check
     * @return true if the word is known, false otherwise
     */
    public boolean isKnownWord(String word) {
        if (word == null) {
            return false;
        }
        return dictionary.contains(word.toLowerCase());
    }

    /**
     * Finds all tokens in the text that are not found in the dictionary.
     * Ignores tokens of length 2 or less.
     *
     * @param text the text to check for misspelled words
     * @return a list of tokens not found in the dictionary
     */
    public List<String> findMisspelled(String text) {
        List<String> misspelled = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) {
            return misspelled;
        }

        String[] tokens = text.split("\\s+");
        for (String token : tokens) {
            String clean = token.toLowerCase().replaceAll("[^a-zA-Z']", "");
            if (clean.length() > 2 && !dictionary.contains(clean)) {
                misspelled.add(clean);
            }
        }

        return misspelled;
    }
}
