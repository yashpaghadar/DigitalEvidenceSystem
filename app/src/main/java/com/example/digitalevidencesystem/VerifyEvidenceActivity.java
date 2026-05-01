package com.example.digitalevidencesystem;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.Nullable;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class VerifyEvidenceActivity extends BaseActivity {

    TextInputEditText etEvidenceId;
    Button btnVerifyEvidence, btnViewAllEvidence;
    TextView txtVerificationResult;
    LoadingDialog loadingDialog;
    FirebaseFirestore db;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_evidence);
        setupToolbar();

        db = FirebaseFirestore.getInstance();
        etEvidenceId = findViewById(R.id.etEvidenceId);
        btnVerifyEvidence = findViewById(R.id.btnVerifyEvidence);
        btnViewAllEvidence = findViewById(R.id.btnViewAllEvidence);
        txtVerificationResult = findViewById(R.id.txtVerificationResult);
        loadingDialog = new LoadingDialog(this);

        // ✅ VERIFY BUTTON
        btnVerifyEvidence.setOnClickListener(v -> {
            loadingDialog.show("Verify Evidence...");
            loadingDialog.setExtraText("Please do not close the app");
            String evidenceId = etEvidenceId.getText().toString().trim();

            if (evidenceId.isEmpty()) {
                txtVerificationResult.setText("⚠️ Please enter Evidence ID");
                txtVerificationResult.setTextColor(Color.parseColor("#956927"));
                return;
            }

            db.collection("evidence")
                    .whereEqualTo("evidence_id", evidenceId)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful() && !task.getResult().isEmpty()) {
                            String caseId = null;

                            for (QueryDocumentSnapshot doc : task.getResult()) {
                                caseId = String.valueOf(doc.getLong("case_id"));
                                break;
                            }

                            if (caseId != null) {
                                verifyEvidenceFromServer(evidenceId, caseId);
                            } else {
                                txtVerificationResult.setText("❌ Case ID not found for this Evidence ID");
                                txtVerificationResult.setTextColor(Color.parseColor("#D13E2F"));
                            }

                        } else {
                            txtVerificationResult.setText("❌ Evidence not found!");
                            txtVerificationResult.setTextColor(Color.parseColor("#D13E2F"));
                        }
                    });
        });

        // 📂 VIEW ALL EVIDENCE BUTTON
        btnViewAllEvidence.setOnClickListener(v -> {
            Intent intent = new Intent(VerifyEvidenceActivity.this, ViewAllEvidenceActivity.class);
            startActivity(intent);
        });
    }

    // 🔥 MAIN VERIFICATION LOGIC
        void verifyEvidenceFromServer(String evidenceId, String caseId) {

        txtVerificationResult.setText("Verifying... ⏳");
        txtVerificationResult.setTextColor(Color.parseColor("#3F51B5"));

        String url = "https://evidence-backend-g0t5.onrender.com/verifyEvidence"; // 🔥 CHANGE THIS

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("evidenceId", evidenceId);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    url,
                    jsonBody,

                    response -> {
                        try {
                            boolean success = response.getBoolean("success");

                            if (!success) {
                                String message = response.getString("message");
                                txtVerificationResult.setText("❌ " + message);
                                txtVerificationResult.setTextColor(Color.parseColor("#D13E2F"));
                                return;
                            }

                            String status = response.getString("status");

                            if (status.equals("VALID")) {
                                txtVerificationResult.setText("✔ Evidence Verified");
                                txtVerificationResult.setTextColor(Color.parseColor("#0F6201"));
                            } else {
                                txtVerificationResult.setText("⚠ Evidence Tampered");
                                txtVerificationResult.setTextColor(Color.parseColor("#D13E2F"));
                            }

                            // ✅ LOG VERIFY ACTION TO AUDIT LOG (SESSION-BASED)
                            SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
                            String investigatorId = sp.getString("investigatorId", null);
                            String sessionId = sp.getString("sessionId", null);

                            if(investigatorId != null && sessionId != null){
                                Map<String, Object> verifyLog = new HashMap<>();
                                verifyLog.put("actionType", "Verify");
                                verifyLog.put("caseId", caseId);        // pass the caseId from selected evidence
                                verifyLog.put("evidenceId", evidenceId);
                                verifyLog.put("timestamp", System.currentTimeMillis());
                                verifyLog.put("investigatorId", investigatorId);
                                verifyLog.put("sessionId", sessionId);

                                FirebaseFirestore.getInstance().collection("audit_logs")
                                        .add(verifyLog)
                                        .addOnSuccessListener(docRef -> {
                                            // Optional: Toast for debug
                                            Log.d("AUDIT_LOG", "Verify action logged successfully");
                                        })
                                        .addOnFailureListener(e -> {
                                            Log.e("AUDIT_LOG", "Failed to log verify action", e);
                                        });
                            }
                            loadingDialog.dismiss();

                        } catch (Exception e) {
                            txtVerificationResult.setText("❌ Parsing Error");
                            txtVerificationResult.setTextColor(Color.parseColor("#D13E2F"));
                            e.printStackTrace();
                            loadingDialog.dismiss();
                        }
                    },

                    error -> {
                        txtVerificationResult.setText("❌ Server Error");
                        txtVerificationResult.setTextColor(Color.parseColor("#D13E2F"));
                        Log.e("API_ERROR", error.toString());
                        loadingDialog.dismiss();

                    }
            );

            Volley.newRequestQueue(this).add(request);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

}