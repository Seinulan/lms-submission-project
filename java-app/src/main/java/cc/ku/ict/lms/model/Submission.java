package cc.ku.ict.lms.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Submission {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private int id;
    private String studentName;
    private String assignmentTitle;
    private String content;
    private LocalDateTime submittedAt;
    private SubmissionStatus status;
    private Integer grade;

    public Submission(String studentName, String assignmentTitle, String content) {
        this(0, studentName, assignmentTitle, content,
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), SubmissionStatus.SUBMITTED, null);
    }

    public Submission(int id, String studentName, String assignmentTitle, String content,
                      LocalDateTime submittedAt, SubmissionStatus status, Integer grade) {
        this.id = id;
        this.studentName = studentName;
        this.assignmentTitle = assignmentTitle;
        this.content = content;
        this.submittedAt = submittedAt;
        this.status = status;
        this.grade = grade;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getAssignmentTitle() {
        return assignmentTitle;
    }

    public void setAssignmentTitle(String assignmentTitle) {
        this.assignmentTitle = assignmentTitle;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public SubmissionStatus getStatus() {
        return status;
    }

    public Integer getGrade() {
        return grade;
    }

    public boolean isGraded() {
        return status == SubmissionStatus.GRADED;
    }

    public void assignGrade(int grade) {
        this.grade = grade;
        this.status = SubmissionStatus.GRADED;
    }

    @Override
    public String toString() {
        String result = String.format("#%d | %s | %s | %s | %s",
                id, studentName, assignmentTitle, submittedAt.format(DATE_FORMAT), status);
        if (grade != null) {
            result += " | grade " + grade + "/100";
        }
        return result + System.lineSeparator() + "     " + content;
    }
}
