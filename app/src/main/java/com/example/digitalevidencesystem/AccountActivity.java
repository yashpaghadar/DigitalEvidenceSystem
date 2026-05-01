package com.example.digitalevidencesystem;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;

public class AccountActivity extends BaseActivity {

    TextInputEditText txtInvestigatorId, txtEmail, txtMobile, txtCases, txtRole;
    Button btnLogout;
    DatabaseHelper db;
    FirebaseFirestore fb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);
        setupToolbar();

        txtInvestigatorId = findViewById(R.id.txtInvestigatorId);
        txtEmail = findViewById(R.id.txtEmail);
        txtMobile = findViewById(R.id.txtMobile);
        txtCases = findViewById(R.id.txtCases);
        btnLogout = findViewById(R.id.btnLogout);
        txtRole = findViewById(R.id.txtRole);
        db = new DatabaseHelper(this);
        fb = FirebaseFirestore.getInstance();

        SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
        String investigatorId = sp.getString("investigatorId", null);

        if(investigatorId == null){
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        fb.collection("cases").whereEqualTo("investigator_id", investigatorId).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        int totalCases = task.getResult().size();
                        txtCases.setText(totalCases + " cases assigned.");
                    } else {
                        Toast.makeText(this, "Failed to fetch cases", Toast.LENGTH_SHORT).show();
                    }
        });

        db.getUserData(investigatorId, document -> {
            if (document != null && document.exists()) {
                txtInvestigatorId.setText(investigatorId);
                txtEmail.setText(document.getString("email"));
                txtMobile.setText(document.getString("mobile"));
                txtRole.setText(document.getString("role"));
            }
        });

        btnLogout.setOnClickListener(v -> {
            SharedPreferences.Editor editor = sp.edit();
            editor.clear();
            editor.apply();
            startActivity(new Intent(AccountActivity.this, LoginActivity.class));
            finish();
        });
    }
}