package com.example.familybudgethome.activities;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import com.example.familybudgethome.utils.SessionManager;

// Classe utilizada
public class LauncherActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Obter o ‘token’ de sessão
        String token = SessionManager.getInstance(this).getToken();

        Class<?> targetActivity = (token != null && !token.isEmpty())
                ? MainActivity.class
                : LoginActivity.class;

        // Iniciar a activity escolhida
        startActivity(new Intent(LauncherActivity.this, targetActivity));
        finish();
    }
}
