/**
 * StressCalculator Class - Core Logic Engine for Stress Analysis
 * Implements a sophisticated multi-factor weighted algorithm to calculate stress levels
 * 
 * ALGORITHM OVERVIEW:
 * The stress calculation uses a weighted scoring system across 5 major factors:
 * 1. Sleep Impact (25 points) - Analyzes sleep deprivation effects
 * 2. Workload Impact (20 points) - Evaluates exam density and time pressure
 * 3. Preparation Impact (30 points) - Assesses syllabus completion vs time remaining
 * 4. Anxiety Impact (20 points) - Considers self-reported mental state
 * 5. Recovery Impact (5 points) - Evaluates break frequency for mental recovery
 * 
 * Total Score: 0-100 (Higher = More Stressed)
 * 
 * The algorithm also includes:
 * - Non-linear scaling for realistic stress progression
 * - Interaction effects between factors (e.g., low sleep amplifies anxiety)
 * - Trigger detection for identifying primary stress sources
 * - Dynamic suggestion generation based on specific deficiencies
 * 
 * @author Exam Stress Analyzer Team
 * @version 1.0
 */
public class StressCalculator {
    
    // Weight constants for each stress factor
    private static final double SLEEP_WEIGHT = 25.0;
    private static final double WORKLOAD_WEIGHT = 20.0;
    private static final double PREPARATION_WEIGHT = 30.0;
    private static final double ANXIETY_WEIGHT = 20.0;
    private static final double RECOVERY_WEIGHT = 5.0;
    
    // Threshold values for optimal conditions
    private static final double OPTIMAL_SLEEP = 7.0;
    private static final double MINIMUM_SLEEP = 4.0;
    private static final double OPTIMAL_STUDY_HOURS = 6.0;
    private static final int OPTIMAL_BREAKS = 4;
    
    /**
     * Main method to calculate stress score and generate comprehensive report
     * 
     * @param student The student object containing all behavioral and academic data
     * @return StressReport object with complete analysis
     */
    public StressReport calculateStress(Student student) {
        // Calculate individual factor impacts
        double sleepImpact = calculateSleepImpact(student);
        double workloadImpact = calculateWorkloadImpact(student);
        double preparationImpact = calculatePreparationImpact(student);
        double anxietyImpact = calculateAnxietyImpact(student);
        double recoveryImpact = calculateRecoveryImpact(student);
        
        // Calculate total stress score
        double baseScore = sleepImpact + workloadImpact + preparationImpact + 
                          anxietyImpact + recoveryImpact;
        
        // Apply interaction multipliers for compounding effects
        double interactionMultiplier = calculateInteractionMultiplier(student);
        double finalScore = Math.min(100.0, baseScore * interactionMultiplier);
        
        // Classify stress level
        String stressLevel = classifyStressLevel(finalScore);
        
        // Create report object
        StressReport report = new StressReport(
            student.getName(),
            student.getRollNumber(),
            finalScore,
            stressLevel,
            sleepImpact,
            workloadImpact,
            preparationImpact,
            anxietyImpact,
            recoveryImpact
        );
        
        // Detect stress triggers
        detectStressTriggers(student, report);
        
        // Generate personalized suggestions
        generateSuggestions(student, report);
        
        return report;
    }
    
    /**
     * Calculate Sleep Impact (25 points max)
     * 
     * Logic:
     * - Optimal sleep (7+ hours) = Low impact (0-5 points)
     * - Moderate sleep (5-7 hours) = Medium impact (5-15 points)
     * - Poor sleep (< 5 hours) = High impact (15-25 points)
     * - Uses exponential curve for realistic stress progression
     */
    private double calculateSleepImpact(Student student) {
        double sleepHours = student.getSleepHours();
        double impact;
        
        if (sleepHours >= OPTIMAL_SLEEP) {
            // Adequate sleep - minimal stress contribution
            impact = 2.0 + (sleepHours - OPTIMAL_SLEEP) * 0.5;
            impact = Math.min(impact, 5.0);
        } else if (sleepHours >= 5.0) {
            // Moderate sleep deficit - linear increase
            double deficit = OPTIMAL_SLEEP - sleepHours;
            impact = 5.0 + (deficit * 5.0);
        } else if (sleepHours >= MINIMUM_SLEEP) {
            // Severe sleep deficit - exponential increase
            double deficit = 5.0 - sleepHours;
            impact = 15.0 + (deficit * deficit * 2.5);
        } else {
            // Critical sleep deprivation - maximum stress
            double deficit = MINIMUM_SLEEP - sleepHours;
            impact = 22.0 + (deficit * 1.5);
            impact = Math.min(impact, SLEEP_WEIGHT);
        }
        
        return Math.min(impact, SLEEP_WEIGHT);
    }
    
