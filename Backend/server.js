const express = require("express");
const mysql = require("mysql2/promise");
const bcrypt = require("bcrypt");
const cors = require("cors");

const app = express();
app.use(express.json());
app.use(cors());

const PORT = 3000;

// DATABASE CONNECTION
const pool = mysql.createPool({
    host: "localhost",
    user: "intescout",
    password: "intescout.123",
    database: "intescout",
    typeCast: function (field, next) {
        if (field.type === 'TINY' && field.length === 1) {
            return (field.string() === '1'); // Macht aus "1" -> true und "0" -> false
        }
        return next();
    }
});

// LOGIN
app.post("/login", async (req, res) => {

    const { username, password } = req.body;

    const [rows] = await pool.query(
        "SELECT * FROM users WHERE username = ?",
        [username]
    );

    if (rows.length === 0) {
        return res.json({ success: false });
    }

    const user = rows[0];

    const match = await bcrypt.compare(password, user.password);

    if (!match) {
        return res.json({ success: false });
    }

    res.json({
        success: true,
        user: {
            username: user.username
        }
    });
});

// STUDENTS LIST
app.get("/students", async (req, res) => {
    
    const [rows] = await pool.query("SELECT * FROM students");
    
    res.json(rows);
});

// STUDENT EXISTS
app.get("/students/:id/exists", async (req, res) => {

    const id = req.params.id;

    const [rows] = await pool.query(
        "SELECT id FROM students WHERE id = ?",
        [id]
    );

    res.json({
        id: id,
        exists: rows.length > 0
    });
});

// STUDENT CREATE
app.post("/students/:id", async (req, res) => {
    const id = req.params.id;

    await pool.query(
        "INSERT INTO students (id) VALUES (?)",
        [id]
    );

    res.status(201).send();
});

// STUDENT DELETE
app.delete("/students/:id", async (req, res) => {
    const id = req.params.id;

    await pool.query(
        "DELETE FROM students WHERE id = ?",
        [id]
    );

    res.status(204).send();
});

// AUTHORS LIST
app.get("/authors", async (req, res) => {

    const [rows] = await pool.query("SELECT * FROM authors");

    res.json(rows);
});

// AUTHORS SEARCH
app.get("/authors/search", async (req, res) => {

    const name = req.query.name;

    const [rows] = await pool.query(
        "SELECT * FROM authors WHERE name LIKE ?",
        [`%${name}%`]
    );

    res.json({
        query: name,
        count: rows.length,
        results: rows
    });
});

// AUTHOR CREATE
app.post("/authors", async (req, res) => {

    const { name, born, died, citizenship, education, knownFor, fields } = req.body;

    await pool.query(
        "INSERT INTO authors (name, born, died, citizenship, education, knownFor, fields) VALUES (?, ?, ?, ?, ?, ?, ?)",
        [name, born, died, citizenship, education, knownFor, fields]
    );

    res.status(201).send();
});

// DELETE AUTHOR
app.delete("/authors/:id", async (req, res) => {

    const id = req.params.id;

    const [result] = await pool.query(
        "DELETE FROM authors WHERE id = ?",
        [id]
    );

    if (result.affectedRows === 0) {
        return res.status(404).send();
    }

    res.status(204).send();
});

// ADMINS LIST
app.get("/admins", async (req, res) => {

    const [rows] = await pool.query(
        "SELECT username, admin FROM users"
    );

    res.json(rows);
});

// ADMIN CREATE
app.post("/admins", async (req, res) => {
    const { username, admin, password } = req.body;

    const hash = await bcrypt.hash(password, 10);

    await pool.query(
        "INSERT INTO users (username, password, admin) VALUES (?, ?, ?)",
        [username, hash, admin]
    );

    res.status(201).json({
        username,
        admin
    });
});

// ADMIN UPDATE
app.put("/admins/:username", async (req, res) => {

    const username = req.params.username;
    const { admin } = req.body;

    const [result] = await pool.query(
        "UPDATE users SET admin = ? WHERE username = ?",
        [admin, username]
    );

    if (result.affectedRows === 0) {
        return res.status(404).send();
    }

    res.json({
        username,
        admin
    });
});

// ADMIN DELETE
app.delete("/admins/:username", async (req, res) => {

    const username = req.params.username;

    const [result] = await pool.query(
        "DELETE FROM users WHERE username = ?",
        [username]
    );

    if (result.affectedRows === 0) {
        return res.status(404).send();
    }

    res.status(204).send();
});

// SERVER START
app.listen(PORT, () => {
    console.log("Server running on port " + PORT);
});