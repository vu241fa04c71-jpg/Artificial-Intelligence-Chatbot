package lib;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * A lexicon-based sentiment analyzer that evaluates the emotional tone of text.
 * <p>
 * Uses a dictionary of scored positive and negative words, with support for
 * negation detection (e.g., "not good") and intensifier handling (e.g., "very happy").
 * Returns a {@link SentimentResult} containing a label, numeric score, and confidence value.
 * </p>
 *
 * @author AI-Chatbot Project
 * @version 1.0
 */
public class SentimentAnalyzer {

    /** Lexicon mapping words to sentiment scores (-1.0 to +1.0). */
    private static final Map<String, Double> SENTIMENT_LEXICON = new HashMap<>();

    /** Set of negation words that flip sentiment polarity. */
    private static final Set<String> NEGATION_WORDS = new HashSet<>();

    /** Set of intensifier words that amplify sentiment scores. */
    private static final Set<String> INTENSIFIERS = new HashSet<>();

    /** Random instance for selecting empathy prefixes. */
    private final Random random = new Random();

    static {
        // ==================== Positive Words (80+) ====================
        SENTIMENT_LEXICON.put("happy", 0.8);
        SENTIMENT_LEXICON.put("great", 0.8);
        SENTIMENT_LEXICON.put("love", 0.9);
        SENTIMENT_LEXICON.put("excellent", 0.9);
        SENTIMENT_LEXICON.put("wonderful", 0.9);
        SENTIMENT_LEXICON.put("amazing", 0.9);
        SENTIMENT_LEXICON.put("good", 0.6);
        SENTIMENT_LEXICON.put("nice", 0.6);
        SENTIMENT_LEXICON.put("fantastic", 0.9);
        SENTIMENT_LEXICON.put("awesome", 0.8);
        SENTIMENT_LEXICON.put("brilliant", 0.8);
        SENTIMENT_LEXICON.put("perfect", 1.0);
        SENTIMENT_LEXICON.put("beautiful", 0.8);
        SENTIMENT_LEXICON.put("enjoy", 0.7);
        SENTIMENT_LEXICON.put("helpful", 0.7);
        SENTIMENT_LEXICON.put("thank", 0.6);
        SENTIMENT_LEXICON.put("thanks", 0.6);
        SENTIMENT_LEXICON.put("glad", 0.7);
        SENTIMENT_LEXICON.put("pleased", 0.7);
        SENTIMENT_LEXICON.put("best", 0.9);
        SENTIMENT_LEXICON.put("superb", 0.9);
        SENTIMENT_LEXICON.put("outstanding", 0.9);
        SENTIMENT_LEXICON.put("magnificent", 0.9);
        SENTIMENT_LEXICON.put("delightful", 0.8);
        SENTIMENT_LEXICON.put("cheerful", 0.7);
        SENTIMENT_LEXICON.put("kind", 0.6);
        SENTIMENT_LEXICON.put("friendly", 0.7);
        SENTIMENT_LEXICON.put("clever", 0.6);
        SENTIMENT_LEXICON.put("smart", 0.6);
        SENTIMENT_LEXICON.put("impressive", 0.8);
        SENTIMENT_LEXICON.put("remarkable", 0.8);
        SENTIMENT_LEXICON.put("positive", 0.5);
        SENTIMENT_LEXICON.put("joyful", 0.8);
        SENTIMENT_LEXICON.put("excited", 0.7);
        SENTIMENT_LEXICON.put("thrilled", 0.8);
        SENTIMENT_LEXICON.put("grateful", 0.7);
        SENTIMENT_LEXICON.put("blessed", 0.7);
        SENTIMENT_LEXICON.put("appreciate", 0.7);
        SENTIMENT_LEXICON.put("fabulous", 0.8);
        SENTIMENT_LEXICON.put("phenomenal", 0.9);
        SENTIMENT_LEXICON.put("spectacular", 0.9);
        SENTIMENT_LEXICON.put("incredible", 0.9);
        SENTIMENT_LEXICON.put("marvelous", 0.8);
        SENTIMENT_LEXICON.put("splendid", 0.8);
        SENTIMENT_LEXICON.put("terrific", 0.8);
        SENTIMENT_LEXICON.put("glorious", 0.8);
        SENTIMENT_LEXICON.put("charming", 0.6);
        SENTIMENT_LEXICON.put("elegant", 0.7);
        SENTIMENT_LEXICON.put("graceful", 0.7);
        SENTIMENT_LEXICON.put("lovely", 0.7);
        SENTIMENT_LEXICON.put("pleasant", 0.6);
        SENTIMENT_LEXICON.put("satisfying", 0.7);
        SENTIMENT_LEXICON.put("victorious", 0.8);
        SENTIMENT_LEXICON.put("successful", 0.7);
        SENTIMENT_LEXICON.put("triumph", 0.8);
        SENTIMENT_LEXICON.put("win", 0.7);
        SENTIMENT_LEXICON.put("fun", 0.6);
        SENTIMENT_LEXICON.put("comfortable", 0.5);
        SENTIMENT_LEXICON.put("confident", 0.6);
        SENTIMENT_LEXICON.put("courageous", 0.7);
        SENTIMENT_LEXICON.put("creative", 0.6);
        SENTIMENT_LEXICON.put("determined", 0.6);
        SENTIMENT_LEXICON.put("enthusiastic", 0.7);
        SENTIMENT_LEXICON.put("fortunate", 0.6);
        SENTIMENT_LEXICON.put("generous", 0.7);
        SENTIMENT_LEXICON.put("hopeful", 0.6);
        SENTIMENT_LEXICON.put("inspiring", 0.7);
        SENTIMENT_LEXICON.put("lively", 0.6);
        SENTIMENT_LEXICON.put("optimistic", 0.6);
        SENTIMENT_LEXICON.put("peaceful", 0.6);
        SENTIMENT_LEXICON.put("proud", 0.7);
        SENTIMENT_LEXICON.put("reliable", 0.5);
        SENTIMENT_LEXICON.put("warm", 0.5);
        SENTIMENT_LEXICON.put("welcome", 0.5);
        SENTIMENT_LEXICON.put("worthy", 0.6);
        SENTIMENT_LEXICON.put("radiant", 0.7);
        SENTIMENT_LEXICON.put("sublime", 0.8);
        SENTIMENT_LEXICON.put("exquisite", 0.8);
        SENTIMENT_LEXICON.put("stellar", 0.8);
        SENTIMENT_LEXICON.put("wondrous", 0.8);
        SENTIMENT_LEXICON.put("blissful", 0.8);
        SENTIMENT_LEXICON.put("euphoric", 0.9);

        // ==================== Negative Words (80+) ====================
        SENTIMENT_LEXICON.put("angry", -0.8);
        SENTIMENT_LEXICON.put("bad", -0.6);
        SENTIMENT_LEXICON.put("terrible", -0.9);
        SENTIMENT_LEXICON.put("horrible", -0.9);
        SENTIMENT_LEXICON.put("awful", -0.9);
        SENTIMENT_LEXICON.put("hate", -0.9);
        SENTIMENT_LEXICON.put("annoying", -0.6);
        SENTIMENT_LEXICON.put("boring", -0.5);
        SENTIMENT_LEXICON.put("stupid", -0.7);
        SENTIMENT_LEXICON.put("ugly", -0.7);
        SENTIMENT_LEXICON.put("worst", -1.0);
        SENTIMENT_LEXICON.put("pathetic", -0.8);
        SENTIMENT_LEXICON.put("useless", -0.8);
        SENTIMENT_LEXICON.put("disgusting", -0.9);
        SENTIMENT_LEXICON.put("dreadful", -0.9);
        SENTIMENT_LEXICON.put("poor", -0.5);
        SENTIMENT_LEXICON.put("sad", -0.7);
        SENTIMENT_LEXICON.put("frustrated", -0.7);
        SENTIMENT_LEXICON.put("disappointed", -0.7);
        SENTIMENT_LEXICON.put("confused", -0.4);
        SENTIMENT_LEXICON.put("worried", -0.5);
        SENTIMENT_LEXICON.put("upset", -0.7);
        SENTIMENT_LEXICON.put("wrong", -0.5);
        SENTIMENT_LEXICON.put("fail", -0.7);
        SENTIMENT_LEXICON.put("broken", -0.6);
        SENTIMENT_LEXICON.put("slow", -0.3);
        SENTIMENT_LEXICON.put("error", -0.5);
        SENTIMENT_LEXICON.put("crash", -0.7);
        SENTIMENT_LEXICON.put("problem", -0.5);
        SENTIMENT_LEXICON.put("difficult", -0.4);
        SENTIMENT_LEXICON.put("negative", -0.5);
        SENTIMENT_LEXICON.put("miserable", -0.8);
        SENTIMENT_LEXICON.put("depressed", -0.8);
        SENTIMENT_LEXICON.put("anxious", -0.6);
        SENTIMENT_LEXICON.put("fearful", -0.7);
        SENTIMENT_LEXICON.put("hostile", -0.8);
        SENTIMENT_LEXICON.put("furious", -0.9);
        SENTIMENT_LEXICON.put("enraged", -0.9);
        SENTIMENT_LEXICON.put("irritated", -0.6);
        SENTIMENT_LEXICON.put("annoyed", -0.6);
        SENTIMENT_LEXICON.put("bitter", -0.6);
        SENTIMENT_LEXICON.put("gloomy", -0.6);
        SENTIMENT_LEXICON.put("hopeless", -0.8);
        SENTIMENT_LEXICON.put("helpless", -0.7);
        SENTIMENT_LEXICON.put("lonely", -0.6);
        SENTIMENT_LEXICON.put("painful", -0.7);
        SENTIMENT_LEXICON.put("suffering", -0.8);
        SENTIMENT_LEXICON.put("tragic", -0.8);
        SENTIMENT_LEXICON.put("wretched", -0.8);
        SENTIMENT_LEXICON.put("vile", -0.8);
        SENTIMENT_LEXICON.put("repulsive", -0.8);
        SENTIMENT_LEXICON.put("atrocious", -0.9);
        SENTIMENT_LEXICON.put("abysmal", -0.9);
        SENTIMENT_LEXICON.put("dismal", -0.7);
        SENTIMENT_LEXICON.put("lousy", -0.6);
        SENTIMENT_LEXICON.put("mediocre", -0.3);
        SENTIMENT_LEXICON.put("inferior", -0.5);
        SENTIMENT_LEXICON.put("defective", -0.6);
        SENTIMENT_LEXICON.put("flawed", -0.5);
        SENTIMENT_LEXICON.put("faulty", -0.5);
        SENTIMENT_LEXICON.put("rubbish", -0.7);
        SENTIMENT_LEXICON.put("trash", -0.7);
        SENTIMENT_LEXICON.put("garbage", -0.7);
        SENTIMENT_LEXICON.put("rotten", -0.7);
        SENTIMENT_LEXICON.put("nasty", -0.7);
        SENTIMENT_LEXICON.put("cruel", -0.8);
        SENTIMENT_LEXICON.put("harsh", -0.6);
        SENTIMENT_LEXICON.put("unfair", -0.6);
        SENTIMENT_LEXICON.put("unjust", -0.6);
        SENTIMENT_LEXICON.put("shameful", -0.7);
        SENTIMENT_LEXICON.put("disgraceful", -0.8);
        SENTIMENT_LEXICON.put("dreadfully", -0.8);
        SENTIMENT_LEXICON.put("appalling", -0.9);
        SENTIMENT_LEXICON.put("horrendous", -0.9);
        SENTIMENT_LEXICON.put("nightmare", -0.8);
        SENTIMENT_LEXICON.put("disaster", -0.8);
        SENTIMENT_LEXICON.put("catastrophe", -0.9);
        SENTIMENT_LEXICON.put("agony", -0.8);
        SENTIMENT_LEXICON.put("torment", -0.8);
        SENTIMENT_LEXICON.put("despair", -0.9);
        SENTIMENT_LEXICON.put("grief", -0.8);
        SENTIMENT_LEXICON.put("sorrow", -0.7);
        SENTIMENT_LEXICON.put("regret", -0.6);

        // ==================== Negation Words ====================
        NEGATION_WORDS.addAll(Arrays.asList(
            "not", "no", "never", "neither", "nobody", "nothing", "nowhere",
            "nor", "cannot", "can't", "don't", "doesn't", "didn't", "won't",
            "wouldn't", "shouldn't", "isn't", "aren't", "wasn't", "weren't",
            "hasn't", "haven't", "hadn't"
        ));

        // ==================== Intensifiers ====================
        INTENSIFIERS.addAll(Arrays.asList(
            "very", "really", "extremely", "absolutely", "incredibly",
            "truly", "highly", "especially", "particularly", "utterly",
            "totally", "completely", "remarkably"
        ));
    }

