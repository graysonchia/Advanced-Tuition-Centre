package ReceptionistApp;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

import common.auth.MainLoginPageTest;

public class RVisitorMenuGUI {
    public static void showVisitorMenu(JFrame parent) {
        JDialog menuDialog = new JDialog(parent, "Visitor Management", true);
        menuDialog.setSize(400, 300);
        menuDialog.setLocationRelativeTo(parent);
        menuDialog.getContentPane().setBackground(new Color(240, 242, 245));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(240, 242, 245));

        JButton btnRecordVisitor = createStyledButton("Record Visitor", new Color(52, 152, 219));
        JButton btnViewVisitors = createStyledButton("View Visitors", new Color(24, 144, 255));
        JButton btnClose = createStyledButton("Close", new Color(100, 100, 100));

        btnRecordVisitor.addActionListener(e -> showRecordVisitorDialog(SwingUtilities.getWindowAncestor(menuDialog)));
        btnViewVisitors.addActionListener(e -> showViewVisitorsDialog(SwingUtilities.getWindowAncestor(menuDialog)));
        btnClose.addActionListener(e -> menuDialog.dispose());

        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(btnRecordVisitor);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(btnViewVisitors);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(btnClose);

        menuDialog.add(mainPanel);
        menuDialog.setVisible(true);
    }

    private static JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Inter", Font.BOLD, 16));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setUI(new MainLoginPageTest.ClassInButtonUI(25));
        return button;
    }

    private static void showRecordVisitorDialog(Window parent) {
        JDialog dialog = new JDialog(parent, "Record Visitor", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(parent);
        dialog.getContentPane().setBackground(new Color(240, 242, 245));

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridLayout(5, 2, 10, 15));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(new Color(240, 242, 245));

        JTextField txtName = new JTextField();
        JTextField txtIC = new JTextField();
        JTextField txtEmail = new JTextField();
        JTextField txtPhone = new JTextField();

        formPanel.add(new JLabel("Name:"));
        formPanel.add(txtName);
        formPanel.add(new JLabel("IC:"));
        formPanel.add(txtIC);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(txtEmail);
        formPanel.add(new JLabel("Phone:"));
        formPanel.add(txtPhone);

        JButton btnSave = createStyledButton("Save", new Color(46, 204, 113));
        JButton btnCancel = createStyledButton("Cancel", new Color(100, 100, 100));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);

        btnSave.addActionListener(e -> {
            String name = txtName.getText().trim();
            String ic = txtIC.getText().trim();
            String email = txtEmail.getText().trim();
            String phone = txtPhone.getText().trim();
            if (name.isEmpty() || ic.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill in all fields.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String record = String.format("%s,%s,%s,%s", name, ic, email, phone);
            boolean success = common.util.FileHandler.appendLine("visitors.txt", record);
            if (success) {
                JOptionPane.showMessageDialog(dialog, "Visitor recorded successfully.");
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to record visitor.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnCancel.addActionListener(e -> dialog.dispose());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(240, 242, 245));
        mainPanel.add(formPanel);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(buttonPanel);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private static void showViewVisitorsDialog(Window parent) {
        java.util.List<String> visitors = common.util.FileHandler.readAllLines("visitors.txt");
        if (visitors.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "No visitors recorded.");
            return;
        }
        JDialog dialog = new JDialog(parent, "View Visitors", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(parent);
        dialog.getContentPane().setBackground(new Color(240, 242, 245));

        String[] columnNames = {"Name", "IC", "Email", "Phone"};
        String[][] data = visitors.stream()
                .map(line -> line.split(",", 4))
                .toArray(String[][]::new);
        JTable table = new JTable(data, columnNames);
        table.setFont(new Font("Inter", Font.PLAIN, 14));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Inter", Font.BOLD, 14));
        table.setShowGrid(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JButton btnClose = createStyledButton("Close", new Color(100, 100, 100));
        btnClose.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnClose);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(240, 242, 245));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
} 