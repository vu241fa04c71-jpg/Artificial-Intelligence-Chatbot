package chatbot;

import java.util.*;
import java.util.regex.*;

public class NLPProcessor {
    
    // Static map of common contractions to their expanded forms
    private static final Map<String, String> CONTRACTIONS = new LinkedHashMap<>();
    
    static {
        CONTRACTIONS.put("don't", "do not");
        CONTRACTIONS.put("doesn't", "does not");
        CONTRACTIONS.put("didn't", "did not");
        CONTRACTIONS.put("can't", "cannot");
        CONTRACTIONS.put("couldn't", "could not");
        CONTRACTIONS.put("wouldn't", "would not");
        CONTRACTIONS.put("shouldn't", "should not");
        CONTRACTIONS.put("won't", "will not");
        CONTRACTIONS.put("isn't", "is not");
        CONTRACTIONS.put("aren't", "are not");
        CONTRACTIONS.put("wasn't", "was not");
        CONTRACTIONS.put("weren't", "were not");
        CONTRACTIONS.put("hasn't", "has not");
        CONTRACTIONS.put("haven't", "have not");
        CONTRACTIONS.put("hadn't", "had not");
        CONTRACTIONS.put("i'm", "i am");
        CONTRACTIONS.put("i've", "i have");
        CONTRACTIONS.put("i'll", "i will");
        CONTRACTIONS.put("i'd", "i would");
        CONTRACTIONS.put("you're", "you are");
        CONTRACTIONS.put("you've", "you have");
        CONTRACTIONS.put("you'll", "you will");
        CONTRACTIONS.put("he's", "he is");
        CONTRACTIONS.put("she's", "she is");
        CONTRACTIONS.put("it's", "it is");
        CONTRACTIONS.put("we're", "we are");
        CONTRACTIONS.put("they're", "they are");
        CONTRACTIONS.put("that's", "that is");
        CONTRACTIONS.put("what's", "what is");
        CONTRACTIONS.put("there's", "there is");
        CONTRACTIONS.put("let's", "let us");
    }
    
