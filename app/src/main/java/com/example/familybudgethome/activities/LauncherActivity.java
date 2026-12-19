package com.example.familybudgethome.activities;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import com.example.familybudgethome.data.local.SessionManager;
import com.example.familybudgethome.data.models.Familia;

public class LauncherActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager sessionManager = SessionManager.getInstance(this);
        String token = sessionManager.getToken();

        if (token == null || token.isEmpty()) {
            startActivity(new Intent(LauncherActivity.this, LoginActivity.class));
            finish();
            return;
        }

        if (sessionManager.hasFamily()) {
            Familia familia = sessionManager.getSavedFamilia();
            Intent intent = new Intent(LauncherActivity.this, FamilyActivity.class);
            if (familia != null) {
                intent.putExtra(FamilyActivity.EXTRA_FAMILIA, familia);
            }
            startActivity(intent);
        } else {
            startActivity(new Intent(LauncherActivity.this, CreateJoinFamilyActivity.class));
        }
        finish();
    }
}
