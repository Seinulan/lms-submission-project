let editingId = null;

const form = document.getElementById("submission-form");
const list = document.getElementById("submission-list");
const statusFilter = document.getElementById("status-filter");

function showMessage(text, isError = false) {
  const message = document.getElementById("message");
  message.textContent = text;
  message.classList.toggle("error", isError);
}

async function api(method, url, body) {
  const options = { method };
  if (body !== undefined) {
    options.headers = { "Content-Type": "application/json" };
    options.body = JSON.stringify(body);
  }

  const response = await fetch(url, options);
  if (response.status === 204) return null;

  const data = await response.json();
  if (!response.ok) {
    throw new Error(`${data.error} (HTTP ${response.status})`);
  }
  return data;
}

function formatDate(value) {
  return new Date(value).toLocaleString("en-GB", { dateStyle: "short", timeStyle: "short" });
}

function createCell(content, className) {
  const cell = document.createElement("td");
  if (className) cell.className = className;
  if (content instanceof Node) {
    cell.append(content);
  } else {
    cell.textContent = content ?? "";
  }
  return cell;
}

function createButton(label, action, id, className) {
  const button = document.createElement("button");
  button.type = "button";
  button.textContent = label;
  button.dataset.action = action;
  button.dataset.id = id;
  if (className) button.className = className;
  return button;
}

function createContent(text) {
  if (!/^https?:\/\/\S+$/i.test(text)) return text;

  const link = document.createElement("a");
  link.href = text;
  link.target = "_blank";
  link.rel = "noopener noreferrer";
  link.textContent = text;
  return link;
}

function createStatusBadge(status) {
  const badge = document.createElement("span");
  badge.className = `badge ${status.toLowerCase()}`;
  badge.textContent = status === "GRADED" ? "Graded" : "Submitted";
  return badge;
}

function createGradeBox(submission) {
  const box = document.createElement("div");
  box.className = "grade-box";

  const input = document.createElement("input");
  input.type = "number";
  input.min = 0;
  input.max = 100;
  input.placeholder = "0-100";
  input.value = submission.grade ?? "";
  input.id = `grade-${submission.id}`;
  input.setAttribute("aria-label", `Grade for submission ${submission.id}`);

  box.append(input, createButton(submission.grade === null ? "Grade" : "Regrade", "grade", submission.id));
  return box;
}

function renderSubmissions(submissions) {
  const rows = submissions.map((submission) => {
    const row = document.createElement("tr");

    const editButton = createButton("Edit", "edit", submission.id);
    if (submission.status === "GRADED") {
      editButton.disabled = true;
      editButton.title = "Graded submissions cannot be edited";
    }

    const actions = createCell(null, "actions");
    actions.append(editButton, createButton("Delete", "delete", submission.id, "danger"));

    row.append(
      createCell(submission.id),
      createCell(submission.student_name),
      createCell(submission.assignment_title),
      createCell(createContent(submission.content), "content"),
      createCell(formatDate(submission.submitted_at), "date"),
      createCell(createStatusBadge(submission.status)),
      createCell(createGradeBox(submission)),
      actions
    );
    return row;
  });

  list.replaceChildren(...rows);
  document.getElementById("empty").hidden = submissions.length > 0;
}

async function loadSubmissions() {
  const status = statusFilter.value;
  const url = status ? `/api/submissions?status=${encodeURIComponent(status)}` : "/api/submissions";
  renderSubmissions(await api("GET", url));
}

function resetForm() {
  editingId = null;
  form.reset();
  document.getElementById("form-title").textContent = "Submit work";
  document.getElementById("form-submit").textContent = "Submit";
  document.getElementById("form-cancel").hidden = true;
}

async function startEditing(id) {
  const submission = await api("GET", `/api/submissions/${id}`);
  editingId = submission.id;
  document.getElementById("student-name").value = submission.student_name;
  document.getElementById("assignment-title").value = submission.assignment_title;
  document.getElementById("content").value = submission.content;
  document.getElementById("form-title").textContent = `Edit submission #${submission.id}`;
  document.getElementById("form-submit").textContent = "Save changes";
  document.getElementById("form-cancel").hidden = false;
  form.scrollIntoView({ behavior: "smooth" });
  showMessage(`Editing submission #${submission.id}.`);
}

async function gradeSubmission(id) {
  const input = document.getElementById(`grade-${id}`);
  if (input.value.trim() === "") {
    showMessage("Enter a grade from 0 to 100 first.", true);
    return;
  }

  const graded = await api("PATCH", `/api/submissions/${id}`, { grade: Number(input.value) });
  if (editingId === graded.id) resetForm();
  showMessage(`Submission #${graded.id} graded: ${graded.grade}/100.`);
  await loadSubmissions();
}

async function deleteSubmission(id) {
  if (!confirm(`Delete submission #${id}?`)) return;

  await api("DELETE", `/api/submissions/${id}`);
  if (editingId === Number(id)) resetForm();
  showMessage(`Submission #${id} deleted.`);
  await loadSubmissions();
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();

  const data = {
    student_name: document.getElementById("student-name").value,
    assignment_title: document.getElementById("assignment-title").value,
    content: document.getElementById("content").value,
  };

  try {
    if (editingId === null) {
      const created = await api("POST", "/api/submissions", data);
      showMessage(`Submission #${created.id} created.`);
    } else {
      const updated = await api("PUT", `/api/submissions/${editingId}`, data);
      showMessage(`Submission #${updated.id} saved.`);
    }
    resetForm();
    await loadSubmissions();
  } catch (err) {
    showMessage(err.message, true);
  }
});

document.getElementById("form-cancel").addEventListener("click", () => {
  resetForm();
  showMessage("Editing cancelled.");
});

list.addEventListener("click", async (event) => {
  const button = event.target.closest("button[data-action]");
  if (!button) return;

  const { action, id } = button.dataset;
  try {
    if (action === "edit") await startEditing(id);
    if (action === "grade") await gradeSubmission(id);
    if (action === "delete") await deleteSubmission(id);
  } catch (err) {
    showMessage(err.message, true);
  }
});

statusFilter.addEventListener("change", () => {
  loadSubmissions().catch((err) => showMessage(err.message, true));
});

loadSubmissions()
  .then(() => showMessage("Ready."))
  .catch((err) => showMessage(err.message, true));
