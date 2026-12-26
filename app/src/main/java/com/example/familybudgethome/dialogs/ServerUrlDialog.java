package com.example.familybudgethome.dialogs;

import android.app.Activity;
import androidx.appcompat.app.AlertDialog;
import android.util.Patterns;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import android.content.Intent;
import android.widget.Toast;
import com.example.familybudgethome.R;
import com.example.familybudgethome.activities.LoginActivity;
import com.example.familybudgethome.data.local.SessionManagerSingleton;
import com.example.familybudgethome.utils.ServerConfig;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Diálogo utilitário para visualização e alteração da URL do servidor da API.
 */
public class ServerUrlDialog {

    /**
     * Exibe o diálogo Material para alterar a URL do servidor.
     *
     * @param activity A activity onde o diálogo será apresentado.
     */
    public static void show(Activity activity) {
        // Inflar o layout personalizado do diálogo
        View view = activity.getLayoutInflater().inflate(R.layout.dialog_server_url, null);

        TextInputLayout layout = view.findViewById(R.id.tilServerUrl);
        TextInputEditText input = view.findViewById(R.id.etServerUrl);

        // Inserir a URL atualmente guardada nas SharedPreferences no campo de texto
        input.setText(ServerConfig.getUrl(activity));

        // Construir o diálogo com botões de ação (Guardar / Cancelar)
        AlertDialog dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.dialog_server_url_title)
                .setView(view)
                .setNegativeButton(R.string.dialog_server_url_cancel, null)
                .setPositiveButton(R.string.dialog_server_url_save, null)
                .create();

        // Atribuir um listener personalizado ao botão positivo para validar antes de fechar
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    // Obter e limpar os espaços do texto inserido
                    String url = input.getText().toString().trim();

                    // Validar se o formato da URL é válido
                    if (!Patterns.WEB_URL.matcher(url).matches()) {
                        layout.setError(activity.getString(R.string.dialog_server_url_error));
                        return;
                    }

                    // Guardar a nova URL nas SharedPreferences
                    ServerConfig.setUrl(activity, url);
                    dialog.dismiss();
                })
        );

        // Mostrar o diálogo ao utilizador
        dialog.show();
    }

    /**
     * Configura o comportamento e as animações do menu de botões flutuantes (FABs) de definições.
     * Implementa um padrão de animação Speed Dial com rotação do botão principal e escala/opacidade dos sub-botões.
     *
     * @param activity        A activity atual.
     * @param fabSettingsView A view do container dos FABs (layout_settings_fab).
     */
    public static void setupFab(Activity activity, View fabSettingsView) {
        if (fabSettingsView == null) return;

        View fabMain = fabSettingsView.findViewById(R.id.fabMain);
        View fabServerUrl = fabSettingsView.findViewById(R.id.fabServerUrl);
        View fabClearToken = fabSettingsView.findViewById(R.id.fabClearToken);

        if (fabMain != null) {
            final boolean[] isExpanded = {false};

            fabMain.setOnClickListener(v -> {
                isExpanded[0] = !isExpanded[0];

                if (isExpanded[0]) {
                    // --- ANIMAÇÃO DE ABERTURA (EXPANDIR) ---
                    if (fabServerUrl != null) animateShow(fabServerUrl, 0);
                    if (fabClearToken != null) animateShow(fabClearToken, 40);

                    fabMain.animate()
                            .rotation(135f)
                            .setDuration(250)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();

                } else {
                    // --- ANIMAÇÃO DE FECHO (COLAPSAR) ---
                    if (fabServerUrl != null) animateHide(fabServerUrl);
                    if (fabClearToken != null) animateHide(fabClearToken);

                    fabMain.animate()
                            .rotation(0f)
                            .setDuration(200)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                }
            });

            // Clique no sub-FAB (Servidor): Abre o diálogo de configuração da URL
            if (fabServerUrl != null) {
                fabServerUrl.setOnClickListener(v -> show(activity));
            }

            // Clique no sub-FAB (Limpar Token): Limpa as SharedPreferences e redireciona para o Login
            if (fabClearToken != null) {
                fabClearToken.setOnClickListener(v -> {
                    SessionManagerSingleton.getInstance(activity).clear();
                    Toast.makeText(activity, R.string.token_cleared, Toast.LENGTH_SHORT).show();

                    if (!(activity instanceof LoginActivity)) {
                        Intent intent = new Intent(activity, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        activity.startActivity(intent);
                        activity.finish();
                    }
                });
            }
        }
    }

    private static void animateShow(View view, long startDelay) {
        view.setVisibility(View.VISIBLE);
        view.setAlpha(0f);
        view.setScaleX(0f);
        view.setScaleY(0f);
        view.setTranslationY(30f);

        view.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0f)
                .setStartDelay(startDelay)
                .setDuration(250)
                .setInterpolator(new OvershootInterpolator(1.2f))
                .start();
    }

    private static void animateHide(View view) {
        view.animate()
                .alpha(0f)
                .scaleX(0f)
                .scaleY(0f)
                .translationY(30f)
                .setStartDelay(0)
                .setDuration(200)
                .setInterpolator(new AccelerateInterpolator())
                .withEndAction(() -> view.setVisibility(View.GONE))
                .start();
    }
}