    /**
     * Calculate Workload Impact (20 points max)
     * 
     * Logic:
     * - Considers both number of exams and time pressure
     * - Exam density factor: more exams in less time = higher stress
     * - Study load factor: daily study hours vs optimal balance
     * - Non-linear scaling for realistic workload stress
     */
    private double calculateWorkloadImpact(Student student) {
        int exams = student.getNumberOfExams();
        int daysLeft = student.getDaysLeftForExam();
        double studyHours = student.getDailyStudyHours();
        
        // Calculate exam density (exams per day available)
        double examDensity;
        if (daysLeft == 0) {
            examDensity = exams * 2.0; // Extreme pressure
        } else {
            examDensity = (double) exams / (daysLeft + 1);
        }
        
        // Exam density contribution (0-12 points)
        double densityImpact;
        if (examDensity <= 0.2) {
            densityImpact = examDensity * 15.0;
        } else if (examDensity <= 0.5) {
            densityImpact = 3.0 + (examDensity - 0.2) * 20.0;
        } else {
            densityImpact = 9.0 + (examDensity - 0.5) * 6.0;
            densityImpact = Math.min(densityImpact, 12.0);
        }
        
        // Study hours contribution (0-8 points)
        double studyImpact;
        if (studyHours <= OPTIMAL_STUDY_HOURS) {
            // Under-studying or balanced
            studyImpact = (OPTIMAL_STUDY_HOURS - studyHours) * 0.8;
        } else {
            // Over-studying (burnout risk)
            double excess = studyHours - OPTIMAL_STUDY_HOURS;
            studyImpact = 2.0 + (excess * excess * 0.3);
        }
        studyImpact = Math.min(studyImpact, 8.0);
        
        double totalImpact = densityImpact + studyImpact;
        return Math.min(totalImpact, WORKLOAD_WEIGHT);
    }
    
    /**
     * Calculate Preparation Impact (30 points max)
     * 
     * Logic:
     * - Most critical factor - measures readiness vs time remaining
     * - Considers syllabus completion percentage and days left
     * - Calculates required daily completion rate
     * - Identifies preparation gap (actual vs needed)
     * - Uses urgency multiplier based on time pressure
     */
    private double calculatePreparationImpact(Student student) {
        double syllabusCompletion = student.getSyllabusCompletion();
        int daysLeft = student.getDaysLeftForExam();
        double remaining = 100.0 - syllabusCompletion;
        
        // Base impact from incomplete syllabus
        double incompletionImpact = (remaining / 100.0) * 15.0;
        
        // Calculate urgency factor based on time available
        double urgencyMultiplier;
        if (daysLeft == 0) {
            urgencyMultiplier = 2.5; // Exam is today/tomorrow
        } else if (daysLeft <= 3) {
            urgencyMultiplier = 2.0; // Very urgent
        } else if (daysLeft <= 7) {
            urgencyMultiplier = 1.5; // Urgent
        } else if (daysLeft <= 14) {
            urgencyMultiplier = 1.2; // Moderate pressure
        } else {
            urgencyMultiplier = 1.0; // Low pressure
        }
        
        // Calculate required daily completion rate
        double requiredDailyRate = daysLeft > 0 ? remaining / daysLeft : remaining;
        
        // Preparation gap stress (0-15 points)
        double gapImpact;
        if (requiredDailyRate <= 5.0) {
            gapImpact = requiredDailyRate * 1.0; // Manageable pace
        } else if (requiredDailyRate <= 10.0) {
            gapImpact = 5.0 + (requiredDailyRate - 5.0) * 1.5;
        } else if (requiredDailyRate <= 20.0) {
            gapImpact = 12.5 + (requiredDailyRate - 10.0) * 0.25;
        } else {
            gapImpact = 15.0; // Unrealistic target
        }
        
        double totalImpact = (incompletionImpact + gapImpact) * urgencyMultiplier;
        return Math.min(totalImpact, PREPARATION_WEIGHT);
    }
    
