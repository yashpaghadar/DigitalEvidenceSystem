package com.example.digitalevidencesystem;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;


public class SigninActivity extends BaseActivity {

    EditText etInvestigatorId, etEmail, etPassword, etConfirmPassword, etMobile;
    Button btnSubmit, btnReset;
    TextView txtStatus;
    LoadingDialog loadingDialog;
    AutoCompleteTextView spinnerRole;
    String selectedRole = "";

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
        loadingDialog = new LoadingDialog(this);
        db = new DatabaseHelper(this);

        spinnerRole = findViewById(R.id.spinnerRole);

        // Dropdown items
        String[] roles = {"Admin", "Investigator"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                roles
        );

        spinnerRole.setAdapter(adapter);

        // Handle selection
        spinnerRole.setOnItemClickListener((parent, view, position, id) -> {

            if(position == 0){
                selectedRole = "admin";
            } else {
                selectedRole = "investigator";
            }
        });

        btnSubmit.setOnClickListener(v -> {
            loadingDialog.show("Create Investigator account ...");
            loadingDialog.setExtraText("Please do not close the app");
            String id = etInvestigatorId.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String pass = generateHash(etPassword.getText().toString().trim());
            String confirm = generateHash(etConfirmPassword.getText().toString().trim());
            String mobile = etMobile.getText().toString().trim();
            if(id.isEmpty() || email.isEmpty() || pass.isEmpty() || confirm.isEmpty() || mobile.isEmpty())
            {
                txtStatus.setText("Please fill all fields");
                loadingDialog.dismiss();
                return;
            }

            if(!pass.equals(confirm))
            {
                txtStatus.setText("Passwords do not match");
                loadingDialog.dismiss();
                return;
            }
            if (!mobile.matches("^[6-9][0-9]{9}$")) {
                txtStatus.setText("Mobile number must be 10 digits");
                loadingDialog.dismiss();
                return;
            }

            if(selectedRole.isEmpty()){
                loadingDialog.dismiss();
                txtStatus.setText("Please select role");
                return;
            }


            // Check if Investigator ID already exists
            db.checkInvestigatorId(id, exists -> {
                if (exists) {
                    loadingDialog.dismiss();
                    txtStatus.setText("Investigator ID already used");
                    etInvestigatorId.setText("");
                    return;
                }

                db.insertUser(id, email, mobile, pass, selectedRole, result -> {

                    if (result) {
                        loadingDialog.dismiss();
                        txtStatus.setText("Account Created Successfully");
                        txtStatus.setTextColor(Color.parseColor("#0F6201"));
                        Intent i = new Intent(SigninActivity.this, LoginActivity.class);
                        startActivity(i);
                        finish();
                    } else {
                        loadingDialog.dismiss();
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