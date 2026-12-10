package cc.ku.ict.lms.repository;

import cc.ku.ict.lms.model.Submission;
import cc.ku.ict.lms.model.SubmissionStatus;
import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import org.bson.Document;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class SubmissionMongodbImplementation implements ISubmissionRepository {

    private final MongoClient mongoClient;
    private final MongoCollection<Document> submissions;
    private final MongoCollection<Document> counters;

    public SubmissionMongodbImplementation(String connectionString, String databaseName) {
        mongoClient = MongoClients.create(connectionString);
        MongoDatabase database = mongoClient.getDatabase(databaseName);
        submissions = database.getCollection("submissions");
        counters = database.getCollection("counters");
    }

    @Override
    public Submission save(Submission submission) {
        try {
            submission.setId(nextId());
            submissions.insertOne(toDocument(submission));
            return submission;
        } catch (MongoException e) {
            throw new RepositoryException("Could not save the submission in MongoDB", e);
        }
    }

    @Override
    public Optional<Submission> findById(int id) {
        try {
            Document document = submissions.find(Filters.eq("id", id)).first();
            return Optional.ofNullable(document).map(this::toSubmission);
        } catch (MongoException e) {
            throw new RepositoryException("Could not read the submission from MongoDB", e);
        }
    }

    @Override
    public List<Submission> findAll() {
        try {
            List<Submission> result = new ArrayList<>();
            for (Document document : submissions.find().sort(Sorts.ascending("id"))) {
                result.add(toSubmission(document));
            }
            return result;
        } catch (MongoException e) {
            throw new RepositoryException("Could not read submissions from MongoDB", e);
        }
    }

    @Override
    public boolean update(Submission submission) {
        try {
            return submissions.replaceOne(Filters.eq("id", submission.getId()), toDocument(submission))
                    .getMatchedCount() > 0;
        } catch (MongoException e) {
            throw new RepositoryException("Could not update the submission in MongoDB", e);
        }
    }

    @Override
    public boolean deleteById(int id) {
        try {
            return submissions.deleteOne(Filters.eq("id", id)).getDeletedCount() > 0;
        } catch (MongoException e) {
            throw new RepositoryException("Could not delete the submission from MongoDB", e);
        }
    }

    @Override
    public String getDatabaseName() {
        return "MongoDB";
    }

    @Override
    public void close() {
        mongoClient.close();
    }

    private int nextId() {
        Document counter = counters.findOneAndUpdate(
                Filters.eq("_id", "submissions"),
                Updates.inc("seq", 1),
                new FindOneAndUpdateOptions().upsert(true).returnDocument(ReturnDocument.AFTER));
        return ((Number) counter.get("seq")).intValue();
    }

    private Document toDocument(Submission submission) {
        Date submittedAt = Date.from(submission.getSubmittedAt().atZone(ZoneId.systemDefault()).toInstant());
        return new Document("id", submission.getId())
                .append("studentName", submission.getStudentName())
                .append("assignmentTitle", submission.getAssignmentTitle())
                .append("content", submission.getContent())
                .append("submittedAt", submittedAt)
                .append("status", submission.getStatus().name())
                .append("grade", submission.getGrade());
    }

    private Submission toSubmission(Document document) {
        Object grade = document.get("grade");
        LocalDateTime submittedAt = LocalDateTime.ofInstant(
                document.getDate("submittedAt").toInstant(), ZoneId.systemDefault());
        return new Submission(
                ((Number) document.get("id")).intValue(),
                document.getString("studentName"),
                document.getString("assignmentTitle"),
                document.getString("content"),
                submittedAt,
                SubmissionStatus.valueOf(document.getString("status")),
                grade == null ? null : ((Number) grade).intValue());
    }
}
