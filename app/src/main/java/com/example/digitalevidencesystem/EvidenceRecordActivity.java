package com.example.digitalevidencesystem;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.cardview.widget.CardView;

import com.google.android.material.button.MaterialButton;

public class EvidenceRecordActivity extends BaseActivity {

    LinearLayout caseContainer;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_evidence_record);
        setupToolbar();
        caseContainer = findViewById(R.id.caseContainer);

        dbHelper = new DatabaseHelper(this);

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
        tvEvidenceCount.setText("Total Evidence: " + String.valueOf(evidenceCount));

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
                startActivity(intent);
            });
        });

        caseContainer.addView(view);
    }
}