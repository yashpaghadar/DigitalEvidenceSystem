package com.example.digitalevidencesystem;

import android.app.Dialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;


public class LoadingDialog {

    private Dialog dialog;
    private TextView txtMessage, txtExtra;

    public LoadingDialog(@NonNull Context context) {
        dialog = new Dialog(context);
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_loading, null);

        txtMessage = view.findViewById(R.id.txtMessage);
        txtExtra = view.findViewById(R.id.txtExtra);

        dialog.setContentView(view);
        dialog.setCancelable(false);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
    }

    // Show with message
    public void show(String message) {
        txtMessage.setText(message);
        dialog.show();
    }

    // Set extra text (optional)
    public void setExtraText(String extraText) {
        txtExtra.setText(extraText);
    }

    public void dismiss() {
        if (dialog.isShowing()) {
            dialog.dismiss();
        }
    }
}