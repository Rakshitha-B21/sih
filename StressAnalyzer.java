import java.io.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * StressAnalyzer - Main Driver Class
 * Provides menu-driven console interface for Exam Stress Analysis System
 * 
 * Features:
 * - Interactive student data collection
 * - Stress analysis and report generation
 * - File-based storage of analysis history
 * - Trend analysis across multiple assessments
 * - Exception handling for robust operation
 * 
 * @author Exam Stress Analyzer Team
 * @version 1.0
 */
public class StressAnalyzer {
    
    private static final String REPORTS_FILE = "stress_reports.csv";
    private static final Scanner scanner = new Scanner(System.in);
    private static final StressCalculator calculator = new StressCalculator();
    
    /**
     * Main method - Entry point of the application
     */
    public static void main(String[] args) {
        displayWelcomeBanner();
        
        boolean running = true;
        while (running) {
            try {
                displayMainMenu();
                int choice = getIntInput("Enter your choice: ");
                
                switch (choice) {
                    case 1:
                        performStressAnalysis();
                        break;
                    case 2:
                        viewAnalysisHistory();
                        break;
                    case 3:
                        viewStressTrends();
                        break;
                    case 4:
                        displayAboutSystem();
                        break;
                    case 5:
                        System.out.println("\n✓ Thank you for using Exam Stress Analyzer!");
                        System.out.println("✓ Take care of your mental health. Good luck with your exams!\n");
                        running = false;
                        break;
                    default:
                        System.out.println("\n✖ Invalid choice! Please select 1-5.\n");
                }
            } catch (Exception e) {
                System.out.println("\n✖ Error: " + e.getMessage());
                System.out.println("Please try again.\n");
                scanner.nextLine(); // Clear buffer
            }
        }
        
        scanner.close();
    }
    
    /**
     * Display welcome banner
     */
    private static void displayWelcomeBanner() {
        System.out.println("\n╔══════════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                                  ║");
        System.out.println("║         EXAM STRESS ANALYZER FOR STUDENTS                        ║");
        System.out.println("║         Java ABL Project - Behavioral Analysis System            ║");
        System.out.println("║                                                                  ║");
        System.out.println("║         Analyze • Predict • Improve                              ║");
        System.out.println("║                                                                  ║");
        System.out.println("╚══════════════════════════════════════════════════════════════════╝\n");
    }
    
    /**
     * Display main menu options
     */
    private static void displayMainMenu() {
        System.out.println("═══════════════════════════════════════════════════════════════════");
        System.out.println("                         MAIN MENU");
        System.out.println("═══════════════════════════════════════════════════════════════════");
        System.out.println("  1. Perform New Stress Analysis");
        System.out.println("  2. View Analysis History");
        System.out.println("  3. View Stress Trends");
        System.out.println("  4. About This System");
        System.out.println("  5. Exit");
        System.out.println("═══════════════════════════════════════════════════════════════════");
    }
    
    /**
     * Perform stress analysis for a student
     */
    private static void performStressAnalysis() {
        System.out.println("\n╔══════════════════════════════════════════════════════════════════╗");
        System.out.println("║              NEW STRESS ANALYSIS - DATA COLLECTION               ║");
        System.out.println("╚══════════════════════════════════════════════════════════════════╝\n");
        
        try {
            Student student = collectStudentData();
            
            System.out.println("\n⚙ Analyzing behavioral patterns...");
            System.out.println("⚙ Calculating stress factors...");
            System.out.println("⚙ Generating personalized report...\n");
            
            // Simulate processing time for realism
            Thread.sleep(1500);
            
            StressReport report = calculator.calculateStress(student);
            
            // Display the detailed report
            System.out.println(report.generateDetailedReport());
            
            // Check for trends if previous reports exist
            displayTrendComparison(student.getRollNumber(), report.getStressScore());
            
            // Save report to file
            saveReport(report);
            
            System.out.println("✓ Report saved successfully!\n");
            
            // Prompt for actions
            promptNextAction();
            
        } catch (InterruptedException e) {
            System.out.println("\n✖ Analysis interrupted.");
        } catch (Exception e) {
            System.out.println("\n✖ Error during analysis: " + e.getMessage());
        }
    }
    
