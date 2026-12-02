package com.example.familybudgethome.dialogs;

import android.app.Activity;
import androidx.appcompat.app.AlertDialog;
import android.util.Patterns;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import com.example.familybudgethome.R;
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
     * Implementa um padrão de animação Speed Dial com rotação do botão principal e escala/opacidade do sub-botão.
     *
     * @param activity        A activity atual.
     * @param fabSettingsView A view do container dos FABs (layout_settings_fab).
     */
    public static void setupFab(Activity activity, View fabSettingsView) {
        if (fabSettingsView == null) return;

        View fabMain = fabSettingsView.findViewById(R.id.fabMain);
        View fabServerUrl = fabSettingsView.findViewById(R.id.fabServerUrl);

        if (fabMain != null && fabServerUrl != null) {
            // Guardar o estado de expansão do menu
            final boolean[] isExpanded = {false};

            fabMain.setOnClickListener(v -> {
                isExpanded[0] = !isExpanded[0];

                if (isExpanded[0]) {
                    // --- ANIMAÇÃO DE ABERTURA (EXPANDIR) ---

                    // 1. Preparar o sub-FAB no estado inicial (invisível, encolhido e ligeiramente deslocado)
                    fabServerUrl.setVisibility(View.VISIBLE);
                    fabServerUrl.setAlpha(0f);
                    fabServerUrl.setScaleX(0f);
                    fabServerUrl.setScaleY(0f);
                    fabServerUrl.setTranslationY(30f);

                    // 2. Animar a entrada do sub-FAB com um efeito elástico (Overshoot)
                    fabServerUrl.animate()
                            .alpha(1f)
                            .scaleX(1f)
                            .scaleY(1f)
                            .translationY(0f)
                            .setDuration(250)
                            .setInterpolator(new OvershootInterpolator(1.2f))
                            .start();

                    // 3. Rodar o FAB principal (engrenagem) 135 graus para dar feedback visual de abertura
                    fabMain.animate()
                            .rotation(135f)
                            .setDuration(250)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();

                } else {
                    // --- ANIMAÇÃO DE FECHO (COLAPSAR) ---

                    // 1. Animar a saída do sub-FAB (encolher e desaparecer)
                    fabServerUrl.animate()
                            .alpha(0f)
                            .scaleX(0f)
                            .scaleY(0f)
                            .translationY(30f)
                            .setDuration(200)
                            .setInterpolator(new AccelerateInterpolator())
                            .withEndAction(() -> fabServerUrl.setVisibility(View.GONE))
                            .start();

                    // 2. Rodar o FAB principal de volta aos 0 graus
                    fabMain.animate()
                            .rotation(0f)
                            .setDuration(200)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                }
            });

            // Clique no sub-FAB (Servidor): Abre o diálogo de configuração da URL
            fabServerUrl.setOnClickListener(v -> show(activity));
        }
    }
}
