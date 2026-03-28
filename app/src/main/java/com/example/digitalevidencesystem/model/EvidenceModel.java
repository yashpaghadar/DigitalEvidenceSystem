package com.example.digitalevidencesystem.model;
import com.google.firebase.firestore.PropertyName;

public class EvidenceModel {

        @PropertyName("evidence_id")
        public String evidenceId;

        @PropertyName("case_id")
        public int caseId;

        @PropertyName("created_at")
        public long timestamp;

        @PropertyName("file_cid")
        public String fileCid;

        @PropertyName("metadata")
        public String metadata;

        public String status;

        public EvidenceModel() {}

}