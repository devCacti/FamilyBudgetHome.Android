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

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.familybudgethome.R;
import com.example.familybudgethome.data.models.Familia;
import com.example.familybudgethome.databinding.ActivityFamilySettingsBinding;
import com.example.familybudgethome.dialogs.ConfirmDeleteFamilyDialog;
import com.example.familybudgethome.network.VolleySingleton;
import com.example.familybudgethome.utils.ApiErrorParser;
import com.example.familybudgethome.utils.Constants;
import com.example.familybudgethome.data.local.SessionManager;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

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
        // Vai buscar o id da familia a eliminar, se não existir, o id fica a -1
        int familyId = (familia != null) ? familia.getId() : -1;

        // Se não houver familia para eliminar, o utilizador é informado que não há familia para eliminar
        if (familyId == -1) {
            Toast.makeText(this, "Erro ao eliminar a família (ID inválido)", Toast.LENGTH_SHORT).show();
            return;
        }

        // Vai buscar o url para eliminar a família `familia/{id}`
        String url = Constants.getBaseUrl(this) + "/familia" + "/" + familyId;

        // Dá log do url a ser usado para eliminar a familia
        Log.d("FAMILY_SETTINGS", "Deleting family request to URL: " + url);

        // Desativar o botão para evitar cliques duplicados
        binding.btnDeleteFamily.setEnabled(false);

        // Preparar o request com handlers
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,
                new Response.Listener<JSONObject>() {
                    // Quando o pedido é bem-sucedido, voltar para a CreateJoinFamilyActivity
                    @Override
                    public void onResponse(JSONObject response) {
                        // Voltar a ativar o botão
                        binding.btnDeleteFamily.setEnabled(true);

                        // Indicar a mensagem que o servidor deu
                        String message = response.optString("message");
                        Toast.makeText(FamilySettingsActivity.this, message, Toast.LENGTH_SHORT).show();

                        // Limpar a sessão da família
                        SessionManager.getInstance(FamilySettingsActivity.this).clearFamilia();

                        // Voltar para a CreateJoinFamilyActivity
                        Intent intent = new Intent(FamilySettingsActivity.this, CreateJoinFamilyActivity.class);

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
