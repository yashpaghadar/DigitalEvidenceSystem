package com.example.digitalevidencesystem;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.content.Intent;
import android.widget.TextView;

public class LoginActivity extends BaseActivity {

    EditText investigatorId, password;
    Button btnLogin, btnSignup;
    TextView loginMessage;
    DatabaseHelper db;
    LoadingDialog loadingDialog;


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
        loadingDialog = new LoadingDialog(this);

        btnLogin.setOnClickListener(view -> validateLogin());
        btnSignup.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SigninActivity.class);
            startActivity(intent);
            finish(); // optional
        });
    }

    private void validateLogin() {
        loadingDialog.show("Check id & Password ...");
        loadingDialog.setExtraText("Please do not close the app");

        String id = investigatorId.getText().toString().trim();
        String pass = generateHash(password.getText().toString().trim());

        if(id.isEmpty() || pass.isEmpty())
        {
            loginMessage.setText("Please enter Investigator ID and Password");
            loginMessage.setTextColor(Color.parseColor("#E53935"));
            loadingDialog.dismiss();
            return;
        }
        // Optional UX improvement
        loginMessage.setText("Checking...");
        loginMessage.setTextColor(Color.GRAY);

        db.checkLogin(id, pass, (result, role) -> {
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
                editor.putString("role", role); // ✅ STORE ROLE

                String sessionId = "S_" + System.currentTimeMillis();
                editor.putString("sessionId", sessionId);
                editor.apply();

                new android.os.Handler().postDelayed(() -> {

                    Intent intent;

                    if(role != null && role.equals("admin")){
                        intent = new Intent(LoginActivity.this, DashboardActivity.class);
                    } else {
                        intent = new Intent(LoginActivity.this, DashboardActivity.class);
                    }

                    intent.putExtra("INVESTIGATOR_ID", id);
                    intent.putExtra("ROLE", role);

                    startActivity(intent);
                    finish();
                    loadingDialog.dismiss();

                },2000);
            }
            else
            {
                loginMessage.setText("!! Invalid Investigator ID or Password !!");
                loginMessage.setTextColor(Color.parseColor("#E53935"));
                password.setText("");
                loadingDialog.dismiss();
            }


        });
    }
}