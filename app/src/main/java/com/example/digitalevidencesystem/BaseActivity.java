package com.example.digitalevidencesystem;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.digitalevidencesystem.model.EvidenceModel;

import org.json.JSONObject;

public class BaseActivity extends AppCompatActivity {
    boolean isLoggedIn = false; // later connect with real login
    String investigatorId;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
        isLoggedIn = sp.getBoolean("isLoggedIn", false);
        investigatorId = sp.getString("investigatorId", null);
    }
    protected void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setOverflowIcon(getDrawable(R.drawable.ic_menu_white));
    }

    // Menu inflate
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.dashboard_menu, menu);
        MenuItem loginItem = menu.findItem(R.id.menu_login_logout);
        if(isLoggedIn){
            loginItem.setTitle("Logout");
        }else{
            loginItem.setTitle("User Login");
        }
        return true;
    }

    @Override
    public boolean onMenuOpened(int featureId, Menu menu) {
        if (menu != null) {
            if (menu.getClass().getSimpleName().equals("MenuBuilder")) {
                try {
                    Method method = menu.getClass().getDeclaredMethod("setOptionalIconsVisible", Boolean.TYPE);
                    method.setAccessible(true);
                    method.invoke(menu, true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return super.onMenuOpened(featureId, menu);
    }

    // Menu click handling
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_login_logout) {
            SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
            SharedPreferences.Editor editor = sp.edit();
            if (isLoggedIn) {
                // Logout
                editor.clear();
                editor.apply();
                isLoggedIn = false;
                startActivity(new Intent(this, DashboardActivity.class));
                finish();
            } else {
                // Open Login page
                startActivity(new Intent(this, LoginActivity.class));
            }
            invalidateOptionsMenu();
            return true;
        }

        if (id == R.id.home) {
            startActivity(new Intent(this, DashboardActivity.class));
            return true;
        }

        if (id == R.id.account) {
            SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
            boolean isLoggedIn = sp.getBoolean("isLoggedIn", false);
            if(isLoggedIn) {
                Intent intent = new Intent(this, AccountActivity.class);
                startActivity(intent);
            } else {
                Intent intent = new Intent(this, LoginActivity.class);
                startActivity(intent);
            }
        }

        if (id == R.id.menu_exit) {
            finishAffinity(); // close whole app
            return true;
        }

        return super.onOptionsItemSelected(item);
    }


    // 🔐 HASH FUNCTION (SHA-256)
    public String generateHash(String data){
        try{
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes("UTF-8"));

            StringBuilder hex = new StringBuilder();
            for(byte b : hash){
                String s = Integer.toHexString(0xff & b);
                if(s.length()==1) hex.append('0');
                hex.append(s);
            }
            return hex.toString();
        }
        catch(Exception e){
            e.printStackTrace();
            return null;
        }
    }

    public interface ValidationCallback {
        void onResult(String status);
    }

    protected void validateEvidence(EvidenceModel evidence, ValidationCallback callback) {

        String url = "https://evidence-backend-g0t5.onrender.com/verifyEvidence";

        try {
            JSONObject json = new JSONObject();
            json.put("evidenceId", evidence.evidenceId);
            Log.d("API_REQUEST", json.toString());
            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    url,
                    json,

                    response -> {
                        try {
                            boolean success = response.getBoolean("success");

                            if (!success) {
                                callback.onResult("ERROR");
                                return;
                            }

                            String status = response.getString("status");

                            if ("VALID".equalsIgnoreCase(status)) {
                                callback.onResult("VALID");
                            } else {
                                callback.onResult("TAMPERED");
                            }

                        } catch (Exception e) {
                            callback.onResult("ERROR");
                        }
                    },

                    error -> {
                        callback.onResult("ERROR");
                    }
            );

            Volley.newRequestQueue(this).add(request);

        } catch (Exception e) {
            callback.onResult("ERROR");
        }
    }
}