package chatbot;

import java.util.*;
import java.util.regex.*;
import lib.SynonymExpander;

public class ResponseGenerator {

    private final List<Document> documents = new ArrayList<>();
    private final Set<String> vocabulary = new HashSet<>();
    private final Map<String, Double> idfMap = new HashMap<>();
    private final SynonymExpander synonymExpander = new SynonymExpander();
    private List<String[]> faqData = new ArrayList<>();
    private String chatHistoryPath = "";
    private final List<String> fallbackResponses = Arrays.asList(
        "I'm sorry, I didn't quite understand that. Could you please rephrase?",
        "I am not sure how to answer that. Can you try asking in a different way?",
        "Interesting question! Unfortunately, I don't have an answer for that yet.",
        "I'm still learning and don't know how to respond to that query. Try asking something else or check /help!"
    );

    // Inner class representing a document (either an intent pattern or FAQ question)
    private static class Document {
        String id; // Intent tag or FAQ ID
        List<String> terms;
        List<String> responses;
        boolean isFaq;
        Map<String, Double> tfIdfVector = new HashMap<>();
    }

    // Class to return matching details
    public static class MatchResult {
        private final String matchedTag;
        private final String response;
        private final double confidence;

        public MatchResult(String matchedTag, String response, double confidence) {
            this.matchedTag = matchedTag;
            this.response = response;
            this.confidence = confidence;
        }

        public String getMatchedTag() {
            return matchedTag;
        }

        public String getResponse() {
            return response;
        }

        public double getConfidence() {
            return confidence;
        }
    }

    /**
     * Trains the model using intents and FAQs by building vocabulary and calculating TF-IDF vectors.
     */
    public void train(List<TrainingData> intents, List<String[]> faqs) {
        documents.clear();
        vocabulary.clear();
        idfMap.clear();
        this.faqData = faqs;

        // 1. Add intents patterns as documents
        for (TrainingData intent : intents) {
            for (String pattern : intent.getPatterns()) {
                Document doc = new Document();
                doc.id = intent.getTag();
                doc.terms = NLPProcessor.preprocess(pattern);
                doc.responses = intent.getResponses();
                doc.isFaq = false;
                documents.add(doc);
            }
        }

        // 2. Add FAQ pairs as documents
        for (int idx = 0; idx < faqs.size(); idx++) {
            String[] faq = faqs.get(idx);
            String question = faq[0];
            String answer = faq[1];

            Document doc = new Document();
            doc.id = "faq_" + idx;
            doc.terms = NLPProcessor.preprocess(question);
            doc.responses = Collections.singletonList(answer);
            doc.isFaq = true;
            documents.add(doc);
        }

        int totalDocs = documents.size();
        if (totalDocs == 0) return;

        // 3. Compute Document Frequency (DF)
        Map<String, Integer> dfMap = new HashMap<>();
        for (Document doc : documents) {
            Set<String> uniqueTerms = new HashSet<>(doc.terms);
            for (String term : uniqueTerms) {
                dfMap.put(term, dfMap.getOrDefault(term, 0) + 1);
                vocabulary.add(term);
            }
        }

        // 4. Compute IDF for each term in the vocabulary
        for (String term : vocabulary) {
            // Standard smooth IDF: log(1 + totalDocs / df)
            double idf = Math.log(1.0 + ((double) totalDocs / dfMap.get(term)));
            idfMap.put(term, idf);
        }

        // 5. Compute TF-IDF vector for all documents
        for (Document doc : documents) {
            doc.tfIdfVector = computeTfIdfVector(doc.terms);
        }
        
        System.out.println("Chatbot successfully trained on " + totalDocs + " patterns and FAQs. Vocabulary size: " + vocabulary.size());
    }

    /**
     * Generates a TF-IDF vector for a set of terms.
     */
    private Map<String, Double> computeTfIdfVector(List<String> terms) {
        Map<String, Double> vector = new HashMap<>();
        if (terms == null || terms.isEmpty()) {
            return vector;
        }

        // Calculate Term Frequency (TF)
        Map<String, Double> tf = new HashMap<>();
        for (String term : terms) {
            tf.put(term, tf.getOrDefault(term, 0.0) + 1.0);
        }

        // Apply TF-IDF
        for (Map.Entry<String, Double> entry : tf.entrySet()) {
            String term = entry.getKey();
            double count = entry.getValue();
            double idf = idfMap.getOrDefault(term, 0.0);
            if (idf > 0) {
                vector.put(term, count * idf);
            }
        }

        return vector;
    }

