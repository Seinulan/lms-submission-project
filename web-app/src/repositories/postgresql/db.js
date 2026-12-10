const { Pool } = require("pg");
const config = require("../../config");

const pool = new Pool(config.database);

pool.on("error", (err) => console.error("Unexpected PostgreSQL pool error:", err.message));

async function testConnection() {
  try {
    await pool.query("SELECT 1");
    console.log(`Connected to PostgreSQL database "${config.database.database}" as user "${config.database.user}"`);
  } catch (err) {
    console.error(`Cannot connect to PostgreSQL: ${err.message}`);
    console.error("Check DB_USER, DB_PASSWORD, DB_PORT and DB_NAME in the .env file.");
  }
}

module.exports = { pool, testConnection };
