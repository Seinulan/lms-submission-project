const express = require("express");
const path = require("path");
const config = require("./config");
const { ConflictError } = require("./errors");

const createSubmissionRoutes = require("./routes/submissions");
const submissionRepository = require("./repositories/postgresql/submissionRepository");
const { testConnection } = require("./repositories/postgresql/db");

const app = express();

app.use(express.json());
app.use(express.static(path.join(__dirname, "..", "public")));

app.use("/api/submissions", createSubmissionRoutes(submissionRepository));

app.use("/api", (req, res) => {
  res.status(404).json({ error: "Route not found" });
});

app.use((err, req, res, next) => {
  if (err.type === "entity.parse.failed") {
    return res.status(400).json({ error: "Invalid JSON" });
  }
  if (err instanceof ConflictError) {
    return res.status(409).json({ error: err.message });
  }
  console.error(err);
  res.status(500).json({ error: "Internal server error" });
});

app.listen(config.port, () => {
  console.log(`Server running on http://localhost:${config.port}`);
  testConnection();
});
