package com.example.mau_result_system;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AdminLoginActivity extends AppCompatActivity {

    Button btnBackAdminLogin, btnAdminLoginSubmit;
    EditText etAdminLoginUser, etAdminLoginPass;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        dbHelper = new DatabaseHelper(this);

        btnBackAdminLogin = findViewById(R.id.btnBackAdminLogin);
        etAdminLoginUser = findViewById(R.id.etAdminLoginUser);
        etAdminLoginPass = findViewById(R.id.etAdminLoginPass);
        btnAdminLoginSubmit = findViewById(R.id.btnAdminLoginSubmit);

        btnBackAdminLogin.setOnClickListener(v -> finish());

        btnAdminLoginSubmit.setOnClickListener(v -> {
            String user = etAdminLoginUser.getText().toString().trim();
            String pass = etAdminLoginPass.getText().toString().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show();
                return;
            }

            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor c = db.rawQuery(
                    "SELECT id FROM admin_table WHERE username=? AND password=?",
                    new String[]{user, pass}
            );

            if (c.moveToFirst()) {
                c.close();
                startActivity(new Intent(this, AdminDashboardActivity.class));
            } else {
                c.close();
                Toast.makeText(this, "Invalid Admin credentials", Toast.LENGTH_SHORT).show();
            }
        });
    }
}