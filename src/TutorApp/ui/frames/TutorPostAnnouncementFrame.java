package TutorApp.ui.frames;

import TutorApp.utils.FileUtil;
import common.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import java.util.HashMap;
import java.util.Map;

public class TutorPostAnnouncementFrame extends JFrame {

    private JComboBox<String> studentComboBox;
    private JTextArea announcementTextArea;
    private JButton postButton;
    private Map<String, String> studentNameToIdMap;
    private User currentTutorUser;

    private static final String STUDENTS_FILE = "students.txt";
    private static final String NOTIFICATION_FILE = "notification.txt";

    public TutorPostAnnouncementFrame(User tutorUser) {
        this.currentTutorUser = tutorUser;

        setTitle("Post Announcement");
        setSize(600, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        studentNameToIdMap = new HashMap<>();

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        topPanel.add(new JLabel("Select Student:"));
        studentComboBox = new JComboBox<>();
        topPanel.add(studentComboBox);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        announcementTextArea = new JTextArea(10, 40);
        announcementTextArea.setLineWrap(true);
        announcementTextArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(announcementTextArea);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        postButton = new JButton("Post Announcement");
        postButton.addActionListener(e -> postAnnouncement());
        bottomPanel.add(postButton);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
        
        populateStudentComboBox();
    }

    private void populateStudentComboBox() {
        studentComboBox.removeAllItems();
        studentNameToIdMap.clear();

        int studentCount = 0; // For debugging

        try (BufferedReader br = new BufferedReader(new FileReader(STUDENTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = FileUtil.parseCsvLine(line);
                if (parts.length >= 8 && parts[7].trim().equalsIgnoreCase("student")) {
                    String username = parts[1].trim();
                    String name = parts[0].trim();
                    String display = name + " (" + username + ")";
                    studentComboBox.addItem(display);
                    studentNameToIdMap.put(display, username);
                    studentCount++;
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading student data: " + e.getMessage(),
                    "File Read Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return;
        }

        if (studentComboBox.getItemCount() == 0) {
            studentComboBox.addItem("No students enrolled");
            postButton.setEnabled(false);
        } else {
            postButton.setEnabled(true);
        }

        // Optional: Debugging output
        System.out.println("Loaded students: " + studentCount);
    }

    private void postAnnouncement() {
        String selectedStudentDisplay = (String) studentComboBox.getSelectedItem();
        String announcementText = announcementTextArea.getText().trim();

        if (selectedStudentDisplay == null || selectedStudentDisplay.equals("No students enrolled")) {
            JOptionPane.showMessageDialog(this, "Please select a student to post an announcement.",
                    "No Student Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (announcementText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Announcement cannot be empty.",
                    "Empty Announcement", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String username = studentNameToIdMap.get(selectedStudentDisplay);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        // Change: Write only username as the first field
        String notificationEntry = username + "," + timestamp + "," + escapeCsv(announcementText);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(NOTIFICATION_FILE, true))) {
            bw.write(notificationEntry);
            bw.newLine();
            JOptionPane.showMessageDialog(this, "Announcement posted successfully to " + selectedStudentDisplay + "!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            announcementTextArea.setText("");
            this.dispose();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error writing announcement to file: " + e.getMessage(),
                    "File Write Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private String escapeCsv(String text) {
        if (text.contains(",") || text.contains("\"") || text.contains("\n")) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }
}