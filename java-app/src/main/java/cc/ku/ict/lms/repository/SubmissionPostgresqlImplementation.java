package cc.ku.ict.lms.repository;

import cc.ku.ict.lms.model.Submission;
import cc.ku.ict.lms.model.SubmissionStatus;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SubmissionPostgresqlImplementation implements ISubmissionRepository {

    private static final String COLUMNS =
            "id, student_name, assignment_title, content, submitted_at, status, grade";

    private final String url;
    private final String user;
    private final String password;

    public SubmissionPostgresqlImplementation(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    @Override
    public Submission save(Submission submission) {
        String sql = "INSERT INTO submissions (student_name, assignment_title, content, submitted_at, status, grade) "
                + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        try (Connection conn = connect();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            setFields(statement, submission);
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                submission.setId(rs.getInt("id"));
            }
            return submission;
        } catch (SQLException e) {
            throw new RepositoryException("Could not save the submission in PostgreSQL", e);
        }
    }

    @Override
    public Optional<Submission> findById(int id) {
        String sql = "SELECT " + COLUMNS + " FROM submissions WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(toSubmission(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Could not read the submission from PostgreSQL", e);
        }
    }

    @Override
    public List<Submission> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM submissions ORDER BY id";
        List<Submission> submissions = new ArrayList<>();
        try (Connection conn = connect();
             PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                submissions.add(toSubmission(rs));
            }
            return submissions;
        } catch (SQLException e) {
            throw new RepositoryException("Could not read submissions from PostgreSQL", e);
        }
    }

    @Override
    public boolean update(Submission submission) {
        String sql = "UPDATE submissions SET student_name = ?, assignment_title = ?, content = ?, "
                + "submitted_at = ?, status = ?, grade = ? WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            setFields(statement, submission);
            statement.setInt(7, submission.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Could not update the submission in PostgreSQL", e);
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM submissions WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Could not delete the submission from PostgreSQL", e);
        }
    }

    @Override
    public String getDatabaseName() {
        return "PostgreSQL";
    }

    private void setFields(PreparedStatement statement, Submission submission) throws SQLException {
        statement.setString(1, submission.getStudentName());
        statement.setString(2, submission.getAssignmentTitle());
        statement.setString(3, submission.getContent());
        statement.setTimestamp(4, Timestamp.valueOf(submission.getSubmittedAt()));
        statement.setString(5, submission.getStatus().name());
        if (submission.getGrade() == null) {
            statement.setNull(6, Types.INTEGER);
        } else {
            statement.setInt(6, submission.getGrade());
        }
    }

    private Submission toSubmission(ResultSet rs) throws SQLException {
        int grade = rs.getInt("grade");
        Integer nullableGrade = rs.wasNull() ? null : grade;
        return new Submission(
                rs.getInt("id"),
                rs.getString("student_name"),
                rs.getString("assignment_title"),
                rs.getString("content"),
                rs.getTimestamp("submitted_at").toLocalDateTime(),
                SubmissionStatus.valueOf(rs.getString("status")),
                nullableGrade);
    }
}
