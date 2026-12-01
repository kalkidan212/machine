package com.example.mau_result_system;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class InstructorLoginActivity extends AppCompatActivity {

    Button btnBackInstructorLogin, btnInstructorLoginSubmit;
    EditText etInstructorLoginId, etInstructorLoginPass;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_instructor_login);

        dbHelper = new DatabaseHelper(this);

        btnBackInstructorLogin = findViewById(R.id.btnBackInstructorLogin);
        etInstructorLoginId = findViewById(R.id.etInstructorLoginId);
        etInstructorLoginPass = findViewById(R.id.etInstructorLoginPass);
        btnInstructorLoginSubmit = findViewById(R.id.btnInstructorLoginSubmit);

        btnBackInstructorLogin.setOnClickListener(v -> finish());

        btnInstructorLoginSubmit.setOnClickListener(v -> {
            String instId = etInstructorLoginId.getText().toString().trim();
            String pass = etInstructorLoginPass.getText().toString().trim();

            if (instId.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Please enter Instructor ID and Password", Toast.LENGTH_SHORT).show();
                return;
            }

            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor c = db.rawQuery(
                    "SELECT id FROM instructors_table WHERE instructor_id=? AND password=?",
                    new String[]{instId, pass}
            );

            if (c.moveToFirst()) {
                c.close();
                startActivity(new Intent(this, InstructorDashboardActivity.class));
            } else {
                c.close();
                Toast.makeText(this, "Invalid Instructor ID or Password", Toast.LENGTH_SHORT).show();
            }
        });
    }
}