package com.example.digitalevidencesystem.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.digitalevidencesystem.R;
import com.example.digitalevidencesystem.model.AuditLog;

import java.util.List;

public class AuditLogAdapter extends RecyclerView.Adapter<AuditLogAdapter.ViewHolder> {

    private List<AuditLog> logs;

    public AuditLogAdapter(List<AuditLog> logs) {
        this.logs = logs;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_audit_log, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AuditLog log = logs.get(position);
        String action = log.getActionType();
        holder.tvActionType.setText("Action: " + action);
        holder.tvCaseId.setText("Case ID: " + log.getCaseId());
        holder.tvEvidenceId.setText("Evidence ID: " + log.getEvidenceId());
        holder.tvTimestamp.setText("Timestamp: " + log.getTimestamp());

        if (log.getActionType().equalsIgnoreCase("UPLOAD")) {
            holder.tvActionType.setTextColor(Color.parseColor("#2E7D32")); // Green
        } else if (log.getActionType().equalsIgnoreCase("VERIFY")) {
            holder.tvActionType.setTextColor(Color.parseColor("#1565C0")); // Blue
        } else {
            holder.tvActionType.setTextColor(Color.parseColor("#757575")); // Gray
        }
    }

    @Override
    public int getItemCount() {
        return logs.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvActionType, tvCaseId, tvEvidenceId, tvTimestamp;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvActionType = itemView.findViewById(R.id.tvActionType);
            tvCaseId = itemView.findViewById(R.id.tvCaseId);
            tvEvidenceId = itemView.findViewById(R.id.tvEvidenceId);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
        }
    }
}