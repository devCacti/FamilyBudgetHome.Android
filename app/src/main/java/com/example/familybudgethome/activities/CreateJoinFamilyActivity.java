package com.example.familybudgethome.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.util.Pair;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.familybudgethome.R;
import com.example.familybudgethome.data.local.SessionManagerSingleton;
import com.example.familybudgethome.data.models.Familia;
import com.example.familybudgethome.data.models.User;
import com.example.familybudgethome.data.repository.AuthRepository;
import com.example.familybudgethome.data.repository.FamilyRepository;
import com.example.familybudgethome.databinding.ActivityCreateJoinFamilyBinding;
import com.example.familybudgethome.dialogs.ServerUrlDialog;
import com.example.familybudgethome.network.ApiCallback;

public class CreateJoinFamilyActivity extends AppCompatActivity {

    private ActivityCreateJoinFamilyBinding binding;
    private FamilyRepository familyRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityCreateJoinFamilyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        familyRepository = new FamilyRepository(this);

        ViewCompat.setOnApplyWindowInsetsListener(binding.familyRoot, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bottomPadding = Math.max(systemBars.bottom, ime.bottom);
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, bottomPadding);
            return insets;
        });

        setupListeners();

        // Configurar o menu de botões flutuantes (FABs) de definições (Servidor e Limpar Token)
        ServerUrlDialog.setupFab(this, binding.fabSettings.getRoot());

        // Verificar o estado atual via auth/me
        AuthRepository authRepo = new AuthRepository(this);
        authRepo.getCurrentUser(new ApiCallback<Pair<User, Familia>>() {
            @Override
            public void onSuccess(Pair<User, Familia> response) {
                if (response != null && response.second != null && response.second.getId() > 0) {
                    SessionManagerSingleton.getInstance(CreateJoinFamilyActivity.this).saveFamilia(response.second);
                    Intent intent = new Intent(CreateJoinFamilyActivity.this, FamilyActivity.class);
                    intent.putExtra(FamilyActivity.EXTRA_FAMILIA, response.second);
                    startActivity(intent);
                    finish();
                }
            }

            @Override
            public void onError(String errorMessage) {
                // Manter na página se houver erro
            }
        });
    }

    private void setupListeners() {
        binding.btnCreateFamily.setOnClickListener(v -> {
            clearErrors();
            String familyName = binding.etFamilyName.getText() != null
                    ? binding.etFamilyName.getText().toString().trim() : "";

            if (familyName.isEmpty()) {
                binding.tilFamilyName.setError(getString(R.string.error_field_required));
                return;
            }

            createFamily(familyName);
        });
    }

    private void createFamily(String familyName) {
        binding.btnCreateFamily.setEnabled(false);

        familyRepository.createFamily(familyName, new ApiCallback<Familia>() {
            @Override
            public void onSuccess(Familia familia) {
                binding.btnCreateFamily.setEnabled(true);
                Toast.makeText(CreateJoinFamilyActivity.this, R.string.create_family_success, Toast.LENGTH_SHORT).show();

                if (familia != null) {
                    SessionManagerSingleton.getInstance(CreateJoinFamilyActivity.this).saveFamilia(familia);
                }

                Intent intent = new Intent(CreateJoinFamilyActivity.this, FamilyActivity.class);
                if (familia != null) {
                    intent.putExtra(FamilyActivity.EXTRA_FAMILIA, familia);
                }
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String errorMessage) {
                binding.btnCreateFamily.setEnabled(true);
                showGlobalError(errorMessage);
                Toast.makeText(CreateJoinFamilyActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void clearErrors() {
        binding.tilFamilyName.setError(null);
        binding.tvError.setVisibility(View.GONE);
    }

    private void showGlobalError(String message) {
        binding.tvError.setText(message);
        binding.tvError.setVisibility(View.VISIBLE);
    }
}
