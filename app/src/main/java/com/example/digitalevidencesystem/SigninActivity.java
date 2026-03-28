package com.example.digitalevidencesystem;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;


public class SigninActivity extends BaseActivity {

    EditText etInvestigatorId, etEmail, etPassword, etConfirmPassword, etMobile;
    Button btnSubmit, btnReset;
    TextView txtStatus;

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signin);

        etInvestigatorId = findViewById(R.id.investigatorId);
        etEmail = findViewById(R.id.email);
        etPassword = findViewById(R.id.password);
        etMobile = findViewById(R.id.mobile);
        etConfirmPassword = findViewById(R.id.confirmPassword);

        btnSubmit = findViewById(R.id.btnSubmit);
        btnReset = findViewById(R.id.btnReset);

        txtStatus = findViewById(R.id.signupMessage);

        db = new DatabaseHelper(this);

        btnSubmit.setOnClickListener(v -> {

            String id = etInvestigatorId.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String pass = generateHash(etPassword.getText().toString().trim());
            String confirm = generateHash(etConfirmPassword.getText().toString().trim());
            String mobile = etMobile.getText().toString().trim();
            if(id.isEmpty() || email.isEmpty() || pass.isEmpty() || confirm.isEmpty() || mobile.isEmpty())
            {
                txtStatus.setText("Please fill all fields");
                return;
            }

            if(!pass.equals(confirm))
            {
                txtStatus.setText("Passwords do not match");
                return;
            }
            if (!mobile.matches("^[6-9][0-9]{9}$")) {
                txtStatus.setText("Mobile number must be 10 digits");
                return;
            }

            // Check if Investigator ID already exists
            db.checkInvestigatorId(id, exists -> {
                if (exists) {
                    txtStatus.setText("Investigator ID already used");
                    etInvestigatorId.setText("");
                    return;
                }

                db.insertUser(id, email, mobile, pass, result -> {

                    if (result) {
                        txtStatus.setText("Account Created Successfully");
                        txtStatus.setTextColor(Color.parseColor("#0F6201"));
                        Intent i = new Intent(SigninActivity.this, LoginActivity.class);
                        startActivity(i);
                        finish();
                    } else {
                        txtStatus.setText("Registration Failed");
                    }
                });

            });

        });

        btnReset.setOnClickListener(v -> {
            etInvestigatorId.setText("");
            etEmail.setText("");
            etPassword.setText("");
            etConfirmPassword.setText("");
            etMobile.setText("");
            txtStatus.setText("");
        });
    }
}