    /**
     * Calculate Anxiety Impact (20 points max)
     * 
     * Logic:
     * - Uses self-reported anxiety level (1-10 scale)
     * - Applies non-linear scaling (anxiety compounds exponentially)
     * - Higher anxiety levels have disproportionate impact
     */
    private double calculateAnxietyImpact(Student student) {
        int anxietyLevel = student.getAnxietyLevel();
        
        double impact;
        if (anxietyLevel <= 3) {
            // Low anxiety - minimal impact
            impact = anxietyLevel * 1.5;
        } else if (anxietyLevel <= 6) {
            // Moderate anxiety - linear increase
            impact = 4.5 + (anxietyLevel - 3) * 2.5;
        } else if (anxietyLevel <= 8) {
            // High anxiety - accelerated increase
            impact = 12.0 + (anxietyLevel - 6) * 3.0;
        } else {
            // Extreme anxiety - near maximum impact
            impact = 18.0 + (anxietyLevel - 8) * 1.0;
        }
        
        return Math.min(impact, ANXIETY_WEIGHT);
    }
    
    /**
     * Calculate Recovery Impact (5 points max)
     * 
     * Logic:
     * - Evaluates break frequency during study sessions
     * - Too few breaks = burnout risk
     * - Optimal breaks (3-5 per session) = minimal stress
     * - Too many breaks = inefficiency stress
     */
    private double calculateRecoveryImpact(Student student) {
        int breakFrequency = student.getBreakFrequency();
        
        double impact;
        if (breakFrequency >= 3 && breakFrequency <= 5) {
            // Optimal break frequency
            impact = 0.5;
        } else if (breakFrequency < 3) {
            // Too few breaks - burnout risk
            impact = (3 - breakFrequency) * 1.5;
        } else {
            // Too many breaks - potential inefficiency
            impact = 0.5 + (breakFrequency - 5) * 0.5;
        }
        
        return Math.min(impact, RECOVERY_WEIGHT);
    }
    
    /**
     * Calculate Interaction Multiplier (1.0 - 1.3)
     * 
     * Logic:
     * - Certain factor combinations amplify overall stress
     * - Low sleep + high anxiety = compounding effect
     * - Poor preparation + time pressure = panic multiplier
     * - Multiple deficiencies create synergistic stress increase
     */
    private double calculateInteractionMultiplier(Student student) {
        double multiplier = 1.0;
        
        // Sleep-Anxiety interaction
        if (student.getSleepHours() < 5.5 && student.getAnxietyLevel() >= 7) {
            multiplier += 0.15; // Sleep deprivation amplifies anxiety
        }
        
        // Preparation-Time interaction
        if (student.getSyllabusCompletion() < 50.0 && student.getDaysLeftForExam() <= 3) {
            multiplier += 0.10; // Severe time pressure with poor preparation
        }
        
        // Workload-Recovery interaction
        if (student.getDailyStudyHours() > 8.0 && student.getBreakFrequency() < 2) {
            multiplier += 0.05; // Overwork without adequate breaks
        }
        
        return Math.min(multiplier, 1.3);
    }
    
    /**
     * Classify stress level based on final score
     * 
     * Classification Thresholds:
     * - LOW: 0-30 (Manageable stress)
     * - MODERATE: 31-55 (Needs attention)
     * - HIGH: 56-75 (Action required)
     * - CRITICAL: 76-100 (Immediate intervention needed)
     */
    private String classifyStressLevel(double score) {
        if (score <= 30.0) {
            return "LOW";
        } else if (score <= 55.0) {
            return "MODERATE";
        } else if (score <= 75.0) {
            return "HIGH";
        } else {
            return "CRITICAL";
        }
    }
    
