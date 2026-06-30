package utils;

import chatbot.TrainingData;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    
    public static String readFile(String filePath) throws IOException {
        return Files.readString(Path.of(filePath));
    }
    
    public static void appendToFile(String filePath, String content) throws IOException {
        Files.writeString(Path.of(filePath), content, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
    
    /**
     * Custom lightweight JSON parser to parse training_data.json without external libraries.
     */
    public static List<TrainingData> parseTrainingData(String json) {
        List<TrainingData> list = new ArrayList<>();
        if (json == null || json.trim().isEmpty()) {
            return list;
        }
        
        int i = 0;
        int len = json.length();
        
        while (i < len) {
            char c = json.charAt(i);
            if (c == '{') {
                i = parseObject(json, i, list);
            } else {
                i++;
            }
        }
        
        return list;
    }
    
    private static int parseObject(String json, int start, List<TrainingData> list) {
        int i = start + 1;
        int len = json.length();
        
        String tag = "";
        List<String> patterns = new ArrayList<>();
        List<String> responses = new ArrayList<>();
        
        while (i < len) {
            char c = json.charAt(i);
            if (c == '}') {
                list.add(new TrainingData(tag, patterns, responses));
                return i + 1;
            } else if (c == '"') {
                StringBuilder keyBuilder = new StringBuilder();
                i = parseString(json, i, keyBuilder);
                String key = keyBuilder.toString();
                
                // Skip to ':'
                while (i < len && json.charAt(i) != ':') {
                    i++;
                }
                i++; // Skip ':'
                
                // Skip spaces
                while (i < len && Character.isWhitespace(json.charAt(i))) {
                    i++;
                }
                
                if (i < len) {
                    if (json.charAt(i) == '"') {
                        StringBuilder valBuilder = new StringBuilder();
                        i = parseString(json, i, valBuilder);
                        String val = valBuilder.toString();
                        if (key.equals("tag")) {
                            tag = val;
                        }
                    } else if (json.charAt(i) == '[') {
                        List<String> arr = new ArrayList<>();
                        i = parseArray(json, i, arr);
                        if (key.equals("patterns")) {
                            patterns = arr;
                        } else if (key.equals("responses")) {
                            responses = arr;
                        }
                    } else {
                        i++;
                    }
                }
            } else {
                i++;
            }
        }
        return i;
    }
    
    private static int parseString(String json, int start, StringBuilder sb) {
        int i = start + 1;
        int len = json.length();
        while (i < len) {
            char c = json.charAt(i);
            if (c == '\\') {
                if (i + 1 < len) {
                    sb.append(json.charAt(i + 1));
                    i += 2;
                } else {
                    i++;
                }
            } else if (c == '"') {
                return i + 1;
            } else {
                sb.append(c);
                i++;
            }
        }
        return i;
    }
    
    private static int parseArray(String json, int start, List<String> arr) {
        int i = start + 1;
        int len = json.length();
        while (i < len) {
            char c = json.charAt(i);
            if (c == ']') {
                return i + 1;
            } else if (c == '"') {
                StringBuilder sb = new StringBuilder();
                i = parseString(json, i, sb);
                arr.add(sb.toString());
            } else {
                i++;
            }
        }
        return i;
    }
}
