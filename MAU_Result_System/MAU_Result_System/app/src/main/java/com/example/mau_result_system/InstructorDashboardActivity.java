package com.example.mau_result_system;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class InstructorDashboardActivity extends AppCompatActivity {

    Button btnBackInstructor, btnSaveDeptCourse, btnCalculateGradeGpa, btnInsertResult, btnUpdateResult, btnDeleteResult, btnViewResults, btnDeleteComment;
    Spinner spInstructorYear;
    EditText etDeptName, etCourseName;
    EditText etResultRecordId, etResStudentName, etResStudentId, etQuiz, etAssignment, etMid, etFinal, etGpa, etGrade;
    EditText etDeleteCommentId;
    TextView tvSavedResultsList, tvCommentsList;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_instructor_dashboard);

        dbHelper = new DatabaseHelper(this);

        btnBackInstructor = findViewById(R.id.btnBackInstructor);
        spInstructorYear = findViewById(R.id.spInstructorYear);
        etDeptName = findViewById(R.id.etDeptName);
        etCourseName = findViewById(R.id.etCourseName);
        btnSaveDeptCourse = findViewById(R.id.btnSaveDeptCourse);

        etResultRecordId = findViewById(R.id.etResultRecordId);
        etResStudentName = findViewById(R.id.etResStudentName);
        etResStudentId = findViewById(R.id.etResStudentId);
        etQuiz = findViewById(R.id.etQuiz);
        etAssignment = findViewById(R.id.etAssignment);
        etMid = findViewById(R.id.etMid);
        etFinal = findViewById(R.id.etFinal);
        etGpa = findViewById(R.id.etGpa);
        etGrade = findViewById(R.id.etGrade);

        btnCalculateGradeGpa = findViewById(R.id.btnCalculateGradeGpa);
        btnInsertResult = findViewById(R.id.btnInsertResult);
        btnUpdateResult = findViewById(R.id.btnUpdateResult);
        btnDeleteResult = findViewById(R.id.btnDeleteResult);
        btnViewResults = findViewById(R.id.btnViewResults);

        tvSavedResultsList = findViewById(R.id.tvSavedResultsList);
        tvCommentsList = findViewById(R.id.tvCommentsList);
        etDeleteCommentId = findViewById(R.id.etDeleteCommentId);
        btnDeleteComment = findViewById(R.id.btnDeleteComment);

        btnBackInstructor.setOnClickListener(v -> finish());

        String[] years = {"1st Year", "2nd Year", "3rd Year", "4th Year"};
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, years);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spInstructorYear.setAdapter(yearAdapter);

        loadSavedResults();
        loadComments();

        btnCalculateGradeGpa.setOnClickListener(v -> calculateGradeAndGpa());

        btnViewResults.setOnClickListener(v -> {
            loadSavedResults();
            loadComments();
            Toast.makeText(this, "Results and comments refreshed", Toast.LENGTH_SHORT).show();
        });

        btnSaveDeptCourse.setOnClickListener(v -> {
            String year = spInstructorYear.getSelectedItem().toString();
            String dept = etDeptName.getText().toString().trim();
            String course = etCourseName.getText().toString().trim();

            if (dept.isEmpty() || course.isEmpty()) {
                Toast.makeText(this, "Enter both Department and Course", Toast.LENGTH_SHORT).show();
                return;
            }

            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues cvDept = new ContentValues();
            cvDept.put("dept_name", dept);
            cvDept.put("year_level", year);
            db.insert("departments_table", null, cvDept);

            ContentValues cvCourse = new ContentValues();
            cvCourse.put("dept_name", dept);
            cvCourse.put("year_level", year);
            cvCourse.put("course_name", course);
            db.insert("courses_table", null, cvCourse);

            Toast.makeText(this, "Department & Course saved!", Toast.LENGTH_SHORT).show();
        });

        btnInsertResult.setOnClickListener(v -> {
            if (!validateResultFields()) return;
            String year = spInstructorYear.getSelectedItem().toString();
            String dept = etDeptName.getText().toString().trim();
            String course = etCourseName.getText().toString().trim();
            String stuName = etResStudentName.getText().toString().trim();
            String stuId = etResStudentId.getText().toString().trim();
            double quiz = Double.parseDouble(etQuiz.getText().toString().trim());
            double assignment = Double.parseDouble(etAssignment.getText().toString().trim());
            double mid = Double.parseDouble(etMid.getText().toString().trim());
            double finalExam = Double.parseDouble(etFinal.getText().toString().trim());
            double gpa = Double.parseDouble(etGpa.getText().toString().trim());
            String grade = etGrade.getText().toString().trim();

            if (dbHelper.insertStudentResult(stuName, stuId, year, dept, course, quiz, assignment, mid, finalExam, gpa, grade)) {
                Toast.makeText(this, "Student result inserted!", Toast.LENGTH_SHORT).show();
                clearResultFields();
                loadSavedResults();
            } else {
                Toast.makeText(this, "Failed to insert result", Toast.LENGTH_SHORT).show();
            }
        });

        btnUpdateResult.setOnClickListener(v -> {
            String recIdStr = etResultRecordId.getText().toString().trim();
            if (recIdStr.isEmpty() || !validateResultFields()) {
                Toast.makeText(this, "Enter Result ID and all fields to update", Toast.LENGTH_SHORT).show();
                return;
            }

            int recId = Integer.parseInt(recIdStr);
            String year = spInstructorYear.getSelectedItem().toString();
            String dept = etDeptName.getText().toString().trim();
            String course = etCourseName.getText().toString().trim();
            String stuName = etResStudentName.getText().toString().trim();
            String stuId = etResStudentId.getText().toString().trim();
            double quiz = Double.parseDouble(etQuiz.getText().toString().trim());
            double assignment = Double.parseDouble(etAssignment.getText().toString().trim());
            double mid = Double.parseDouble(etMid.getText().toString().trim());
            double finalExam = Double.parseDouble(etFinal.getText().toString().trim());
            double gpa = Double.parseDouble(etGpa.getText().toString().trim());
            String grade = etGrade.getText().toString().trim();

            if (dbHelper.updateStudentResult(recId, stuName, stuId, year, dept, course, quiz, assignment, mid, finalExam, gpa, grade)) {
                Toast.makeText(this, "Student result updated!", Toast.LENGTH_SHORT).show();
                clearResultFields();
                loadSavedResults();
            } else {
                Toast.makeText(this, "Result ID not found", Toast.LENGTH_SHORT).show();
            }
        });

        btnDeleteResult.setOnClickListener(v -> {
            String recIdStr = etResultRecordId.getText().toString().trim();
            if (recIdStr.isEmpty()) {
                Toast.makeText(this, "Enter Result ID to delete", Toast.LENGTH_SHORT).show();
                return;
            }
            if (dbHelper.deleteStudentResult(Integer.parseInt(recIdStr))) {
                Toast.makeText(this, "Student result deleted!", Toast.LENGTH_SHORT).show();
                etResultRecordId.setText("");
                loadSavedResults();
            } else {
                Toast.makeText(this, "Result ID not found", Toast.LENGTH_SHORT).show();
            }
        });

        btnDeleteComment.setOnClickListener(v -> {
            String idStr = etDeleteCommentId.getText().toString().trim();
            if (idStr.isEmpty()) {
                Toast.makeText(this, "Enter Comment ID to delete", Toast.LENGTH_SHORT).show();
                return;
            }
            if (dbHelper.deleteComment(Integer.parseInt(idStr))) {
                Toast.makeText(this, "Comment deleted!", Toast.LENGTH_SHORT).show();
                etDeleteCommentId.setText("");
                loadComments();
            } else {
                Toast.makeText(this, "Comment ID not found", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void calculateGradeAndGpa() {
        if (etQuiz.getText().toString().trim().isEmpty()
                || etAssignment.getText().toString().trim().isEmpty()
                || etMid.getText().toString().trim().isEmpty()
                || etFinal.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Enter Quiz, Assignment, Mid, and Final scores first", Toast.LENGTH_SHORT).show();
            return;
        }

        double quiz = Double.parseDouble(etQuiz.getText().toString().trim());
        double assignment = Double.parseDouble(etAssignment.getText().toString().trim());
        double mid = Double.parseDouble(etMid.getText().toString().trim());
        double finalExam = Double.parseDouble(etFinal.getText().toString().trim());

        double total = quiz + assignment + mid + finalExam;
        String grade;
        double gpa;

        if (total >= 90) {
            grade = "A+";
            gpa = 4.0;
        } else if (total >= 85) {
            grade = "A";
            gpa = 4.0;
        } else if (total >= 80) {
            grade = "A-";
            gpa = 3.75;
        } else if (total >= 75) {
            grade = "B+";
            gpa = 3.5;
        } else if (total >= 70) {
            grade = "B";
            gpa = 3.0;
        } else if (total >= 65) {
            grade = "B-";
            gpa = 2.75;
        } else if (total >= 60) {
            grade = "C+";
            gpa = 2.5;
        } else if (total >= 50) {
            grade = "C";
            gpa = 2.0;
        } else if (total >= 40) {
            grade = "D";
            gpa = 1.0;
        } else {
            grade = "F";
            gpa = 0.0;
        }

        etGrade.setText(grade);
        etGpa.setText(String.format(Locale.US, "%.2f", gpa));
        Toast.makeText(this, "Total: " + total + " -> Grade: " + grade + ", GPA: " + gpa, Toast.LENGTH_SHORT).show();
    }

    private boolean validateResultFields() {
        if (etDeptName.getText().toString().trim().isEmpty()
                || etCourseName.getText().toString().trim().isEmpty()
                || etResStudentName.getText().toString().trim().isEmpty()
                || etResStudentId.getText().toString().trim().isEmpty()
                || etQuiz.getText().toString().trim().isEmpty()
                || etAssignment.getText().toString().trim().isEmpty()
                || etMid.getText().toString().trim().isEmpty()
                || etFinal.getText().toString().trim().isEmpty()
                || etGpa.getText().toString().trim().isEmpty()
                || etGrade.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Please fill all fields (or tap Calculate Grade & GPA)", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void clearResultFields() {
        etResultRecordId.setText("");
        etResStudentName.setText("");
        etResStudentId.setText("");
        etQuiz.setText("");
        etAssignment.setText("");
        etMid.setText("");
        etFinal.setText("");
        etGpa.setText("");
        etGrade.setText("");
    }

    private void loadSavedResults() {
        Cursor c = dbHelper.getAllStudentResults();
        StringBuilder sb = new StringBuilder();
        if (c.moveToFirst()) {
            do {
                int id = c.getInt(c.getColumnIndexOrThrow("id"));
                String name = c.getString(c.getColumnIndexOrThrow("student_name"));
                String stuId = c.getString(c.getColumnIndexOrThrow("student_id"));
                String year = c.getString(c.getColumnIndexOrThrow("year_level"));
                String dept = c.getString(c.getColumnIndexOrThrow("dept_name"));
                String course = c.getString(c.getColumnIndexOrThrow("course_name"));
                double gpa = c.getDouble(c.getColumnIndexOrThrow("gpa"));
                String grade = c.getString(c.getColumnIndexOrThrow("grade"));

                sb.append("ID: ").append(id)
                        .append(" | Student: ").append(name)
                        .append(" (ID: ").append(stuId).append(")\n")
                        .append(year).append(" | ").append(dept).append(" | ").append(course).append("\n")
                        .append("GPA: ").append(gpa).append(" | Grade: ").append(grade).append("\n\n");
            } while (c.moveToNext());
            tvSavedResultsList.setText(sb.toString().trim());
        } else {
            tvSavedResultsList.setText("No student results recorded yet.");
        }
        c.close();
    }

    private void loadComments() {
        Cursor c = dbHelper.getAllComments();
        StringBuilder sb = new StringBuilder();
        if (c.moveToFirst()) {
            do {
                int id = c.getInt(0);
                String stuName = c.getString(1);
                String stuId = c.getString(2);
                String course = c.getString(3);
                String comment = c.getString(4);

                sb.append("Comment ID: ").append(id)
                        .append(" | Student Name: ").append(stuName)
                        .append(" | Student ID: ").append(stuId).append("\n")
                        .append("Course: ").append(course).append("\n")
                        .append("Comment: ").append(comment).append("\n\n");
            } while (c.moveToNext());
            tvCommentsList.setText(sb.toString().trim());
        } else {
            tvCommentsList.setText("No student comments yet.");
        }
        c.close();
    }
}