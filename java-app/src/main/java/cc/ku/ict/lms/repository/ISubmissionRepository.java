package cc.ku.ict.lms.repository;

import cc.ku.ict.lms.model.Submission;

import java.util.List;
import java.util.Optional;

/**
 * Data access contract for submissions.
 * The business logic depends only on this interface, so the storage
 * (PostgreSQL or MongoDB) can be replaced without changing it.
 * Every method throws {@link RepositoryException} when the database cannot be used.
 */
public interface ISubmissionRepository extends AutoCloseable {

    /** Stores a new submission, assigns the generated id to it and returns it. */
    Submission save(Submission submission);

    /** Returns the submission with the given id, or an empty Optional if it does not exist. */
    Optional<Submission> findById(int id);

    /** Returns all submissions ordered by id. */
    List<Submission> findAll();

    /** Replaces the stored submission that has the same id. Returns false if it does not exist. */
    boolean update(Submission submission);

    /** Deletes the submission with the given id. Returns false if it does not exist. */
    boolean deleteById(int id);

    /** Name of the database, shown to the user. */
    String getDatabaseName();

    /** Releases the database resources. Does nothing by default. */
    @Override
    default void close() {
    }
}