    /**
     * Collect student data through interactive prompts
     */
    private static Student collectStudentData() {
        Student student = new Student();
        
        System.out.print("Enter Student Name: ");
        student.setName(scanner.nextLine());
        
        System.out.print("Enter Roll Number: ");
        student.setRollNumber(scanner.nextLine());
        
        System.out.println("\n--- Behavioral & Academic Parameters ---\n");
        
        // Sleep hours
        double sleepHours = getDoubleInput(
            "Average sleep hours per day (0-24): ", 0.0, 24.0);
        student.setSleepHours(sleepHours);
        
        // Number of exams
        int numExams = getIntInput(
            "Number of upcoming exams: ", 0, 20);
        student.setNumberOfExams(numExams);
        
        // Days left
        int daysLeft = getIntInput(
            "Days left until first exam: ", 0, 365);
        student.setDaysLeftForExam(daysLeft);
        
        // Syllabus completion
        double syllabusCompletion = getDoubleInput(
            "Syllabus completion percentage (0-100): ", 0.0, 100.0);
        student.setSyllabusCompletion(syllabusCompletion);
        
        // Daily study hours
        double studyHours = getDoubleInput(
            "Average daily study hours (0-24): ", 0.0, 24.0);
        student.setDailyStudyHours(studyHours);
        
        // Anxiety level
        int anxietyLevel = getIntInput(
            "Self-reported anxiety level (1-10, 1=calm, 10=extreme): ", 1, 10);
        student.setAnxietyLevel(anxietyLevel);
        
        // Break frequency
        int breakFrequency = getIntInput(
            "Number of breaks per study session: ", 0, 20);
        student.setBreakFrequency(breakFrequency);
        
        System.out.println("\n✓ Data collection complete!\n");
        
        return student;
    }
    
    /**
     * View analysis history from file
     */
    private static void viewAnalysisHistory() {
        System.out.println("\n╔══════════════════════════════════════════════════════════════════╗");
        System.out.println("║                    ANALYSIS HISTORY                              ║");
        System.out.println("╚══════════════════════════════════════════════════════════════════╝\n");
        
        File file = new File(REPORTS_FILE);
        if (!file.exists()) {
            System.out.println("✖ No analysis history found. Perform an analysis first.\n");
            return;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int count = 0;
            
            System.out.println("Recent Stress Analysis Reports:");
            System.out.println("───────────────────────────────────────────────────────────────────\n");
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    count++;
                    System.out.printf("%d. [%s] %s (%s) - Score: %s - Level: %s\n",
                        count, parts[2], parts[0], parts[1], parts[3], parts[4]);
                }
            }
            
