import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.effect.*;
import javafx.animation.*;
import javafx.util.Duration;
import javafx.scene.chart.*;
import java.io.*;
import java.util.*;

/**
 * StressAnalyzerGUI - Beautiful JavaFX Interface
 * Modern, colorful UI for the Exam Stress Analyzer
 * 
 * Features:
 * - Gradient backgrounds and modern design
 * - Color-coded stress levels
 * - Interactive charts and animations
 * - Responsive layout
 * - Material Design inspired
 */
public class StressAnalyzerGUI extends Application {
    
    private static final String REPORTS_FILE = "stress_reports.csv";
    private StressCalculator calculator = new StressCalculator();
    
    // Color scheme
    private static final String PRIMARY_COLOR = "#6C63FF";
    private static final String ACCENT_COLOR = "#FF6B9D";
    private static final String SUCCESS_COLOR = "#4CAF50";
    private static final String WARNING_COLOR = "#FF9800";
    private static final String ERROR_COLOR = "#F44336";
    private static final String BACKGROUND_START = "#667eea";
    private static final String BACKGROUND_END = "#764ba2";
    
    // Current view
    private BorderPane mainLayout;
    private Student currentStudent;
    private StressReport currentReport;
    
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Exam Stress Analyzer - Smart Student Wellness System");
        
