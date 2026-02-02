package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import javax.imageio.ImageIO;

// to run ->
// mvn exec:java "-Dexec.mainClass=org.example.PineconeUI"

// TODO : 1. Bookings and Results -> Book an appointment, My appointments, Book a home test kit. 2. Settings

public class PineconeUI {
    private JFrame frame;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private final User currentUser;
    private JPanel bottomNav;
    
    // Page identifiers
    private static final String WELCOME_PAGE = "welcome";
    private static final String SETTINGS_PAGE = "settings";
    private static final String APPOINTMENTS_PAGE = "appointments";
    private static final String TEST_RESULTS_PAGE = "testResults";
    private static final String ARTICLE_DETAIL_PAGE = "articleDetail";
    
    // org.example.Article data
    private Article currentArticle;

    public static void main(String[] args) {
        // Create sample user data
        User user = new User("John Doe", "JDoe", "jdoe@gmail.com", "12345678", 29, "Male", "Straight");
        
        // Add test results
        user.addTestResult(new TestResult(1, "HIV", "available", LocalDate.of(2025, 9, 10)));
        user.addTestResult(new TestResult(2, "Chlamydia", "available", LocalDate.of(2025, 9, 15)));
        user.addTestResult(new TestResult(3, "Gonorrhea", "available", LocalDate.of(2025, 9, 20)));
        user.addTestResult(new TestResult(4, "Syphilis", "available", LocalDate.of(2025, 10, 5)));
        user.addTestResult(new TestResult(5, "Hepatitis B", "available", LocalDate.of(2025, 10, 12)));
        user.addTestResult(new TestResult(6, "Hepatitis C", "available", LocalDate.of(2025, 11, 1)));

        SwingUtilities.invokeLater(() -> {
            PineconeUI ui = new PineconeUI(user);
            ui.showUI();
        });
    }

    public PineconeUI(User user) {
        this.currentUser = user;
        initializeUI();
    }

    private void initializeUI() {
        frame = new JFrame("Pinecone App");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(375, 667);
        frame.setLayout(new BorderLayout());

        // Content panel with CardLayout for navigation
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        
        // Add all pages
        contentPanel.add(createWelcomePage(), WELCOME_PAGE);
        contentPanel.add(createSettingsPage(), SETTINGS_PAGE);
        contentPanel.add(createAppointmentsPage(), APPOINTMENTS_PAGE);
        contentPanel.add(createTestResultsPage(), TEST_RESULTS_PAGE);
        contentPanel.add(createArticleDetailPage(), ARTICLE_DETAIL_PAGE);
        
        frame.add(contentPanel, BorderLayout.CENTER);
        
        // Create bottom navigation (DRY - used across all pages)
        bottomNav = createBottomNavigation();
        frame.add(bottomNav, BorderLayout.SOUTH);
        
        frame.setLocationRelativeTo(null);
    }

    public void showUI() {
        frame.setVisible(true);
    }

    // ==================== WELCOME PAGE ====================
    private JPanel createWelcomePage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(Color.WHITE);

        // Header with title and icons
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        header.setPreferredSize(new Dimension(375, 80));

