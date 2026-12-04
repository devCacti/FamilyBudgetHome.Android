package com.example.familybudgethome.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.familybudgethome.R;
import com.example.familybudgethome.databinding.ActivityFamilySettingsBinding;
import com.example.familybudgethome.databinding.DialogConfirmDeleteFamilyBinding;
import com.example.familybudgethome.network.VolleySingleton;
import com.example.familybudgethome.utils.ApiErrorParser;
import com.example.familybudgethome.utils.Constants;
import com.example.familybudgethome.utils.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class FamilySettingsActivity extends AppCompatActivity {

    private ActivityFamilySettingsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityFamilySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.familySettingsRoot, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bottomPadding = Math.max(systemBars.bottom, ime.bottom);
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, bottomPadding);
            return insets;
        });

        // Configurar o subtítulo por defeito
        // Implementação do nome da Família será implementada depois
        String familyName = binding.etFamilyName.getText() != null
                ? binding.etFamilyName.getText().toString().trim() : "";
        if (familyName.isEmpty()) {
            familyName = "Família Projeto";
            binding.etFamilyName.setText(familyName);
        }
        binding.tvFamilySubtitle.setText(getString(R.string.family_settings_subtitle_format, familyName));

        binding.btnDeleteFamily.setOnClickListener(v -> showDeleteConfirmationDialog());
    }

    private void showDeleteConfirmationDialog() {
        DialogConfirmDeleteFamilyBinding dialogBinding = DialogConfirmDeleteFamilyBinding.inflate(getLayoutInflater());

        String familyName = binding.etFamilyName.getText() != null
                ? binding.etFamilyName.getText().toString().trim() : "Família Projeto";
        dialogBinding.tvDialogFamilyName.setText(familyName);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(dialogBinding.getRoot())
                .setCancelable(true)
                .create();

        dialogBinding.btnDialogCancel.setOnClickListener(v -> dialog.dismiss());

        dialogBinding.btnDialogConfirmDelete.setOnClickListener(v -> {
            dialog.dismiss();
            deleteFamily();
        });

        dialog.show();
    }

    private void deleteFamily() {
        int familyId = SessionManager.getInstance(this).getFamilyId();
        if (familyId == -1) {
            showGlobalError("Não está em nenhuma família");
            return;
        }

        String url = Constants.getBaseUrl(this) + "/familia" + "/" + familyId;

        Log.d("FAMILY_SETTINGS", "Deleting family request to URL: " + url);

        binding.btnDeleteFamily.setEnabled(false);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        binding.btnDeleteFamily.setEnabled(true);

                        String message = response.optString("message");
                        Toast.makeText(FamilySettingsActivity.this, message, Toast.LENGTH_SHORT).show();

                        // Limpar o ID da família guardado localmente
                        SessionManager.getInstance(FamilySettingsActivity.this).setFamilyId(-1);

                        // Redirecionar para a MainActivity após eliminar a família
                        Intent intent = new Intent(FamilySettingsActivity.this, MainActivity.class);

                        // Limpa o histórico de ecrãs para impedir que o utilizador
                        // volte às definições ou a ecrãs da família já eliminada ao carregar em "Voltar"
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        binding.btnDeleteFamily.setEnabled(true);
                        String parsedError = ApiErrorParser.getMessage(volleyError);
                        showGlobalError(parsedError);
                        Toast.makeText(FamilySettingsActivity.this, parsedError, Toast.LENGTH_SHORT).show();
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                String token = SessionManager.getInstance(FamilySettingsActivity.this).getToken();
                if (token != null && !token.isEmpty()) {
                    headers.put("Authorization", "Bearer " + token);
                }
                return headers;
            }
        };

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void showGlobalError(String message) {
        binding.tvError.setText(message);
        binding.tvError.setVisibility(View.VISIBLE);
    }
}
