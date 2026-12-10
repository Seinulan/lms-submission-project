use("lms");

db.submissions.drop();
db.counters.drop();

db.createCollection("submissions", {
  validator: {
    $jsonSchema: {
      bsonType: "object",
      required: ["id", "studentName", "assignmentTitle", "content", "submittedAt", "status"],
      properties: {
        id: { bsonType: "int", minimum: 1 },
        studentName: { bsonType: "string", minLength: 1, maxLength: 100 },
        assignmentTitle: { bsonType: "string", minLength: 1, maxLength: 150 },
        content: { bsonType: "string", minLength: 1 },
        submittedAt: { bsonType: "date" },
        status: { enum: ["SUBMITTED", "GRADED"] },
        grade: { bsonType: ["int", "null"], minimum: 0, maximum: 100 }
      }
    }
  }
});

db.submissions.createIndex({ id: 1 }, { unique: true });

db.submissions.insertMany([
  {
    id: NumberInt(1),
    studentName: "Alan Usseinov",
    assignmentTitle: "Assignment 1: Java Basics",
    content: "https://github.com/alan/java-basics",
    submittedAt: new Date("2026-11-10T14:30:00"),
    status: "GRADED",
    grade: NumberInt(92)
  },
  {
    id: NumberInt(2),
    studentName: "Dana Serikova",
    assignmentTitle: "Assignment 1: Java Basics",
    content: "Solutions to tasks 1-5 are in the attached file.",
    submittedAt: new Date("2026-11-11T09:15:00"),
    status: "SUBMITTED",
    grade: null
  },
  {
    id: NumberInt(3),
    studentName: "Timur Akhmetov",
    assignmentTitle: "Assignment 2: Web Service",
    content: "https://github.com/timur/web-service",
    submittedAt: new Date("2026-11-28T22:05:00"),
    status: "SUBMITTED",
    grade: null
  }
]);

db.counters.insertOne({ _id: "submissions", seq: NumberInt(3) });

db.submissions.find().sort({ id: 1 });
