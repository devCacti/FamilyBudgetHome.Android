package com.example.familybudgethome.activities;

import android.content.Intent;
import android.os.Bundle;
import android.se.omapi.Session;
import android.util.Log;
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
import org.json.JSONException;
import org.json.JSONObject;

import com.example.familybudgethome.R;
import com.example.familybudgethome.databinding.ActivityLoginBinding;
import com.example.familybudgethome.dialogs.ServerUrlDialog;
import com.example.familybudgethome.network.VolleySingleton;
import com.example.familybudgethome.utils.ApiErrorParser;
import com.example.familybudgethome.utils.Constants;
import com.example.familybudgethome.utils.SessionManager;

import org.json.JSONException;
import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;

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
        // Definir Endpoint Login
        String url = Constants.getBaseUrl(this) + "/auth/login";

        // Definir corpo do Request
        JSONObject body = new JSONObject();
        try {
            body.put("username", etUsername.getText().toString());
            body.put("password", etPassword.getText().toString());
        } catch (JSONException e) {
            // Escrever a exceção para o log
            Log.e("LOGIN", "Error creating JSON object: " + e.getMessage());
        }

        Log.d("LOGIN", "Request body: " + body.toString());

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
                        SessionManager.getInstance(LoginActivity.this).setToken(token);

                        // Toast
                        Toast.makeText(LoginActivity.this, R.string.login_success, Toast.LENGTH_SHORT).show();

                        // Ir para a Main Activity
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));

                        // Terminar a Login Activity
                        finish();
                    }
                },
                new Response.ErrorListener() { // Handler de erros
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        String msg;

                        if (volleyError.networkResponse != null) {
                            msg = "Login failed with status code: " + volleyError.networkResponse.statusCode + " : " + new String(volleyError.networkResponse.data);
                            Log.e(String.valueOf(R.string.login_debug_title), msg);
                        } else {
                            msg = volleyError.getMessage();
                            Log.e(String.valueOf(R.string.login_debug_title), msg != null ? msg : R.string.login_failed_no_message + ".");
                        }
                        Toast.makeText(LoginActivity.this, ApiErrorParser.getMessage(volleyError), Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // Adicionar à queue (fila) de pedidos pelo Volley
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }
}
