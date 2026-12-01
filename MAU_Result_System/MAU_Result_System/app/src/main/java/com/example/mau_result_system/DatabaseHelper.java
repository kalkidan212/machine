package com.example.mau_result_system;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "mau_result_system.db";
    public static final int DB_VERSION = 3;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS admin_table (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "username TEXT UNIQUE," +
                "password TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS instructors_table (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT," +
                "instructor_id TEXT UNIQUE," +
                "password TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS departments_table (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "dept_name TEXT," +
                "year_level TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS courses_table (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "dept_name TEXT," +
                "year_level TEXT," +
                "course_name TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS results_table (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "student_name TEXT," +
                "student_id TEXT," +
                "year_level TEXT," +
                "dept_name TEXT," +
                "course_name TEXT," +
                "quiz REAL," +
                "assignment REAL," +
                "mid REAL," +
                "final_exam REAL," +
                "gpa REAL," +
                "grade TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS comments_table (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "student_name TEXT," +
                "student_id TEXT," +
                "course_name TEXT," +
                "comment_text TEXT)");

        db.execSQL("INSERT OR IGNORE INTO admin_table (username, password) VALUES ('admin', '1234')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS admin_table");
        db.execSQL("DROP TABLE IF EXISTS instructors_table");
        db.execSQL("DROP TABLE IF EXISTS departments_table");
        db.execSQL("DROP TABLE IF EXISTS courses_table");
        db.execSQL("DROP TABLE IF EXISTS results_table");
        db.execSQL("DROP TABLE IF EXISTS comments_table");
        onCreate(db);
    }

    // --- Admin Instructor CRUD ---
    public boolean insertInstructor(String name, String instructorId, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name.trim());
        cv.put("instructor_id", instructorId.trim());
        cv.put("password", password.trim());
        long res = db.insertWithOnConflict("instructors_table", null, cv, SQLiteDatabase.CONFLICT_IGNORE);
        return res != -1;
    }

    public boolean updateInstructor(int id, String name, String instructorId, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name.trim());
        cv.put("instructor_id", instructorId.trim());
        cv.put("password", password.trim());
        return db.update("instructors_table", cv, "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean deleteInstructor(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("instructors_table", "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    public Cursor getAllInstructors() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT id, name, instructor_id, password FROM instructors_table ORDER BY id ASC", null);
    }

    // --- Instructor Student Result CRUD ---
    public boolean insertStudentResult(String studentName, String studentId, String yearLevel,
                                       String deptName, String courseName, double quiz,
                                       double assignment, double mid, double finalExam,
                                       double gpa, String grade) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("student_name", studentName.trim());
        cv.put("student_id", studentId.trim());
        cv.put("year_level", yearLevel.trim());
        cv.put("dept_name", deptName.trim());
        cv.put("course_name", courseName.trim());
        cv.put("quiz", quiz);
        cv.put("assignment", assignment);
        cv.put("mid", mid);
        cv.put("final_exam", finalExam);
        cv.put("gpa", gpa);
        cv.put("grade", grade.trim());
        return db.insert("results_table", null, cv) != -1;
    }

    public boolean updateStudentResult(int id, String studentName, String studentId, String yearLevel,
                                       String deptName, String courseName, double quiz,
                                       double assignment, double mid, double finalExam,
                                       double gpa, String grade) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("student_name", studentName.trim());
        cv.put("student_id", studentId.trim());
        cv.put("year_level", yearLevel.trim());
        cv.put("dept_name", deptName.trim());
        cv.put("course_name", courseName.trim());
        cv.put("quiz", quiz);
        cv.put("assignment", assignment);
        cv.put("mid", mid);
        cv.put("final_exam", finalExam);
        cv.put("gpa", gpa);
        cv.put("grade", grade.trim());
        return db.update("results_table", cv, "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean deleteStudentResult(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("results_table", "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    public Cursor getAllStudentResults() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM results_table ORDER BY id ASC", null);
    }

    // --- Student Comments (with Student Name + Student ID) ---
    public boolean insertComment(String studentName, String studentId, String courseName, String commentText) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("student_name", studentName.trim());
        cv.put("student_id", studentId.trim());
        cv.put("course_name", courseName.trim());
        cv.put("comment_text", commentText.trim());
        return db.insert("comments_table", null, cv) != -1;
    }

    public Cursor getAllComments() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT id, student_name, student_id, course_name, comment_text FROM comments_table ORDER BY id DESC", null);
    }

    public boolean deleteComment(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("comments_table", "id=?", new String[]{String.valueOf(id)}) > 0;
    }
}