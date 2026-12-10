package cc.ku.ict.lms.service;

public class NotFoundException extends RuntimeException {

    public NotFoundException(int id) {
        super("Submission #" + id + " not found");
    }
}
