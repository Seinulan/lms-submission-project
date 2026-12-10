package cc.ku.ict.lms.service;

import cc.ku.ict.lms.model.Submission;
import cc.ku.ict.lms.repository.ISubmissionRepository;

import java.util.List;

public class SubmissionService {

    public static final int MIN_GRADE = 0;
    public static final int MAX_GRADE = 100;

    private final ISubmissionRepository repository;

    public SubmissionService(ISubmissionRepository repository) {
        this.repository = repository;
    }

    public List<Submission> getAll() {
        return repository.findAll();
    }

    public Submission getById(int id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException(id));
    }

    public Submission submit(String studentName, String assignmentTitle, String content) {
        Submission submission = new Submission(
                requireText(studentName, "Student name", 100),
                requireText(assignmentTitle, "Assignment title", 150),
                requireText(content, "Content", 5000));
        return repository.save(submission);
    }

    public Submission edit(int id, String studentName, String assignmentTitle, String content) {
        Submission submission = getById(id);
        if (submission.isGraded()) {
            throw new ValidationException("Submission #" + id + " is already graded and cannot be edited");
        }
        submission.setStudentName(requireText(studentName, "Student name", 100));
        submission.setAssignmentTitle(requireText(assignmentTitle, "Assignment title", 150));
        submission.setContent(requireText(content, "Content", 5000));
        saveChanges(submission);
        return submission;
    }

    public Submission grade(int id, int grade) {
        if (grade < MIN_GRADE || grade > MAX_GRADE) {
            throw new ValidationException("Grade must be between " + MIN_GRADE + " and " + MAX_GRADE);
        }
        Submission submission = getById(id);
        submission.assignGrade(grade);
        saveChanges(submission);
        return submission;
    }

    public void delete(int id) {
        if (!repository.deleteById(id)) {
            throw new NotFoundException(id);
        }
    }

    private void saveChanges(Submission submission) {
        if (!repository.update(submission)) {
            throw new NotFoundException(submission.getId());
        }
    }

    private String requireText(String value, String field, int maxLength) {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            throw new ValidationException(field + " is required");
        }
        if (text.length() > maxLength) {
            throw new ValidationException(field + " must be at most " + maxLength + " characters");
        }
        return text;
    }
}
