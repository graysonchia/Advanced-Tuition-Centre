package AdminApp;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Vector;
import AdminApp.controller.AdminPaymentReportFunction;
import common.auth.MainLoginPageTest; // Assuming this class exists for ClassInButtonUI

public class AdminPaymentHistory {
    /**
     * Displays a dialog showing the payment history for a specific student.
     * This includes payment details, form level, and subjects.
     *
     * @param username The username of the student whose payment history is to be displayed.
     * @param parent The parent JFrame for the dialog.
     */
    public static void showPaymentHistory(String username, JFrame parent) {
        JDialog dialog = new JDialog(parent, "Payment History for " + username, true);
        dialog.setSize(800, 500); // Increased width and height for better display
        dialog.setLocationRelativeTo(parent);
        dialog.getContentPane().setBackground(new Color(240, 242, 245)); // Consistent background

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(240, 242, 245)); // Consistent background

        // Define the column names for the payment history table
        String[] columnNames = {"Student Username", "Form Level", "Subjects", "Amount (RM)", "Status", "Due Date"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make all cells non-editable
            }
        };

        JTable paymentTable = new JTable(tableModel);
        paymentTable.setFont(new Font("Inter", Font.PLAIN, 14)); // Consistent font
        paymentTable.setRowHeight(25);
        paymentTable.getTableHeader().setFont(new Font("Inter", Font.BOLD, 15)); // Consistent font
        paymentTable.getTableHeader().setBackground(new Color(70, 130, 180)); // Consistent header color
        paymentTable.getTableHeader().setForeground(Color.WHITE); // Consistent header font color
        paymentTable.setSelectionBackground(new Color(173, 216, 230)); // Consistent selection color
        paymentTable.setSelectionForeground(Color.BLACK);
        paymentTable.setFillsViewportHeight(true);

        // Wrap the JScrollPane in a RoundedPanel for consistent styling
        RoundedPanel tableRoundedPanel = new RoundedPanel(20, false); // Arc radius 20, no shadow
        tableRoundedPanel.setLayout(new BorderLayout());
        tableRoundedPanel.setBackground(Color.WHITE); // White background for the table area
        tableRoundedPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5)); // Padding inside rounded panel

        JScrollPane scrollPane = new JScrollPane(paymentTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder()); // Remove default scroll pane border
        scrollPane.setBackground(Color.WHITE);

        tableRoundedPanel.add(scrollPane, BorderLayout.CENTER);

        // Load and display payment data for the selected student
        loadPaymentData(username, tableModel);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        JButton closeButton = createStyledButton("Close", new Color(100, 100, 100)); // Consistent button style
        closeButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(closeButton);

        JLabel titleLabel = new JLabel("Payment Records for " + username, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Inter", Font.BOLD, 18)); // Consistent font style for titles
        titleLabel.setForeground(new Color(50, 50, 50)); // Consistent text color
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0)); // Add some space below title

        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(tableRoundedPanel, BorderLayout.CENTER); // Add the new rounded panel here
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    /**
     * Creates a JButton with consistent styling.
     * @param text The text to display on the button.
     * @param bgColor The background color of the button.
     * @return A styled JButton.
     */
    private static JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Inter", Font.BOLD, 16));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // Assuming MainLoginPageTest.ClassInButtonUI is accessible and provides the custom UI
        button.setUI(new MainLoginPageTest.ClassInButtonUI(25));
        return button;
    }

    /**
     * Loads payment data for a specific student into the provided table model.
     * It retrieves all payment records and filters them by the target username.
     * It also fetches the student's enrollment details (form level and subjects)
     * using AdminPaymentReportFunction.
     *
     * @param targetUsername The username of the student to load data for.
     * @param tableModel The DefaultTableModel to populate with data.
     */
    private static void loadPaymentData(String targetUsername, DefaultTableModel tableModel) {
        // Clear any existing data in the table
        tableModel.setRowCount(0);

        // Retrieve all payment records
        List<String[]> allPaymentRecords = AdminPaymentReportFunction.getAllPaymentRecords();

        boolean paymentsFound = false;
        for (String[] record : allPaymentRecords) {
            // Ensure the record has at least 4 parts (username, amount, status, dueDate)
            if (record.length >= 4) {
                String username = record[0]; // Student username from the payment record
                String amount = record[1];
                String status = record[2];
                String dueDate = record[3];

                // Filter records by the target username
                if (username.equals(targetUsername)) {
                    String formLevel = "N/A"; // Default value
                    String subjects = "N/A"; // Default value

                    try {
                        // Get student's enrollment details (Form Level and Subjects)
                        String[] enrollmentDetails = AdminPaymentReportFunction.getStudentEnrollmentDetails(username);
                        if (enrollmentDetails != null && enrollmentDetails.length >= 2) {
                            formLevel = enrollmentDetails[0];
                            subjects = enrollmentDetails[1];
                        } else {
                            System.err.println("Warning: Enrollment details for " + username + " are incomplete or null. Using 'N/A'.");
                        }
                    } catch (Exception e) {
                        System.err.println("Error fetching enrollment details for " + username + ": " + e.getMessage());
                        // Keep default "N/A" values if an error occurs
                    }

                    // Create a new row vector with all the required data
                    Vector<String> row = new Vector<>();
                    row.add(username);
                    row.add(formLevel);
                    row.add(subjects);
                    row.add(amount);
                    row.add(status);
                    row.add(dueDate);
                    tableModel.addRow(row); // Add the row to the table model
                    paymentsFound = true;
                }
            } else {
                System.err.println("Warning: Skipping malformed payment record: " + String.join(",", record));
            }
        }
        // Display a message if no payment records are found for the student
        if (!paymentsFound) {
            JOptionPane.showMessageDialog(null, "No payment records found for " + targetUsername + ".", "No Records", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * A custom JPanel that draws itself with rounded corners and an optional shadow.
     * This class is included here for self-containment of the UI styling.
     */
    static class RoundedPanel extends JPanel {
        private int arcRadius;
        private boolean hasShadow;

        public RoundedPanel(int arcRadius, boolean hasShadow) {
            this.arcRadius = arcRadius;
            this.hasShadow = hasShadow;
            setOpaque(false); // Ensure the panel itself is transparent so paintComponent can draw the rounded rect
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            if (hasShadow) {
                // Draw a slight shadow behind the main shape
                g2.setColor(new Color(0, 0, 0, 20)); // Semi-transparent black
                g2.fillRoundRect(5, 5, width - 5, height - 5, arcRadius * 2, arcRadius * 2);
            }

            g2.setColor(getBackground()); // Use the background color set for this panel
            g2.fillRoundRect(0, 0, width, height, arcRadius, arcRadius);
            g2.dispose();
        }
    }
}
