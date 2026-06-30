package chatbot;

import lib.ContextTracker;
import lib.SentimentAnalyzer;
import lib.SpellChecker;
import lib.SynonymExpander;
import utils.FileManager;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Chatbot {
    private final ResponseGenerator responseGenerator = new ResponseGenerator();
    private final SpellChecker spellChecker = new SpellChecker();
    private final SynonymExpander synonymExpander = new SynonymExpander();
    private final SentimentAnalyzer sentimentAnalyzer = new SentimentAnalyzer();
    private final ContextTracker contextTracker = new ContextTracker();
    
    private String trainingDataPath;
    private String faqDataPath;
    private String chatHistoryPath;
    
    private List<TrainingData> loadedIntents = new ArrayList<>();
    private List<String[]> loadedFaqs = new ArrayList<>();

    public Chatbot() {
        resolveFilePaths();
    }

    /**
     * Dynamically finds file paths regardless of the running working directory.
     */
    private void resolveFilePaths() {
        String[] prefixes = {"", "AI-Chatbot/"};
        
        // Find training_data.json
        for (String prefix : prefixes) {
            String path = prefix + "resources/training_data.json";
            if (new File(path).exists()) {
                trainingDataPath = path;
                break;
            }
        }
        if (trainingDataPath == null) {
            trainingDataPath = "resources/training_data.json"; // default fallback
        }

        // Find FAQData.txt
        for (String prefix : prefixes) {
            String path = prefix + "src/database/FAQData.txt";
            if (new File(path).exists()) {
                faqDataPath = path;
                break;
            }
        }
        if (faqDataPath == null) {
            faqDataPath = "src/database/FAQData.txt"; // default fallback
        }

        // Find ChatHistory.txt
        for (String prefix : prefixes) {
            String path = prefix + "src/database/ChatHistory.txt";
            if (new File(path).exists()) {
                chatHistoryPath = path;
                break;
            }
        }
        if (chatHistoryPath == null) {
            chatHistoryPath = "src/database/ChatHistory.txt"; // default fallback
        }
    }

    /**
     * Loads files and trains the response system.
     */
    public boolean initialize() {
        try {
            System.out.println("Initializing Chatbot...");
            System.out.println("Loading training data from: " + trainingDataPath);
            System.out.println("Loading FAQ data from: " + faqDataPath);

            // 1. Load Intent Training Data
            File trFile = new File(trainingDataPath);
            if (trFile.exists()) {
                String jsonContent = FileManager.readFile(trainingDataPath);
                loadedIntents = FileManager.parseTrainingData(jsonContent);
                System.out.println("Loaded " + loadedIntents.size() + " intents from training_data.json.");
            } else {
                System.err.println("Warning: training_data.json not found. Creating default empty structure.");
            }

            // 2. Load FAQ Data
            File faqFile = new File(faqDataPath);
            if (faqFile.exists()) {
                String faqContent = FileManager.readFile(faqDataPath);
                loadedFaqs = parseFaqContent(faqContent);
                System.out.println("Loaded " + loadedFaqs.size() + " FAQ Q&A pairs.");
            } else {
                System.err.println("Warning: FAQData.txt not found.");
            }

            // 3. Train NLP Response Generator
            responseGenerator.train(loadedIntents, loadedFaqs);
            responseGenerator.setChatHistoryPath(new File(chatHistoryPath).getAbsolutePath());

            // 4. Log lib module status
            System.out.println("SpellChecker dictionary loaded. SynonymExpander groups: " + synonymExpander.getSynonymGroupCount());
            System.out.println("SentimentAnalyzer and ContextTracker initialized.");
            return true;

        } catch (IOException e) {
            System.err.println("Error initializing chatbot: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Parses FAQ file content separated by ---
     */
    private List<String[]> parseFaqContent(String content) {
        List<String[]> faqs = new ArrayList<>();
        // Split by lines consisting solely of hyphens
        String[] sections = content.split("(?m)^-+$");
        for (String section : sections) {
            String trimmed = section.trim();
            if (trimmed.isEmpty()) continue;

            String question = "";
            String answer = "";
            String[] lines = trimmed.split("\\r?\\n");
            for (String line : lines) {
                if (line.startsWith("Q:")) {
                    question = line.substring(2).trim();
                } else if (line.startsWith("A:")) {
                    answer = line.substring(2).trim();
                }
            }
            if (!question.isEmpty() && !answer.isEmpty()) {
                faqs.add(new String[]{question, answer});
            }
        }
        return faqs;
    }

    /**
     * Processes input queries and returns responses, logging them to history.
     */
    public String getResponse(String userQuery) {
        if (userQuery == null || userQuery.trim().isEmpty()) {
            return "Please type something, and I will do my best to assist you!";
        }

        // Step 1: Auto-correct spelling
        String correctedQuery = spellChecker.correctText(userQuery);

        // Step 2: Check for follow-up using context tracker
        if (contextTracker.isFollowUp(correctedQuery)) {
            String lastTag = contextTracker.getLastIntentTag();
            if (lastTag != null && !lastTag.equals("fallback") && !lastTag.equals("rule_match")) {
                // Re-route to the same intent for a different response
                correctedQuery = contextTracker.getLastUserMessage();
            }
        }

        // Step 3: Generate response (ResponseGenerator handles /faq, /history, etc.)
        ResponseGenerator.MatchResult result = responseGenerator.generateResponse(correctedQuery);
        String response = result.getResponse();

        // Step 4: Analyze sentiment and prepend empathy prefix
        SentimentAnalyzer.SentimentResult sentiment = sentimentAnalyzer.analyze(userQuery);
        String empathyPrefix = sentimentAnalyzer.getEmpathyPrefix(sentiment);
        if (!empathyPrefix.isEmpty() && !result.getMatchedTag().equals("rule_match")) {
            response = empathyPrefix + response;
        }

        // Step 5: Track conversation context
        contextTracker.addTurn(userQuery, response, result.getMatchedTag());

        // Step 6: Log transaction to chat history
        logHistory(userQuery, response);

        return response;
    }

    /**
     * Logs conversation history with timestamps.
     */
    private void logHistory(String userMsg, String botMsg) {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedDateTime = now.format(formatter);

        // Strip HTML tags from bot responses for clean text logging
        String cleanBotMsg = botMsg.replaceAll("<[^>]*>", "");

        String logEntry = String.format("[%s] USER: %s\n[%s] BOT: %s\n\n", 
                formattedDateTime, userMsg, formattedDateTime, cleanBotMsg);
        
        try {
            FileManager.appendToFile(chatHistoryPath, logEntry);
        } catch (IOException e) {
            System.err.println("Failed to write to chat history: " + e.getMessage());
        }
    }

    // Getters for status and files
    public List<String[]> getLoadedFaqs() {
        return loadedFaqs;
    }

    public List<TrainingData> getLoadedIntents() {
        return loadedIntents;
    }

    public String getChatHistoryPath() {
        return new File(chatHistoryPath).getAbsolutePath();
    }

    public SpellChecker getSpellChecker() {
        return spellChecker;
    }

    public SynonymExpander getSynonymExpander() {
        return synonymExpander;
    }

    public SentimentAnalyzer getSentimentAnalyzer() {
        return sentimentAnalyzer;
    }

    public ContextTracker getContextTracker() {
        return contextTracker;
    }
}
