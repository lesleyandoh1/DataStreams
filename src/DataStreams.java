import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class DataStreams extends JFrame implements ActionListener {

    private final JTextArea originalTextArea;
    private final JTextArea filteredTextArea;
    private final JTextField searchField;
    private final JButton loadButton;
    private final JButton searchButton;
    private final JButton quitButton;

    private Path loadedFilePath;

    public DataStreams() {
        super("Stream File Search");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));


        originalTextArea = new JTextArea();
        originalTextArea.setEditable(false);
        originalTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        filteredTextArea = new JTextArea();
        filteredTextArea.setEditable(false);
        filteredTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));


        JPanel displayPanel = new JPanel(new GridLayout(1, 2, 5, 5));
        displayPanel.add(new JScrollPane(originalTextArea));
        displayPanel.add(new JScrollPane(filteredTextArea));

        add(displayPanel, BorderLayout.CENTER);


        JPanel controlPanel = new JPanel(new FlowLayout());

        controlPanel.add(new JLabel("Search String:"));
        searchField = new JTextField(20);
        controlPanel.add(searchField);

        loadButton = new JButton("Load File");
        controlPanel.add(loadButton);

        searchButton = new JButton("Search");
        controlPanel.add(searchButton);

        quitButton = new JButton("Quit");
        controlPanel.add(quitButton);

        add(controlPanel, BorderLayout.SOUTH);

        loadButton.addActionListener(this);
        searchButton.addActionListener(this);
        quitButton.addActionListener(this);


        searchButton.setEnabled(false);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == loadButton) {
            doLoadFile();
        } else if (source == searchButton) {
            doSearch();
        } else if (source == quitButton) {
            System.exit(0);
        }
    }

    private void doLoadFile() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            loadedFilePath = fileChooser.getSelectedFile().toPath();

            originalTextArea.setText("");
            filteredTextArea.setText("");

            try (Stream<String> stream = Files.lines(loadedFilePath)) {
                stream.forEach(line -> originalTextArea.append(line + "\n"));


                searchButton.setEnabled(true);

            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error reading file: " + ex.getMessage(),
                        "File Error",
                        JOptionPane.ERROR_MESSAGE);
                loadedFilePath = null;
                searchButton.setEnabled(false);
            }
        }
    }

    private void doSearch() {
        final String searchTerm = searchField.getText();

        if (loadedFilePath == null) {
            JOptionPane.showMessageDialog(this, "Please load a file first.", "Error", JOptionPane.ERROR_MESSAGE);

            return;
        }

        filteredTextArea.setText("");


        try (Stream<String> stream = Files.lines(loadedFilePath)) {
            stream.filter(line -> line.contains(searchTerm))
                    .forEach(filteredLine -> filteredTextArea.append(filteredLine + "\n"));

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error searching file: " + ex.getMessage(),
                    "File Error",
                    JOptionPane.ERROR_MESSAGE);
        }


    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DataStreams frame = new DataStreams();
            frame.setVisible(true);
        });
    }


}



































