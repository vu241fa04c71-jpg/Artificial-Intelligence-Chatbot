# Artificial Intelligence Chatbot

This is a high-performance, lightweight Java-based AI chatbot application designed for interactive communication. It implements custom Natural Language Processing (NLP) techniques, a rule-based matching engine, and an intent-classification system utilizing TF-IDF and Cosine Similarity.

## Features

1. **Custom NLP Engine**:
   - **Text Normalization**: Strips punctuation, handles whitespace, and lowercases text.
   - **Stop-word Removal**: Filters out common high-frequency noise words (e.g. *the, is, an, to*).
   - **Suffix-Stripping Stemming**: Integrates a custom Porter-like suffix stripper to map different word forms to their stems (e.g. *helping, helper, helps, helped* all stem to *help*).
   - **Vector Space Matching**: Builds document term vectors and scores matching using Term Frequency - Inverse Document Frequency (TF-IDF) & Cosine Similarity.

2. **Rule-Based Hybrid Core**:
   - Matches strict system commands like `/help`, `/clear`, `/faq`, and `/history`.
   - Incorporates a regex calculator rule to perform real-time math operations (e.g. *calculate 12 * 4*).

3. **Rich Desktop GUI (Swing)**:
   - Modern dark-mode layout.
   - Distinct rounded text bubble styling for user vs bot messages.
   - Clickable sidebar list of FAQ shortcuts.
   - Typing indicator simulation for a natural conversation pace.
   - Direct button links to open chat history logs or clear the screen.

4. **NLP Enhancement Libraries** (`lib/` package):
   - **Spell Checker**: Levenshtein edit-distance based auto-correction using a 500+ word dictionary.
   - **Synonym Expander**: Normalizes 30+ synonym groups to canonical forms for better intent matching.
   - **Sentiment Analyzer**: Lexicon-based sentiment detection (160+ scored words) with negation and intensifier handling, adding empathetic response prefixes.
   - **Context Tracker**: Sliding-window conversation context (10 turns) with follow-up detection for coherent multi-turn conversations.

5. **Conversation Logs**:
   - Automatically records all chat queries and responses with timestamps to `src/database/ChatHistory.txt` (with HTML tags stripped out for clean text logs).

---

## File Structure

```
AI-Chatbot/
│
├── src/
│   ├── Main.java                   # Main Entry Point
│   ├── chatbot/
│   │   ├── Chatbot.java            # Orchestrates NLP, data loading, and routing
│   │   ├── NLPProcessor.java       # Tokenizer, Stop-words filter, Stemmer, Cosine Similarity
│   │   ├── ResponseGenerator.java  # Custom TF-IDF matching and rules engine
│   │   └── TrainingData.java       # Model representing trained intents
│   ├── gui/
│   │   └── ChatbotGUI.java         # Desktop Swing User Interface
│   ├── lib/
│   │   ├── ContextTracker.java     # Conversation context tracking (sliding window)
│   │   ├── SentimentAnalyzer.java  # Lexicon-based sentiment analysis
│   │   ├── SpellChecker.java       # Levenshtein distance spell correction
│   │   └── SynonymExpander.java    # Synonym normalization engine
│   ├── database/
│   │   ├── FAQData.txt             # Simple Q&A database text file
│   │   └── ChatHistory.txt         # Conversation history log file
│   └── utils/
│       └── FileManager.java        # Custom JSON parsing and file operations
│
├── resources/
│   └── training_data.json          # Intents dataset (tags, patterns, responses)
│
├── README.md                       # Documentation
└── pom.xml                         # Maven build configuration
```

---

## Getting Started

### Prerequisites
- Java JDK 17 or higher (Java 25 supported and tested).

### Running without Maven (Easiest & Quickest)
Open your terminal in the `AI-Chatbot` root directory and compile all files:
```bash
javac -d bin src/Main.java src/chatbot/*.java src/gui/*.java src/utils/*.java src/lib/*.java
```

Once compiled, start the chatbot with:
```bash
java -cp bin Main
```

### Running with Maven
If you prefer to build the project as a packaged JAR file using Maven, run:
```bash
mvn clean package
java -jar target/ai-chatbot-1.0-SNAPSHOT.jar
```

---

## Training and Customization

### 1. Training Intents (`resources/training_data.json`)
You can expand the bot's conversational intelligence by appending intent structures to the JSON array. Example:
```json
  {
    "tag": "weather",
    "patterns": [
      "what is the weather like",
      "how is the temperature today",
      "is it going to rain"
    ],
    "responses": [
      "I don't have real-time weather sensors yet, but I hope it's sunny where you are!",
      "I recommend checking your weather app, but I hope the climate is pleasant!"
    ]
  }
```

### 2. Custom FAQs (`src/database/FAQData.txt`)
You can add plain text FAQ entries separated by lines consisting solely of hyphens (`---`). Example:
```text
Q: What are your system requirements?
A: Any operating system supporting Java Runtime Environment (JRE) 17 or later can run this bot.
---
Q: Can I run this in offline mode?
A: Yes! The chatbot runs entirely locally on your machine with zero external network dependencies.
```
