package cc.ku.ict.lms.ui;

import cc.ku.ict.lms.model.Submission;
import cc.ku.ict.lms.repository.RepositoryException;
import cc.ku.ict.lms.service.NotFoundException;
import cc.ku.ict.lms.service.SubmissionService;
import cc.ku.ict.lms.service.ValidationException;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ConsoleMenu {

    private final SubmissionService service;
    private final Scanner scanner;
    private final String databaseName;

    public ConsoleMenu(SubmissionService service, Scanner scanner, String databaseName) {
        this.service = service;
        this.scanner = scanner;
        this.databaseName = databaseName;
    }

    public boolean run() {
        try {
            if (!checkConnection()) {
                return readLine("Choose another database? (y/n): ").equalsIgnoreCase("y");
            }
            while (true) {
                printMenu();
                String choice = readLine("Choose an option: ");
                try {
                    switch (choice) {
                        case "1" -> listAll();
                        case "2" -> findById();
                        case "3" -> submit();
                        case "4" -> edit();
                        case "5" -> grade();
                        case "6" -> delete();
                        case "7" -> {
                            return true;
                        }
                        case "0" -> {
                            return false;
                        }
                        default -> System.out.println("Unknown option, please try again.");
                    }
                } catch (ValidationException | NotFoundException e) {
                    System.out.println("Error: " + e.getMessage());
                } catch (RepositoryException e) {
                    printDatabaseError(e);
                }
            }
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    private boolean checkConnection() {
        try {
            int count = service.getAll().size();
            System.out.println("Connected to " + databaseName + ". Stored submissions: " + count);
            return true;
        } catch (RepositoryException e) {
            printDatabaseError(e);
            return false;
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== LMS Submissions (" + databaseName + ") =====");
        System.out.println("1. List all submissions");
        System.out.println("2. Find a submission by id");
        System.out.println("3. Submit new work");
        System.out.println("4. Edit a submission");
        System.out.println("5. Grade a submission");
        System.out.println("6. Delete a submission");
        System.out.println("7. Switch database");
        System.out.println("0. Exit");
    }

    private void listAll() {
        List<Submission> submissions = service.getAll();
        if (submissions.isEmpty()) {
            System.out.println("No submissions yet.");
            return;
        }
        submissions.forEach(System.out::println);
        System.out.println("Total: " + submissions.size());
    }

    private void findById() {
        int id = readInt("Submission id: ");
        System.out.println(service.getById(id));
    }

    private void submit() {
        String studentName = readLine("Student name: ");
        String assignmentTitle = readLine("Assignment title: ");
        String content = readLine("Content (answer text or link): ");
        Submission saved = service.submit(studentName, assignmentTitle, content);
        System.out.println("Saved: " + saved);
    }

    private void edit() {
        int id = readInt("Submission id: ");
        Submission current = service.getById(id);
        if (current.isGraded()) {
            System.out.println("Submission #" + id + " is already graded and cannot be edited.");
            return;
        }
        System.out.println("Press Enter to keep the current value.");
        String studentName = readLineOrKeep("Student name", current.getStudentName());
        String assignmentTitle = readLineOrKeep("Assignment title", current.getAssignmentTitle());
        String content = readLineOrKeep("Content", current.getContent());
        Submission updated = service.edit(id, studentName, assignmentTitle, content);
        System.out.println("Updated: " + updated);
    }

    private void grade() {
        int id = readInt("Submission id: ");
        int grade = readInt("Grade (" + SubmissionService.MIN_GRADE + "-" + SubmissionService.MAX_GRADE + "): ");
        Submission graded = service.grade(id, grade);
        System.out.println("Graded: " + graded);
    }

    private void delete() {
        int id = readInt("Submission id: ");
        String answer = readLine("Delete submission #" + id + "? (y/n): ");
        if (answer.equalsIgnoreCase("y")) {
            service.delete(id);
            System.out.println("Submission #" + id + " deleted.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private String readLineOrKeep(String field, String currentValue) {
        String value = readLine(field + " [" + currentValue + "]: ");
        return value.isEmpty() ? currentValue : value;
    }

    private int readInt(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private void printDatabaseError(RepositoryException e) {
        Throwable cause = e.getCause();
        String details = cause == null || cause.getMessage() == null ? "" : cause.getMessage();
        if (details.length() > 200) {
            details = details.substring(0, 200) + "...";
        }
        System.out.println("Database error: " + e.getMessage() + (details.isEmpty() ? "" : " - " + details));
    }
}
