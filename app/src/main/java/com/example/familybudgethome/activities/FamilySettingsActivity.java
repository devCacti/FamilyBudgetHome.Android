package com.example.familybudgethome.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.familybudgethome.R;
import com.example.familybudgethome.data.local.SessionManager;
import com.example.familybudgethome.data.models.Familia;
import com.example.familybudgethome.data.repository.FamilyRepository;
import com.example.familybudgethome.databinding.ActivityFamilySettingsBinding;
import com.example.familybudgethome.dialogs.ConfirmDeleteFamilyDialog;
import com.example.familybudgethome.network.ApiCallback;

public class FamilySettingsActivity extends AppCompatActivity {

    public static final String EXTRA_FAMILIA = "extra_familia";
    private ActivityFamilySettingsBinding binding;
    private Familia familia;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityFamilySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getIntent() != null && getIntent().hasExtra(EXTRA_FAMILIA)) {
            familia = (Familia) getIntent().getSerializableExtra(EXTRA_FAMILIA);
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.familySettingsRoot, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bottomPadding = Math.max(systemBars.bottom, ime.bottom);
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, bottomPadding);
            return insets;
        });

        String familyName = (familia != null && familia.getNome() != null) ? familia.getNome() : "Família Projeto";
        binding.etFamilyName.setText(familyName);
        binding.tvFamilySubtitle.setText(getString(R.string.family_settings_subtitle_format, familyName));

        SessionManager sessionManager = SessionManager.getInstance(this);
        int currentUserId = sessionManager.getUserId();
        String currentUsername = sessionManager.getUsername();

        boolean isOwner = false;
        if (familia != null && familia.getOwner() != null) {
            isOwner = (familia.getOwner().getId() == currentUserId) ||
                      (currentUsername != null && currentUsername.equalsIgnoreCase(familia.getOwner().getUsername()));
        }

        binding.btnDeleteFamily.setEnabled(isOwner);
        binding.btnDeleteFamily.setAlpha(isOwner ? 1.0f : 0.5f);
        binding.etFamilyName.setEnabled(isOwner);
        binding.btnSaveChanges.setEnabled(isOwner);

        final boolean isOwnerFinal = isOwner;
        binding.btnDeleteFamily.setOnClickListener(v -> {
            if (isOwnerFinal) {
                showDeleteConfirmationDialog();
            } else {
                Toast.makeText(this, "Apenas o líder criador pode eliminar a família", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDeleteConfirmationDialog() {
        String familyName = String.valueOf(binding.etFamilyName.getText()).trim();
        ConfirmDeleteFamilyDialog.show(this, familyName, this::deleteFamily);
    }

    private void deleteFamily() {
        int familyId = (familia != null) ? familia.getId() : -1;

        if (familyId == -1) {
            Toast.makeText(this, "Erro ao eliminar a família (ID inválido)", Toast.LENGTH_SHORT).show();
            return;
        }

        // Desativar o botão de eliminar para evitar múltiplos cliques
        binding.btnDeleteFamily.setEnabled(false);

        // Ir buscar o "Repositório" de familia para eliminar a família
        FamilyRepository familyRepository = new FamilyRepository(this);
        familyRepository.deleteFamily(familyId, new ApiCallback<String>() {
            @Override
            public void onSuccess(String message) {
                binding.btnDeleteFamily.setEnabled(true);
                Toast.makeText(FamilySettingsActivity.this, message, Toast.LENGTH_SHORT).show();

                // Limpar a família do utilizador
                SessionManager.getInstance(FamilySettingsActivity.this).clearFamilia();

                // Ir para a tela de criação/ligação de família
                Intent intent = new Intent(FamilySettingsActivity.this, CreateJoinFamilyActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String errorMessage) {
                // Mostrar erro caso não tenha resultado
                binding.btnDeleteFamily.setEnabled(true);
                showGlobalError(errorMessage);
                Toast.makeText(FamilySettingsActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showGlobalError(String message) {
        binding.tvError.setText(message);
        binding.tvError.setVisibility(View.VISIBLE);
    }
}
