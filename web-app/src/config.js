const fs = require("fs");
const path = require("path");

const ENV_FILE = path.join(__dirname, "..", ".env");

if (fs.existsSync(ENV_FILE)) {
  process.loadEnvFile(ENV_FILE);
}

module.exports = {
  port: Number(process.env.PORT ?? 3000),

  database: {
    host: process.env.DB_HOST ?? "localhost",
    port: Number(process.env.DB_PORT ?? 5432),
    database: process.env.DB_NAME ?? "lms",
    user: process.env.DB_USER ?? "lectureuser",
    password: process.env.DB_PASSWORD ?? "lecturepassword",
  },
};
