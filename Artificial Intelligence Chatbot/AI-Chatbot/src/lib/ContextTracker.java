package lib;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

/**
 * Manages conversation context by maintaining a sliding window of recent conversation turns.
 * <p>
 * Tracks user messages, bot responses, and intent tags for the most recent interactions.
 * Supports follow-up detection to determine if a user query references a previous turn.
 * The maximum window size is 10 turns; older turns are automatically discarded.
 * </p>
 *
 * @author AI-Chatbot Project
 * @version 1.0
 */
public class ContextTracker {

    /** Maximum number of conversation turns to retain. */
    private static final int MAX_CAPACITY = 10;

    /** Sliding window of recent conversation turns. */
    private final LinkedList<ConversationTurn> turns;

    /** Phrases that indicate a follow-up query. */
    private static final Set<String> FOLLOW_UP_INDICATORS = new HashSet<>(Arrays.asList(
        "more", "tell me more", "what else", "elaborate", "explain more",
        "and", "also", "another", "again", "continue", "go on"
    ));

    /**
     * Represents a single turn in the conversation, containing the user's message,
     * the bot's response, the detected intent tag, and a timestamp.
     */
    public static class ConversationTurn {
        /** The user's input message. */
        public final String userMessage;

        /** The chatbot's response. */
        public final String botResponse;

        /** The detected intent tag for this turn. */
        public final String intentTag;

        /** The timestamp (epoch milliseconds) when this turn occurred. */
        public final long timestamp;

        /**
         * Constructs a ConversationTurn with the given details.
         *
         * @param userMessage the user's input message
         * @param botResponse the chatbot's response
         * @param intentTag   the detected intent tag
         * @param timestamp   the timestamp of the turn in epoch milliseconds
         */
        public ConversationTurn(String userMessage, String botResponse,
                                String intentTag, long timestamp) {
            this.userMessage = userMessage;
            this.botResponse = botResponse;
            this.intentTag = intentTag;
            this.timestamp = timestamp;
        }

        @Override
        public String toString() {
            return String.format("ConversationTurn{intent='%s', user='%s', bot='%s', time=%d}",
                    intentTag, userMessage, botResponse, timestamp);
        }
    }

    /**
     * Constructs a new ContextTracker with an empty conversation history.
     */
    public ContextTracker() {
        this.turns = new LinkedList<>();
    }

    /**
     * Adds a new conversation turn to the context tracker.
     * If the tracker is at maximum capacity, the oldest turn is removed first.
     *
     * @param userMsg     the user's input message
     * @param botResponse the chatbot's response
     * @param intentTag   the detected intent tag for this turn
     */
    public void addTurn(String userMsg, String botResponse, String intentTag) {
        if (turns.size() >= MAX_CAPACITY) {
            turns.removeFirst();
        }
        turns.addLast(new ConversationTurn(userMsg, botResponse, intentTag,
                System.currentTimeMillis()));
    }

    /**
     * Returns the intent tag of the most recent conversation turn.
     *
     * @return the last intent tag, or null if no turns exist
     */
    public String getLastIntentTag() {
        if (turns.isEmpty()) {
            return null;
        }
        return turns.getLast().intentTag;
    }

    /**
     * Returns the user message from the most recent conversation turn.
     *
     * @return the last user message, or null if no turns exist
     */
    public String getLastUserMessage() {
        if (turns.isEmpty()) {
            return null;
        }
        return turns.getLast().userMessage;
    }

    /**
     * Returns the bot response from the most recent conversation turn.
     *
     * @return the last bot response, or null if no turns exist
     */
    public String getLastBotResponse() {
        if (turns.isEmpty()) {
            return null;
        }
        return turns.getLast().botResponse;
    }

    /**
     * Determines if the current query is a follow-up to a previous conversation turn.
     * <p>
     * Checks if the query contains any follow-up indicator phrases such as "more",
     * "tell me more", "what else", "elaborate", "also", "again", "continue", etc.
     * </p>
     *
     * @param currentQuery the user's current query
     * @return true if the query appears to be a follow-up, false otherwise
     */
    public boolean isFollowUp(String currentQuery) {
        if (currentQuery == null || currentQuery.trim().isEmpty()) {
            return false;
        }

        String lowerQuery = currentQuery.toLowerCase().trim();

        for (String indicator : FOLLOW_UP_INDICATORS) {
            // Check for exact word match or phrase match
            if (lowerQuery.equals(indicator)) {
                return true;
            }
            // Check if the indicator appears as a word boundary match
            if (lowerQuery.contains(indicator)) {
                // Verify it's a word boundary (not part of another word)
                int index = lowerQuery.indexOf(indicator);
                boolean startOk = (index == 0 || !Character.isLetter(lowerQuery.charAt(index - 1)));
                boolean endOk = (index + indicator.length() >= lowerQuery.length()
                        || !Character.isLetter(lowerQuery.charAt(index + indicator.length())));
                if (startOk && endOk) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Returns the most recent conversation turns, up to the specified count.
     *
     * @param n the maximum number of recent turns to return
     * @return a list of the most recent {@link ConversationTurn} entries
     */
    public List<ConversationTurn> getRecentTurns(int n) {
        List<ConversationTurn> recent = new ArrayList<>();
        int start = Math.max(0, turns.size() - n);
        for (int i = start; i < turns.size(); i++) {
            recent.add(turns.get(i));
        }
        return recent;
    }

    /**
     * Returns the total number of conversation turns currently tracked.
     *
     * @return the number of turns in the tracker
     */
    public int getTurnCount() {
        return turns.size();
    }

    /**
     * Clears all conversation turns from the tracker.
     */
    public void clear() {
        turns.clear();
    }
}
