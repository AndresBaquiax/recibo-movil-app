package com.example.proyecto_2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MenuPrincipal extends AppCompatActivity {

    private Button btnUsuarios, btnEquipo, btnSolicitudes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu_principal);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnUsuarios = findViewById(R.id.btnUsuarios);
        btnEquipo = findViewById(R.id.btnEquipo);
        btnSolicitudes = findViewById(R.id.btnSolicitudes);

        btnUsuarios.setOnClickListener(v -> {
            Intent intent = new Intent(MenuPrincipal.this, Usuarios.class);
            startActivity(intent);
        });

        btnEquipo.setOnClickListener(v -> {
            Intent intent = new Intent(MenuPrincipal.this, Equipo.class);
            startActivity(intent);
        });

        btnSolicitudes.setOnClickListener(v -> {
            Intent intent = new Intent(MenuPrincipal.this, Solicitud_Equipo.class);
            startActivity(intent);
        });
    }
}
