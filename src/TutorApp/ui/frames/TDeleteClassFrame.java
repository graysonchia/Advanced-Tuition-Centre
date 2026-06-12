package TutorApp.ui.frames;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import TutorApp.utils.FileUtil;
import common.model.User;

public class TDeleteClassFrame extends JFrame {
    private JComboBox<String> classComboBox;
    private List<String[]> classes;
    private JPanel panel;
    private User currentTutorUser;

    private static final String SUBJECTS_FILE = "subjects.txt";

    public TDeleteClassFrame(User tutorUser) {
        this.currentTutorUser = tutorUser;

        setTitle("Delete Class");
        setSize(500, 350);
        setLocationRelativeTo(null);

        classes = new ArrayList<>();

        panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel titleLabel = new JLabel("Delete Class", JLabel.CENTER);
        titleLabel.setFont(new Font("Inter", Font.BOLD, 20));
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        panel.add(new JLabel("Select Class:"), gbc);

        gbc.gridx = 1;
        classComboBox = new JComboBox<>();
        populateClassComboBox();
        panel.add(classComboBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton deleteButton = new JButton("Delete Selected Class");
        deleteButton.addActionListener(e -> deleteClass());
        panel.add(deleteButton, gbc);

        add(panel);
    }

    private void populateClassComboBox() {
        classes.clear();
        classComboBox.removeAllItems();

        try (BufferedReader br = new BufferedReader(new FileReader(SUBJECTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 6 && parts[5].trim().equals(currentTutorUser.getUsername())) {
                    String subject = parts[0].trim();
                    String formLevel = parts[1].trim();
                    classes.add(parts);
                    classComboBox.addItem(subject + " ( " + formLevel + ")");
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading class data: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }

        if (classes.isEmpty()) {
            classComboBox.addItem("No classes available");
            classComboBox.setEnabled(false);
            for (Component comp : panel.getComponents()) {
                if (comp instanceof JButton && ((JButton) comp).getText().equals("Delete Selected Class")) {
                    comp.setEnabled(false);
                }
            }
        } else {
            classComboBox.setEnabled(true);
            for (Component comp : panel.getComponents()) {
                if (comp instanceof JButton && ((JButton) comp).getText().equals("Delete Selected Class")) {
                    comp.setEnabled(true);
                }
            }
        }
    }

    private void deleteClass() {
        int selectedIndex = classComboBox.getSelectedIndex();
        if (selectedIndex == -1 || classes.isEmpty() || classComboBox.getSelectedItem().equals("No classes available")) {
            JOptionPane.showMessageDialog(this, "Please select a class to delete.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this class?", "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String[] classToDelete = classes.get(selectedIndex);
            String subjectToDelete = classToDelete[0].trim();
            String formToDelete = classToDelete[1].trim();
            String tutorUsernameOfClass = classToDelete[5].trim();

            if (!tutorUsernameOfClass.equals(currentTutorUser.getUsername())) {
                JOptionPane.showMessageDialog(this, "You can only delete classes you've added.",
                        "Permission Denied", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                List<String> remainingLines = new ArrayList<>();
                List<String> allFileLines = FileUtil.readAllLines(SUBJECTS_FILE);

                for (String line : allFileLines) {
                    String[] parts = line.split(",");
                    if (parts.length >= 6) {
                        if (!(parts[0].trim().equals(subjectToDelete) &&
                                parts[1].trim().equals(formToDelete) &&
                                parts[5].trim().equals(tutorUsernameOfClass))) {
                            remainingLines.add(line);
                        }
                    } else {
                        remainingLines.add(line);
                    }
                }

                FileUtil.writeAllLines(SUBJECTS_FILE, remainingLines);

                JOptionPane.showMessageDialog(this, "Class deleted successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                this.dispose();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error deleting class data: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }
}