    // Standard stop-words list to filter out high-frequency noise words
    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
        "a", "about", "above", "after", "again", "against", "all", "am", "an", "and", "any", "are", 
        "as", "at", "be", "because", "been", "before", "being", "below", "between", "both", "but", "by", 
        "can", "cannot", "could", "did", "do", "does", "doing", "down", "during", "each", "few", "for", 
        "from", "further", "had", "has", "have", "having", "he", "her", "here", "hers", "herself", 
        "him", "himself", "his", "how", "i", "i'm", "i've", "if", "in", "into", "is", "it", "its", 
        "itself", "me", "more", "most", "my", "myself", "no", "nor", "not", "of", "off", "on", "once", 
        "only", "or", "other", "ought", "our", "ours", "ourselves", "out", "over", "own", "same", 
        "she", "should", "so", "some", "such", "than", "that", "the", "their", "theirs", "them", 
        "themselves", "then", "there", "these", "they", "this", "those", "through", "to", "too", 
        "under", "until", "up", "very", "was", "we", "were", "what", "when", "where", "which", 
        "while", "who", "whom", "why", "with", "would", "you", "your", "yours", "yourself", "yourselves"
    ));
    
    /**
     * Simple Suffix Stripper (Porter Stemmer simplified) to map word forms to their stems.
     */
    public static String stem(String word) {
        if (word == null || word.length() <= 2) {
            return word;
        }
        
        String w = word.toLowerCase();
        
        // Strip common plural suffixes
        if (w.endsWith("sses")) {
            w = w.substring(0, w.length() - 2); // sses -> ss
        } else if (w.endsWith("ies")) {
            w = w.substring(0, w.length() - 3) + "i"; // ies -> i
        } else if (w.endsWith("ss")) {
            // Keep ss
        } else if (w.endsWith("s") && !w.endsWith("us") && !w.endsWith("as") && !w.endsWith("is")) {
            w = w.substring(0, w.length() - 1);
        }
        
        // Strip other common verbal/adjectival suffixes
        if (w.endsWith("eed")) {
            w = w.substring(0, w.length() - 1); // eed -> ee (e.g. agreed -> agree)
        } else if (w.endsWith("ing")) {
            w = w.substring(0, w.length() - 3);
            if (w.endsWith("at") || w.endsWith("bl") || w.endsWith("iz")) {
                w = w + "e"; // e.g. graduating -> graduate, enabling -> enable
            }
        } else if (w.endsWith("ed")) {
            w = w.substring(0, w.length() - 2);
            if (w.endsWith("at") || w.endsWith("bl") || w.endsWith("iz")) {
                w = w + "e";
            }
        }
        
        // Strip common derivation suffixes if length is reasonable
        if (w.length() > 4) {
            if (w.endsWith("ation")) {
                w = w.substring(0, w.length() - 5) + "ate"; // creation -> create
            } else if (w.endsWith("ical")) {
                w = w.substring(0, w.length() - 4) + "ic"; // historical -> historic
            } else if (w.endsWith("ly")) {
                w = w.substring(0, w.length() - 2);
            } else if (w.endsWith("ment")) {
                w = w.substring(0, w.length() - 4);
            } else if (w.endsWith("ness")) {
                w = w.substring(0, w.length() - 4);
            } else if (w.endsWith("ful")) {
                w = w.substring(0, w.length() - 3);
            } else if (w.endsWith("able")) {
                w = w.substring(0, w.length() - 4);
            } else if (w.endsWith("tion")) {
                w = w.substring(0, w.length() - 4) + "t"; // generation -> generat -> generate
            } else if (w.endsWith("ize")) {
                w = w.substring(0, w.length() - 3); // normalize -> normal
            } else if (w.endsWith("ous")) {
                w = w.substring(0, w.length() - 3); // dangerous -> danger
            } else if (w.endsWith("ive")) {
                w = w.substring(0, w.length() - 3); // active -> act
            } else if (w.endsWith("ity")) {
                w = w.substring(0, w.length() - 3); // ability -> abil
            }
        }
        
        return w;
    }
    
    /**
     * Normalizes common English contractions in the input text by expanding them
     * to their full forms. Uses case-insensitive regex with word boundaries.
     */
    public static String normalizeContractions(String text) {
        if (text == null) {
            return null;
        }
        String result = text;
        for (Map.Entry<String, String> entry : CONTRACTIONS.entrySet()) {
            // Case-insensitive replacement using regex word boundaries
            String pattern = "(?i)\\b" + Pattern.quote(entry.getKey()) + "\\b";
            result = result.replaceAll(pattern, entry.getValue());
        }
        return result;
    }
    
    /**
     * Generates bigrams (2-word phrases) from a list of tokens.
     * Adjacent tokens are joined with an underscore.
     * For example, ["machine", "learn", "model"] produces ["machine_learn", "learn_model"].
     */
    public static List<String> generateBigrams(List<String> tokens) {
        List<String> bigrams = new ArrayList<>();
        if (tokens == null || tokens.size() < 2) {
            return bigrams;
        }
        for (int i = 0; i < tokens.size() - 1; i++) {
            bigrams.add(tokens.get(i) + "_" + tokens.get(i + 1));
        }
        return bigrams;
    }
    
    /**
     * Preprocesses raw text into a list of normalized, stemmed terms.
     * Expands contractions, removes stop words, stems tokens, and appends bigrams.
     */
    public static List<String> preprocess(String text) {
        if (text == null) {
            return new ArrayList<>();
        }
        
        // Normalize contractions before any other processing
        String normalized = normalizeContractions(text);
        
        // Lowercase and strip punctuation
        String cleaned = normalized.toLowerCase().replaceAll("[^a-zA-Z0-9\\s]", " ");
        String[] tokens = cleaned.split("\\s+");
        List<String> stemmed = new ArrayList<>();
        
        for (String token : tokens) {
            if (token.isEmpty()) continue;
            
            // Skip stop words
            if (STOP_WORDS.contains(token)) {
                continue;
            }
            
            // Stem token
            stemmed.add(stem(token));
        }
        
        // Build result: unigrams + bigrams
        List<String> processed = new ArrayList<>(stemmed);
        processed.addAll(generateBigrams(stemmed));
        
        return processed;
    }
    
    /**
     * Calculates Cosine Similarity between two term-frequency maps.
     */
    public static double cosineSimilarity(Map<String, Double> vecA, Map<String, Double> vecB) {
        if (vecA == null || vecB == null || vecA.isEmpty() || vecB.isEmpty()) {
            return 0.0;
        }
        
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        
        for (double val : vecA.values()) {
            normA += val * val;
        }
        
        for (double val : vecB.values()) {
            normB += val * val;
        }
        
        if (normA == 0.0 || normB == 0.0) {
            return 0.0;
        }
        
        for (Map.Entry<String, Double> entry : vecA.entrySet()) {
            String term = entry.getKey();
            if (vecB.containsKey(term)) {
                dotProduct += entry.getValue() * vecB.get(term);
            }
        }
        
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
