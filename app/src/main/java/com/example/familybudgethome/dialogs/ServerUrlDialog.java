package com.example.familybudgethome.dialogs;

import android.app.Activity;
import androidx.appcompat.app.AlertDialog;
import android.util.Patterns;
import android.view.View;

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
     * Configura o comportamento dos botões flutuantes (FABs) de definições.
     * Alterna a visibilidade do botão secundário e associa o clique para abrir o diálogo de URL.
     *
     * @param activity        A activity atual.
     * @param fabSettingsView A view do container dos FABs (layout_settings_fab).
     */
    public static void setupFab(Activity activity, View fabSettingsView) {
        if (fabSettingsView == null) return;

        View fabMain = fabSettingsView.findViewById(R.id.fabMain);
        View fabServerUrl = fabSettingsView.findViewById(R.id.fabServerUrl);

        if (fabMain != null && fabServerUrl != null) {
            // Clique no FAB principal (Engrenagem): Mostra/Esconde o sub-FAB (Servidor)
            fabMain.setOnClickListener(v -> {
                boolean isVisible = fabServerUrl.getVisibility() == View.VISIBLE;
                fabServerUrl.setVisibility(isVisible ? View.GONE : View.VISIBLE);
            });

            // Clique no sub-FAB (Servidor): Abre o diálogo de configuração de URL
            fabServerUrl.setOnClickListener(v -> show(activity));
        }
    }
}
