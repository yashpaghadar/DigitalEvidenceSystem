package com.example.digitalevidencesystem;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toolbar;
import androidx.cardview.widget.CardView;

public class DashboardActivity extends BaseActivity {

    CardView uploadCard, verifyCard, recordsCard, auditCard, newCase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        setupToolbar();

        newCase = findViewById(R.id.card_newCase);
        uploadCard = findViewById(R.id.card_upload);
        verifyCard = findViewById(R.id.card_verify);
        recordsCard = findViewById(R.id.card_records);
        auditCard = findViewById(R.id.card_audit);

        // Navigation
        newCase.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterNewCaseActivity.class)));

        uploadCard.setOnClickListener(v ->
                startActivity(new Intent(this, UploadEvidenceActivity.class)));

        verifyCard.setOnClickListener(v ->
                startActivity(new Intent(this, VerifyEvidenceActivity.class)));

        recordsCard.setOnClickListener(v ->
                startActivity(new Intent(this, EvidenceRecordActivity.class)));

        auditCard.setOnClickListener(v ->
                startActivity(new Intent(this, AuditLogActivity.class)));
    }


}