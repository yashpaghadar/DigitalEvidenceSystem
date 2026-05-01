package com.example.digitalevidencesystem;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class RegisterNewCaseActivity extends BaseActivity {

    TextInputEditText etCaseId, etDescription;
    AutoCompleteTextView etInvestigatorId;

    Button btnSubmitCase, btnViewCases;

    DatabaseHelper dbHelper;

    String investigatorId;
    String selectedInvestigator = "";
    String role = "";

    List<String> investigatorList = new ArrayList<>();

    int caseId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_new_case);
        setupToolbar();

        etCaseId = findViewById(R.id.etCaseId);
        etDescription = findViewById(R.id.etDescription);
        etInvestigatorId = findViewById(R.id.etInvestigatorId);

        btnSubmitCase = findViewById(R.id.btnSubmitCase);
        btnViewCases = findViewById(R.id.btnViewCases);

        dbHelper = new DatabaseHelper(this);

        // 🔹 Get session data
        SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
        investigatorId = sp.getString("investigatorId", null);
        role = sp.getString("role", "");

        // 🔐 Check login
        if(investigatorId == null || investigatorId.isEmpty()){
            Toast.makeText(this, "Login Required", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // 🔥 ROLE BASED LOGIC
        if(role.equals("admin")){

            loadInvestigators(); // dropdown

            etInvestigatorId.setEnabled(true);

            etInvestigatorId.setOnItemClickListener((parent, view, position, id) -> {
                selectedInvestigator = investigatorList.get(position);
            });

        } else {

            etInvestigatorId.setText(investigatorId);
            selectedInvestigator = investigatorId;

            etInvestigatorId.setEnabled(false);
        }

        // 🔹 Generate Case ID
        dbHelper.getNextCaseId(nextId -> {
            caseId = nextId;
            etCaseId.setText(String.valueOf(caseId));
            btnSubmitCase.setEnabled(true);
        });

        // 🔹 Submit
        btnSubmitCase.setOnClickListener(v -> submitCase());

        // 🔹 View Cases
        btnViewCases.setOnClickListener(v -> {
            startActivity(new Intent(this, EvidenceRecordActivity.class));
        });
    }

    // 🔥 SUBMIT CASE
    private void submitCase(){

        String description = etDescription.getText().toString().trim();

        if(caseId == -1){
            Toast.makeText(this, "Please wait...", Toast.LENGTH_SHORT).show();
            return;
        }

        if(description.isEmpty()){
            Toast.makeText(this, "Enter case description", Toast.LENGTH_SHORT).show();
            return;
        }

        if(role.equals("admin") && selectedInvestigator.isEmpty()){
            Toast.makeText(this, "Select Investigator", Toast.LENGTH_SHORT).show();
            return;
        }

        // FINAL investigator ID
        String finalInvestigatorId = role.equals("admin") ? selectedInvestigator : investigatorId;

        btnSubmitCase.setEnabled(false);

        dbHelper.insertCase(
                caseId,
                finalInvestigatorId,
                description,
                result -> {

                    if(result){
                        Toast.makeText(this, "Case Registered Successfully", Toast.LENGTH_LONG).show();

                        dbHelper.getNextCaseId(nextId -> {
                            caseId = nextId;
                            etCaseId.setText(String.valueOf(caseId));
                        });

                        etDescription.setText("");
                        etInvestigatorId.setText("");

                    } else {
                        Toast.makeText(this, "Error registering case", Toast.LENGTH_SHORT).show();
                    }

                    btnSubmitCase.setEnabled(true);
                }
        );
    }

    // 🔹 LOAD INVESTIGATORS
    private void loadInvestigators(){

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("investigators")
                .whereEqualTo("role", "investigator")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    investigatorList.clear();

                    for(DocumentSnapshot doc : queryDocumentSnapshots){
                        investigatorList.add(doc.getId());
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_dropdown_item_1line,
                            investigatorList
                    );

                    etInvestigatorId.setAdapter(adapter);
                });
    }
}