    /**
     * Holds the result of a sentiment analysis, including label, score, and confidence.
     */
    public static class SentimentResult {
        /** Sentiment label: POSITIVE, NEGATIVE, or NEUTRAL. */
        public final String label;

        /** Numeric sentiment score from -1.0 (most negative) to +1.0 (most positive). */
        public final double score;

        /** Confidence value from 0.0 (uncertain) to 1.0 (very confident). */
        public final double confidence;

        /**
         * Constructs a SentimentResult with the given label, score, and confidence.
         *
         * @param label      the sentiment label (POSITIVE, NEGATIVE, or NEUTRAL)
         * @param score      the numeric sentiment score (-1.0 to +1.0)
         * @param confidence the confidence value (0.0 to 1.0)
         */
        public SentimentResult(String label, double score, double confidence) {
            this.label = label;
            this.score = score;
            this.confidence = confidence;
        }

        @Override
        public String toString() {
            return String.format("SentimentResult{label='%s', score=%.4f, confidence=%.4f}",
                    label, score, confidence);
        }
    }

    /**
     * Analyzes the sentiment of the given text.
     * <p>
     * Tokenizes the text (lowercase, split on whitespace and punctuation), iterates
     * through tokens and looks up sentiment scores. Handles negation (flips score sign)
     * and intensifiers (multiplies score by 1.5). The final score is normalized by
     * token count.
     * </p>
     *
     * @param text the text to analyze
     * @return a {@link SentimentResult} with label, score, and confidence
     */
    public SentimentResult analyze(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new SentimentResult("NEUTRAL", 0.0, 0.0);
        }

