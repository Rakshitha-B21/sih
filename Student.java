/**
 * Student Class - Represents a student with behavioral and academic parameters
 * Used for stress analysis based on exam preparation patterns
 * 
 * @author Exam Stress Analyzer Team
 * @version 1.0
 */
public class Student {
    // Private fields for encapsulation
    private String name;
    private String rollNumber;
    private double sleepHours;          // Average sleep hours per day
    private int numberOfExams;          // Total number of upcoming exams
    private int daysLeftForExam;        // Days remaining until first exam
    private double syllabusCompletion;  // Percentage of syllabus completed (0-100)
    private double dailyStudyHours;     // Average study hours per day
    private int anxietyLevel;           // Self-reported anxiety (1-10 scale)
    private int breakFrequency;         // Number of breaks taken per study session
    
    /**
     * Default constructor
     */
    public Student() {
        this.name = "";
        this.rollNumber = "";
        this.sleepHours = 0.0;
        this.numberOfExams = 0;
        this.daysLeftForExam = 0;
        this.syllabusCompletion = 0.0;
        this.dailyStudyHours = 0.0;
        this.anxietyLevel = 0;
        this.breakFrequency = 0;
    }
    
    /**
     * Parameterized constructor for complete student data
     */
    public Student(String name, String rollNumber, double sleepHours, 
                   int numberOfExams, int daysLeftForExam, double syllabusCompletion,
                   double dailyStudyHours, int anxietyLevel, int breakFrequency) {
        this.name = name;
        this.rollNumber = rollNumber;
        this.sleepHours = sleepHours;
        this.numberOfExams = numberOfExams;
        this.daysLeftForExam = daysLeftForExam;
        this.syllabusCompletion = syllabusCompletion;
        this.dailyStudyHours = dailyStudyHours;
        this.anxietyLevel = anxietyLevel;
        this.breakFrequency = breakFrequency;
    }
    
    // Getters and Setters with validation
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getRollNumber() {
        return rollNumber;
    }
    
    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }
    
    public double getSleepHours() {
        return sleepHours;
    }
    
    public void setSleepHours(double sleepHours) throws IllegalArgumentException {
        if (sleepHours < 0 || sleepHours > 24) {
            throw new IllegalArgumentException("Sleep hours must be between 0 and 24");
        }
        this.sleepHours = sleepHours;
    }
    
    public int getNumberOfExams() {
        return numberOfExams;
    }
    
    public void setNumberOfExams(int numberOfExams) throws IllegalArgumentException {
        if (numberOfExams < 0) {
            throw new IllegalArgumentException("Number of exams cannot be negative");
        }
        this.numberOfExams = numberOfExams;
    }
    
    public int getDaysLeftForExam() {
        return daysLeftForExam;
    }
    
    public void setDaysLeftForExam(int daysLeftForExam) throws IllegalArgumentException {
        if (daysLeftForExam < 0) {
            throw new IllegalArgumentException("Days left cannot be negative");
        }
        this.daysLeftForExam = daysLeftForExam;
    }
    
    public double getSyllabusCompletion() {
        return syllabusCompletion;
    }
    
    public void setSyllabusCompletion(double syllabusCompletion) throws IllegalArgumentException {
        if (syllabusCompletion < 0 || syllabusCompletion > 100) {
            throw new IllegalArgumentException("Syllabus completion must be between 0 and 100");
        }
        this.syllabusCompletion = syllabusCompletion;
    }
    
    public double getDailyStudyHours() {
        return dailyStudyHours;
    }
    
    public void setDailyStudyHours(double dailyStudyHours) throws IllegalArgumentException {
        if (dailyStudyHours < 0 || dailyStudyHours > 24) {
            throw new IllegalArgumentException("Daily study hours must be between 0 and 24");
        }
        this.dailyStudyHours = dailyStudyHours;
    }
    
    public int getAnxietyLevel() {
        return anxietyLevel;
    }
    
    public void setAnxietyLevel(int anxietyLevel) throws IllegalArgumentException {
        if (anxietyLevel < 1 || anxietyLevel > 10) {
            throw new IllegalArgumentException("Anxiety level must be between 1 and 10");
        }
        this.anxietyLevel = anxietyLevel;
    }
    
    public int getBreakFrequency() {
        return breakFrequency;
    }
    
    public void setBreakFrequency(int breakFrequency) throws IllegalArgumentException {
        if (breakFrequency < 0) {
            throw new IllegalArgumentException("Break frequency cannot be negative");
        }
        this.breakFrequency = breakFrequency;
    }
    
    /**
     * Returns a formatted string representation of student data
     */
    @Override
    public String toString() {
        return String.format(
            "Student: %s (%s)\n" +
            "Sleep Hours: %.1f | Exams: %d | Days Left: %d\n" +
            "Syllabus: %.1f%% | Study Hours: %.1f | Anxiety: %d/10 | Breaks: %d",
            name, rollNumber, sleepHours, numberOfExams, daysLeftForExam,
            syllabusCompletion, dailyStudyHours, anxietyLevel, breakFrequency
        );
    }
    
    /**
     * Converts student data to CSV format for file storage
     */
    public String toCSV() {
        return String.format("%s,%s,%.2f,%d,%d,%.2f,%.2f,%d,%d",
            name, rollNumber, sleepHours, numberOfExams, daysLeftForExam,
            syllabusCompletion, dailyStudyHours, anxietyLevel, breakFrequency);
    }
}
