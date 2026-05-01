package com.example.digitalevidencesystem;

import android.content.Context;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DatabaseHelper {

    private FirebaseFirestore db;

    public DatabaseHelper(Context context) {
        db = FirebaseFirestore.getInstance();
    }

    // =============================
    // INVESTIGATOR FUNCTIONS
    // =============================

    public void checkEvidenceExists(int caseId, FirestoreCallback<Boolean> callback) {

        db.collection("evidence")
                .whereEqualTo("case_id", caseId)
                .get()
                .addOnSuccessListener(query -> {
                    callback.onComplete(!query.isEmpty());
                })
                .addOnFailureListener(e -> callback.onComplete(false));
    }
    public void insertUser(String investigatorId,
                           String email,
                           String mobile,
                           String password,
                           String role,
                           FirestoreCallback<Boolean> callback) {

        Map<String, Object> user = new HashMap<>();
        user.put("investigator_id", investigatorId);
        user.put("email", email);
        user.put("mobile", mobile);
        user.put("password", password);
        user.put("role", role);

        db.collection("investigators")
                .document(investigatorId)
                .set(user)
                .addOnSuccessListener(unused -> callback.onComplete(true))
                .addOnFailureListener(e -> callback.onComplete(false));
    }

    public void checkLogin(String investigatorId, String password,
                           FirestoreLoginCallback callback) {

        db.collection("investigators")
                .document(investigatorId)
                .get()
                .addOnSuccessListener(document -> {

                    if (document.exists() &&
                            password.equals(document.getString("password"))) {

                        String role = document.getString("role"); // ✅ GET ROLE
                        callback.onComplete(true, role);

                    } else {
                        callback.onComplete(false, null);
                    }
                })
                .addOnFailureListener(e -> callback.onComplete(false, null));
    }

    public void getUserData(String investigatorId,
                            FirestoreCallback<DocumentSnapshot> callback) {

        db.collection("investigators")
                .document(investigatorId)
                .get()
                .addOnSuccessListener(callback::onComplete)
                .addOnFailureListener(e -> callback.onComplete(null));
    }

    // =============================
    // CASE FUNCTIONS
    // =============================

    public void getNextCaseId(FirestoreCallback<Integer> callback) {

        db.collection("cases")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    int max = 100;

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Long id = doc.getLong("case_id");
                        if (id != null && id > max) {
                            max = id.intValue();
                        }
                    }

                    callback.onComplete(max + 1);
                })
                .addOnFailureListener(e -> callback.onComplete(101));
    }

    public void getNextEvidenceId(FirestoreCallback<String> callback) {

        db.collection("evidence")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    int max = 0; // start from 0 if no evidence exists

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        String evIdStr = doc.getString("evidence_id"); // get current evidence_id
                        if (evIdStr != null && evIdStr.startsWith("EVD_")) {
                            try {
                                int num = Integer.parseInt(evIdStr.substring(4)); // extract number after EVD_
                                if (num > max) {
                                    max = num;
                                }
                            } catch (NumberFormatException ignored) {
                            }
                        }
                    }

                    // Next evidence ID
                    String nextId = String.format("EVD_%02d", max + 1);
                    callback.onComplete(nextId);

                })
                .addOnFailureListener(e -> {
                    // If query fails, start from EVD_01
                    callback.onComplete("EVD_01");
                });
    }
    public void insertCase(int caseId,
                           String investigatorId,
                           String description,
                           FirestoreCallback<Boolean> callback) {

        Map<String, Object> data = new HashMap<>();
        data.put("case_id", caseId);
        data.put("investigator_id", investigatorId);
        data.put("description", description);

        db.collection("cases")
                .document(String.valueOf(caseId))
                .set(data)
                .addOnSuccessListener(unused -> callback.onComplete(true))
                .addOnFailureListener(e -> callback.onComplete(false));
    }

    public void isCaseExists(int caseId, FirestoreCallback<Boolean> callback) {

        db.collection("cases")
                .document(String.valueOf(caseId))
                .get()
                .addOnSuccessListener(doc -> callback.onComplete(doc.exists()))
                .addOnFailureListener(e -> callback.onComplete(false));
    }

    // =============================
    // EVIDENCE FUNCTIONS
    // =============================

    public void saveEvidence(String investigatorId,
                             int caseId,
                             String metadata,
                             String metadataHash,
                             String cid,
                             FirestoreCallback<String> callback) {

        getNextEvidenceId(nextEvidenceId -> {

            Map<String, Object> data = new HashMap<>();
            data.put("investigator_id", investigatorId);
            data.put("case_id", caseId);
            data.put("metadata", metadata);
            data.put("metadata_hash", metadataHash);
            data.put("file_cid", cid);
            data.put("created_at", System.currentTimeMillis());
            data.put("evidence_id", nextEvidenceId);

            db.collection("evidence")
                    .document(nextEvidenceId)
                    .set(data)
                    .addOnSuccessListener(aVoid -> callback.onComplete(nextEvidenceId)) // ✅ RETURN ID
                    .addOnFailureListener(e -> callback.onComplete(null));
        });
    }

    public void getAllCasesWithEvidenceCount(FirestoreCallback<QuerySnapshot> callback) {

        db.collection("cases")
                .get()
                .addOnSuccessListener(callback::onComplete)
                .addOnFailureListener(e -> callback.onComplete(null));
    }


    public void getEvidenceByCaseId(int caseId, EvidenceCallback callback){

        db.collection("evidence")
                .whereEqualTo("case_id", caseId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {

                        EvidenceModel e = new EvidenceModel();

                        e.id = doc.getId();
                        e.investigatorId = doc.getString("investigator_id");
                        e.metadata = doc.getString("metadata");
                        e.metadataHash = doc.getString("metadata_hash");
                        e.cid = doc.getString("file_cid");

                        Object createdAtObj = doc.get("created_at");
                        if (createdAtObj instanceof Long) {
                            long millis = (Long) createdAtObj;
                            Date date = new Date(millis);
                            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
                            e.timestamp = sdf.format(date);
                        } else if (createdAtObj instanceof com.google.firebase.Timestamp) {
                            com.google.firebase.Timestamp ts = (com.google.firebase.Timestamp) createdAtObj;
                            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
                            e.timestamp = sdf.format(ts.toDate());
                        } else if (createdAtObj instanceof String) {
                            e.timestamp = (String) createdAtObj;
                        } else {
                            e.timestamp = "";
                        }

                        callback.onCallback(e);
                    }
                });
    }
    public void checkInvestigatorId(String investigatorId, OnResultListener<Boolean> listener) {

        db.collection("investigators")
                .document(investigatorId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    listener.onResult(documentSnapshot.exists());
                })
                .addOnFailureListener(e -> {
                    e.printStackTrace();
                    listener.onResult(false);
                });
    }
    public void getEvidenceCount(int caseId, FirestoreCallback<Integer> callback){
        db.collection("evidence")
                .whereEqualTo("case_id", caseId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    int count = queryDocumentSnapshots.size();

                    // 🔥 USE YOUR ORIGINAL METHOD NAME
                    callback.onComplete(count);

                });
    }
    public interface OnResultListener<T> {
        void onResult(T result);
    }

}