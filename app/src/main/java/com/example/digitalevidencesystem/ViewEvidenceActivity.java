package com.example.digitalevidencesystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

public class ViewEvidenceActivity extends BaseActivity {

    LinearLayout evidenceContainer;
    TextView txtTitle;

    DatabaseHelper dbHelper;
    String caseId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_evidence);
        setupToolbar();

        evidenceContainer = findViewById(R.id.evidenceContainer);
        txtTitle = findViewById(R.id.txtTitle);

        dbHelper = new DatabaseHelper(this);

        caseId = getIntent().getStringExtra("case_id");
        txtTitle.setText("Evidence - Case #" + caseId);

        loadEvidence();
    }

    private void loadEvidence() {

        dbHelper.getEvidenceByCaseId(Integer.parseInt(caseId), evidence -> {

            createEvidenceCard(
                    evidence.id,
                    evidence.investigatorId,
                    evidence.metadata,
                    evidence.metadataHash,
                    evidence.cid,
                    evidence.timestamp
            );

        });
    }

    private void createEvidenceCard(String evidenceId,
                                    String investigatorId,
                                    String metadata,
                                    String hash,
                                    String cid,
                                    String timestamp) {

        View view = getLayoutInflater().inflate(R.layout.item_evidence_card, null);

        TextView txtId = view.findViewById(R.id.txtId);
        TextView txtInvestigator = view.findViewById(R.id.txtInvestigator);
        TextView txtMetadata = view.findViewById(R.id.txtMetadata);
        TextView txtHash = view.findViewById(R.id.txtHash);
        TextView txtTime = view.findViewById(R.id.txtTime);
        TextView txtStatus = view.findViewById(R.id.txtStatus);
        Button btnViewFile = view.findViewById(R.id.btnViewFile);

        txtId.setText("Evidence ID: " + evidenceId);
        txtInvestigator.setText("Investator ID: " + investigatorId);
        txtMetadata.setText("Metadata: " + metadata);
        txtHash.setText("Evidence Hash Data: " + hash);
        txtTime.setText("Added On: " + timestamp);
        txtStatus.setText("Status: Checking...");
        txtStatus.setTextColor(Color.GRAY);

        // 🔥 CALL VERIFY API HERE
        verifyEvidenceStatus(evidenceId, txtStatus);

        btnViewFile.setOnClickListener(v -> {
            String url = "https://ipfs.io/ipfs/" + cid;
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url));
            startActivity(browserIntent);
        });

        evidenceContainer.addView(view);
    }
    private void verifyEvidenceStatus(String evidenceId, TextView txtStatus) {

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
                                txtStatus.setText("Status: Error");
                                txtStatus.setTextColor(Color.RED);
                                return;
                            }

                            String status = response.getString("status");

                            if (status.equals("VALID")) {
                                txtStatus.setText("Status: ✔ VALID EVIDENCE");
                                txtStatus.setTextColor(Color.parseColor("#0F6201"));
                            } else {
                                txtStatus.setText("Status: ⚠ TAMPERED EVIDENCE");
                                txtStatus.setTextColor(Color.parseColor("#D13E2F"));
                            }

                        } catch (Exception e) {
                            txtStatus.setText("Status: Error");
                            txtStatus.setTextColor(Color.RED);
                            e.printStackTrace();
                        }
                    },

                    error -> {
                        txtStatus.setText("Status: Server Error");
                        txtStatus.setTextColor(Color.RED);
                    }
            );

            Volley.newRequestQueue(this).add(request);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

class EvidenceModel {
    public String id;
    public String investigatorId;
    public String metadata;
    public String metadataHash;
    public String cid;
    public String timestamp;
}

interface EvidenceCallback {
    void onCallback(EvidenceModel evidence);
}