            if (count == 0) {
                System.out.println("✖ No valid reports found in history.\n");
            } else {
                System.out.println("\n✓ Total Reports: " + count + "\n");
            }
            
        } catch (IOException e) {
            System.out.println("✖ Error reading history: " + e.getMessage() + "\n");
        }
    }
    
    /**
     * View stress trends for a specific student
     */
    private static void viewStressTrends() {
        System.out.println("\n╔══════════════════════════════════════════════════════════════════╗");
        System.out.println("║                    STRESS TREND ANALYSIS                         ║");
        System.out.println("╚══════════════════════════════════════════════════════════════════╝\n");
        
        System.out.print("Enter Roll Number to analyze trends: ");
        String rollNumber = scanner.nextLine();
        
        List<Double> scores = getStudentScores(rollNumber);
        
        if (scores.isEmpty()) {
            System.out.println("\n✖ No analysis records found for roll number: " + rollNumber + "\n");
            return;
        }
        
        System.out.println("\n═══════════════════════════════════════════════════════════════════");
        System.out.println("              STRESS TREND REPORT FOR: " + rollNumber);
        System.out.println("═══════════════════════════════════════════════════════════════════\n");
        
        System.out.println("Total Assessments: " + scores.size());
        System.out.println("\nStress Score History:");
        System.out.println("───────────────────────────────────────────────────────────────────");
        
        for (int i = 0; i < scores.size(); i++) {
            double score = scores.get(i);
            String level = classifyScore(score);
            String bar = generateScoreBar(score);
            System.out.printf("  Assessment %d: %.2f / 100  [%s] %s\n", 
                i + 1, score, level, bar);
        }
        
        // Calculate statistics
        double avgScore = calculateAverage(scores);
        double minScore = Collections.min(scores);
        double maxScore = Collections.max(scores);
        
        System.out.println("\n═══════════════════════════════════════════════════════════════════");
        System.out.println("                      STATISTICAL SUMMARY");
        System.out.println("═══════════════════════════════════════════════════════════════════\n");
        System.out.printf("  Average Stress Score : %.2f / 100\n", avgScore);
        System.out.printf("  Lowest Score         : %.2f / 100\n", minScore);
        System.out.printf("  Highest Score        : %.2f / 100\n", maxScore);
        System.out.printf("  Score Range          : %.2f points\n", maxScore - minScore);
        
        // Trend analysis
        if (scores.size() >= 2) {
            System.out.println("\n═══════════════════════════════════════════════════════════════════");
            System.out.println("                       TREND ANALYSIS");
            System.out.println("═══════════════════════════════════════════════════════════════════\n");
            
            String trend = analyzeTrend(scores);
            String trendIcon = getTrendIcon(trend);
            System.out.println("  Overall Trend: " + trendIcon + " " + trend);
            
            if (scores.size() >= 3) {
                double recentChange = scores.get(scores.size() - 1) - scores.get(scores.size() - 2);
                System.out.printf("  Recent Change: %.2f points ", recentChange);
                if (recentChange > 0) {
                    System.out.println("(↑ Stress Increased)");
                } else if (recentChange < 0) {
                    System.out.println("(↓ Stress Decreased)");
                } else {
                    System.out.println("(→ Stable)");
                }
            }
            
            // Recommendations based on trend
            System.out.println("\n  Interpretation:");
            if (trend.equals("Stress Increasing")) {
                System.out.println("  ⚠ Your stress levels are rising. Review recent changes in");
                System.out.println("    sleep patterns, study methods, or time management.");
            } else if (trend.equals("Stress Decreasing")) {
                System.out.println("  ✓ Positive trend! Your stress management strategies are working.");
                System.out.println("    Continue maintaining healthy habits.");
            } else {
                System.out.println("  → Stress levels are stable. Monitor for any sudden changes");
                System.out.println("    as exams approach.");
            }
        }
        
        System.out.println("\n═══════════════════════════════════════════════════════════════════\n");
    }
    
    /**
     * Display trend comparison with previous assessment
     */
    private static void displayTrendComparison(String rollNumber, double currentScore) {
        List<Double> scores = getStudentScores(rollNumber);
        
        if (scores.size() > 1) {
            System.out.println("═══════════════════════════════════════════════════════════════════");
            System.out.println("                    TREND COMPARISON");
            System.out.println("═══════════════════════════════════════════════════════════════════\n");
            
            double previousScore = scores.get(scores.size() - 2);
            double change = currentScore - previousScore;
            double changePercent = (change / previousScore) * 100;
            
            System.out.printf("Previous Assessment : %.2f / 100\n", previousScore);
            System.out.printf("Current Assessment  : %.2f / 100\n", currentScore);
            System.out.printf("Change              : %.2f points (%.1f%%)\n", change, changePercent);
            
            if (change > 5.0) {
                System.out.println("Status              : ↑↑ Stress Significantly Increased");
                System.out.println("\n⚠ Alert: Stress has increased notably since last assessment.");
                System.out.println("  Review the triggers and suggestions above carefully.");
            } else if (change > 0) {
                System.out.println("Status              : ↑ Stress Slightly Increased");
                System.out.println("\n→ Note: Minor increase in stress. Monitor the situation.");
            } else if (change < -5.0) {
                System.out.println("Status              : ↓↓ Stress Significantly Decreased");
                System.out.println("\n✓ Excellent: Your stress management is working effectively!");
            } else if (change < 0) {
                System.out.println("Status              : ↓ Stress Slightly Decreased");
                System.out.println("\n✓ Good: Stress is reducing. Keep up the positive changes.");
            } else {
                System.out.println("Status              : → Stress Stable");
                System.out.println("\n→ Stress remains stable since last assessment.");
            }
            
            System.out.println("\n═══════════════════════════════════════════════════════════════════\n");
        }
    }
    
    /**
     * Display information about the system
     */
    private static void displayAboutSystem() {
        System.out.println("\n╔══════════════════════════════════════════════════════════════════╗");
        System.out.println("║              ABOUT EXAM STRESS ANALYZER SYSTEM                   ║");
        System.out.println("╚══════════════════════════════════════════════════════════════════╝\n");
        
        System.out.println("Project Title:");
        System.out.println("  Exam Stress Analyzer for Students - Java ABL Project\n");
        
        System.out.println("Purpose:");
        System.out.println("  This system analyzes student behavior patterns and academic");
        System.out.println("  parameters to predict and quantify exam-related stress levels.");
        System.out.println("  It provides personalized recommendations for stress management.\n");
        
        System.out.println("Key Features:");
        System.out.println("  • Multi-factor stress calculation algorithm");
        System.out.println("  • Behavioral pattern analysis (sleep, study habits, breaks)");
        System.out.println("  • Academic readiness assessment");
        System.out.println("  • Stress trigger detection");
        System.out.println("  • Personalized recommendation engine");
        System.out.println("  • Historical trend analysis");
        System.out.println("  • File-based data persistence\n");
        
        System.out.println("Stress Factors Analyzed (Weighted Algorithm):");
        System.out.println("  1. Sleep Impact (25%) - Sleep deprivation effects");
        System.out.println("  2. Workload Impact (20%) - Exam density and time pressure");
        System.out.println("  3. Preparation Impact (30%) - Syllabus completion vs deadline");
        System.out.println("  4. Anxiety Impact (20%) - Self-reported mental state");
        System.out.println("  5. Recovery Impact (5%) - Break frequency and recovery\n");
        
        System.out.println("Technical Implementation:");
        System.out.println("  • Pure Java (Core Java only, no external libraries)");
        System.out.println("  • Object-Oriented Design (4 main classes)");
        System.out.println("  • File handling for data persistence");
        System.out.println("  • Exception handling for robust operation");
        System.out.println("  • Collections framework for data management\n");
        
        System.out.println("Classification Levels:");
        System.out.println("  • LOW (0-30): Manageable stress");
        System.out.println("  • MODERATE (31-55): Needs attention");
        System.out.println("  • HIGH (56-75): Action required");
        System.out.println("  • CRITICAL (76-100): Immediate intervention needed\n");
        
        System.out.println("Why This Project is Unique:");
        System.out.println("  ✓ Custom weighted algorithm (not simple if-else logic)");
        System.out.println("  ✓ Factor interaction analysis (compounding effects)");
        System.out.println("  ✓ Dynamic output based on input combinations");
        System.out.println("  ✓ Trend analysis across multiple assessments");
        System.out.println("  ✓ Research-oriented approach with practical application");
        System.out.println("  ✓ No database dependency (file-based system)");
        System.out.println("  ✓ Suitable for ABL project evaluation\n");
        
        System.out.println("═══════════════════════════════════════════════════════════════════\n");
    }
    
    /**
     * Save stress report to file
     */
    private static void saveReport(StressReport report) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(REPORTS_FILE, true))) {
            writer.write(report.toCSV());
            writer.newLine();
        } catch (IOException e) {
            System.out.println("✖ Error saving report: " + e.getMessage());
        }
    }
    
    /**
     * Get all stress scores for a specific student
     */
    private static List<Double> getStudentScores(String rollNumber) {
        List<Double> scores = new ArrayList<>();
        File file = new File(REPORTS_FILE);
        
        if (!file.exists()) {
            return scores;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4 && parts[1].trim().equalsIgnoreCase(rollNumber.trim())) {
                    scores.add(Double.parseDouble(parts[3]));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("✖ Error reading scores: " + e.getMessage());
        }
        
        return scores;
    }
    
    /**
     * Analyze trend from score history
     */
    private static String analyzeTrend(List<Double> scores) {
        if (scores.size() < 2) {
            return "Insufficient Data";
        }
        
        // Calculate overall trend using first and last scores
        double firstScore = scores.get(0);
        double lastScore = scores.get(scores.size() - 1);
        double overallChange = lastScore - firstScore;
        
        // Consider recent trend as well (last 3 assessments if available)
        double recentTrend = 0;
        if (scores.size() >= 3) {
            int startIdx = Math.max(0, scores.size() - 3);
            double startScore = scores.get(startIdx);
            recentTrend = lastScore - startScore;
        }
        
        // Combine overall and recent trends
        if (scores.size() >= 3) {
            if (recentTrend > 3.0) {
                return "Stress Increasing";
            } else if (recentTrend < -3.0) {
                return "Stress Decreasing";
            } else {
                return "Stress Stable";
            }
        } else {
            if (overallChange > 3.0) {
                return "Stress Increasing";
            } else if (overallChange < -3.0) {
                return "Stress Decreasing";
            } else {
                return "Stress Stable";
            }
        }
    }
    
    /**
     * Get icon for trend
     */
    private static String getTrendIcon(String trend) {
        switch (trend) {
            case "Stress Increasing":
                return "↑";
            case "Stress Decreasing":
                return "↓";
            case "Stress Stable":
                return "→";
            default:
                return "•";
        }
    }
    
    /**
     * Calculate average of scores
     */
    private static double calculateAverage(List<Double> scores) {
        return scores.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }
    
    /**
     * Classify score into stress level
     */
    private static String classifyScore(double score) {
        if (score <= 30.0) {
            return "LOW";
        } else if (score <= 55.0) {
            return "MOD";
        } else if (score <= 75.0) {
            return "HIGH";
        } else {
            return "CRIT";
        }
    }
    
    /**
     * Generate visual bar for score
     */
    private static String generateScoreBar(double score) {
        int filled = (int) (score / 5);
        StringBuilder bar = new StringBuilder();
        
        for (int i = 0; i < 20; i++) {
            if (i < filled) {
                bar.append("█");
            } else {
                bar.append("░");
            }
        }
        
        return bar.toString();
    }
    
    /**
     * Prompt for next action after analysis
     */
    private static void promptNextAction() {
        System.out.print("Press Enter to return to main menu...");
        scanner.nextLine();
        System.out.println();
    }
    
    /**
     * Get integer input with validation
     */
    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int value = scanner.nextInt();
                scanner.nextLine(); // Clear buffer
                return value;
            } catch (InputMismatchException e) {
                System.out.println("✖ Invalid input! Please enter a valid integer.");
                scanner.nextLine(); // Clear buffer
            }
        }
    }
    
    /**
     * Get integer input with range validation
     */
    private static int getIntInput(String prompt, int min, int max) {
        while (true) {
            try {
                System.out.print(prompt);
                int value = scanner.nextInt();
                scanner.nextLine(); // Clear buffer
                
                if (value < min || value > max) {
                    System.out.printf("✖ Value must be between %d and %d!\n", min, max);
                    continue;
                }
                
                return value;
            } catch (InputMismatchException e) {
                System.out.println("✖ Invalid input! Please enter a valid integer.");
                scanner.nextLine(); // Clear buffer
            }
        }
    }
    
    /**
     * Get double input with range validation
     */
    private static double getDoubleInput(String prompt, double min, double max) {
        while (true) {
            try {
                System.out.print(prompt);
                double value = scanner.nextDouble();
                scanner.nextLine(); // Clear buffer
                
                if (value < min || value > max) {
                    System.out.printf("✖ Value must be between %.1f and %.1f!\n", min, max);
                    continue;
                }
                
                return value;
            } catch (InputMismatchException e) {
                System.out.println("✖ Invalid input! Please enter a valid number.");
                scanner.nextLine(); // Clear buffer
            }
        }
    }
}
