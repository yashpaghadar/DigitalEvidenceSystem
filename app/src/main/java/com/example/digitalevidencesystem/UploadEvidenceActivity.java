package com.example.digitalevidencesystem;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;

public class UploadEvidenceActivity extends BaseActivity {

    Button btnSelectFile, btnSubmit;
    TextView txtFileName;
    TextInputEditText etDescription, etDateTime, etInvestigatorId, etEvidenceId;
    ProgressBar progressUpload;
    AutoCompleteTextView etCaseId;
    Uri fileUri;
    private static final int FILE_PICK = 1;
    String investigatorId, currentDateTime ;
    DatabaseHelper dbHelper;
    LoadingDialog loadingDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_evidence);
        setupToolbar();

        etCaseId = findViewById(R.id.etCaseId);
        etInvestigatorId = findViewById(R.id.etInvestigatorId);
        etDescription = findViewById(R.id.etDescription);
        etDateTime = findViewById(R.id.etDateTime);
        etEvidenceId = findViewById(R.id.etEvidenceId);
        btnSelectFile = findViewById(R.id.btnSelectFile);
        btnSubmit = findViewById(R.id.btnSubmitEvidence);
        txtFileName = findViewById(R.id.txtFileName);
        progressUpload = findViewById(R.id.progressUpload);
        dbHelper = new DatabaseHelper(this);

        loadingDialog = new LoadingDialog(this);
        SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
        investigatorId = sp.getString("investigatorId", null);
        if(investigatorId == null || investigatorId.isEmpty()){
            Toast.makeText(this,
                    "Please login first to upload evidence",
                    Toast.LENGTH_LONG).show();
            btnSubmit.setEnabled(false);
            return;
        }
        loadCasesForInvestigator();
        loadNextEvidenceId();
        etInvestigatorId.setText(investigatorId);
        etInvestigatorId.setEnabled(false);
        currentDateTime = new SimpleDateFormat("dd MMM yyyy, hh:mm: a", Locale.getDefault()).format(new Date());
        etDateTime.setText(currentDateTime);
        btnSelectFile.setOnClickListener(v -> selectFile());
        btnSubmit.setOnClickListener(v -> uploadEvidence());
    }

    private void loadNextEvidenceId() {
        dbHelper.getNextEvidenceId(nextId -> {
            if (nextId != null) {
                etEvidenceId.setText(nextId);
            } else {
                etEvidenceId.setText("EVD_01");
            }
        });
    }

    private void selectFile(){
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        startActivityForResult(intent, FILE_PICK);
    }

    @Override
    protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode == FILE_PICK && resultCode == RESULT_OK){
            fileUri = data.getData();
            txtFileName.setText(getFileName(fileUri));
        }
    }

    private String getFileName(Uri uri){
        Cursor cursor = getContentResolver().query(uri,null,null,null,null);
        int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
        cursor.moveToFirst();
        String name = cursor.getString(nameIndex);
        cursor.close();
        return name;
    }

    private void uploadEvidence(){

        loadingDialog.show("Uploading evidence to blockchain...");
        loadingDialog.setExtraText("Please do not close the app");

        String caseIdStr = etCaseId.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String dateTime = etDateTime.getText().toString().trim();
        if(caseIdStr.isEmpty()){
            Toast.makeText(this,"Enter Case ID",Toast.LENGTH_SHORT).show();
            return;
        }
        int caseId = Integer.parseInt(caseIdStr);
        // CHECK IF CASE EXISTS
        dbHelper.isCaseExists(caseId, exists -> {
            if(caseIdStr.isEmpty()){
                loadingDialog.dismiss(); // IMPORTANT FIX
                Toast.makeText(this,"Select Case ID",Toast.LENGTH_SHORT).show();
                return;
            }
            if(description.isEmpty()){
                loadingDialog.dismiss();
                Toast.makeText(this,"Enter Description",Toast.LENGTH_SHORT).show();
                return;
            }
            if(fileUri == null){
                loadingDialog.dismiss();
                Toast.makeText(this,"Select evidence file",Toast.LENGTH_SHORT).show();
                return;
            }

            try{
                InputStream inputStream = getContentResolver().openInputStream(fileUri);
                String fileHash = generateFileHash(inputStream);
                String metadata = "{\n" + "\"caseId\":\""+caseId+"\",\n"+
                                "\"investigatorId\":\""+investigatorId+"\",\n"+
                                "\"description\":\""+description+"\",\n"+
                                "\"timestamp\":\""+dateTime+"\",\n"+
                                "\"fileHash\":\""+fileHash+"\"\n"+ "}";

                uploadFileToIPFS(fileUri, metadata, caseId);
                etCaseId.setText("");
                etDescription.setText("");
                txtFileName.setText("");
                currentDateTime = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date());
                etDateTime.setText(currentDateTime);

            } catch(Exception e){
                e.printStackTrace();
                loadingDialog.dismiss();
                Toast.makeText(this, "Error processing evidence", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String generateFileHash(InputStream inputStream) throws Exception{
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] buffer = new byte[1024];
        int read;
        while((read = inputStream.read(buffer)) != -1){
            digest.update(buffer,0,read);
        }

        byte[] hashBytes = digest.digest();
        StringBuilder hash = new StringBuilder();
        for(byte b : hashBytes){
            hash.append(String.format("%02x",b));
        }
        return hash.toString();
    }

    private void uploadFileToIPFS(Uri fileUri,String metadata,int caseId){
           new Thread(() -> {
            try{
                InputStream inputStream = getContentResolver().openInputStream(fileUri);
                byte[] fileBytes = getBytes(inputStream);
                OkHttpClient client = new OkHttpClient();
                RequestBody fileBody = RequestBody.create(fileBytes, MediaType.parse("application/octet-stream"));
                MultipartBody requestBody = new MultipartBody.Builder()
                        .setType(MultipartBody.FORM).addFormDataPart("file","evidence_file",fileBody).build();

                okhttp3.Request request = new okhttp3.Request.Builder().url("https://api.pinata.cloud/pinning/pinFileToIPFS").post(requestBody)
                        .addHeader("Authorization","Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySW5mb3JtYXRpb24iOnsiaWQiOiI5ZmFhNmRjYS1kNTEwLTQ3ZmYtYWViMC04ZTZmNjEwZTQ0MDciLCJlbWFpbCI6Inlhc2hrcGFnaGFkYXIxODA5QGdtYWlsLmNvbSIsImVtYWlsX3ZlcmlmaWVkIjp0cnVlLCJwaW5fcG9saWN5Ijp7InJlZ2lvbnMiOlt7ImRlc2lyZWRSZXBsaWNhdGlvbkNvdW50IjoxLCJpZCI6IkZSQTEifSx7ImRlc2lyZWRSZXBsaWNhdGlvbkNvdW50IjoxLCJpZCI6Ik5ZQzEifV0sInZlcnNpb24iOjF9LCJtZmFfZW5hYmxlZCI6ZmFsc2UsInN0YXR1cyI6IkFDVElWRSJ9LCJhdXRoZW50aWNhdGlvblR5cGUiOiJzY29wZWRLZXkiLCJzY29wZWRLZXlLZXkiOiI4YmM3MDE0YmE5OTE5OTQwMTA5OCIsInNjb3BlZEtleVNlY3JldCI6IjI0OTIyNzQwNDI0ZmVkY2U5YmRjZGQ4NTdhNTlhMjhlZTgyNDIyYzI1ZWI1YzM1M2NjZjM5YmY0NGI3ODZkNDQiLCJleHAiOjE4MDQ0MTM4MDh9.TcaL6xmXfUJ7DPe3gRFFYm9NKOspbCBiklH8xVzoTa4")
                        .build();

                okhttp3.Response response = client.newCall(request).execute();
                String responseBody = response.body().string();
                Log.d("PINATA_RESPONSE", responseBody);
                JSONObject json = new JSONObject(responseBody);

                String cid = json.getString("IpfsHash");
                String combinedData = "metadata:" + metadata + "|cid:" + cid;

                // 🔐 Generate secure hash
                String metadataHash = generateHash(combinedData);
                dbHelper.saveEvidence(investigatorId, caseId, metadata, metadataHash, cid, evidenceId -> {
                    if(evidenceId != null){
                        storeHashToBlockchain(evidenceId);
                        Toast.makeText(this, "✅ Evidence Uploaded Successfully\nID: " + evidenceId, Toast.LENGTH_SHORT).show();
                        // 🔥 UPDATE NEXT ID FOR NEXT UPLOAD
                        loadNextEvidenceId();

                    } else {
                        loadingDialog.dismiss();
                        Toast.makeText(this, "❌ Failed to save evidence", Toast.LENGTH_SHORT).show();
                    }
                });

                runOnUiThread(() -> {
                    loadingDialog.dismiss();
                    Toast.makeText(this, "Evidence Uploaded\nCID: "+cid, Toast.LENGTH_SHORT).show();
                });
            }
            catch(Exception e){
                e.printStackTrace();
                runOnUiThread(() -> {progressUpload.setVisibility(View.GONE);
                    loadingDialog.dismiss();
                    Toast.makeText(this, "IPFS Upload Failed", Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private byte[] getBytes(InputStream inputStream) throws Exception{
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];
        int len;
        while((len = inputStream.read(buffer)) != -1){
            byteBuffer.write(buffer,0,len);
        }
        return byteBuffer.toByteArray();
    }

    private void storeHashToBlockchain(String evidenceId) {
        String url = "https://evidence-backend-g0t5.onrender.com/storeBlockchain";
        RequestQueue queue = Volley.newRequestQueue(this);
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("evidenceId", evidenceId);
        } catch (JSONException e) {
            e.printStackTrace();
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jsonBody, response -> {
            Log.d("BLOCKCHAIN", "Stored Successfully: " + response.toString());
            Toast.makeText(this, "✅ Evidence Stored on Blockchain", Toast.LENGTH_SHORT).show();
            }, error -> {
            Log.e("BLOCKCHAIN_ERROR", error.toString());
            Toast.makeText(this, "Blockchain Storage Failed", Toast.LENGTH_SHORT).show();
        });

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
        loadingDialog.dismiss();
    }

    private void loadCasesForInvestigator() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        List<String> caseList = new ArrayList<>();

        db.collection("cases")
                .whereEqualTo("investigator_id", investigatorId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    caseList.clear();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Long caseId = doc.getLong("case_id");

                        if (caseId != null) {
                            caseList.add(String.valueOf(caseId));
                        }
                    }

                    setupCaseDropdown(caseList);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load cases", Toast.LENGTH_SHORT).show();
                });
    }
    private void setupCaseDropdown(List<String> caseList) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                caseList
        );

        etCaseId.setAdapter(adapter);

        // Disable manual typing
        etCaseId.setKeyListener(null);
    }
}