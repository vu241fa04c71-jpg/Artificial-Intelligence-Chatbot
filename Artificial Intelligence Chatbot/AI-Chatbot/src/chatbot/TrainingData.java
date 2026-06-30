package chatbot;

import java.util.List;

public class TrainingData {
    private final String tag;
    private final List<String> patterns;
    private final List<String> responses;

    public TrainingData(String tag, List<String> patterns, List<String> responses) {
        this.tag = tag;
        this.patterns = patterns;
        this.responses = responses;
    }

    public String getTag() {
        return tag;
    }

    public List<String> getPatterns() {
        return patterns;
    }

    public List<String> getResponses() {
        return responses;
    }

    @Override
    public String toString() {
        return "TrainingData{tag='" + tag + "', patternsCount=" + patterns.size() + ", responsesCount=" + responses.size() + "}";
    }
}
