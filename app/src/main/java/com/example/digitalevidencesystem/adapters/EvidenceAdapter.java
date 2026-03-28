package com.example.digitalevidencesystem.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.digitalevidencesystem.R;
import com.example.digitalevidencesystem.model.EvidenceModel;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EvidenceAdapter extends RecyclerView.Adapter<EvidenceAdapter.ViewHolder> {

    private List<EvidenceModel> list;
    private Context context;

    public EvidenceAdapter(Context context, List<EvidenceModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_evidence, parent, false);
        return new ViewHolder(view);
    }

    private String formatTimestamp(long timestamp) {
        try {
            Date date = new Date(timestamp);
            return new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(date);
        } catch (Exception e) {
            return "Invalid time";
        }
    }
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        EvidenceModel e = list.get(position);
        holder.tvEvidenceId.setText("Evidence ID: " + e.evidenceId);
        holder.tvCaseId.setText("Case ID: " + e.caseId);
        holder.tvTimestamp.setText("Upload Time: " + formatTimestamp(e.timestamp));
        holder.tvStatus.setText("Status: " + e.status);
        String currentDateTime = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date());
        holder.tvNewTime.setText("Verified Time: "+currentDateTime);

        if ("VALID".equals(e.status)) {
            holder.tvStatus.setTextColor(Color.GREEN);
        } else {
            holder.tvStatus.setTextColor(Color.RED);
        }

        // 🔗 PINATA CID → URL
        holder.btnViewEvidence.setOnClickListener(v -> {
            String url = "https://gateway.pinata.cloud/ipfs/" + e.fileCid;
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvEvidenceId, tvCaseId, tvTimestamp, tvStatus, tvNewTime;
        Button btnViewEvidence;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEvidenceId = itemView.findViewById(R.id.tvEvidenceId);
            tvCaseId = itemView.findViewById(R.id.tvCaseId);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnViewEvidence = itemView.findViewById(R.id.btnViewEvidence);
            tvNewTime = itemView.findViewById(R.id.tvNewTime);
        }
    }


}