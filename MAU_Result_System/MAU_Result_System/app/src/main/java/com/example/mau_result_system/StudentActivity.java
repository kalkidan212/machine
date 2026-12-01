package com.example.mau_result_system;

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

import java.util.ArrayList;
import java.util.List;

public class StudentActivity extends AppCompatActivity {

    EditText etStuName, etStuIdPassword, etStudentComment;
    Spinner spStuYear, spStuDepartment, spStuCourse;
    Button btnViewResult, btnSendComment, btnBackStudent;
    TextView tvResultDisplay;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student);

        dbHelper = new DatabaseHelper(this);

        btnBackStudent = findViewById(R.id.btnBackStudent);
        etStuName = findViewById(R.id.etStuName);
        etStuIdPassword = findViewById(R.id.etStuIdPassword);
        etStudentComment = findViewById(R.id.etStudentComment);
        spStuYear = findViewById(R.id.spStuYear);
        spStuDepartment = findViewById(R.id.spStuDepartment);
        spStuCourse = findViewById(R.id.spStuCourse);
        btnViewResult = findViewById(R.id.btnViewResult);
        btnSendComment = findViewById(R.id.btnSendComment);
        tvResultDisplay = findViewById(R.id.tvResultDisplay);

        btnBackStudent.setOnClickListener(v -> finish());

        String[] years = {"1st Year", "2nd Year", "3rd Year", "4th Year"};
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, years);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStuYear.setAdapter(yearAdapter);

        loadDepartmentsAndCourses();

        btnViewResult.setOnClickListener(v -> viewStudentResult());

        btnSendComment.setOnClickListener(v -> {
            String name = etStuName.getText().toString().trim();
            String stuId = etStuIdPassword.getText().toString().trim();
            String course = spStuCourse.getSelectedItem() != null ? spStuCourse.getSelectedItem().toString() : "General";
            String comment = etStudentComment.getText().toString().trim();

            if (name.isEmpty() || stuId.isEmpty() || comment.isEmpty()) {
                Toast.makeText(this, "Please enter Student Name, Student ID, and Comment", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean saved = dbHelper.insertComment(name, stuId, course, comment);
            if (saved) {
                Toast.makeText(this, "Comment sent successfully!", Toast.LENGTH_SHORT).show();
                etStudentComment.setText("");
            } else {
                Toast.makeText(this, "Failed to send comment", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadDepartmentsAndCourses() {
        List<String> deptList = new ArrayList<>();
        List<String> courseList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cDept = db.rawQuery("SELECT DISTINCT dept_name FROM departments_table", null);
        if (cDept.moveToFirst()) {
            do {
                deptList.add(cDept.getString(0));
            } while (cDept.moveToNext());
        }
        cDept.close();
        if (deptList.isEmpty()) {
            deptList.add("Software Engineering");
            deptList.add("Computer Science");
            deptList.add("Information Systems");
        }

        Cursor cCourse = db.rawQuery("SELECT DISTINCT course_name FROM courses_table", null);
        if (cCourse.moveToFirst()) {
            do {
                courseList.add(cCourse.getString(0));
            } while (cCourse.moveToNext());
        }
        cCourse.close();
        if (courseList.isEmpty()) {
            courseList.add("Mobile Application Development");
            courseList.add("Database Systems");
        }

        ArrayAdapter<String> deptAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, deptList);
        deptAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStuDepartment.setAdapter(deptAdapter);

        ArrayAdapter<String> courseAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, courseList);
        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStuCourse.setAdapter(courseAdapter);
    }

    private void viewStudentResult() {
        String name = etStuName.getText().toString().trim();
        String stuId = etStuIdPassword.getText().toString().trim();
        String year = spStuYear.getSelectedItem().toString();
        String dept = spStuDepartment.getSelectedItem().toString();
        String course = spStuCourse.getSelectedItem().toString();

        if (name.isEmpty() || stuId.isEmpty()) {
            tvResultDisplay.setText("Please enter both Student Name and Student ID.");
            return;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM results_table WHERE LOWER(student_name)=LOWER(?) AND student_id=? AND year_level=? AND dept_name=? AND course_name=?",
                new String[]{name, stuId, year, dept, course}
        );

        if (cursor.moveToFirst()) {
            double quiz = cursor.getDouble(cursor.getColumnIndexOrThrow("quiz"));
            double assignment = cursor.getDouble(cursor.getColumnIndexOrThrow("assignment"));
            double mid = cursor.getDouble(cursor.getColumnIndexOrThrow("mid"));
            double finalExam = cursor.getDouble(cursor.getColumnIndexOrThrow("final_exam"));
            double gpa = cursor.getDouble(cursor.getColumnIndexOrThrow("gpa"));
            String grade = cursor.getString(cursor.getColumnIndexOrThrow("grade"));

            String report = "Student: " + name + " (" + stuId + ")\n" +
                    "Year: " + year + " | Dept: " + dept + "\n" +
                    "Course: " + course + "\n" +
                    "-----------------------------\n" +
                    "Quiz: " + quiz + "\n" +
                    "Assignment: " + assignment + "\n" +
                    "Mid Exam: " + mid + "\n" +
                    "Final Exam: " + finalExam + "\n" +
                    "GPA: " + gpa + " | Grade: " + grade;
            tvResultDisplay.setText(report);
        } else {
            tvResultDisplay.setText("No matching result found. Please check Student Name, ID, Year, Department, and Course.");
        }
        cursor.close();
    }
}