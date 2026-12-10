const { pool } = require("./db");
const { ConflictError } = require("../../errors");

const COLUMNS = "id, student_name, assignment_title, content, submitted_at, status, grade";

async function findAll(status) {
  const result =
    status === undefined
      ? await pool.query(`SELECT ${COLUMNS} FROM submissions ORDER BY id`)
      : await pool.query(`SELECT ${COLUMNS} FROM submissions WHERE status = $1 ORDER BY id`, [status]);
  return result.rows;
}

async function findById(id) {
  const result = await pool.query(`SELECT ${COLUMNS} FROM submissions WHERE id = $1`, [id]);
  return result.rows[0] ?? null;
}

async function save({ student_name, assignment_title, content }) {
  const result = await pool.query(
    `INSERT INTO submissions (student_name, assignment_title, content)
     VALUES ($1, $2, $3)
     RETURNING ${COLUMNS}`,
    [student_name, assignment_title, content]
  );
  return result.rows[0];
}

async function update(id, { student_name, assignment_title, content }) {
  const result = await pool.query(
    `UPDATE submissions
     SET student_name = $1, assignment_title = $2, content = $3
     WHERE id = $4 AND status = 'SUBMITTED'
     RETURNING ${COLUMNS}`,
    [student_name, assignment_title, content, id]
  );
  return result.rows[0] ?? rejectIfGraded(id);
}

async function partialUpdate(id, fields) {
  const changesDetails = ["student_name", "assignment_title", "content"].some((field) => fields[field] !== undefined);

  const result = await pool.query(
    `UPDATE submissions
     SET student_name = COALESCE($1, student_name),
         assignment_title = COALESCE($2, assignment_title),
         content = COALESCE($3, content),
         grade = COALESCE($4, grade),
         status = CASE WHEN $4::integer IS NULL THEN status ELSE 'GRADED' END
     WHERE id = $5 AND (NOT $6::boolean OR status = 'SUBMITTED')
     RETURNING ${COLUMNS}`,
    [
      fields.student_name ?? null,
      fields.assignment_title ?? null,
      fields.content ?? null,
      fields.grade ?? null,
      id,
      changesDetails,
    ]
  );
  return result.rows[0] ?? rejectIfGraded(id);
}

async function deleteById(id) {
  const result = await pool.query("DELETE FROM submissions WHERE id = $1", [id]);
  return result.rowCount > 0;
}

async function rejectIfGraded(id) {
  if ((await findById(id)) === null) return null;
  throw new ConflictError(`Submission #${id} is already graded, its details cannot be changed`);
}

module.exports = { findAll, findById, save, update, partialUpdate, deleteById };
