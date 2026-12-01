package com.example.mau_result_system;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends AppCompatActivity {

    Button btnBackAdmin, btnSaveAdminCreds, btnInsertInstructor, btnUpdateInstructor, btnDeleteInstructor, btnViewInstructors;
    EditText etAdminName, etNewAdminPassword;
    EditText etInstructorRowId, etInstructorName, etInstructorId, etInstructorPassword;
    TextView tvInstructorsList;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        dbHelper = new DatabaseHelper(this);

        btnBackAdmin = findViewById(R.id.btnBackAdmin);
        etAdminName = findViewById(R.id.etAdminName);
        etNewAdminPassword = findViewById(R.id.etNewAdminPassword);
        btnSaveAdminCreds = findViewById(R.id.btnSaveAdminCreds);

        etInstructorRowId = findViewById(R.id.etInstructorRowId);
        etInstructorName = findViewById(R.id.etInstructorName);
        etInstructorId = findViewById(R.id.etInstructorId);
        etInstructorPassword = findViewById(R.id.etInstructorPassword);

        btnInsertInstructor = findViewById(R.id.btnInsertInstructor);
        btnUpdateInstructor = findViewById(R.id.btnUpdateInstructor);
        btnDeleteInstructor = findViewById(R.id.btnDeleteInstructor);
        btnViewInstructors = findViewById(R.id.btnViewInstructors);
        tvInstructorsList = findViewById(R.id.tvInstructorsList);

        btnBackAdmin.setOnClickListener(v -> finish());

        loadInstructors();

        btnViewInstructors.setOnClickListener(v -> {
            loadInstructors();
            Toast.makeText(this, "Instructors list refreshed", Toast.LENGTH_SHORT).show();
        });

        btnSaveAdminCreds.setOnClickListener(v -> {
            String username = etAdminName.getText().toString().trim();
            String newPass = etNewAdminPassword.getText().toString().trim();
            if (username.isEmpty() || newPass.isEmpty()) {
                Toast.makeText(this, "Enter Admin username and new password", Toast.LENGTH_SHORT).show();
                return;
            }
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("username", username);
            cv.put("password", newPass);
            int updated = db.update("admin_table", cv, "id=1", null);
            if (updated == 0) {
                db.insert("admin_table", null, cv);
            }
            Toast.makeText(this, "Admin credentials updated!", Toast.LENGTH_SHORT).show();
            etNewAdminPassword.setText("");
        });

        btnInsertInstructor.setOnClickListener(v -> {
            String name = etInstructorName.getText().toString().trim();
            String instId = etInstructorId.getText().toString().trim();
            String pass = etInstructorPassword.getText().toString().trim();

            if (name.isEmpty() || instId.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Fill Instructor Name, ID, and Password", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dbHelper.insertInstructor(name, instId, pass)) {
                Toast.makeText(this, "Instructor inserted!", Toast.LENGTH_SHORT).show();
                clearInstructorInputs();
                loadInstructors();
            } else {
                Toast.makeText(this, "Instructor ID already exists", Toast.LENGTH_SHORT).show();
            }
        });

        btnUpdateInstructor.setOnClickListener(v -> {
            String rowIdStr = etInstructorRowId.getText().toString().trim();
            String name = etInstructorName.getText().toString().trim();
            String instId = etInstructorId.getText().toString().trim();
            String pass = etInstructorPassword.getText().toString().trim();

            if (rowIdStr.isEmpty() || name.isEmpty() || instId.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Enter Record ID and all Instructor fields to update", Toast.LENGTH_SHORT).show();
                return;
            }

            int rowId = Integer.parseInt(rowIdStr);
            if (dbHelper.updateInstructor(rowId, name, instId, pass)) {
                Toast.makeText(this, "Instructor updated!", Toast.LENGTH_SHORT).show();
                clearInstructorInputs();
                loadInstructors();
            } else {
                Toast.makeText(this, "Record ID not found or duplicate Instructor ID", Toast.LENGTH_SHORT).show();
            }
        });

        btnDeleteInstructor.setOnClickListener(v -> {
            String rowIdStr = etInstructorRowId.getText().toString().trim();
            if (rowIdStr.isEmpty()) {
                Toast.makeText(this, "Enter Record ID to delete", Toast.LENGTH_SHORT).show();
                return;
            }
            int rowId = Integer.parseInt(rowIdStr);
            if (dbHelper.deleteInstructor(rowId)) {
                Toast.makeText(this, "Instructor deleted!", Toast.LENGTH_SHORT).show();
                etInstructorRowId.setText("");
                loadInstructors();
            } else {
                Toast.makeText(this, "Record ID not found", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void clearInstructorInputs() {
        etInstructorRowId.setText("");
        etInstructorName.setText("");
        etInstructorId.setText("");
        etInstructorPassword.setText("");
    }

    private void loadInstructors() {
        Cursor c = dbHelper.getAllInstructors();
        StringBuilder sb = new StringBuilder();
        if (c.moveToFirst()) {
            do {
                int id = c.getInt(0);
                String name = c.getString(1);
                String instId = c.getString(2);
                String pass = c.getString(3);
                sb.append("ID: ").append(id)
                        .append(" | Name: ").append(name)
                        .append(" | Inst ID: ").append(instId)
                        .append(" | Pass: ").append(pass).append("\n\n");
            } while (c.moveToNext());
            tvInstructorsList.setText(sb.toString().trim());
        } else {
            tvInstructorsList.setText("No instructors registered yet.");
        }
        c.close();
    }
}