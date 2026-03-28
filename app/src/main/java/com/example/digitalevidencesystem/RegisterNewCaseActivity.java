package com.example.digitalevidencesystem;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;

public class RegisterNewCaseActivity extends BaseActivity {

    TextInputEditText etCaseId, etInvestigatorId, etDescription;

    Button btnSubmitCase, btnViewCases;

    DatabaseHelper dbHelper;

    String investigatorId;

    int caseId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_new_case);
        setupToolbar();

        etCaseId = findViewById(R.id.etCaseId);
        etInvestigatorId = findViewById(R.id.etInvestigatorId);
        etDescription = findViewById(R.id.etDescription);

        btnSubmitCase = findViewById(R.id.btnSubmitCase);
        btnViewCases = findViewById(R.id.btnViewCases);

        dbHelper = new DatabaseHelper(this);

        // Get logged investigator ID
        SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
        investigatorId = sp.getString("investigatorId", null);

        if(investigatorId == null || investigatorId.isEmpty()){

            Toast.makeText(this,
                    "Login Required to Register New case",
                    Toast.LENGTH_LONG).show();
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();

            return;
        }

        etInvestigatorId.setText(investigatorId);
        etInvestigatorId.setEnabled(false);

        // Generate next Case ID
        dbHelper.getNextCaseId(nextId -> {
            caseId = nextId;
            etCaseId.setText(String.valueOf(caseId));

            // enable button after ID loaded
            btnSubmitCase.setEnabled(true);
        });

        // Submit Case
        btnSubmitCase.setOnClickListener(v -> submitCase());

        // View All Cases
        btnViewCases.setOnClickListener(v -> {
            Intent intent = new Intent(this, EvidenceRecordActivity.class);
            startActivity(intent);
        });
    }

    private void submitCase(){
        String description = etDescription.getText().toString().trim();
        if(caseId == -1){
            Toast.makeText(this, "Please wait...", Toast.LENGTH_SHORT).show();
            return;
        }
        if(description.isEmpty()){

            Toast.makeText(this,
                    "Enter case description",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Disable button to prevent multiple clicks
        btnSubmitCase.setEnabled(false);
        dbHelper.insertCase(
                caseId,
                investigatorId,
                description,
                result -> {

                    if(result){
                        Toast.makeText(this,
                                "Case Registered Successfully",
                                Toast.LENGTH_LONG).show();

                        // Generate next case ID again
                        dbHelper.getNextCaseId(nextId -> {
                            caseId = nextId;
                            etCaseId.setText(String.valueOf(caseId));
                        });

                        etDescription.setText("");

                    } else {
                        Toast.makeText(this,
                                "Error registering case",
                                Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }
}