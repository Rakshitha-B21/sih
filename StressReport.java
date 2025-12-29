import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * StressReport Class - Encapsulates the results of stress analysis
 * Contains stress score, classification, detected triggers, and personalized suggestions
 * 
 * @author Exam Stress Analyzer Team
 * @version 1.0
 */
public class StressReport {
    // Report identification and timing
    private String studentName;
    private String rollNumber;
    private LocalDateTime analysisTime;
    
    // Stress metrics
    private double stressScore;          // Final stress score (0-100)
    private String stressLevel;          // Classification: LOW/MODERATE/HIGH/CRITICAL
    
    // Detailed analysis components
    private double sleepImpact;          // Individual factor impacts
    private double workloadImpact;
    private double preparationImpact;
    private double anxietyImpact;
    private double recoveryImpact;
    
    // Identified issues and recommendations
    private List<String> triggers;       // Detected stress triggers
    private List<String> suggestions;    // Personalized recommendations
    
    /**
     * Constructor with all parameters
     */
    public StressReport(String studentName, String rollNumber, double stressScore,
                       String stressLevel, double sleepImpact, double workloadImpact,
                       double preparationImpact, double anxietyImpact, double recoveryImpact) {
        this.studentName = studentName;
        this.rollNumber = rollNumber;
        this.analysisTime = LocalDateTime.now();
        this.stressScore = stressScore;
        this.stressLevel = stressLevel;
        this.sleepImpact = sleepImpact;
        this.workloadImpact = workloadImpact;
        this.preparationImpact = preparationImpact;
        this.anxietyImpact = anxietyImpact;
        this.recoveryImpact = recoveryImpact;
        this.triggers = new ArrayList<>();
        this.suggestions = new ArrayList<>();
    }
    
    // Getters and Setters
    
    public String getStudentName() {
        return studentName;
    }
    
    public String getRollNumber() {
        return rollNumber;
    }
    
    public LocalDateTime getAnalysisTime() {
        return analysisTime;
    }
    
    public double getStressScore() {
        return stressScore;
    }
    
    public void setStressScore(double stressScore) {
        this.stressScore = stressScore;
    }
    
    public String getStressLevel() {
        return stressLevel;
    }
    
    public void setStressLevel(String stressLevel) {
        this.stressLevel = stressLevel;
    }
    
    public double getSleepImpact() {
        return sleepImpact;
    }
    
    public double getWorkloadImpact() {
        return workloadImpact;
    }
    
    public double getPreparationImpact() {
        return preparationImpact;
    }
    
    public double getAnxietyImpact() {
        return anxietyImpact;
    }
    
    public double getRecoveryImpact() {
        return recoveryImpact;
    }
    
    public List<String> getTriggers() {
        return triggers;
    }
    
    public void addTrigger(String trigger) {
        this.triggers.add(trigger);
    }
    
    public List<String> getSuggestions() {
        return suggestions;
    }
    
    public void addSuggestion(String suggestion) {
        this.suggestions.add(suggestion);
    }
    
    /**
     * Generates a comprehensive formatted report for display
     */
    public String generateDetailedReport() {
        StringBuilder report = new StringBuilder();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        
        report.append("\n╔════════════════════════════════════════════════════════════════════╗\n");
        report.append("║          EXAM STRESS ANALYSIS REPORT - DETAILED VIEW               ║\n");
        report.append("╚════════════════════════════════════════════════════════════════════╝\n\n");
        
        report.append(String.format("Student Name    : %s\n", studentName));
        report.append(String.format("Roll Number     : %s\n", rollNumber));
        report.append(String.format("Analysis Date   : %s\n\n", analysisTime.format(formatter)));
        
        report.append("═══════════════════════════════════════════════════════════════════\n");
        report.append("                      STRESS ASSESSMENT\n");
        report.append("═══════════════════════════════════════════════════════════════════\n\n");
        
        report.append(String.format("Overall Stress Score  : %.2f / 100\n", stressScore));
        report.append(String.format("Stress Classification : %s\n\n", getColoredStressLevel()));
        
        report.append("-------------------------------------------------------------------\n");
        report.append("                   CONTRIBUTING FACTORS\n");
        report.append("-------------------------------------------------------------------\n\n");
        
        report.append(String.format("├─ Sleep Impact       : %.2f / 25  %s\n", sleepImpact, getImpactBar(sleepImpact, 25)));
        report.append(String.format("├─ Workload Impact    : %.2f / 20  %s\n", workloadImpact, getImpactBar(workloadImpact, 20)));
        report.append(String.format("├─ Preparation Impact : %.2f / 30  %s\n", preparationImpact, getImpactBar(preparationImpact, 30)));
        report.append(String.format("├─ Anxiety Impact     : %.2f / 20  %s\n", anxietyImpact, getImpactBar(anxietyImpact, 20)));
        report.append(String.format("└─ Recovery Impact    : %.2f / 5   %s\n\n", recoveryImpact, getImpactBar(recoveryImpact, 5)));
        
        if (!triggers.isEmpty()) {
            report.append("═══════════════════════════════════════════════════════════════════\n");
            report.append("                   DETECTED STRESS TRIGGERS\n");
            report.append("═══════════════════════════════════════════════════════════════════\n\n");
            
            for (int i = 0; i < triggers.size(); i++) {
                report.append(String.format("⚠ Trigger %d: %s\n", i + 1, triggers.get(i)));
            }
            report.append("\n");
        }
        
        if (!suggestions.isEmpty()) {
            report.append("═══════════════════════════════════════════════════════════════════\n");
            report.append("                 PERSONALIZED RECOMMENDATIONS\n");
            report.append("═══════════════════════════════════════════════════════════════════\n\n");
            
            for (int i = 0; i < suggestions.size(); i++) {
                report.append(String.format("✓ Suggestion %d: %s\n", i + 1, suggestions.get(i)));
            }
            report.append("\n");
        }
        
        report.append("═══════════════════════════════════════════════════════════════════\n\n");
        
        return report.toString();
    }
    
    /**
     * Creates a visual bar representation of impact level
     */
    private String getImpactBar(double value, double max) {
        int barLength = 20;
        int filled = (int) ((value / max) * barLength);
        StringBuilder bar = new StringBuilder("[");
        
        for (int i = 0; i < barLength; i++) {
            if (i < filled) {
                bar.append("█");
            } else {
                bar.append("░");
            }
        }
        bar.append("]");
        
        return bar.toString();
    }
    
    /**
     * Returns stress level with visual indicator
     */
    private String getColoredStressLevel() {
        switch (stressLevel) {
            case "LOW":
                return "✓ LOW (Manageable)";
            case "MODERATE":
                return "⚡ MODERATE (Needs Attention)";
            case "HIGH":
                return "⚠ HIGH (Action Required)";
            case "CRITICAL":
                return "✖ CRITICAL (Immediate Intervention)";
            default:
                return stressLevel;
        }
    }
    
    /**
     * Converts report to CSV format for file storage
     */
    public String toCSV() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        return String.format("%s,%s,%s,%.2f,%s,%.2f,%.2f,%.2f,%.2f,%.2f",
            studentName, rollNumber, analysisTime.format(formatter),
            stressScore, stressLevel, sleepImpact, workloadImpact,
            preparationImpact, anxietyImpact, recoveryImpact);
    }
    
    /**
     * Returns a summary of the report
     */
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        return String.format("[%s] %s - Score: %.2f - Level: %s",
            analysisTime.format(formatter), studentName, stressScore, stressLevel);
    }
}
