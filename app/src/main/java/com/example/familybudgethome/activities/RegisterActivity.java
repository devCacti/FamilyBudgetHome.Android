package com.example.familybudgethome.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.familybudgethome.R;
import com.example.familybudgethome.databinding.ActivityRegisterBinding;
import com.example.familybudgethome.dialogs.ServerUrlDialog;
import com.example.familybudgethome.network.VolleySingleton;
import com.example.familybudgethome.utils.ApiErrorParser;
import com.example.familybudgethome.utils.Constants;
import com.example.familybudgethome.utils.SessionManager;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;

    // EditText
    EditText etUsername;
    EditText etEmail;
    EditText etPassword;
    EditText etConfirmPassword;

    // TextInputLayout
    TextInputLayout tilUsername;
    TextInputLayout tilEmail;
    TextInputLayout tilPassword;
    TextInputLayout tilConfirmPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.registerRoot, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bottomPadding = Math.max(systemBars.bottom, ime.bottom);
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, bottomPadding);
            return insets;
        });

        // Bindings
        etUsername = binding.etUsername;
        etEmail = binding.etEmail;
        etPassword = binding.etPassword;
        etConfirmPassword = binding.etConfirmPassword;

        tilUsername = binding.tilUsername;
        tilEmail = binding.tilEmail;
        tilPassword = binding.tilPassword;
        tilConfirmPassword = binding.tilConfirmPassword;

        setupTextWatchers();



        // Botão de registo com validações de formulário
        binding.btnRegister.setOnClickListener(v -> {
            if (validateForm()) {
                register();
            }
        });

        // Navegação de volta para o Login
        binding.btnHasAccount.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        // Configurar o menu de botões flutuantes (FABs) de definições
        ServerUrlDialog.setupFab(this, binding.fabSettings.getRoot());
    }

    private void setupTextWatchers() {
        clearErrorOnType(etUsername, tilUsername);
        clearErrorOnType(etEmail, tilEmail);
        clearErrorOnType(etPassword, tilPassword);
        clearErrorOnType(etConfirmPassword, tilConfirmPassword);
    }

    private void clearErrorOnType(android.widget.EditText editText, TextInputLayout textInputLayout) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int count, int after) {
                textInputLayout.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private boolean validateForm() {
        boolean isValid = true;

        String username = binding.etUsername.getText() != null ? binding.etUsername.getText().toString().trim() : "";
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString() : "";
        String confirmPassword = binding.etConfirmPassword.getText() != null ? binding.etConfirmPassword.getText().toString() : "";

        // Validação do Username
        if (TextUtils.isEmpty(username)) {
            binding.tilUsername.setError(getString(R.string.error_field_required));
            isValid = false;
        } else {
            binding.tilUsername.setError(null);
        }

        // Validação do Email (tem de ser válido)
        if (TextUtils.isEmpty(email)) {
            binding.tilEmail.setError(getString(R.string.error_field_required));
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError(getString(R.string.error_invalid_email));
            isValid = false;
        } else {
            binding.tilEmail.setError(null);
        }

        // Validação da Password (tem de ter mais de 8 caracteres)
        if (TextUtils.isEmpty(password)) {
            binding.tilPassword.setError(getString(R.string.error_field_required));
            isValid = false;
        } else if (password.length() < 8) {
            binding.tilPassword.setError(getString(R.string.error_password_length));
            isValid = false;
        } else {
            binding.tilPassword.setError(null);
        }

        // Validação da Confirmação de Password (tem de coincidir com a password)
        if (TextUtils.isEmpty(confirmPassword)) {
            binding.tilConfirmPassword.setError(getString(R.string.error_field_required));
            isValid = false;
        } else if (!confirmPassword.equals(password)) {
            binding.tilConfirmPassword.setError(getString(R.string.error_passwords_do_not_match));
            isValid = false;
        } else {
            binding.tilConfirmPassword.setError(null);
        }

        return isValid;
    }

    private void register() {
        // Definir Endpoint Register
        String url = Constants.getBaseUrl(this) + "/auth/signup";

        // Definir corpo do Request
        JSONObject body = new JSONObject();

        try {
            body.put("username", etUsername.getText().toString());
            body.put("email", etEmail.getText().toString());
            body.put("password", etPassword.getText().toString());
        } catch (JSONException e) {
            // Escrever a exceção para o log
            Log.e("REGISTER", "Error creating JSON object: " + e.getMessage());
        }

        Log.d("REGISTER", "Request body: " + body.toString());

        // Preparar o request com handlers
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, // Method
                url, // URL
                body, // Body
                new Response.Listener<JSONObject>() { // Handler de sucesso
                    @Override
                    public void onResponse(JSONObject response) {
                        // Obter o token
                        String token = response.optString("token");

                        // Guardar o token em Shared Preferences
                        SessionManager.getInstance(RegisterActivity.this).setToken(token);

                        // Toast
                        Toast.makeText(RegisterActivity.this, R.string.register_success, Toast.LENGTH_SHORT).show();

                        // Ir para a Main Activity
                        startActivity(new Intent(RegisterActivity.this, MainActivity.class));

                        // Terminar a Register Activity
                        finish();
                    }
                },
                new Response.ErrorListener() { // Handler de erros
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        String msg;
                        if (volleyError.networkResponse != null) {
                            msg = "Register failed with status code: " + volleyError.networkResponse.statusCode + " : " + new String(volleyError.networkResponse.data);
                            Log.e(String.valueOf(R.string.register_debug_title), msg);
                        } else {
                            msg = volleyError.getMessage();
                            Log.e(String.valueOf(R.string.register_debug_title), msg != null ? msg : R.string.register_failed_no_message + ".");
                        }
                        Toast.makeText(RegisterActivity.this, ApiErrorParser.getMessage(volleyError), Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // Adicionar à queue (fila) de pedidos pelo Volley
        VolleySingleton.getInstance(this).addToRequestQueue(request);

    }
}