        // Tokenize: lowercase and split on non-alphanumeric characters
        String[] tokens = text.toLowerCase().split("[^a-zA-Z']+");
        List<String> tokenList = new ArrayList<>();
        for (String token : tokens) {
            if (!token.isEmpty()) {
                tokenList.add(token);
            }
        }

        if (tokenList.isEmpty()) {
            return new SentimentResult("NEUTRAL", 0.0, 0.0);
        }

        double totalScore = 0.0;
        int scoredTokenCount = 0;

        for (int i = 0; i < tokenList.size(); i++) {
            String token = tokenList.get(i);
            Double sentimentValue = SENTIMENT_LEXICON.get(token);

            if (sentimentValue != null) {
                double adjustedScore = sentimentValue;

                // Check if previous token was a negation word — flip the sign
                if (i > 0 && NEGATION_WORDS.contains(tokenList.get(i - 1))) {
                    adjustedScore = -adjustedScore;
                }

                // Check if previous token was an intensifier — multiply by 1.5
                if (i > 0 && INTENSIFIERS.contains(tokenList.get(i - 1))) {
                    adjustedScore *= 1.5;
                }

                totalScore += adjustedScore;
                scoredTokenCount++;
            }
        }

        // Normalize by total token count
        double normalizedScore = totalScore / tokenList.size();

