package com.example.digitalevidencesystem;

import android.os.Bundle;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.digitalevidencesystem.adapters.EvidenceAdapter;
import com.example.digitalevidencesystem.model.EvidenceModel;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ViewAllEvidenceActivity extends BaseActivity {

    private RecyclerView recyclerView;
    private List<EvidenceModel> list;
    private EvidenceAdapter adapter;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_all_evidence);
        setupToolbar();
        recyclerView = findViewById(R.id.recyclerEvidence);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        list = new ArrayList<>();
        adapter = new EvidenceAdapter(this, list);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        loadEvidence();
    }

    private void loadEvidence() {
        db.collection("evidence")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    list.clear();

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {

                        EvidenceModel e = doc.toObject(EvidenceModel.class);

                        // Default status while checking
                        e.status = "CHECKING...";

                        list.add(e);

                        // 🔥 Background validation
                        validateEvidence(e, status -> {

                            if ("ERROR".equals(status)) {
                                e.status = "SERVER ERROR";
                            } else {
                                e.status = status;
                            }

                            adapter.notifyDataSetChanged();
                        });
                    }

                    adapter.notifyDataSetChanged();
                });
    }
}