        mainLayout = new BorderPane();
        mainLayout.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, " + BACKGROUND_START + ", " + BACKGROUND_END + ");"
        );
        
        // Create navigation sidebar
        VBox sidebar = createSidebar();
        mainLayout.setLeft(sidebar);
        
        // Show home view by default
        showHomeView();
        
        Scene scene = new Scene(mainLayout, 1200, 750);
        primaryStage.setScene(scene);
        primaryStage.show();
        
        // Welcome animation
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.8), mainLayout);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }
    
    /**
     * Create navigation sidebar
     */
    private VBox createSidebar() {
        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(220);
        sidebar.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.15);" +
            "-fx-background-radius: 0 20 20 0;"
        );
        
        // Logo/Title
        Label title = new Label("🎓 Stress Analyzer");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        title.setTextFill(Color.WHITE);
        
        Label subtitle = new Label("Student Wellness");
        subtitle.setFont(Font.font("Segoe UI", 12));
        subtitle.setTextFill(Color.rgb(255, 255, 255, 0.8));
        
        VBox header = new VBox(5, title, subtitle);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(0, 0, 20, 0));
        
        // Navigation buttons
        Button homeBtn = createNavButton("🏠 Home", PRIMARY_COLOR);
        Button analyzeBtn = createNavButton("📊 New Analysis", ACCENT_COLOR);
        Button historyBtn = createNavButton("📜 History", "#9C27B0");
        Button trendsBtn = createNavButton("📈 Trends", "#00BCD4");
        Button aboutBtn = createNavButton("ℹ️ About", "#607D8B");
        
        homeBtn.setOnAction(e -> showHomeView());
        analyzeBtn.setOnAction(e -> showAnalysisView());
        historyBtn.setOnAction(e -> showHistoryView());
        trendsBtn.setOnAction(e -> showTrendsView());
        aboutBtn.setOnAction(e -> showAboutView());
        
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        
        sidebar.getChildren().addAll(
            header,
            new Separator(),
            homeBtn, analyzeBtn, historyBtn, trendsBtn, aboutBtn,
            spacer
        );
        
        return sidebar;
    }
    
    /**
     * Create styled navigation button
     */
    private Button createNavButton(String text, String color) {
        Button btn = new Button(text);
        btn.setPrefWidth(180);
        btn.setPrefHeight(45);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        btn.setTextFill(Color.WHITE);
        btn.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.1);" +
            "-fx-background-radius: 10;" +
            "-fx-cursor: hand;"
        );
        
        // Hover effect
        btn.setOnMouseEntered(e -> {
            btn.setStyle(
                "-fx-background-color: " + color + ";" +
                "-fx-background-radius: 10;" +
                "-fx-cursor: hand;"
            );
            ScaleTransition st = new ScaleTransition(Duration.millis(100), btn);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();
        });
        
        btn.setOnMouseExited(e -> {
            btn.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                "-fx-background-radius: 10;" +
                "-fx-cursor: hand;"
            );
            ScaleTransition st = new ScaleTransition(Duration.millis(100), btn);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
        
        return btn;
    }
    
    /**
     * Show home/dashboard view
     */
    private void showHomeView() {
        VBox homeView = new VBox(30);
        homeView.setPadding(new Insets(40));
        homeView.setAlignment(Pos.TOP_CENTER);
        
        // Welcome header
        Label welcome = new Label("Welcome to Exam Stress Analyzer");
        welcome.setFont(Font.font("Segoe UI", FontWeight.BOLD, 36));
        welcome.setTextFill(Color.WHITE);
        
        Label subtext = new Label("Analyze your stress levels and get personalized recommendations");
        subtext.setFont(Font.font("Segoe UI", 16));
        subtext.setTextFill(Color.rgb(255, 255, 255, 0.9));
        
        VBox headerBox = new VBox(10, welcome, subtext);
        headerBox.setAlignment(Pos.CENTER);
        
        // Statistics cards
        HBox statsBox = new HBox(20);
        statsBox.setAlignment(Pos.CENTER);
        
        int totalReports = getTotalReports();
        double avgStress = getAverageStress();
        
        VBox card1 = createStatCard("📊", "Total Analyses", String.valueOf(totalReports), "#4CAF50");
        VBox card2 = createStatCard("📈", "Avg Stress Score", String.format("%.1f", avgStress), "#FF9800");
        VBox card3 = createStatCard("👥", "Students Tracked", String.valueOf(getUniqueStudents()), "#2196F3");
        
        statsBox.getChildren().addAll(card1, card2, card3);
        
        // Quick action button
        Button startBtn = new Button("🚀 Start New Analysis");
        startBtn.setPrefSize(250, 60);
        startBtn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        startBtn.setTextFill(Color.WHITE);
        startBtn.setStyle(
            "-fx-background-color: linear-gradient(to right, " + ACCENT_COLOR + ", #FF8A80);" +
            "-fx-background-radius: 30;" +
            "-fx-cursor: hand;"
        );
        
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(255, 107, 157, 0.5));
        shadow.setRadius(20);
        startBtn.setEffect(shadow);
        
        startBtn.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), startBtn);
            st.setToX(1.1);
            st.setToY(1.1);
            st.play();
        });
        
        startBtn.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), startBtn);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
        
        startBtn.setOnAction(e -> showAnalysisView());
        
        homeView.getChildren().addAll(headerBox, statsBox, startBtn);
        
        setContentWithAnimation(homeView);
    }
    
    /**
     * Create statistic card
     */
    private VBox createStatCard(String icon, String label, String value, String color) {
        VBox card = new VBox(10);
        card.setPrefSize(220, 150);
        card.setAlignment(Pos.CENTER);
        card.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.95);" +
            "-fx-background-radius: 20;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 15, 0, 0, 5);"
        );
        
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(40));
        
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        valueLabel.setTextFill(Color.web(color));
        
        Label textLabel = new Label(label);
        textLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        textLabel.setTextFill(Color.gray(0.4));
        
        card.getChildren().addAll(iconLabel, valueLabel, textLabel);
        
        return card;
    }
    
    /**
     * Show analysis input form
     */
    private void showAnalysisView() {
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        
        VBox formView = new VBox(25);
        formView.setPadding(new Insets(40));
        formView.setMaxWidth(700);
        formView.setAlignment(Pos.TOP_CENTER);
        
        // Header
        Label title = new Label("📋 New Stress Analysis");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        title.setTextFill(Color.WHITE);
        
        Label subtitle = new Label("Enter your details for personalized stress assessment");
        subtitle.setFont(Font.font("Segoe UI", 14));
        subtitle.setTextFill(Color.rgb(255, 255, 255, 0.8));
        
        // Form container
        VBox formCard = new VBox(20);
        formCard.setPadding(new Insets(30));
        formCard.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.95);" +
            "-fx-background-radius: 20;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 10);"
        );
        
        // Input fields
        TextField nameField = createStyledTextField("Student Name");
        TextField rollField = createStyledTextField("Roll Number");
        
        TextField sleepField = createStyledNumericField("💤 Sleep Hours per Day", 7);
        TextField examsField = createStyledNumericField("📚 Number of Exams", 4);
        TextField daysField = createStyledNumericField("📅 Days Left for Exam", 7);
        TextField syllabusField = createStyledNumericField("📖 Syllabus Completion (%)", 50);
        TextField studyField = createStyledNumericField("⏰ Daily Study Hours", 6);
        TextField anxietyField = createStyledNumericField("😰 Anxiety Level (1-10)", 5);
        TextField breaksField = createStyledNumericField("☕ Break Frequency", 3);
        
        // Analyze button
        Button analyzeBtn = new Button("🔍 Analyze Stress Level");
        analyzeBtn.setPrefSize(300, 50);
        analyzeBtn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        analyzeBtn.setTextFill(Color.WHITE);
        analyzeBtn.setStyle(
            "-fx-background-color: linear-gradient(to right, " + PRIMARY_COLOR + ", #5856D6);" +
            "-fx-background-radius: 25;" +
            "-fx-cursor: hand;"
        );
        
        analyzeBtn.setOnAction(e -> {
            if (nameField.getText().isEmpty() || rollField.getText().isEmpty()) {
                showAlert("Error", "Please fill in all required fields!", Alert.AlertType.ERROR);
                return;
            }
            
            try {
                Student student = new Student();
                student.setName(nameField.getText());
                student.setRollNumber(rollField.getText());
                student.setSleepHours(Double.parseDouble(sleepField.getText()));
                student.setNumberOfExams(Integer.parseInt(examsField.getText()));
                student.setDaysLeftForExam(Integer.parseInt(daysField.getText()));
                student.setSyllabusCompletion(Double.parseDouble(syllabusField.getText()));
                student.setDailyStudyHours(Double.parseDouble(studyField.getText()));
                student.setAnxietyLevel(Integer.parseInt(anxietyField.getText()));
                student.setBreakFrequency(Integer.parseInt(breaksField.getText()));
                
                currentStudent = student;
                currentReport = calculator.calculateStress(student);
                
                // Save report
                saveReport(currentReport);
                
                // Show results
                showResultsView();
                
            } catch (Exception ex) {
                showAlert("Error", "Invalid input: " + ex.getMessage(), Alert.AlertType.ERROR);
            }
        });
        
        formCard.getChildren().addAll(
            nameField, rollField,
            sleepField, examsField, daysField, syllabusField,
            studyField, anxietyField, breaksField,
            analyzeBtn
        );
        
        formView.getChildren().addAll(title, subtitle, formCard);
        
        // Center the form
        HBox centerBox = new HBox(formView);
        centerBox.setAlignment(Pos.TOP_CENTER);
        
        scrollPane.setContent(centerBox);
        setContentWithAnimation(scrollPane);
    }
    
    /**
     * Create styled text field
     */
    private TextField createStyledTextField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setPrefHeight(45);
        field.setFont(Font.font("Segoe UI", 14));
        field.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: #E0E0E0;" +
            "-fx-border-radius: 10;" +
            "-fx-border-width: 2;" +
            "-fx-padding: 10;"
        );
        
        field.focusedProperty().addListener((obs, old, focused) -> {
            if (focused) {
                field.setStyle(
                    "-fx-background-color: white;" +
                    "-fx-background-radius: 10;" +
                    "-fx-border-color: " + PRIMARY_COLOR + ";" +
                    "-fx-border-radius: 10;" +
                    "-fx-border-width: 2;" +
                    "-fx-padding: 10;"
                );
            } else {
                field.setStyle(
                    "-fx-background-color: white;" +
                    "-fx-background-radius: 10;" +
                    "-fx-border-color: #E0E0E0;" +
                    "-fx-border-radius: 10;" +
                    "-fx-border-width: 2;" +
                    "-fx-padding: 10;"
                );
            }
        });
        
        return field;
    }
    
    /**
     * Create styled numeric text field
     */
    private TextField createStyledNumericField(String prompt, double defaultValue) {
        TextField field = new TextField(String.valueOf(defaultValue));
        field.setPromptText(prompt);
        field.setPrefHeight(45);
        field.setFont(Font.font("Segoe UI", 14));
        field.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: #E0E0E0;" +
            "-fx-border-radius: 10;" +
            "-fx-border-width: 2;" +
            "-fx-padding: 10;"
        );
        
        // Add numeric validation
        field.textProperty().addListener((obs, old, val) -> {
            if (!val.matches("\\d*\\.?\\d*")) {
                field.setText(old);
            }
        });
        
        field.focusedProperty().addListener((obs, old, focused) -> {
            if (focused) {
                field.setStyle(
                    "-fx-background-color: white;" +
                    "-fx-background-radius: 10;" +
                    "-fx-border-color: " + PRIMARY_COLOR + ";" +
                    "-fx-border-radius: 10;" +
                    "-fx-border-width: 2;" +
                    "-fx-padding: 10;"
                );
            } else {
                field.setStyle(
                    "-fx-background-color: white;" +
                    "-fx-background-radius: 10;" +
                    "-fx-border-color: #E0E0E0;" +
                    "-fx-border-radius: 10;" +
                    "-fx-border-width: 2;" +
                    "-fx-padding: 10;"
                );
            }
        });
        
        return field;
    }
    
    /**
     * Create styled slider with label
     */
    private VBox createStyledSlider(String labelText, double min, double max, double initial) {
        VBox container = new VBox(8);
        
        HBox labelBox = new HBox(10);
        labelBox.setAlignment(Pos.CENTER_LEFT);
        
        Label label = new Label(labelText);
        label.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        label.setTextFill(Color.gray(0.2));
        
        Label valueLabel = new Label(String.format("%.1f", initial));
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        valueLabel.setTextFill(Color.web(PRIMARY_COLOR));
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        labelBox.getChildren().addAll(label, spacer, valueLabel);
        
        Slider slider = new Slider(min, max, initial);
        slider.setShowTickLabels(false);
        slider.setShowTickMarks(false);
        slider.setMajorTickUnit((max - min) / 4);
        slider.setStyle(
            "-fx-control-inner-background: #E8E8E8;" +
            "-fx-accent: " + PRIMARY_COLOR + ";"
        );
        
        slider.valueProperty().addListener((obs, old, val) -> {
            if (max <= 10) {
                valueLabel.setText(String.valueOf(val.intValue()));
            } else {
                valueLabel.setText(String.format("%.1f", val.doubleValue()));
            }
        });
        
        container.getChildren().addAll(labelBox, slider);
        return container;
    }
    
    /**
     * Show results view with beautiful visualizations
     */
    private void showResultsView() {
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        
        VBox resultsView = new VBox(30);
        resultsView.setPadding(new Insets(40));
        resultsView.setAlignment(Pos.TOP_CENTER);
        
        // Header
        Label title = new Label("📊 Stress Analysis Results");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        title.setTextFill(Color.WHITE);
        
        // Main results card
        VBox resultsCard = new VBox(25);
        resultsCard.setPadding(new Insets(35));
        resultsCard.setMaxWidth(800);
        resultsCard.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.95);" +
            "-fx-background-radius: 20;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 25, 0, 0, 10);"
        );
        
        // Student info
        Label studentInfo = new Label("Student: " + currentStudent.getName() + " (" + currentStudent.getRollNumber() + ")");
        studentInfo.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 16));
        studentInfo.setTextFill(Color.gray(0.3));
        
        // Stress score display
        double score = currentReport.getStressScore();
        String level = currentReport.getStressLevel();
        Color levelColor = getStressColor(level);
        
        VBox scoreBox = createScoreDisplay(score, level, levelColor);
        
        // Factor breakdown
        Label factorsTitle = new Label("Contributing Factors");
        factorsTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        factorsTitle.setTextFill(Color.gray(0.2));
        
        VBox factorsBox = new VBox(12);
        factorsBox.getChildren().addAll(
            createFactorBar("💤 Sleep Impact", currentReport.getSleepImpact(), 25, "#3F51B5"),
            createFactorBar("📚 Workload Impact", currentReport.getWorkloadImpact(), 20, "#2196F3"),
            createFactorBar("📖 Preparation Impact", currentReport.getPreparationImpact(), 30, "#FF9800"),
            createFactorBar("😰 Anxiety Impact", currentReport.getAnxietyImpact(), 20, "#F44336"),
            createFactorBar("☕ Recovery Impact", currentReport.getRecoveryImpact(), 5, "#4CAF50")
        );
        
        // Triggers
        if (!currentReport.getTriggers().isEmpty()) {
            Label triggersTitle = new Label("⚠️ Detected Stress Triggers");
            triggersTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
            triggersTitle.setTextFill(Color.web(ERROR_COLOR));
            
            VBox triggersBox = new VBox(8);
            for (String trigger : currentReport.getTriggers()) {
                Label triggerLabel = new Label("• " + trigger);
                triggerLabel.setFont(Font.font("Segoe UI", 13));
                triggerLabel.setTextFill(Color.gray(0.3));
                triggerLabel.setWrapText(true);
                triggerLabel.setMaxWidth(700);
                triggersBox.getChildren().add(triggerLabel);
            }
            
            resultsCard.getChildren().addAll(triggersTitle, triggersBox);
        }
        
        // Suggestions
        if (!currentReport.getSuggestions().isEmpty()) {
            Label suggestionsTitle = new Label("✨ Personalized Recommendations");
            suggestionsTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
            suggestionsTitle.setTextFill(Color.web(SUCCESS_COLOR));
            
            VBox suggestionsBox = new VBox(8);
            for (int i = 0; i < Math.min(5, currentReport.getSuggestions().size()); i++) {
                String suggestion = currentReport.getSuggestions().get(i);
                Label suggestionLabel = new Label("✓ " + suggestion);
                suggestionLabel.setFont(Font.font("Segoe UI", 13));
                suggestionLabel.setTextFill(Color.gray(0.3));
                suggestionLabel.setWrapText(true);
                suggestionLabel.setMaxWidth(700);
                suggestionsBox.getChildren().add(suggestionLabel);
            }
            
            resultsCard.getChildren().addAll(suggestionsTitle, suggestionsBox);
        }
        
        resultsCard.getChildren().addAll(0, Arrays.asList(studentInfo, scoreBox, factorsTitle, factorsBox));
        
        // Action buttons
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button newAnalysisBtn = createActionButton("🔄 New Analysis", PRIMARY_COLOR);
        Button viewTrendsBtn = createActionButton("📈 View Trends", "#00BCD4");
        Button homeBtn = createActionButton("🏠 Home", SUCCESS_COLOR);
        
        newAnalysisBtn.setOnAction(e -> showAnalysisView());
        viewTrendsBtn.setOnAction(e -> showTrendsView());
        homeBtn.setOnAction(e -> showHomeView());
        
        buttonBox.getChildren().addAll(newAnalysisBtn, viewTrendsBtn, homeBtn);
        
        resultsView.getChildren().addAll(title, resultsCard, buttonBox);
        
        scrollPane.setContent(resultsView);
        setContentWithAnimation(scrollPane);
    }
    
    /**
     * Create score display with circular progress
     */
    private VBox createScoreDisplay(double score, String level, Color color) {
        VBox box = new VBox(15);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));
        box.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, " + 
            toRgbaString(color, 0.1) + ", " + toRgbaString(color, 0.2) + ");" +
            "-fx-background-radius: 15;"
        );
        
        Label scoreLabel = new Label(String.format("%.1f", score));
        scoreLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 64));
        scoreLabel.setTextFill(color);
        scoreLabel.setEffect(new DropShadow(10, Color.rgb((int)(color.getRed()*255), (int)(color.getGreen()*255), (int)(color.getBlue()*255), 0.3)));
        
        // Add gradient effect for high scores
        if (score > 70) {
            LinearGradient gradient = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#FF6B9D")),
                new Stop(1, Color.web("#C44569")));
            scoreLabel.setTextFill(gradient);
        } else if (score > 40) {
            LinearGradient gradient = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#FF9800")),
                new Stop(1, Color.web("#F57C00")));
            scoreLabel.setTextFill(gradient);
        }
        
        Label maxLabel = new Label("/ 100");
        maxLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 24));
        maxLabel.setTextFill(Color.gray(0.5));
        
        HBox scoreBox = new HBox(10, scoreLabel, maxLabel);
        scoreBox.setAlignment(Pos.CENTER);
        
        Label levelLabel = new Label(level + " STRESS");
        levelLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        levelLabel.setTextFill(color);
        
        Label emoji = new Label(getStressEmoji(level));
        emoji.setFont(Font.font(48));
        
        box.getChildren().addAll(emoji, scoreBox, levelLabel);
        
        return box;
    }
    
    /**
     * Create factor progress bar
     */
    private HBox createFactorBar(String label, double value, double max, String color) {
        HBox container = new HBox(15);
        container.setAlignment(Pos.CENTER_LEFT);
        
        Label nameLabel = new Label(label);
        nameLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        nameLabel.setTextFill(Color.gray(0.3));
        nameLabel.setPrefWidth(180);
        
        ProgressBar bar = new ProgressBar(value / max);
        bar.setPrefWidth(300);
        bar.setPrefHeight(20);
        bar.setStyle(
            "-fx-accent: " + color + ";" +
            "-fx-control-inner-background: #E0E0E0;"
        );
        
        Label valueLabel = new Label(String.format("%.1f / %.0f", value, max));
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        valueLabel.setTextFill(Color.web(color));
        valueLabel.setPrefWidth(80);
        
        container.getChildren().addAll(nameLabel, bar, valueLabel);
        
        return container;
    }
    
    /**
     * Show history view
     */
    private void showHistoryView() {
        VBox historyView = new VBox(25);
        historyView.setPadding(new Insets(40));
        
        Label title = new Label("📜 Analysis History");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        title.setTextFill(Color.WHITE);
        
        VBox historyCard = new VBox(15);
        historyCard.setPadding(new Insets(25));
        historyCard.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.95);" +
            "-fx-background-radius: 20;"
        );
        
        List<String[]> reports = loadAllReports();
        
        if (reports.isEmpty()) {
            Label noData = new Label("No analysis records found. Start your first analysis!");
            noData.setFont(Font.font("Segoe UI", 16));
            noData.setTextFill(Color.gray(0.5));
            historyCard.getChildren().add(noData);
        } else {
            for (int i = Math.max(0, reports.size() - 10); i < reports.size(); i++) {
                String[] report = reports.get(i);
                HBox reportRow = createHistoryRow(report);
                historyCard.getChildren().add(reportRow);
            }
        }
        
        ScrollPane scrollPane = new ScrollPane(historyCard);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        
        historyView.getChildren().addAll(title, scrollPane);
        setContentWithAnimation(historyView);
    }
    
    /**
     * Create history row
     */
    private HBox createHistoryRow(String[] data) {
        HBox row = new HBox(20);
        row.setPadding(new Insets(15));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: #E0E0E0;" +
            "-fx-border-radius: 10;" +
            "-fx-border-width: 1;"
        );
        
        Label nameLabel = new Label(data[0]);
        nameLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        nameLabel.setPrefWidth(150);
        
        Label rollLabel = new Label(data[1]);
        rollLabel.setFont(Font.font("Segoe UI", 13));
        rollLabel.setPrefWidth(100);
        
        Label dateLabel = new Label(data[2]);
        dateLabel.setFont(Font.font("Segoe UI", 12));
        dateLabel.setTextFill(Color.gray(0.5));
        dateLabel.setPrefWidth(150);
        
        double score = Double.parseDouble(data[3]);
        String level = data[4];
        
        Label scoreLabel = new Label(String.format("%.1f", score));
        scoreLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        scoreLabel.setTextFill(getStressColor(level));
        scoreLabel.setPrefWidth(60);
        
        Label levelLabel = new Label(level);
        levelLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        levelLabel.setTextFill(Color.WHITE);
        levelLabel.setPadding(new Insets(5, 15, 5, 15));
        levelLabel.setStyle(
            "-fx-background-color: " + toHexString(getStressColor(level)) + ";" +
            "-fx-background-radius: 15;"
        );
        
        row.getChildren().addAll(nameLabel, rollLabel, dateLabel, scoreLabel, levelLabel);
        
        return row;
    }
    
    /**
     * Show trends view with chart
     */
    private void showTrendsView() {
        VBox trendsView = new VBox(25);
        trendsView.setPadding(new Insets(40));
        
        Label title = new Label("📈 Stress Trends Analysis");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        title.setTextFill(Color.WHITE);
        
        // Input for roll number
        HBox inputBox = new HBox(15);
        inputBox.setAlignment(Pos.CENTER);
        
        TextField rollField = createStyledTextField("Enter Roll Number");
        rollField.setPrefWidth(250);
        
        Button searchBtn = createActionButton("🔍 Search", PRIMARY_COLOR);
        
        inputBox.getChildren().addAll(rollField, searchBtn);
        
        VBox chartCard = new VBox(20);
        chartCard.setPadding(new Insets(30));
        chartCard.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.95);" +
            "-fx-background-radius: 20;"
        );
        
        searchBtn.setOnAction(e -> {
            String roll = rollField.getText().trim();
            if (roll.isEmpty()) {
                showAlert("Error", "Please enter a roll number", Alert.AlertType.ERROR);
                return;
            }
            
            List<Double> scores = getStudentScores(roll);
            if (scores.isEmpty()) {
                showAlert("Info", "No records found for roll number: " + roll, Alert.AlertType.INFORMATION);
                return;
            }
            
            chartCard.getChildren().clear();
            
            // Create line chart
            CategoryAxis xAxis = new CategoryAxis();
            NumberAxis yAxis = new NumberAxis(0, 100, 10);
            xAxis.setLabel("Assessment");
            yAxis.setLabel("Stress Score");
            
            LineChart<String, Number> chart = new LineChart<>(xAxis, yAxis);
            chart.setTitle("Stress Score Trend for " + roll);
            chart.setLegendVisible(false);
            chart.setPrefHeight(400);
            
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            for (int i = 0; i < scores.size(); i++) {
                series.getData().add(new XYChart.Data<>("Test " + (i + 1), scores.get(i)));
            }
            
            chart.getData().add(series);
            
            // Statistics
            double avg = scores.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            double min = Collections.min(scores);
            double max = Collections.max(scores);
            
            HBox statsBox = new HBox(30);
            statsBox.setAlignment(Pos.CENTER);
            statsBox.setPadding(new Insets(20, 0, 0, 0));
            
            VBox avgBox = createMiniStat("Average", String.format("%.1f", avg), "#2196F3");
            VBox minBox = createMiniStat("Lowest", String.format("%.1f", min), "#4CAF50");
            VBox maxBox = createMiniStat("Highest", String.format("%.1f", max), "#F44336");
            
            statsBox.getChildren().addAll(avgBox, minBox, maxBox);
            
            chartCard.getChildren().addAll(chart, statsBox);
        });
        
        trendsView.getChildren().addAll(title, inputBox, chartCard);
        setContentWithAnimation(trendsView);
    }
    
    /**
     * Create mini stat display
     */
    private VBox createMiniStat(String label, String value, String color) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(15));
        box.setPrefWidth(150);
        box.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-background-radius: 10;"
        );
        
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        valueLabel.setTextFill(Color.WHITE);
        
        Label nameLabel = new Label(label);
        nameLabel.setFont(Font.font("Segoe UI", 14));
        nameLabel.setTextFill(Color.rgb(255, 255, 255, 0.9));
        
        box.getChildren().addAll(valueLabel, nameLabel);
        
        return box;
    }
    
    /**
     * Show about view
     */
    private void showAboutView() {
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        
        VBox aboutView = new VBox(25);
        aboutView.setPadding(new Insets(40));
        aboutView.setAlignment(Pos.TOP_CENTER);
        
        Label title = new Label("ℹ️ About This System");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        title.setTextFill(Color.WHITE);
        
        VBox contentCard = new VBox(20);
        contentCard.setPadding(new Insets(35));
        contentCard.setMaxWidth(800);
        contentCard.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.95);" +
            "-fx-background-radius: 20;"
        );
        
        Label heading1 = new Label("Exam Stress Analyzer for Students");
        heading1.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        heading1.setTextFill(Color.web(PRIMARY_COLOR));
        
        Label desc = new Label(
            "This system uses a sophisticated multi-factor weighted algorithm to analyze " +
            "student behavioral patterns and academic parameters to quantify exam-related " +
            "stress and provide personalized recommendations."
        );
        desc.setFont(Font.font("Segoe UI", 14));
        desc.setTextFill(Color.gray(0.3));
        desc.setWrapText(true);
        
        Label heading2 = new Label("Key Features:");
        heading2.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        heading2.setTextFill(Color.gray(0.2));
        
        VBox features = new VBox(8);
        String[] featureList = {
            "Multi-factor stress calculation (Sleep, Workload, Preparation, Anxiety, Recovery)",
            "Behavioral pattern analysis with non-linear scaling",
            "Stress trigger detection",
            "Personalized recommendation engine",
            "Historical trend analysis with visualizations",
            "Color-coded stress level classifications"
        };
        
        for (String feature : featureList) {
            Label featureLabel = new Label("✓ " + feature);
            featureLabel.setFont(Font.font("Segoe UI", 13));
            featureLabel.setTextFill(Color.gray(0.4));
            featureLabel.setWrapText(true);
            features.getChildren().add(featureLabel);
        }
        
        Label tech = new Label("Technology: Core Java + JavaFX | ABL Project 2025");
        tech.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 12));
        tech.setTextFill(Color.gray(0.5));
        tech.setStyle("-fx-padding: 20 0 0 0;");
        
        contentCard.getChildren().addAll(heading1, desc, heading2, features, tech);
        
        aboutView.getChildren().addAll(title, contentCard);
        
        scrollPane.setContent(aboutView);
        setContentWithAnimation(scrollPane);
    }
    
    /**
     * Create action button
     */
    private Button createActionButton(String text, String color) {
        Button btn = new Button(text);
        btn.setPrefSize(160, 45);
        btn.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        btn.setTextFill(Color.WHITE);
        btn.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-background-radius: 22;" +
            "-fx-cursor: hand;"
        );
        
        btn.setOnMouseEntered(e -> {
            btn.setStyle(
                "-fx-background-color: derive(" + color + ", -10%);" +
                "-fx-background-radius: 22;" +
                "-fx-cursor: hand;"
            );
        });
        
        btn.setOnMouseExited(e -> {
            btn.setStyle(
                "-fx-background-color: " + color + ";" +
                "-fx-background-radius: 22;" +
                "-fx-cursor: hand;"
            );
        });
        
        return btn;
    }
    
    /**
     * Set content with fade animation
     */
    private void setContentWithAnimation(javafx.scene.Node content) {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(150), mainLayout.getCenter());
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> {
            mainLayout.setCenter(content);
            FadeTransition fadeIn = new FadeTransition(Duration.millis(300), content);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            fadeIn.play();
        });
        
        if (mainLayout.getCenter() != null) {
            fadeOut.play();
        } else {
            mainLayout.setCenter(content);
        }
    }
    
    // Helper methods
    
    private Color getStressColor(String level) {
        switch (level) {
            case "LOW": return Color.web(SUCCESS_COLOR);
            case "MODERATE": return Color.web(WARNING_COLOR);
            case "HIGH": return Color.web("#FF5722");
            case "CRITICAL": return Color.web(ERROR_COLOR);
            default: return Color.GRAY;
        }
    }
    
    private String getStressEmoji(String level) {
        switch (level) {
            case "LOW": return "😊";
            case "MODERATE": return "😐";
            case "HIGH": return "😰";
            case "CRITICAL": return "😱";
            default: return "😶";
        }
    }
    
    private String toRgbaString(Color color, double alpha) {
        return String.format("rgba(%d, %d, %d, %.2f)",
            (int)(color.getRed() * 255),
            (int)(color.getGreen() * 255),
            (int)(color.getBlue() * 255),
            alpha);
    }
    
    private String toHexString(Color color) {
        return String.format("#%02X%02X%02X",
            (int)(color.getRed() * 255),
            (int)(color.getGreen() * 255),
            (int)(color.getBlue() * 255));
    }
    
    private void saveReport(StressReport report) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(REPORTS_FILE, true))) {
            writer.write(report.toCSV());
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private List<Double> getStudentScores(String rollNumber) {
        List<Double> scores = new ArrayList<>();
        File file = new File(REPORTS_FILE);
        
        if (!file.exists()) return scores;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4 && parts[1].trim().equalsIgnoreCase(rollNumber.trim())) {
                    scores.add(Double.parseDouble(parts[3]));
                }
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
        
        return scores;
    }
    
    private List<String[]> loadAllReports() {
        List<String[]> reports = new ArrayList<>();
        File file = new File(REPORTS_FILE);
        
        if (!file.exists()) return reports;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    reports.add(parts);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        return reports;
    }
    
    private int getTotalReports() {
        return loadAllReports().size();
    }
    
    private double getAverageStress() {
        List<String[]> reports = loadAllReports();
        if (reports.isEmpty()) return 0.0;
        
        double sum = 0;
        for (String[] report : reports) {
            sum += Double.parseDouble(report[3]);
        }
        return sum / reports.size();
    }
    
    private int getUniqueStudents() {
        Set<String> rolls = new HashSet<>();
        for (String[] report : loadAllReports()) {
            rolls.add(report[1]);
        }
        return rolls.size();
    }
    
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
