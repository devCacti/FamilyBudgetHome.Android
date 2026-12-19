package com.example.familybudgethome.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.util.Pair;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.familybudgethome.R;
import com.example.familybudgethome.data.models.Familia;
import com.example.familybudgethome.data.models.User;
import com.example.familybudgethome.data.repository.AuthRepository;
import com.example.familybudgethome.databinding.ActivityCreateJoinFamilyBinding;
import com.example.familybudgethome.network.ApiCallback;
import com.example.familybudgethome.network.VolleySingleton;
import com.example.familybudgethome.utils.ApiErrorParser;
import com.example.familybudgethome.utils.Constants;
import com.example.familybudgethome.data.local.SessionManager;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class CreateJoinFamilyActivity extends AppCompatActivity {

    private ActivityCreateJoinFamilyBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityCreateJoinFamilyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.familyRoot, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bottomPadding = Math.max(systemBars.bottom, ime.bottom);
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, bottomPadding);
            return insets;
        });

        setupListeners();

        // Verificar o estado atual via auth/me
        AuthRepository authRepo = new AuthRepository(this);
        authRepo.getCurrentUser(new ApiCallback<Pair<User, Familia>>() {
            @Override
            public void onSuccess(Pair<User, Familia> response) {
                if (response != null && response.second != null && response.second.getId() > 0) {
                    SessionManager.getInstance(CreateJoinFamilyActivity.this).saveFamilia(response.second);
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
        String url = Constants.getBaseUrl(this) + "/familia";

        // Definir corpo do Request
        JSONObject body = new JSONObject();
        try {
            body.put("nome", familyName);
        } catch (JSONException e) {
            Log.e(getString(R.string.create_family_debug_title), "Error creating JSON object: " + e.getMessage());
        }

        Log.d(getString(R.string.create_family_debug_title), "Request body: " + body.toString());

        // Desativar botão para evitar cliques duplicados
        binding.btnCreateFamily.setEnabled(false);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        binding.btnCreateFamily.setEnabled(true);

                        Toast.makeText(CreateJoinFamilyActivity.this, R.string.create_family_success, Toast.LENGTH_SHORT).show();

                        JSONObject familiaJson = (response != null && response.has("familia"))
                                ? response.optJSONObject("familia") : response;
                        Familia familia =
                                AuthRepository.parseFamilia(familiaJson);

                        if (familia != null) {
                            SessionManager.getInstance(CreateJoinFamilyActivity.this).saveFamilia(familia);
                        }

                        Intent intent = new Intent(CreateJoinFamilyActivity.this, FamilyActivity.class);
                        if (familia != null) {
                            intent.putExtra(FamilyActivity.EXTRA_FAMILIA, familia);
                        }
                        startActivity(intent);
                        finish();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        binding.btnCreateFamily.setEnabled(true);
                        String debugTag = getString(R.string.create_family_debug_title);

                        if (volleyError.networkResponse != null) {
                            String msg = "Create family failed with status code: " + volleyError.networkResponse.statusCode + " : " + new String(volleyError.networkResponse.data);
                            Log.e(debugTag, msg);
                        } else {
                            String msg = volleyError.getMessage();
                            Log.e(debugTag, msg != null ? msg : getString(R.string.create_family_failed_no_message));
                        }

                        String parsedError = ApiErrorParser.getMessage(volleyError);
                        showGlobalError(parsedError);
                        Toast.makeText(CreateJoinFamilyActivity.this, parsedError, Toast.LENGTH_SHORT).show();
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                String token = SessionManager.getInstance(CreateJoinFamilyActivity.this).getToken();
                if (token != null && !token.isEmpty()) {
                    headers.put("Authorization", "Bearer " + token);
                }
                return headers;
            }
        };

        VolleySingleton.getInstance(this).addToRequestQueue(request);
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