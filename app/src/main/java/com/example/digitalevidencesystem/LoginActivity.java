package com.example.digitalevidencesystem;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.content.Intent;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends BaseActivity {

    EditText investigatorId, password;
    Button btnLogin, btnSignup;
    TextView loginMessage;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        db = new DatabaseHelper(this);

        investigatorId = findViewById(R.id.investigatorId);
        password = findViewById(R.id.password);
        btnLogin = findViewById(R.id.btnLogin);
        btnSignup = findViewById(R.id.btnSignup);
        loginMessage = findViewById(R.id.loginMessage);

        btnLogin.setOnClickListener(view -> validateLogin());
        btnSignup.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SigninActivity.class);
            startActivity(intent);
            finish(); // optional
        });
    }

    private void validateLogin() {

        String id = investigatorId.getText().toString().trim();
        String pass = generateHash(password.getText().toString().trim());

        if(id.isEmpty() || pass.isEmpty())
        {
            loginMessage.setText("Please enter Investigator ID and Password");
            loginMessage.setTextColor(Color.parseColor("#E53935"));
            return;
        }
        // Optional UX improvement
        loginMessage.setText("Checking...");
        loginMessage.setTextColor(Color.GRAY);

        db.checkLogin(id, pass, result -> {
            if (isFinishing()) return;

            if(result)
            {
                loginMessage.setText("!! Login Successfully, Welcome: " + id + " !!");
                loginMessage.setTextColor(Color.parseColor("#007506"));

                investigatorId.setText("");
                password.setText("");

                SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
                SharedPreferences.Editor editor = sp.edit();
                editor.putBoolean("isLoggedIn", true);
                editor.putString("investigatorId", id);

                // ✅ Add a session ID for this login
                String sessionId = "S_" + System.currentTimeMillis();
                editor.putString("sessionId", sessionId);
                editor.apply();

                new android.os.Handler().postDelayed(() -> {
                    Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                    intent.putExtra("INVESTIGATOR_ID", id);
                    startActivity(intent);
                    finish();
                },1500);
            }
            else
            {
                loginMessage.setText("!! Invalid Investigator ID or Password !!");
                loginMessage.setTextColor(Color.parseColor("#E53935"));
                password.setText("");
            }

        });
    }
}