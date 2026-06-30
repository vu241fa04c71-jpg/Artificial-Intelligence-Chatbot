package gui;

import chatbot.Chatbot;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ChatbotGUI extends JFrame {
    private final Chatbot chatbot;
    
    // Color Palette (Premium Dark Mode: Slate Gray & Navy Blue)
    private static final Color COLOR_BG = new Color(15, 23, 42);            // Deep Slate / Navy
    private static final Color COLOR_SIDEBAR = new Color(30, 41, 59);       // Lighter Slate Gray
    private static final Color COLOR_CHAT_BG = new Color(15, 23, 42);       // Deep Slate / Navy
    private static final Color COLOR_USER_BUBBLE = new Color(59, 130, 246); // Vivid Blue (User)
    private static final Color COLOR_BOT_BUBBLE = new Color(51, 65, 85);    // Slate Gray (Bot)
    private static final Color COLOR_INPUT_BG = new Color(30, 41, 59);      // Slate Input
    private static final Color COLOR_ACCENT = new Color(37, 99, 235);       // Strong Blue accent
    private static final Color COLOR_TEXT_DARK = new Color(248, 250, 252);  // Off-White for main text
    private static final Color COLOR_TEXT_LIGHT = new Color(248, 250, 252); // Off-White for bubbles
    private static final Color COLOR_TEXT_MUTED = new Color(148, 163, 184); // Muted Slate
    private static final Color COLOR_BORDER = new Color(51, 65, 85);        // Slate Border
    
    private JPanel chatPanel;
    private JScrollPane scrollPane;
    private JTextField inputField;
    private JButton sendButton;
    private JPanel typingIndicator;

    public ChatbotGUI(Chatbot chatbot) {
        this.chatbot = chatbot;
        
        setTitle("Artificial Intelligence Chatbot");
        setSize(950, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        initUI();
        
        // Show welcome message
        addMessage("Hello! I am your Artificial Intelligence Chatbot. How can I help you today?\n" +
                   "Type your query below, or select a question from the Quick FAQs panel on the left.\n" +
                   "Type /help to see custom actions.", false);
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(COLOR_BG);
        setContentPane(mainPanel);

        // --- 1. SIDEBAR PANEL ---
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(COLOR_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(280, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 2, COLOR_BORDER));

        // Header Panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        headerPanel.setBackground(COLOR_SIDEBAR);
        headerPanel.setBorder(new EmptyBorder(25, 10, 10, 10));
        
        JLabel logoLabel = new JLabel("AI CHATBOT");
        logoLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        logoLabel.setForeground(COLOR_TEXT_DARK);
        headerPanel.add(logoLabel);
        
        JLabel subtitleLabel = new JLabel("NLP Engine v1.0");
        subtitleLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        subtitleLabel.setForeground(COLOR_TEXT_MUTED);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        sidebar.add(headerPanel);
        sidebar.add(subtitleLabel);
        sidebar.add(Box.createVerticalStrut(20));

        // Stats Display Panel
        JPanel statsPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        statsPanel.setBackground(COLOR_SIDEBAR);
        statsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(209, 213, 219)), "System Status", 0, 0, new Font("SansSerif", Font.BOLD, 12), COLOR_TEXT_DARK),
            new EmptyBorder(10, 15, 10, 15)
        ));
        
        JLabel intentLabel = new JLabel("Intents Loaded: " + chatbot.getLoadedIntents().size());
        intentLabel.setForeground(COLOR_TEXT_MUTED);
        intentLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        
        JLabel faqCountLabel = new JLabel("FAQs Active: " + chatbot.getLoadedFaqs().size());
        faqCountLabel.setForeground(COLOR_TEXT_MUTED);
        faqCountLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JLabel statusValLabel = new JLabel("Status: ONLINE (Ready)");
        statusValLabel.setForeground(new Color(16, 185, 129)); // Green
        statusValLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        
        statsPanel.add(intentLabel);
        statsPanel.add(faqCountLabel);
        statsPanel.add(statusValLabel);
        sidebar.add(statsPanel);
        sidebar.add(Box.createVerticalStrut(15));

        // FAQ Shortcuts Scroll Area
        JPanel faqHeaderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        faqHeaderPanel.setBackground(COLOR_SIDEBAR);
        JLabel faqTitle = new JLabel("Quick FAQs (Click to Ask)");
        faqTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        faqTitle.setForeground(COLOR_TEXT_DARK);
        faqHeaderPanel.add(faqTitle);
        sidebar.add(faqHeaderPanel);

        JPanel faqContainer = new JPanel();
        faqContainer.setLayout(new BoxLayout(faqContainer, BoxLayout.Y_AXIS));
        faqContainer.setBackground(COLOR_SIDEBAR);

        List<String[]> faqs = chatbot.getLoadedFaqs();
        for (String[] faq : faqs) {
            String question = faq[0];
            JButton faqBtn = new JButton("<html><center>" + question + "</center></html>");
            faqBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            faqBtn.setMaximumSize(new Dimension(260, 45));
            faqBtn.setBackground(COLOR_BG);
            faqBtn.setForeground(new Color(15, 23, 42)); // Hardcoded Dark Navy/Black text for visibility
            faqBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
            faqBtn.setFocusPainted(false);
            faqBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 2),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
            
            faqBtn.addActionListener(e -> handleMessageSend(question));
            faqContainer.add(faqBtn);
            faqContainer.add(Box.createVerticalStrut(5));
        }

        JScrollPane faqScroll = new JScrollPane(faqContainer);
        faqScroll.setBorder(null);
        faqScroll.setBackground(COLOR_SIDEBAR);
        sidebar.add(faqScroll);
        sidebar.add(Box.createVerticalStrut(15));

        // Actions Panel
        JPanel actionsPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        actionsPanel.setBackground(COLOR_SIDEBAR);
        actionsPanel.setBorder(new EmptyBorder(10, 10, 15, 10));

        JButton viewHistoryBtn = new JButton("View Chat History");
        viewHistoryBtn.setBackground(COLOR_INPUT_BG);
        viewHistoryBtn.setForeground(new Color(15, 23, 42)); // Hardcoded Dark Navy/Black text
        viewHistoryBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        viewHistoryBtn.setFocusPainted(false);
        viewHistoryBtn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(COLOR_BORDER, 2), BorderFactory.createEmptyBorder(8, 5, 8, 5)));
        viewHistoryBtn.addActionListener(e -> {
            try {
                File historyFile = new File(chatbot.getChatHistoryPath());
                if (historyFile.exists()) {
                    Desktop.getDesktop().open(historyFile);
                } else {
                    JOptionPane.showMessageDialog(this, "History log file does not exist yet.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Could not open log file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton clearChatBtn = new JButton("Clear Chat Window");
        clearChatBtn.setBackground(COLOR_INPUT_BG);
        clearChatBtn.setForeground(new Color(15, 23, 42)); // Hardcoded Dark Navy/Black text
        clearChatBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        clearChatBtn.setFocusPainted(false);
        clearChatBtn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(COLOR_BORDER, 2), BorderFactory.createEmptyBorder(8, 5, 8, 5)));
        clearChatBtn.addActionListener(e -> {
            chatPanel.removeAll();
            chatPanel.revalidate();
            chatPanel.repaint();
            addMessage("Chat screen cleared. Ask me anything!", false);
        });

        actionsPanel.add(viewHistoryBtn);
        actionsPanel.add(clearChatBtn);
        sidebar.add(actionsPanel);

        mainPanel.add(sidebar, BorderLayout.WEST);

        // --- 2. CHAT PANEL (CENTRAL) ---
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(COLOR_CHAT_BG);
        
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(COLOR_CHAT_BG);
        chatPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        scrollPane = new JScrollPane(chatPanel);
        scrollPane.setBorder(BorderFactory.createMatteBorder(2, 0, 2, 0, COLOR_BORDER));
        scrollPane.setBackground(COLOR_CHAT_BG);
        scrollPane.getViewport().setBackground(COLOR_CHAT_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        centerPanel.add(scrollPane, BorderLayout.CENTER);

        // --- 3. INPUT PANEL (BOTTOM) ---
        JPanel inputPanel = new JPanel(new BorderLayout(10, 10));
        inputPanel.setBackground(COLOR_CHAT_BG);
        inputPanel.setBorder(new EmptyBorder(10, 15, 15, 15));

        inputField = new JTextField();
        inputField.setBackground(COLOR_INPUT_BG);
        inputField.setForeground(COLOR_TEXT_DARK);
        inputField.setCaretColor(COLOR_TEXT_DARK);
        inputField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        inputField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDER, 2),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        inputField.addActionListener(e -> handleMessageSend(inputField.getText()));

        sendButton = new JButton("Send");
        sendButton.setBackground(COLOR_ACCENT);
        sendButton.setForeground(new Color(15, 23, 42)); // Hardcoded Dark Navy/Black text for visibility
        sendButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        sendButton.setFocusPainted(false);
        sendButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(30, 58, 138), 2), // Darker blue border
            BorderFactory.createEmptyBorder(10, 25, 10, 25)
        ));
        sendButton.addActionListener(e -> handleMessageSend(inputField.getText()));

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        centerPanel.add(inputPanel, BorderLayout.SOUTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
    }

    private void handleMessageSend(String message) {
        if (message == null || message.trim().isEmpty()) {
            return;
        }

        String query = message.trim();
        inputField.setText("");

        addMessage(query, true);
        showTypingIndicator();

        Timer botTimer = new Timer(600, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hideTypingIndicator();
                String botResponse = chatbot.getResponse(query);
                
                if (query.trim().equalsIgnoreCase("/clear")) {
                    chatPanel.removeAll();
                    chatPanel.revalidate();
                    chatPanel.repaint();
                    addMessage("Chat screen cleared. Ask me anything!", false);
                } else {
                    // Remove HTML tags since we are using plain text now
                    botResponse = botResponse.replaceAll("<br/>", "\n");
                    botResponse = botResponse.replaceAll("<[^>]*>", "");
                    addMessage(botResponse, false);
                }
            }
        });
        botTimer.setRepeats(false);
        botTimer.start();
    }

    private void addMessage(String text, boolean isUser) {
        LocalTime now = LocalTime.now();
        String timeStr = now.format(DateTimeFormatter.ofPattern("HH:mm"));

        MessageBubble bubble = new MessageBubble(text, isUser, timeStr);
        
        JPanel wrapper = new JPanel(new FlowLayout(isUser ? FlowLayout.RIGHT : FlowLayout.LEFT));
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(5, 5, 5, 5));
        wrapper.add(bubble);

        chatPanel.add(wrapper);
        chatPanel.revalidate();
        chatPanel.repaint();
        
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    private void showTypingIndicator() {
        if (typingIndicator == null) {
            typingIndicator = new JPanel(new FlowLayout(FlowLayout.LEFT));
            typingIndicator.setOpaque(false);
            typingIndicator.setBorder(new EmptyBorder(5, 5, 5, 5));
            
            JPanel bubble = new JPanel(new BorderLayout());
            bubble.setBackground(COLOR_BOT_BUBBLE);
            bubble.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 2),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
            ));
            
            JLabel textLabel = new JLabel("Typing...");
            textLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
            textLabel.setForeground(COLOR_TEXT_MUTED);
            bubble.add(textLabel, BorderLayout.CENTER);
            
            typingIndicator.add(bubble);
        }
        
        chatPanel.add(typingIndicator);
        chatPanel.revalidate();
        chatPanel.repaint();
        
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    private void hideTypingIndicator() {
        if (typingIndicator != null) {
            chatPanel.remove(typingIndicator);
            chatPanel.revalidate();
            chatPanel.repaint();
        }
    }

    // Inner Class representing custom message bubble using robust JTextArea
    private static class MessageBubble extends JPanel {
        public MessageBubble(String text, boolean isUser, String timestamp) {
            setLayout(new BorderLayout(5, 5));
            
            Color bgColor = isUser ? COLOR_USER_BUBBLE : COLOR_BOT_BUBBLE;
            Color fgColor = isUser ? COLOR_TEXT_LIGHT : COLOR_TEXT_DARK;
            
            setBackground(bgColor);
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 2),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
            ));

            JTextArea textArea = new JTextArea(text);
            textArea.setEditable(false);
            textArea.setOpaque(false);
            textArea.setFocusable(false);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            textArea.setFont(new Font("SansSerif", Font.PLAIN, 12));
            textArea.setForeground(fgColor);
            textArea.setHighlighter(null);

            // Calculate width based on text length to prevent it from stretching across the entire screen
            int width = Math.min(450, Math.max(150, text.length() * 7));
            textArea.setSize(new Dimension(width, Short.MAX_VALUE));
            int height = textArea.getPreferredSize().height;
            textArea.setPreferredSize(new Dimension(width, height));

            JLabel timeLabel = new JLabel(timestamp);
            timeLabel.setFont(new Font("SansSerif", Font.PLAIN, 9));
            timeLabel.setForeground(isUser ? new Color(219, 234, 254) : COLOR_TEXT_MUTED);
            timeLabel.setHorizontalAlignment(isUser ? JLabel.RIGHT : JLabel.LEFT);

            add(textArea, BorderLayout.CENTER);
            add(timeLabel, BorderLayout.SOUTH);
        }
    }
}
