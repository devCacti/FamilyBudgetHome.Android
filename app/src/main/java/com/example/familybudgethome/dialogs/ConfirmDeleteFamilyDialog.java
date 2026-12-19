package com.example.familybudgethome.dialogs;

import android.app.Activity;

import androidx.appcompat.app.AlertDialog;

import com.example.familybudgethome.databinding.DialogConfirmDeleteFamilyBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Diálogo de confirmação para eliminar a família.
 */
public class ConfirmDeleteFamilyDialog {

    public static void show(Activity activity, String familyName, Runnable onConfirm) {
        DialogConfirmDeleteFamilyBinding dialogBinding =
                DialogConfirmDeleteFamilyBinding.inflate(activity.getLayoutInflater());

        // Definir o texto do nome da família no diálogo
        dialogBinding.tvDialogFamilyName.setText(familyName);

        // Criar e mostrar o diálogo
        AlertDialog dialog = new MaterialAlertDialogBuilder(activity)
                .setView(dialogBinding.getRoot())
                .create();

        // Configurar os botões do diálogo
        dialogBinding.btnDialogCancel.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.btnDialogConfirmDelete.setOnClickListener(v -> {
            dialog.dismiss();
            if (onConfirm != null) {
                onConfirm.run();
            }
        });

        dialog.show();
    }
}