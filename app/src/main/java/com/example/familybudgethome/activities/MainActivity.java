package com.example.familybudgethome.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.familybudgethome.R;
import com.example.familybudgethome.databinding.ActivityMainBinding;
import com.example.familybudgethome.dialogs.ServerUrlDialog;
import com.example.familybudgethome.data.local.SessionManagerSingleton;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.btnClearToken.setOnClickListener(v -> {
            SessionManagerSingleton.getInstance(MainActivity.this).clear();
            Toast.makeText(MainActivity.this, R.string.token_cleared, Toast.LENGTH_SHORT).show();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });

        // Configurar o menu de botões flutuantes (FABs) de definições
        ServerUrlDialog.setupFab(this, binding.fabSettings.getRoot());
    }
}
