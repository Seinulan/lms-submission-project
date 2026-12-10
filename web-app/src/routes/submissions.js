const express = require("express");
const { STATUSES, TEXT_LIMITS, parseId, isValidText, isValidGrade } = require("../validation");

const TEXT_FIELDS = Object.keys(TEXT_LIMITS);

function validateText(body, partial) {
  for (const field of TEXT_FIELDS) {
    if (partial && body[field] === undefined) continue;
    if (!isValidText(body[field], TEXT_LIMITS[field])) {
      return `${field} is required (text, at most ${TEXT_LIMITS[field]} characters)`;
    }
  }
  return null;
}

function readText(body) {
  const values = {};
  for (const field of TEXT_FIELDS) {
    if (body[field] !== undefined) values[field] = body[field].trim();
  }
  return values;
}

function createSubmissionRoutes(submissionRepository) {
  const router = express.Router();

  router.get("/", async (req, res) => {
    const { status } = req.query;
    if (status === undefined) {
      return res.json(await submissionRepository.findAll());
    }

    const normalized = String(status).toUpperCase();
    if (!STATUSES.includes(normalized)) {
      return res.status(400).json({ error: `status must be one of: ${STATUSES.join(", ")}` });
    }
    res.json(await submissionRepository.findAll(normalized));
  });

  router.get("/:id", async (req, res) => {
    const id = parseId(req.params.id);
    const submission = id === null ? null : await submissionRepository.findById(id);
    if (!submission) return res.status(404).json({ error: "Submission not found" });

    res.json(submission);
  });

  router.post("/", async (req, res) => {
    const body = req.body ?? {};
    const error = validateText(body, false);
    if (error) return res.status(400).json({ error });

    const submission = await submissionRepository.save(readText(body));
    res.status(201).json(submission);
  });

  router.put("/:id", async (req, res) => {
    const id = parseId(req.params.id);
    if (id === null) return res.status(404).json({ error: "Submission not found" });

    const body = req.body ?? {};
    const error = validateText(body, false);
    if (error) return res.status(400).json({ error });

    const submission = await submissionRepository.update(id, readText(body));
    if (!submission) return res.status(404).json({ error: "Submission not found" });

    res.json(submission);
  });

  router.patch("/:id", async (req, res) => {
    const id = parseId(req.params.id);
    if (id === null) return res.status(404).json({ error: "Submission not found" });

    const body = req.body ?? {};
    const hasChanges = [...TEXT_FIELDS, "grade"].some((field) => body[field] !== undefined);
    if (!hasChanges) {
      return res.status(400).json({ error: "Nothing to update: send student_name, assignment_title, content or grade" });
    }

    const error = validateText(body, true);
    if (error) return res.status(400).json({ error });
    if (body.grade !== undefined && !isValidGrade(body.grade)) {
      return res.status(400).json({ error: "grade must be a whole number from 0 to 100" });
    }

    const fields = { ...readText(body), grade: body.grade };
    const submission = await submissionRepository.partialUpdate(id, fields);
    if (!submission) return res.status(404).json({ error: "Submission not found" });

    res.json(submission);
  });

  router.delete("/:id", async (req, res) => {
    const id = parseId(req.params.id);
    const deleted = id !== null && (await submissionRepository.deleteById(id));
    if (!deleted) return res.status(404).json({ error: "Submission not found" });

    res.status(204).end();
  });

  return router;
}

module.exports = createSubmissionRoutes;
