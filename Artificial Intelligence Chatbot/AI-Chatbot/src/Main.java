import chatbot.Chatbot;
import gui.ChatbotGUI;
import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;

public class Main {
    public static void main(String[] args) {
        // Run application setup
        System.out.println("Starting Artificial Intelligence Chatbot...");
        
        Chatbot chatbot = new Chatbot();
        boolean trained = chatbot.initialize();
        
        if (!trained) {
            System.err.println("Fatal Error: Chatbot initialization failed!");
            JOptionPane.showMessageDialog(null, 
                "Failed to initialize Chatbot training datasets. Please ensure FAQData.txt and training_data.json exist.", 
                "Initialization Error", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Launch Desktop GUI in EDT
        SwingUtilities.invokeLater(() -> {
            ChatbotGUI gui = new ChatbotGUI(chatbot);
            gui.setVisible(true);
            System.out.println("Artificial Intelligence Chatbot GUI successfully loaded.");
        });
    }
}