        // Clamp score to [-1.0, 1.0]
        normalizedScore = Math.max(-1.0, Math.min(1.0, normalizedScore));

        // Determine label based on thresholds
        String label;
        if (normalizedScore > 0.05) {
            label = "POSITIVE";
        } else if (normalizedScore < -0.05) {
            label = "NEGATIVE";
        } else {
            label = "NEUTRAL";
        }

        // Confidence is the absolute value of the score
        double confidence = Math.min(1.0, Math.abs(normalizedScore));

        return new SentimentResult(label, normalizedScore, confidence);
    }

    /**
     * Returns an emoji string representing the mood of the sentiment result.
     *
     * @param result the sentiment analysis result
     * @return "✅" for positive, "🟥" for negative, "⬜" for neutral
     */
    public String getMoodEmoji(SentimentResult result) {
        switch (result.label) {
            case "POSITIVE":
                return "[+]";
            case "NEGATIVE":
                return "[-]";
            default:
                return "[ ]";
        }
    }

    /**
     * Returns an empathetic prefix string based on the detected sentiment.
     * <p>
     * For POSITIVE sentiment, returns a randomly chosen encouraging phrase.
     * For NEGATIVE sentiment, returns a randomly chosen empathetic phrase.
     * For NEUTRAL sentiment, returns an empty string.
     * </p>
     *
     * @param result the sentiment analysis result
     * @return an empathetic prefix string
     */
    public String getEmpathyPrefix(SentimentResult result) {
        switch (result.label) {
            case "POSITIVE": {
                String[] prefixes = {
                    "Glad to hear that! ",
                    "That's great! ",
                    "Awesome! ",
                    "I appreciate your positivity! "
                };
                return prefixes[random.nextInt(prefixes.length)];
            }
            case "NEGATIVE": {
                String[] prefixes = {
                    "I understand your frustration. ",
                    "I'm sorry to hear that. ",
                    "Let me try to help. ",
                    "I hear you. "
                };
                return prefixes[random.nextInt(prefixes.length)];
            }
            default:
                return "";
        }
    }
}