    /**
     * Attempts to resolve rule-based questions/commands before doing vector matching.
     */
    private String matchRules(String query) {
        String q = query.trim().toLowerCase();

        // Standard commands
        if (q.equals("/help") || q.equals("help")) {
            return "Here are the commands you can use:<br/>" +
                   "&bull; <b>/faq</b> - List all FAQ topics.<br/>" +
                   "&bull; <b>/history</b> - View chat history log path.<br/>" +
                   "&bull; <b>/clear</b> - Clear current chat screen.<br/>" +
                   "&bull; <b>calculate &lt;num&gt; &lt;op&gt; &lt;num&gt;</b> - Perform math operations (e.g. calculate 25 * 4).";
        }

        // /faq command — list all loaded FAQ questions
        if (q.equals("/faq") || q.equals("faq")) {
            if (faqData.isEmpty()) {
                return "No FAQs have been loaded yet.";
            }
            StringBuilder sb = new StringBuilder("<b>Frequently Asked Questions:</b><br/><br/>");
            for (int i = 0; i < faqData.size(); i++) {
                sb.append("<b>").append(i + 1).append(".</b> ").append(faqData.get(i)[0]).append("<br/>");
            }
            sb.append("<br/>Click any question in the sidebar, or type it to get the answer!");
            return sb.toString();
        }

        // /history command — show history file path
        if (q.equals("/history")) {
            if (!chatHistoryPath.isEmpty()) {
                return "Chat history is logged at:<br/><b>" + chatHistoryPath + "</b><br/>You can also use the 'View Chat History File' button in the sidebar.";
            }
            return "Chat history is logged in <b>database/ChatHistory.txt</b>.";
        }

        // Arithmetic Calculator rule
        if (q.startsWith("calculate")) {
            String expr = q.substring("calculate".length()).trim();
            Pattern p = Pattern.compile("^(\\d+)\\s*([-+*/])\\s*(\\d+)$");
            Matcher m = p.matcher(expr);
            if (m.matches()) {
                try {
                    double num1 = Double.parseDouble(m.group(1));
                    String op = m.group(2);
                    double num2 = Double.parseDouble(m.group(3));
                    double result = 0;
                    switch (op) {
                        case "+": result = num1 + num2; break;
                        case "-": result = num1 - num2; break;
                        case "*": result = num1 * num2; break;
                        case "/": 
                            if (num2 == 0) return "Error: Cannot divide by zero!";
                            result = num1 / num2; 
                            break;
                    }
                    if (result == (long) result) {
                        return "Result of " + expr + " = <b>" + (long) result + "</b>";
                    } else {
                        return String.format("Result of %s = <b>%.4f</b>", expr, result);
                    }
                } catch (Exception e) {
                    return "Error parsing calculation parameters. Try: 'calculate 5 + 10'";
                }
            } else {
                return "Invalid calculation format! Please use: 'calculate [num] [op] [num]' (e.g., calculate 45 / 9)";
            }
        }

        return null;
    }

    /**
     * Matches the user query to the best-suited intent or FAQ response.
     */
    public MatchResult generateResponse(String query) {
        // 1. Check rules
        String ruleResponse = matchRules(query);
        if (ruleResponse != null) {
            return new MatchResult("rule_match", ruleResponse, 1.0);
        }

        // 2. Preprocess query with synonym expansion
        List<String> queryTerms = NLPProcessor.preprocess(query);
        queryTerms = synonymExpander.expandTerms(queryTerms);
        if (queryTerms.isEmpty()) {
            return new MatchResult("fallback", getRandomFallback(), 0.0);
        }

        // 3. Compute query vector
        Map<String, Double> queryVector = computeTfIdfVector(queryTerms);

        // 4. Find best match
        Document bestDoc = null;
        double maxSim = 0.0;

        for (Document doc : documents) {
            double sim = NLPProcessor.cosineSimilarity(queryVector, doc.tfIdfVector);
            if (sim > maxSim) {
                maxSim = sim;
                bestDoc = doc;
            }
        }

        // 5. Select response above confidence threshold
        double threshold = 0.15; // Lower threshold works better for short query comparisons
        if (bestDoc != null && maxSim >= threshold) {
            String response;
            if (bestDoc.isFaq) {
                response = bestDoc.responses.get(0);
            } else {
                Random rand = new Random();
                response = bestDoc.responses.get(rand.nextInt(bestDoc.responses.size()));
            }
            return new MatchResult(bestDoc.id, response, maxSim);
        }

        return new MatchResult("fallback", getRandomFallback(), maxSim);
    }

    private String getRandomFallback() {
        Random rand = new Random();
        return fallbackResponses.get(rand.nextInt(fallbackResponses.size()));
    }

    public void setChatHistoryPath(String path) {
        this.chatHistoryPath = path;
    }
}
