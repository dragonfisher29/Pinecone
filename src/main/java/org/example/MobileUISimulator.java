package org.example;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MobileUISimulator {

    public static void main(String[] args) {
        // Create some dummy data
        User user = new User("John Doe", "JDoe", "jdoe@gmail.com", "12345678", 29, "Male", "Straight");
        // September data
        user.addTestResult(new TestResult(1, "HIV", "available", LocalDate.of(2025, 9, 10)));
        user.addTestResult(new TestResult(2, "Chlamydia", "available", LocalDate.of(2025, 9, 15)));
        user.addTestResult(new TestResult(3, "Gonorrhea", "available", LocalDate.of(2025, 9, 20)));
        
        // October data
        user.addTestResult(new TestResult(4, "Syphilis", "available", LocalDate.of(2025, 10, 5)));
        user.addTestResult(new TestResult(5, "Hepatitis B", "available", LocalDate.of(2025, 10, 12)));
        
        // November data
        user.addTestResult(new TestResult(6, "Hepatitis C", "available", LocalDate.of(2025, 11, 1)));


        // Run UI
        SwingUtilities.invokeLater(() -> createAndShowGUI(user));
    }

    private static void createAndShowGUI(User user) {
        // Main Frame simulating a phone
        JFrame frame = new JFrame("Mobile Simulator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Mobile resolution approximation (e.g. older iPhone size or just generic portrait)
        frame.setSize(375, 667); 
        frame.setLayout(new BorderLayout());

        // Header (Action Bar)
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(Color.WHITE); // Cleaner look
        headerPanel.setPreferredSize(new Dimension(375, 60));
        headerPanel.setLayout(new BorderLayout());
        
        JLabel backButton = new JLabel(" ← ");
        backButton.setFont(new Font("Arial", Font.PLAIN, 24));
        backButton.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
        
        JLabel titleLabel = new JLabel("Test Results", SwingConstants.CENTER);
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        
        JPanel iconsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        iconsPanel.setOpaque(false);
        
        // Try to load custom icons from "resources" folder, otherwise use Unicode fallback
        JLabel editIcon = createIconLabel("edit.png", "\u270E"); 
        editIcon.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        
        JLabel deleteIcon = createIconLabel("delete.png", "\uD83D\uDDD1"); 
        deleteIcon.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        
        iconsPanel.add(editIcon);
        iconsPanel.add(deleteIcon);
        
        headerPanel.add(backButton, BorderLayout.WEST);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(iconsPanel, BorderLayout.EAST);
        
        frame.add(headerPanel, BorderLayout.NORTH);

        // Content Area (List of bookings)
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        List<TestResult> testResults = user.getTestResults();
        // Sort bookings by date
        testResults.sort(Comparator.comparing(TestResult::getLocalDate));

        // Group by Month
        Map<Month, List<TestResult>> testResultsByMonth = testResults.stream()
                .collect(Collectors.groupingBy(b -> b.getLocalDate().getMonth()));
        
        // We want to iterate in chronological order, so we iterate through the sorted list and check if month changes
        if (!testResults.isEmpty()) {
            Month currentMonth = null;
            for (TestResult testResult : testResults) {
                Month month = testResult.getLocalDate().getMonth();
                if (currentMonth != month) {
                    currentMonth = month;
                    // Add Month Header
                    contentPanel.add(Box.createRigidArea(new Dimension(0, 20))); // Spacing
                    JLabel monthLabel = new JLabel(month.name().charAt(0) + month.name().substring(1).toLowerCase());
                    monthLabel.setFont(new Font("Arial", Font.BOLD, 16));
                    monthLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                    contentPanel.add(monthLabel);
                    contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
                }
                
                // Add org.example.TestResult Item
                JPanel itemPanel = createTestResultItem(testResult);
                contentPanel.add(itemPanel);
                contentPanel.add(Box.createRigidArea(new Dimension(0, 5)));
            }
        }

        // Scroll Pane for content
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        frame.add(scrollPane, BorderLayout.CENTER);

        // Bottom Navigation Bar (Simulation) - Optional, maybe remove to match screenshot? 
        // Screenshot doesn't show bottom nav, but I'll keep it simple or remove if user wants strict match.
        // org.example.User said "displayed like this" pointing to the content area. I'll keep the bottom nav but maybe simplify it or leave as is.
        // I will leave it as is for now as it wasn't explicitly asked to be removed.
        JPanel bottomNav = new JPanel();
        bottomNav.setBackground(new Color(240, 240, 240));
        bottomNav.setPreferredSize(new Dimension(375, 50));
        bottomNav.add(new JLabel("Home  |  Search  |  Profile"));
        frame.add(bottomNav, BorderLayout.SOUTH);

        // Center on screen
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static JLabel createIconLabel(String filename, String fallbackUnicode) {
        String path = "resources/" + filename;
        File imgFile = new File(path);
        
        if (imgFile.exists()) {
            // Resize image to fit icon size (e.g., 24x24)
            ImageIcon icon = new ImageIcon(path);
            Image img = icon.getImage();
            Image newImg = img.getScaledInstance(24, 24, Image.SCALE_SMOOTH);
            return new JLabel(new ImageIcon(newImg));
        } else {
            // Fallback to text/unicode
            JLabel label = new JLabel(fallbackUnicode);
            label.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 24));
            label.setForeground(Color.BLACK);
            return label;
        }
    }

    private static JPanel createTestResultItem(TestResult testResult) {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(Color.WHITE);
        panel.setMaximumSize(new Dimension(340, 30));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel bullet = new JLabel("• ");
        bullet.setForeground(Color.GRAY);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        JLabel dateLabel = new JLabel(testResult.getLocalDate().format(formatter));
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        dateLabel.setForeground(Color.GRAY);

        panel.add(bullet);
        panel.add(dateLabel);
        
        return panel;
    }
}
