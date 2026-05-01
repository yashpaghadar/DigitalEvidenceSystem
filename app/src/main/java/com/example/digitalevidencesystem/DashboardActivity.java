package com.example.digitalevidencesystem;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toolbar;
import androidx.cardview.widget.CardView;

public class DashboardActivity extends BaseActivity {

    CardView uploadCard, verifyCard, recordsCard, auditCard, newCase;
    CardView assignCaseCard;
    TextView admin_header;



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
        assignCaseCard = findViewById(R.id.card_assign_case);
        admin_header = findViewById(R.id.admin_header);


        SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
        investigatorId = sp.getString("investigatorId", null);
        String role = sp.getString("role", "");

        if(role.equals("admin")){
            assignCaseCard.setVisibility(View.VISIBLE);
            newCase.setVisibility(View.VISIBLE);
            admin_header.setVisibility(View.VISIBLE);
            auditCard.setVisibility(View.GONE);
            uploadCard.setVisibility(View.GONE);

        } else {
            // 👮 Investigator → hide admin cards
            assignCaseCard.setVisibility(View.GONE);
            newCase.setVisibility(View.GONE);
            admin_header.setVisibility(View.GONE);

        }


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

        assignCaseCard.setOnClickListener(v ->
                startActivity(new Intent(this, AssignCaseActivity.class)));

    }
}