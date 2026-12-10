const MAX_INTEGER = 2147483647;

const STATUSES = ["SUBMITTED", "GRADED"];

const TEXT_LIMITS = {
  student_name: 100,
  assignment_title: 150,
  content: 5000,
};

const parseId = (value) => (/^\d+$/.test(value) && Number(value) <= MAX_INTEGER ? Number(value) : null);

const isValidText = (value, maxLength) =>
  typeof value === "string" && value.trim() !== "" && value.trim().length <= maxLength;

const isValidGrade = (value) => Number.isInteger(value) && value >= 0 && value <= 100;

module.exports = { STATUSES, TEXT_LIMITS, parseId, isValidText, isValidGrade };
