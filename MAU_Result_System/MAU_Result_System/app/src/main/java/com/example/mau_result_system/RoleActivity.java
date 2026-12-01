package com.example.mau_result_system;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class RoleActivity extends AppCompatActivity {

    Button btnBackRole, btnRoleAdmin, btnRoleInstructor, btnRoleStudent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role);

        btnBackRole = findViewById(R.id.btnBackRole);
        btnRoleAdmin = findViewById(R.id.btnRoleAdmin);
        btnRoleInstructor = findViewById(R.id.btnRoleInstructor);
        btnRoleStudent = findViewById(R.id.btnRoleStudent);

        btnBackRole.setOnClickListener(v -> finish());

        btnRoleAdmin.setOnClickListener(v ->
                startActivity(new Intent(this, AdminLoginActivity.class)));

        btnRoleInstructor.setOnClickListener(v ->
                startActivity(new Intent(this, InstructorLoginActivity.class)));

        btnRoleStudent.setOnClickListener(v ->
                startActivity(new Intent(this, StudentActivity.class)));
    }
}