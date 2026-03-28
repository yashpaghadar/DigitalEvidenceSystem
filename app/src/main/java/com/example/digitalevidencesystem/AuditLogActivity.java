package com.example.digitalevidencesystem;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.digitalevidencesystem.adapters.AuditLogAdapter;
import com.example.digitalevidencesystem.model.AuditLog;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class AuditLogActivity extends BaseActivity {

    TextView tvTotalCases, tvTotalEvidence;
    RecyclerView rvEditLogs;
    AuditLogAdapter adapter;
    List<AuditLog> logList = new ArrayList<>();

    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_audit_log);
        setupToolbar();

        tvTotalCases = findViewById(R.id.tvTotalCases);
        tvTotalEvidence = findViewById(R.id.tvTotalEvidence);
        rvEditLogs = findViewById(R.id.rvEditLogs);

        rvEditLogs.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AuditLogAdapter(logList);
        rvEditLogs.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        fetchAuditLogs();
    }

    private void fetchAuditLogs() {
        logList.clear();

        // ✅ Fetch investigator ID from SharedPreferences
        SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
        String investigatorId = sp.getString("investigatorId", null);
        String sessionId = sp.getString("sessionId", null);


        if (investigatorId == null) {
            Toast.makeText(this, "Investigator ID not found in session!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Step 1: Fetch total cases
        db.collection("cases")
                .whereEqualTo("investigator_id", investigatorId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        int totalCases = task.getResult().size();
                        tvTotalCases.setText("Total Cases: " + totalCases);
                    } else {
                        Toast.makeText(this, "Failed to fetch cases", Toast.LENGTH_SHORT).show();
                    }
                });

        // Step 2: Fetch evidence and create audit logs
        db.collection("evidence")
                .whereEqualTo("investigator_id", investigatorId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        int totalEvidence = task.getResult().size();
                        tvTotalEvidence.setText("Uploaded Evidence: " + totalEvidence);

                        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a");

                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            String evidenceId = doc.getString("evidence_id");
                            String caseId = String.valueOf(doc.getLong("case_id"));
                            Long uploadedAtMillis = doc.getLong("created_at");
                            Date uploadedAt = uploadedAtMillis != null ? new Date(uploadedAtMillis) : null;

                            // Upload log
                            logList.add(new AuditLog(
                                    "UPLOAD",
                                    caseId,
                                    evidenceId,
                                    uploadedAt != null ? sdf.format(uploadedAt) : "N/A"
                            ));
                        }

                        db.collection("audit_logs")
                                .whereEqualTo("investigatorId", investigatorId)
                                .whereEqualTo("sessionId", sessionId)
                                .whereEqualTo("actionType", "Verify")
                                .get()
                                .addOnCompleteListener(verifyTask -> {
                                    if(verifyTask.isSuccessful()) {
                                        for(QueryDocumentSnapshot doc : verifyTask.getResult()) {
                                            String evidenceId = doc.getString("evidenceId");
                                            String caseId = doc.getString("caseId");
                                            Long timestampMillis = doc.getLong("timestamp");
                                            Date ts = timestampMillis != null ? new Date(timestampMillis) : null;

                                            logList.add(new AuditLog(
                                                    "VERIFY",
                                                    caseId,
                                                    evidenceId,
                                                    ts != null ? new SimpleDateFormat("dd MMM yyyy, hh:mm a").format(ts) : "N/A"
                                            ));
                                        }

                                        // Sort by timestamp descending
                                        // Example: double-level sort
                                        logList.sort((a, b) -> {
                                            // 1️⃣ Compare caseId descending
                                            int caseCompare = Integer.parseInt(b.getCaseId()) - Integer.parseInt(a.getCaseId());

                                            if (caseCompare != 0) {
                                                return caseCompare; // Different case IDs
                                            } else {
                                                // 2️⃣ Same case ID → sort by timestamp descending
                                                try {
                                                    long timeA = sdf.parse(a.getTimestamp()).getTime();
                                                    long timeB = sdf.parse(b.getTimestamp()).getTime();
                                                    return Long.compare(timeB, timeA); // descending
                                                } catch (Exception e) {
                                                    e.printStackTrace();
                                                    return 0;
                                                }
                                            }
                                        });

                                        // Notify adapter after sorting
                                        adapter.notifyDataSetChanged();
                                    }
                                });


                    } else {
                        Toast.makeText(this, "Failed to fetch evidence", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}