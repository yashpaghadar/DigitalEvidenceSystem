package com.example.digitalevidencesystem;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class AssignCaseActivity extends BaseActivity {

    private AutoCompleteTextView spinnerCase, spinnerInvestigator;
    private Button btnAssign;

    private FirebaseFirestore db;

    private List<String> caseList = new ArrayList<>();
    private List<String> investigatorList = new ArrayList<>();

    private String selectedCase = "";
    private String selectedInvestigator = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assign_case);
        setupToolbar();

        // 🔹 Initialize Views
        spinnerCase = findViewById(R.id.spinnerCase);
        spinnerInvestigator = findViewById(R.id.spinnerInvestigator);
        btnAssign = findViewById(R.id.btnAssign);

        db = FirebaseFirestore.getInstance();

        SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
        investigatorId = sp.getString("investigatorId", null);

        // 🔹 Load Data
        loadCases();
        loadInvestigators();

        // 🔹 Case Selection
        spinnerCase.setOnItemClickListener((parent, view, position, id) -> {
            selectedCase = caseList.get(position);
        });

        // 🔹 Investigator Selection
        spinnerInvestigator.setOnItemClickListener((parent, view, position, id) -> {
            selectedInvestigator = investigatorList.get(position);
        });

        // 🔥 Assign Button Click
        btnAssign.setOnClickListener(v -> assignCase());
    }

    // ✅ Load All Case IDs from Firestore
    private void loadCases() {

        db.collection("cases")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    caseList.clear();

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        caseList.add(doc.getId()); // Case ID
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_dropdown_item_1line,
                            caseList
                    );

                    spinnerCase.setAdapter(adapter);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load cases", Toast.LENGTH_SHORT).show());
    }

    // ✅ Load Investigators (Exclude Admin)
    private void loadInvestigators() {

        db.collection("investigators")
                .whereEqualTo("role", "investigator") // 🔥 Only investigators
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    investigatorList.clear();

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        investigatorList.add(doc.getId()); // Investigator ID
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_dropdown_item_1line,
                            investigatorList
                    );

                    spinnerInvestigator.setAdapter(adapter);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load investigators", Toast.LENGTH_SHORT).show());
    }

    // 🔥 Assign Case to Investigator
    private void assignCase() {

        if (selectedCase.isEmpty()) {
            Toast.makeText(this, "Please select case", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedInvestigator.isEmpty()) {
            Toast.makeText(this, "Please select investigator", Toast.LENGTH_SHORT).show();
            return;
        }

        // 🔥 Update Firestore
        db.collection("cases")
                .document(selectedCase)
                .update("head_investigator", investigatorId, "investigator_id",selectedInvestigator)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Case Assigned Successfully ✅", Toast.LENGTH_SHORT).show();

                    // Reset fields
                    spinnerCase.setText("");
                    spinnerInvestigator.setText("");
                    selectedCase = "";
                    selectedInvestigator = "";
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Assignment Failed ❌", Toast.LENGTH_SHORT).show());
    }

    // 🔙 Back Button Support
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}