package com.example.familybudgethome.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.util.Pair;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import org.json.JSONException;
import org.json.JSONObject;

import com.example.familybudgethome.R;
import com.example.familybudgethome.data.models.Familia;
import com.example.familybudgethome.data.models.User;
import com.example.familybudgethome.data.repository.AuthRepository;
import com.example.familybudgethome.databinding.ActivityLoginBinding;
import com.example.familybudgethome.dialogs.ServerUrlDialog;
import com.example.familybudgethome.network.ApiCallback;
import com.example.familybudgethome.network.VolleySingleton;
import com.example.familybudgethome.utils.ApiErrorParser;
import com.example.familybudgethome.utils.Constants;
import com.example.familybudgethome.data.local.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthRepository authRepository;

    // Variables (From UI)
    EditText etUsername;
    EditText etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityLoginBinding.inflate(getLayoutInflater());

        // Initialize variables
        etUsername = binding.etUsername;
        etPassword = binding.etPassword;

        setContentView(binding.getRoot());
        authRepository = new AuthRepository(this);

        ViewCompat.setOnApplyWindowInsetsListener(binding.loginRoot, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bottomPadding = Math.max(systemBars.bottom, ime.bottom);
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, bottomPadding);
            return insets;
        });

        // Click listeners (sem funcionalidade por agora)
        binding.btnLogin.setOnClickListener(v -> {
            login();
        });

        binding.btnNoAccount.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            finish();
        });

        // Configurar o menu de botões flutuantes (FABs) de definições
        ServerUrlDialog.setupFab(this, binding.fabSettings.getRoot());
    }

    private void login() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Desativar o botão de login
        binding.btnLogin.setEnabled(false);

        authRepository.login(username, password, new ApiCallback<Pair<User, Familia>>() {
            @Override
            public void onSuccess(Pair<User, Familia> response) {
                binding.btnLogin.setEnabled(true);

                if (response == null) {
                    // Mostrar erro
                    Toast.makeText(LoginActivity.this, "Erro ao processar dados do utilizador", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Mostrar mensagem de sucesso
                Toast.makeText(LoginActivity.this, "Login bem-sucedido", Toast.LENGTH_SHORT).show();

                // Redirecionar para a CreateJoin Activity caso não tenha familia
                Familia familia = response.second;
                SessionManager sessionManager = SessionManager.getInstance(LoginActivity.this);
                if (familia == null) {
                    sessionManager.clearFamilia();
                    startActivity(new Intent(LoginActivity.this, CreateJoinFamilyActivity.class));
                    finish();
                } else {
                    sessionManager.saveFamilia(familia);
                    Intent intent = new Intent(LoginActivity.this, FamilyActivity.class);
                    intent.putExtra(FamilyActivity.EXTRA_FAMILIA, familia);
                    startActivity(intent);
                    finish();
                }
            }

            @Override
            public void onError(String errorMessage) {
                // Não redirecionar para lado nenhum, manter na página de login
                binding.btnLogin.setEnabled(true);
                Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
