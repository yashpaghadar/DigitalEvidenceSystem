package com.example.digitalevidencesystem;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.cardview.widget.CardView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import android.os.Handler;
import android.os.Looper;
public class EvidenceRecordActivity extends BaseActivity {

    LinearLayout caseContainer;
    DatabaseHelper dbHelper;
    private ActivityResultLauncher<Intent> launcher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_evidence_record);
        setupToolbar();
        caseContainer = findViewById(R.id.caseContainer);

        dbHelper = new DatabaseHelper(this);
        launcher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {

                        // 🔥 Reload data when coming back
                        caseContainer.removeAllViews();
                        loadCases();
                    }
                }
        );
        loadCases();
    }

    private void loadCases() {

        dbHelper.getAllCasesWithEvidenceCount(query -> {

            if (query == null) return;

            for (com.google.firebase.firestore.DocumentSnapshot doc : query.getDocuments()) {

                int caseId = doc.getLong("case_id").intValue();
                String investigator = doc.getString("investigator_id");
                String description = doc.getString("description");

                // Now get evidence count (same logic as SQL JOIN)
                dbHelper.getEvidenceCount(caseId, count -> {

                    createCaseCard(
                            String.valueOf(caseId),
                            investigator,
                            description,
                            count
                    );

                });
            }
        });
    }
    private void createCaseCard(String caseId, String investigator,
                                String description, int evidenceCount) {

        View view = getLayoutInflater().inflate(R.layout.item_case_card, caseContainer, false);

        TextView tvCaseId = view.findViewById(R.id.tvCaseId);
        TextView tvInvestigator = view.findViewById(R.id.tvInvestigator);
        TextView tvDescription = view.findViewById(R.id.tvDescription);
        TextView tvEvidenceCount = view.findViewById(R.id.tvEvidenceCount);
        TextView btnOpen = view.findViewById(R.id.btnOpen);

        tvCaseId.setText("Case #" + caseId);
        tvInvestigator.setText("Investigator: " + investigator);
        tvDescription.setText("Description: " + description);
        tvEvidenceCount.setText("Total Evidence: " + evidenceCount);

        // ✅ Correct call
        fetchCaseStatusSummary(caseId, view);

        btnOpen.setOnClickListener(v -> {
            dbHelper.checkEvidenceExists(Integer.parseInt(caseId), exists -> {
                if (!exists) {
                    Toast.makeText(this,
                            "Evidence is not uploaded for this case.",
                            Toast.LENGTH_LONG).show();
                    return;
                }

                Intent intent = new Intent(this, ViewEvidenceActivity.class);
                intent.putExtra("case_id", caseId);
                launcher.launch(intent);
            });
        });

        caseContainer.addView(view);
    }
    private void fetchCaseStatusSummary(String caseId, View view) {

        List<EvidenceModel> evidenceList = new ArrayList<>();

        dbHelper.getEvidenceByCaseId(Integer.parseInt(caseId), evidence -> {
            evidenceList.add(evidence);
        });

        // ⏳ wait for data collection
        new Handler(Looper.getMainLooper()).postDelayed(() -> {

            int total = evidenceList.size();

            if (total == 0) {
                updateFinalStatus(view, 0, 0, 0);
                return;
            }

            final int[] validCount = {0};
            final int[] tamperedCount = {0};

            for (EvidenceModel ev : evidenceList) {

                verifySingleEvidence(ev.id, () -> {
                    validCount[0]++;
                    updateFinalStatus(view, total, validCount[0], tamperedCount[0]);

                }, () -> {
                    tamperedCount[0]++;
                    updateFinalStatus(view, total, validCount[0], tamperedCount[0]);
                });
            }

        }, 2000); // wait 2 sec
    }
    private void verifySingleEvidence(String evidenceId,
                                      Runnable onValid,
                                      Runnable onTampered) {

        String url = "https://evidence-backend-g0t5.onrender.com/verifyEvidence";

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
                                onTampered.run();
                                return;
                            }

                            String status = response.getString("status");

                            if (status.equals("VALID")) {
                                onValid.run();
                            } else {
                                onTampered.run();
                            }

                        } catch (Exception e) {
                            onTampered.run();
                        }
                    },

                    error -> onTampered.run()
            );

            Volley.newRequestQueue(this).add(request);

        } catch (Exception e) {
            onTampered.run();
        }
    }

    private void updateFinalStatus(View view, int total, int valid, int tampered) {

        TextView tvAllValid = view.findViewById(R.id.tvAllValid);
        TextView tvValid = view.findViewById(R.id.tvValidCount);
        TextView tvTampered = view.findViewById(R.id.tvTamperedCount);

        // hide all first
        tvAllValid.setVisibility(View.GONE);
        tvValid.setVisibility(View.GONE);
        tvTampered.setVisibility(View.GONE);

        if (total == 0) {
            tvTampered.setVisibility(View.VISIBLE);
            tvTampered.setText("No Evidence");
            tvTampered.setTextColor(Color.GRAY);
            return;
        }

        if (tampered == 0) {
            tvAllValid.setVisibility(View.VISIBLE);
            tvAllValid.setText("All Valid ✔");

        } else if (valid == 0) {
            tvTampered.setVisibility(View.VISIBLE);
            tvTampered.setText("All Tampered ⚠");

        } else {
            tvValid.setVisibility(View.VISIBLE);
            tvValid.setText(valid + " Valid");

            tvTampered.setVisibility(View.VISIBLE);
            tvTampered.setText(tampered + " Tampered");
        }
    }

}