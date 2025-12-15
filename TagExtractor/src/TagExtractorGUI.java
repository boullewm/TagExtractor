import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class TagExtractorGUI extends JFrame {

    // GUI Components
    private JTextArea outputArea;
    private JLabel fileLabel;

    // Data Structures
    private Set<String> stopWords;
    private Map<String, Integer> wordFrequency;

    // Files
    private File textFile;
    private File stopWordFile;

    public TagExtractorGUI() {
        setTitle("Tag Extractor");
        setSize(700, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        stopWords = new TreeSet<>();
        wordFrequency = new TreeMap<>();

        buildGUI();
    }

    private void buildGUI() {
        JPanel topPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton chooseTextButton = new JButton("Choose Text File");
        JButton chooseStopButton = new JButton("Choose Stop Word File");

        fileLabel = new JLabel("No file selected");

        chooseTextButton.addActionListener(this::chooseTextFile);
        chooseStopButton.addActionListener(this::chooseStopWordFile);

        topPanel.add(chooseTextButton);
        topPanel.add(chooseStopButton);
        topPanel.add(new JLabel("Selected File:"));
        topPanel.add(fileLabel);

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(outputArea);

        JButton saveButton = new JButton("Save Output");
        saveButton.addActionListener(this::saveOutput);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(saveButton, BorderLayout.SOUTH);
    }

    // ================= FILE CHOOSERS =================

    private void chooseTextFile(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            textFile = chooser.getSelectedFile();
            fileLabel.setText(textFile.getName());
            processFiles();
        }
    }

    private void chooseStopWordFile(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            stopWordFile = chooser.getSelectedFile();
            try {
                loadStopWords(stopWordFile);
                processFiles();
            } catch (IOException ex) {
                showError("Error loading stop word file.");
            }
        }
    }

    // ================= PROCESSING =================

    private void processFiles() {
        if (textFile == null || stopWordFile == null) {
            return;
        }

        wordFrequency.clear();
        outputArea.setText("");

        try (Scanner scanner = new Scanner(textFile)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();

                // Remove non-letters and normalize
                line = line.replaceAll("[^a-zA-Z ]", "").toLowerCase();
                String[] words = line.split("\\s+");

                for (String word : words) {
                    if (word.isEmpty() || stopWords.contains(word)) {
                        continue;
                    }

                    wordFrequency.put(word,
                            wordFrequency.getOrDefault(word, 0) + 1);
                }
            }

            displayResults();

        } catch (IOException ex) {
            showError("Error reading text file.");
        }
    }

    private void loadStopWords(File file) throws IOException {
        stopWords.clear();

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String word = scanner.nextLine().trim().toLowerCase();
                if (!word.isEmpty()) {
                    stopWords.add(word);
                }
            }
        }
    }

    private void displayResults() {
        for (Map.Entry<String, Integer> entry : wordFrequency.entrySet()) {
            outputArea.append(entry.getKey() + " : " + entry.getValue() + "\n");
        }
    }

    // ================= SAVE OUTPUT =================

    private void saveOutput(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File outputFile = chooser.getSelectedFile();

            try (PrintWriter writer = new PrintWriter(outputFile)) {
                for (Map.Entry<String, Integer> entry : wordFrequency.entrySet()) {
                    writer.println(entry.getKey() + " : " + entry.getValue());
                }
            } catch (IOException ex) {
                showError("Error saving output file.");
            }
        }
    }

    // ================= ERROR HANDLING =================

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // ================= MAIN =================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TagExtractorGUI().setVisible(true);
        });
    }
}