        JLabel welcomeLabel = new JLabel("Welcome");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 36));
        welcomeLabel.setForeground(Color.BLACK);

        JPanel iconsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        iconsPanel.setOpaque(false);
        
        // org.example.Notification icon
        JButton notifButton = createIconButtonWithImage("bell.png", "🔔", 28);
        notifButton.setToolTipText("Notifications");
        
        // Settings icon
        JButton settingsButton = createIconButtonWithImage("settings.png", "⚙", 28);
        settingsButton.setToolTipText("Settings");
        settingsButton.addActionListener(e -> navigateTo(SETTINGS_PAGE));
        
        iconsPanel.add(notifButton);
        iconsPanel.add(settingsButton);

        header.add(welcomeLabel, BorderLayout.WEST);
        header.add(iconsPanel, BorderLayout.EAST);

        // Scrollable content area
        JPanel scrollContent = new JPanel();
        scrollContent.setLayout(new BoxLayout(scrollContent, BoxLayout.Y_AXIS));
        scrollContent.setBackground(Color.WHITE);
        scrollContent.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        // Advice section
        JPanel advicePanel = createAdvicePanel();
        scrollContent.add(advicePanel);
        scrollContent.add(Box.createRigidArea(new Dimension(0, 30)));

        // Personalised Articles section
        JLabel articlesTitle = new JLabel("Personalised Articles");
        articlesTitle.setFont(new Font("Arial", Font.BOLD, 24));
        articlesTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollContent.add(articlesTitle);
        scrollContent.add(Box.createRigidArea(new Dimension(0, 15)));

        // org.example.Article items
        Article article1 = new Article(
            "org.example.Article 1",
            "Short Read", 
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Vivamus sit amet diam molestie, accumsan purus vitae, hendre",
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Vivamus sit amet diam molestie, accumsan purus vitae, hendrerit dolor. Sed euismod, nisl nec ultricies lacinia, nunc nisl aliquam nisl, nec aliquam nisl nisl sit amet nisl.\n\nProin vel nisl nec nisl aliquam aliquam. Sed euismod, nisl nec ultricies lacinia, nunc nisl aliquam nisl, nec aliquam nisl nisl sit amet nisl. Vivamus sit amet diam molestie, accumsan purus vitae, hendrerit dolor.\n\nSed euismod, nisl nec ultricies lacinia, nunc nisl aliquam nisl, nec aliquam nisl nisl sit amet nisl. Proin vel nisl nec nisl aliquam aliquam. Vivamus sit amet diam molestie, accumsan purus vitae, hendrerit dolor.",
            "Dr. Jane Smith",
            "January 15, 2026"
        );
        
        Article article2 = new Article(
            "org.example.Article 2",
            "Long Read", 
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Vivamus sit amet diam molestie, accumsan purus vitae, hendre",
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Vivamus sit amet diam molestie, accumsan purus vitae, hendrerit dolor. Sed euismod, nisl nec ultricies lacinia, nunc nisl aliquam nisl, nec aliquam nisl nisl sit amet nisl.\n\nProin vel nisl nec nisl aliquam aliquam. Sed euismod, nisl nec ultricies lacinia, nunc nisl aliquam nisl, nec aliquam nisl nisl sit amet nisl. Vivamus sit amet diam molestie, accumsan purus vitae, hendrerit dolor.\n\nSed euismod, nisl nec ultricies lacinia, nunc nisl aliquam nisl, nec aliquam nisl nisl sit amet nisl. Proin vel nisl nec nisl aliquam aliquam. Vivamus sit amet diam molestie, accumsan purus vitae, hendrerit dolor.\n\nVivamus sit amet diam molestie, accumsan purus vitae, hendrerit dolor. Sed euismod, nisl nec ultricies lacinia, nunc nisl aliquam nisl, nec aliquam nisl nisl sit amet nisl. Proin vel nisl nec nisl aliquam aliquam.",
            "Dr. John Doe",
            "January 20, 2026"
        );
        
        scrollContent.add(createArticleItem(article1));
        scrollContent.add(Box.createRigidArea(new Dimension(0, 15)));
        
        scrollContent.add(createArticleItem(article2));
        scrollContent.add(Box.createRigidArea(new Dimension(0, 30)));

        // Search information button
        JButton searchButton = createStyledButtonWithIcon("menu.png", "☰", "Search information", new Color(230, 230, 235));
        searchButton.setMaximumSize(new Dimension(335, 50));
        searchButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollContent.add(searchButton);
        scrollContent.add(Box.createRigidArea(new Dimension(0, 15)));

        // Bookings and Results button
        JButton bookingsButton = createStyledButtonWithIcon("calendar.png", "📅", "Bookings and Results", Color.WHITE);
        bookingsButton.setMaximumSize(new Dimension(335, 50));
        bookingsButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        bookingsButton.addActionListener(e -> navigateTo(APPOINTMENTS_PAGE));
        scrollContent.add(bookingsButton);

        JScrollPane scrollPane = new JScrollPane(scrollContent);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        page.add(header, BorderLayout.NORTH);
        page.add(scrollPane, BorderLayout.CENTER);

        return page;
    }

    private JPanel createAdvicePanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        panel.setMaximumSize(new Dimension(335, 120));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Image placeholder
        JPanel imagePanel = new JPanel();
        imagePanel.setPreferredSize(new Dimension(120, 100));
        imagePanel.setBackground(Color.WHITE);
        imagePanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2, true));
        imagePanel.setLayout(new BorderLayout());
        
        JLabel imageIcon = createIconLabel("image-placeholder.png", "🖼", 40);
        imageIcon.setHorizontalAlignment(SwingConstants.CENTER);
        imagePanel.add(imageIcon, BorderLayout.CENTER);

        // Text content
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Advice");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea descArea = new JTextArea("Lorem ipsum dolor sit amet, consectetur adipiscing elit. Vivamus sit amet diam molestie, accumsan purus vitae, hendre");
        descArea.setFont(new Font("Arial", Font.PLAIN, 12));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setBackground(Color.WHITE);
        descArea.setAlignmentX(Component.LEFT_ALIGNMENT);

        textPanel.add(titleLabel);
        textPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        textPanel.add(descArea);

        panel.add(imagePanel, BorderLayout.WEST);
        panel.add(textPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createArticleItem(Article article) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(335, 100));
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Title and badge
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titlePanel.setBackground(Color.WHITE);
        titlePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(article.getTitle() + "  ");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel badge = new JLabel(article.getReadType());
        badge.setFont(new Font("Arial", Font.PLAIN, 11));
        badge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1, true),
            BorderFactory.createEmptyBorder(2, 8, 2, 8)
        ));

        titlePanel.add(titleLabel);
        titlePanel.add(badge);

        // Description
        JTextArea descArea = new JTextArea(article.getShortDescription());
        descArea.setFont(new Font("Arial", Font.PLAIN, 12));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setBackground(Color.WHITE);
        descArea.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(titlePanel);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(descArea);
        
        // Add click listener to navigate to article detail
        panel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                currentArticle = article;
                updateArticleDetailPage();
                navigateTo(ARTICLE_DETAIL_PAGE);
            }
        });

        return panel;
    }

    // ==================== ARTICLE DETAIL PAGE ====================
    private JPanel articleDetailPanel;
    private JLabel articleDetailTitle;
    private JLabel articleDetailBadge;
    private JLabel articleDetailAuthor;
    private JLabel articleDetailDate;
    private JTextArea articleDetailContent;
    
    private JPanel createArticleDetailPage() {
        articleDetailPanel = new JPanel(new BorderLayout());
        articleDetailPanel.setBackground(Color.WHITE);

        // Header
        JPanel header = createHeader("org.example.Article", true, null);
        articleDetailPanel.add(header, BorderLayout.NORTH);

        // Scrollable content area
        JPanel scrollContent = new JPanel();
        scrollContent.setLayout(new BoxLayout(scrollContent, BoxLayout.Y_AXIS));
        scrollContent.setBackground(Color.WHITE);
        scrollContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title and badge container
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titlePanel.setBackground(Color.WHITE);
        titlePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        articleDetailTitle = new JLabel();
        articleDetailTitle.setFont(new Font("Arial", Font.BOLD, 24));

        articleDetailBadge = new JLabel();
        articleDetailBadge.setFont(new Font("Arial", Font.PLAIN, 11));
        articleDetailBadge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1, true),
            BorderFactory.createEmptyBorder(2, 8, 2, 8)
        ));

        titlePanel.add(articleDetailTitle);
        titlePanel.add(Box.createRigidArea(new Dimension(10, 0)));
        titlePanel.add(articleDetailBadge);

        scrollContent.add(titlePanel);
        scrollContent.add(Box.createRigidArea(new Dimension(0, 15)));

        // Author and date
        articleDetailAuthor = new JLabel();
        articleDetailAuthor.setFont(new Font("Arial", Font.ITALIC, 14));
        articleDetailAuthor.setForeground(Color.GRAY);
        articleDetailAuthor.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollContent.add(articleDetailAuthor);
        scrollContent.add(Box.createRigidArea(new Dimension(0, 5)));

        articleDetailDate = new JLabel();
        articleDetailDate.setFont(new Font("Arial", Font.PLAIN, 12));
        articleDetailDate.setForeground(Color.GRAY);
        articleDetailDate.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollContent.add(articleDetailDate);
        scrollContent.add(Box.createRigidArea(new Dimension(0, 20)));

        // Content
        articleDetailContent = new JTextArea();
        articleDetailContent.setFont(new Font("Arial", Font.PLAIN, 14));
        articleDetailContent.setLineWrap(true);
        articleDetailContent.setWrapStyleWord(true);
        articleDetailContent.setEditable(false);
        articleDetailContent.setBackground(Color.WHITE);
        articleDetailContent.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollContent.add(articleDetailContent);

        JScrollPane scrollPane = new JScrollPane(scrollContent);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        articleDetailPanel.add(scrollPane, BorderLayout.CENTER);

        return articleDetailPanel;
    }
    
    private void updateArticleDetailPage() {
        if (currentArticle != null) {
            articleDetailTitle.setText(currentArticle.getTitle() + "  ");
            articleDetailBadge.setText(currentArticle.getReadType());
            articleDetailAuthor.setText("By " + currentArticle.getAuthor());
            articleDetailDate.setText(currentArticle.getDate());
            articleDetailContent.setText(currentArticle.getFullContent());
        }
    }

    // ==================== SETTINGS PAGE ====================
    private JPanel createSettingsPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(Color.WHITE);

        // Header
        JPanel header = createHeader("Settings", true, null);
        page.add(header, BorderLayout.NORTH);

        // Settings list
        JPanel settingsList = new JPanel();
        settingsList.setLayout(new BoxLayout(settingsList, BoxLayout.Y_AXIS));
        settingsList.setBackground(Color.WHITE);
        settingsList.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        String[] settings = {"Profile", "org.example.Appearance", "Notifications", "Account", "My Data", "org.example.Privacy"};
        String[] icons = {"profile.png", "appearance.png", "bell.png", "account.png", "data.png", "privacy.png"};
        String[] fallbackEmojis = {"👤", "🎨", "🔔", "👤", "📊", "🔒"};

        for (int i = 0; i < settings.length; i++) {
            JPanel item = createSettingsItem(icons[i], fallbackEmojis[i], settings[i]);
            settingsList.add(item);
            if (i < settings.length - 1) {
                settingsList.add(createDivider());
            }
        }

        page.add(settingsList, BorderLayout.CENTER);

        return page;
    }

    private JPanel createSettingsItem(String iconFile, String fallbackEmoji, String text) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setPreferredSize(new Dimension(375, 60));
        panel.setMaximumSize(new Dimension(375, 60));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setOpaque(false);

        JLabel iconLabel = createIconLabel(iconFile, fallbackEmoji, 20);

        JLabel textLabel = new JLabel(text);
        textLabel.setFont(new Font("Arial", Font.PLAIN, 16));

        leftPanel.add(iconLabel);
        leftPanel.add(textLabel);

        JLabel arrow = new JLabel("›");
        arrow.setFont(new Font("Arial", Font.PLAIN, 24));
        arrow.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(arrow, BorderLayout.EAST);

        // Make it clickable
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return panel;
    }

    // ==================== APPOINTMENTS PAGE ====================
    private JPanel createAppointmentsPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(Color.WHITE);

        // Header
        JPanel header = createHeader("Appointments", true, null);
        page.add(header, BorderLayout.NORTH);

        // Appointments list
        JPanel appointmentsList = new JPanel();
        appointmentsList.setLayout(new BoxLayout(appointmentsList, BoxLayout.Y_AXIS));
        appointmentsList.setBackground(Color.WHITE);
        appointmentsList.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        String[] appointments = {
            "Book an appointment",
            "My appointments",
            "Book a home test kit",
            "My test results"
        };
        String[] appointmentIcons = {"calendar.png", "folder.png", "calendar.png", "folder.png"};
        String[] appointmentFallbackEmojis = {"📅", "📁", "📅", "📁"};

        for (int i = 0; i < appointments.length; i++) {
            JPanel item = createAppointmentItem(appointmentIcons[i], appointmentFallbackEmojis[i], appointments[i]);
            
            // Add click handler for "My test results"
            if (appointments[i].equals("My test results")) {
                item.addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(java.awt.event.MouseEvent evt) {
                        navigateTo(TEST_RESULTS_PAGE);
                    }
                });
            }
            
            appointmentsList.add(item);
            if (i < appointments.length - 1) {
                appointmentsList.add(createDivider());
            }
        }

        page.add(appointmentsList, BorderLayout.CENTER);

        return page;
    }

    private JPanel createAppointmentItem(String iconFile, String fallbackEmoji, String text) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setPreferredSize(new Dimension(375, 60));
        panel.setMaximumSize(new Dimension(375, 60));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setOpaque(false);

        JLabel iconLabel = createIconLabel(iconFile, fallbackEmoji, 20);

        JLabel textLabel = new JLabel(text);
        textLabel.setFont(new Font("Arial", Font.PLAIN, 16));

        leftPanel.add(iconLabel);
        leftPanel.add(textLabel);

        JLabel arrow = new JLabel("›");
        arrow.setFont(new Font("Arial", Font.PLAIN, 24));
        arrow.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(arrow, BorderLayout.EAST);

        // Make it clickable
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return panel;
    }

    // ==================== TEST RESULTS PAGE ====================
    private JPanel createTestResultsPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(Color.WHITE);

        // Header with icons
        JPanel header = createHeader("Test Results", true, new String[]{"edit.png", "delete.png"}, new String[]{"✎", "🗑"});
        page.add(header, BorderLayout.NORTH);

        // Content
        JPanel contentArea = new JPanel();
        contentArea.setLayout(new BoxLayout(contentArea, BoxLayout.Y_AXIS));
        contentArea.setBackground(Color.WHITE);
        contentArea.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        List<TestResult> testResults = currentUser.getTestResults();
        testResults.sort(Comparator.comparing(TestResult::getLocalDate));

        if (!testResults.isEmpty()) {
            Month currentMonth = null;
            for (TestResult testResult : testResults) {
                Month month = testResult.getLocalDate().getMonth();
                if (currentMonth != month) {
                    currentMonth = month;
                    contentArea.add(Box.createRigidArea(new Dimension(0, 20)));
                    
                    JLabel monthLabel = new JLabel(
                        month.name().charAt(0) + month.name().substring(1).toLowerCase()
                    );
                    monthLabel.setFont(new Font("Arial", Font.BOLD, 16));
                    monthLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                    contentArea.add(monthLabel);
                    contentArea.add(Box.createRigidArea(new Dimension(0, 10)));
                }
                
                JPanel itemPanel = createTestResultItem(testResult);
                contentArea.add(itemPanel);
                contentArea.add(Box.createRigidArea(new Dimension(0, 5)));
            }
        }

        JScrollPane scrollPane = new JScrollPane(contentArea);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        page.add(scrollPane, BorderLayout.CENTER);

        return page;
    }

    private JPanel createTestResultItem(TestResult testResult) {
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

    // ==================== REUSABLE COMPONENTS (DRY) ====================
    
    private JPanel createHeader(String title, boolean showBackButton, String[] rightIconFiles, String[] rightFallbackEmojis) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        header.setPreferredSize(new Dimension(375, 70));

        if (showBackButton) {
            JButton backButton = createIconButton("←", 24);
            backButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
            backButton.addActionListener(e -> navigateTo(WELCOME_PAGE));
            header.add(backButton, BorderLayout.WEST);
        }

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.BLACK);
        header.add(titleLabel, BorderLayout.CENTER);

        if (rightIconFiles != null && rightIconFiles.length > 0) {
            JPanel iconsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            iconsPanel.setOpaque(false);
            
            for (int i = 0; i < rightIconFiles.length; i++) {
                JButton iconButton = createIconButtonWithImage(rightIconFiles[i], rightFallbackEmojis[i], 20);
                iconsPanel.add(iconButton);
            }
            
            header.add(iconsPanel, BorderLayout.EAST);
        }

        return header;
    }
    
    // Overloaded method for backward compatibility
    private JPanel createHeader(String title, boolean showBackButton, String[] rightIcons) {
        return createHeader(title, showBackButton, null, rightIcons);
    }

    private JPanel createBottomNavigation() {
        JPanel nav = new JPanel(new GridLayout(1, 3));
        nav.setBackground(new Color(250, 250, 250));
        nav.setPreferredSize(new Dimension(375, 60));
        nav.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)));

        // Home button
        JButton homeButton = createNavButton("home.png", "🏠", "Home");
        homeButton.addActionListener(e -> navigateTo(WELCOME_PAGE));
        
        // Search button
        JButton searchButton = createNavButton("search.png", "🔍", "Search");
        
        // Profile button
        JButton profileButton = createNavButton("profile.png", "👤", "Profile");
        profileButton.addActionListener(e -> navigateTo(SETTINGS_PAGE));

        nav.add(homeButton);
        nav.add(searchButton);
        nav.add(profileButton);

        return nav;
    }

    private JButton createNavButton(String iconFile, String fallbackEmoji, String text) {
        JButton button = new JButton();
        button.setLayout(new BoxLayout(button, BoxLayout.Y_AXIS));
        button.setBackground(new Color(250, 250, 250));
        button.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel iconLabel = createIconLabel(iconFile, fallbackEmoji, 24);
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel textLabel = new JLabel(text);
        textLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        textLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        textLabel.setForeground(Color.GRAY);

        button.add(iconLabel);
        button.add(textLabel);

        return button;
    }

    private JButton createIconButton(String icon, int fontSize) {
        JButton button = new JButton(icon);
        button.setFont(new Font("Arial", Font.PLAIN, fontSize));
        button.setBackground(Color.WHITE);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    private JButton createIconButtonWithImage(String iconFile, String fallbackEmoji, int size) {
        ImageIcon icon = loadIcon(iconFile, size);
        JButton button;
        if (icon != null) {
            button = new JButton(icon);
        } else {
            button = new JButton(fallbackEmoji);
            button.setFont(new Font("Arial", Font.PLAIN, size));
        }
        button.setBackground(Color.WHITE);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 16));
        button.setBackground(bgColor);
        button.setForeground(Color.BLACK);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        return button;
    }
    
    private JButton createStyledButtonWithIcon(String iconFile, String fallbackEmoji, String text, Color bgColor) {
        ImageIcon icon = loadIcon(iconFile, 20);
        JButton button;
        
        if (icon != null) {
            button = new JButton(text, icon);
        } else {
            button = new JButton(fallbackEmoji + "  " + text);
        }
        
        button.setFont(new Font("Arial", Font.PLAIN, 16));
        button.setBackground(bgColor);
        button.setForeground(Color.BLACK);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        return button;
    }

    private JPanel createDivider() {
        JPanel divider = new JPanel();
        divider.setBackground(new Color(230, 230, 230));
        divider.setPreferredSize(new Dimension(375, 1));
        divider.setMaximumSize(new Dimension(375, 1));
        return divider;
    }

    private void navigateTo(String pageName) {
        cardLayout.show(contentPanel, pageName);
    }

    // Helper method to load icon from resources
    private ImageIcon loadIcon(String iconName, int size) {
        try {
            InputStream is = getClass().getResourceAsStream("/icons/" + iconName);
            if (is != null) {
                BufferedImage img = ImageIO.read(is);
                if (img != null) {
                    Image scaledImg = img.getScaledInstance(size, size, Image.SCALE_SMOOTH);
                    return new ImageIcon(scaledImg);
                }
            }
        } catch (IOException e) {
            System.err.println("Could not load icon: " + iconName + " - " + e.getMessage());
        }
        return null;
    }

    // Helper method to create icon label with fallback to emoji
    private JLabel createIconLabel(String iconName, String fallbackEmoji, int size) {
        ImageIcon icon = loadIcon(iconName, size);
        if (icon != null) {
            return new JLabel(icon);
        } else {
            // Fallback to emoji
            JLabel label = new JLabel(fallbackEmoji);
            label.setFont(new Font("Arial", Font.PLAIN, size));
            return label;
        }
    }
}
