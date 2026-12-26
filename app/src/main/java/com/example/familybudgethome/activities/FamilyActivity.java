package com.example.familybudgethome.activities;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.util.Pair;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.familybudgethome.R;
import com.example.familybudgethome.data.local.SessionManagerSingleton;
import com.example.familybudgethome.data.models.Familia;
import com.example.familybudgethome.data.models.User;
import com.example.familybudgethome.data.repository.AuthRepository;
import com.example.familybudgethome.databinding.ActivityFamilyBinding;
import com.example.familybudgethome.dialogs.ServerUrlDialog;
import com.example.familybudgethome.fragments.FamilyHomeFragment;
import com.example.familybudgethome.fragments.FamilySettingsFragment;
import com.example.familybudgethome.network.ApiCallback;

public class FamilyActivity extends AppCompatActivity {
    public static final String EXTRA_FAMILIA = "extra_familia";

    private ActivityFamilyBinding binding;
    private Familia familia;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityFamilyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.familyRoot, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bottomPadding = ime.bottom;
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, bottomPadding);
            return insets;
        });

        // Receber o modelo de Família enviado da Activity anterior
        if (getIntent() != null && getIntent().hasExtra(EXTRA_FAMILIA)) {
            familia = (Familia) getIntent().getSerializableExtra(EXTRA_FAMILIA);
        } else {
            familia = SessionManagerSingleton.getInstance(this).getSavedFamilia();
        }

        setupBottomNavigation();

        // Carregar o fragmento inicial se for a primeira vez
        if (savedInstanceState == null) {
            loadFragment(FamilyHomeFragment.newInstance(familia));
        }

        // Configurar o FAB de definições do servidor
        ServerUrlDialog.setupFab(this, binding.fabSettings.getRoot());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshUserData();
    }

    private void refreshUserData() {
        AuthRepository authRepo =
                new AuthRepository(this);
        authRepo.getCurrentUser(new ApiCallback<Pair<User, Familia>>() {
            @Override
            public void onSuccess(Pair<User, Familia> response) {
                if (response != null) {
                    if (response.first != null) {
                        SessionManagerSingleton.getInstance(FamilyActivity.this).saveUser(response.first);
                    }
                    if (response.second != null) {
                        familia = response.second;
                        SessionManagerSingleton.getInstance(FamilyActivity.this).saveFamilia(familia);
                    }
                    setupBottomNavigation();
                }
            }

            @Override
            public void onError(String errorMessage) {
                // Ignorar falhas silenciosas de atualização em background
            }
        });
    }

    private void setupBottomNavigation() {
        SessionManagerSingleton sessionManagerSingleton =
                SessionManagerSingleton.getInstance(this);

        boolean isLeader = sessionManagerSingleton.isLeader();
        if (binding.bottomNavigation.getMenu().findItem(R.id.nav_family_settings) != null) {
            binding.bottomNavigation.getMenu().findItem(R.id.nav_family_settings).setVisible(isLeader);
        }

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_family_home) {
                loadFragment(FamilyHomeFragment.newInstance(familia));
                return true;
            } else if (itemId == R.id.nav_family_settings) {
                loadFragment(FamilySettingsFragment.newInstance(familia));
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.familyFragmentContainer, fragment)
                .commit();
    }
}