    /**
     * Detect specific stress triggers based on individual factor analysis
     * Identifies the primary sources of stress for targeted intervention
     */
    private void detectStressTriggers(Student student, StressReport report) {
        // Sleep trigger
        if (student.getSleepHours() < 5.5) {
            report.addTrigger("Severe Sleep Deprivation - Getting less than 6 hours of sleep");
        }
        
        // Workload trigger
        if (student.getNumberOfExams() > 5 && student.getDaysLeftForExam() <= 7) {
            report.addTrigger("Heavy Exam Load - Multiple exams in short timeframe");
        }
        
        // Preparation trigger
        double remaining = 100.0 - student.getSyllabusCompletion();
        if (remaining > 40.0 && student.getDaysLeftForExam() <= 5) {
            report.addTrigger("Critical Preparation Gap - Over 40% syllabus incomplete with limited time");
        }
        
        // Anxiety trigger
        if (student.getAnxietyLevel() >= 8) {
            report.addTrigger("High Anxiety Levels - Self-reported anxiety is critically high");
        }
        
        // Study pattern trigger
        if (student.getDailyStudyHours() > 10.0) {
            report.addTrigger("Excessive Study Hours - Risk of burnout from over-studying");
        } else if (student.getDailyStudyHours() < 2.0 && remaining > 30.0) {
            report.addTrigger("Insufficient Study Time - Not studying enough given syllabus remaining");
        }
        
        // Recovery trigger
        if (student.getBreakFrequency() < 2 && student.getDailyStudyHours() > 5.0) {
            report.addTrigger("Poor Recovery Pattern - Not taking enough breaks during study");
        }
        
        // Combined trigger (interaction effect)
        if (student.getSleepHours() < 6.0 && student.getDailyStudyHours() > 8.0 && 
            student.getAnxietyLevel() >= 7) {
            report.addTrigger("Burnout Risk - Combination of low sleep, high study hours, and high anxiety");
        }
    }
    
    /**
     * Generate personalized suggestions based on identified deficiencies
     * Provides actionable recommendations for stress reduction
     */
    private void generateSuggestions(Student student, StressReport report) {
        // Sleep suggestions
        if (student.getSleepHours() < 6.0) {
            report.addSuggestion("Prioritize sleep - aim for at least 7 hours daily. Quality sleep improves memory retention");
        } else if (student.getSleepHours() > 9.0) {
            report.addSuggestion("Optimize sleep duration - excessive sleep may indicate poor quality or other issues");
        }
        
        // Study pattern suggestions
        if (student.getDailyStudyHours() > 8.0) {
            report.addSuggestion("Reduce study hours to 6-8 hours maximum. Quality over quantity prevents burnout");
        } else if (student.getDailyStudyHours() < 3.0 && (100 - student.getSyllabusCompletion()) > 20.0) {
            report.addSuggestion("Increase focused study time to at least 4-5 hours to cover remaining syllabus");
        }
        
        // Preparation suggestions
        double remaining = 100.0 - student.getSyllabusCompletion();
        if (remaining > 30.0) {
            if (student.getDaysLeftForExam() <= 3) {
                report.addSuggestion("Focus on high-weightage topics and previous year questions. Complete coverage may not be possible");
            } else if (student.getDaysLeftForExam() <= 7) {
                report.addSuggestion("Create a structured revision schedule. Allocate " + 
                    String.format("%.1f", remaining / student.getDaysLeftForExam()) + 
                    "% syllabus completion per day");
            } else {
                report.addSuggestion("Maintain consistent daily progress. You have time to cover remaining topics thoroughly");
            }
        }
        
        // Break and recovery suggestions
        if (student.getBreakFrequency() < 3) {
            report.addSuggestion("Take regular breaks (5-10 min every hour). Use Pomodoro technique: 25 min study, 5 min break");
        } else if (student.getBreakFrequency() > 6) {
            report.addSuggestion("Reduce break frequency. Too many interruptions reduce study effectiveness");
        }
        
        // Anxiety management suggestions
        if (student.getAnxietyLevel() >= 7) {
            report.addSuggestion("Practice stress management: deep breathing, meditation, or light exercise before study sessions");
            report.addSuggestion("Avoid negative peer discussions about exam difficulty. Focus on your own preparation");
        }
        
        // Time management suggestions
        if (student.getDaysLeftForExam() <= 3 && remaining > 40.0) {
            report.addSuggestion("Strategic focus needed: Identify must-know topics, skip low-priority content");
            report.addSuggestion("Use active recall and practice tests instead of passive reading");
        }
        
        // Workload management
        if (student.getNumberOfExams() > 4) {
            report.addSuggestion("Prioritize exams by difficulty and date. Allocate study time proportionally");
        }
        
        // Positive reinforcement for good practices
        if (student.getSleepHours() >= 7.0 && student.getSleepHours() <= 8.5) {
            report.addSuggestion("Excellent sleep schedule! Maintain this for optimal cognitive performance");
        }
        
        if (student.getSyllabusCompletion() >= 80.0 && student.getDaysLeftForExam() >= 3) {
            report.addSuggestion("Great preparation progress! Focus on revision and practice problems now");
        }
    }
}
