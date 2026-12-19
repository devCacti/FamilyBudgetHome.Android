package com.example.familybudgethome.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.example.familybudgethome.R;
import com.example.familybudgethome.data.local.SessionManager;
import com.example.familybudgethome.data.models.Familia;
import com.example.familybudgethome.data.repository.FamilyRepository;
import com.example.familybudgethome.network.ApiCallback;

public class LauncherActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_launcher);

        SessionManager sessionManager = SessionManager.getInstance(this);
        String token = sessionManager.getToken();

        if (token == null || token.isEmpty()) {
            startActivity(new Intent(LauncherActivity.this, LoginActivity.class));
            finish();
            return;
        }

        // Fazer um pedido à API (FamilyRepository) para obter os dados mais recentes ao abrir a aplicação
        FamilyRepository familyRepository = new FamilyRepository(this);
        familyRepository.getMyFamily(new ApiCallback<Familia>() {
            @Override
            public void onSuccess(Familia familia) {
                if (isFinishing()) return;

                if (familia != null && familia.getId() > 0) {
                    sessionManager.saveFamilia(familia);
                    Intent intent = new Intent(LauncherActivity.this, FamilyActivity.class);
                    intent.putExtra(FamilyActivity.EXTRA_FAMILIA, familia);
                    startActivity(intent);
                } else {
                    sessionManager.clearFamilia();
                    startActivity(new Intent(LauncherActivity.this, CreateJoinFamilyActivity.class));
                }
                finish();
            }

            @Override
            public void onError(String errorMessage) {
                if (isFinishing()) return;
                Log.e("LauncherActivity", "Erro ao obter família atualizada: " + errorMessage);

                // Em caso de erro de autenticação (ex: 401/unauthorized), redirecionar para Login
                if (errorMessage != null && (errorMessage.toLowerCase().contains("não autorizado")
                        || errorMessage.toLowerCase().contains("unauthorized")
                        || errorMessage.toLowerCase().contains("401"))) {
                    sessionManager.clear();
                    startActivity(new Intent(LauncherActivity.this, LoginActivity.class));
                } else if (sessionManager.hasFamily()) {
                    // Fallback para dados guardados se houver erro de ligação (servidor offline)
                    Familia localFamilia = sessionManager.getSavedFamilia();
                    Intent intent = new Intent(LauncherActivity.this, FamilyActivity.class);
                    if (localFamilia != null) {
                        intent.putExtra(FamilyActivity.EXTRA_FAMILIA, localFamilia);
                    }
                    startActivity(intent);
                } else {
                    startActivity(new Intent(LauncherActivity.this, CreateJoinFamilyActivity.class));
                }
                finish();
            }
        });
    }
}
