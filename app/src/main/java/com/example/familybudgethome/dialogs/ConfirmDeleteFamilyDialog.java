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

        dialogBinding.tvDialogFamilyName.setText(familyName);

        AlertDialog dialog = new MaterialAlertDialogBuilder(activity)
                .setView(dialogBinding.getRoot())
                .create();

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