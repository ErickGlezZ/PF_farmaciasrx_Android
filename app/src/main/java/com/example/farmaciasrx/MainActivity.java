package com.example.farmaciasrx;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.farmaciasrx.data.SessionManager;
import com.example.farmaciasrx.ui.medicos.MedicosActivity;
import com.example.farmaciasrx.ui.pacientes.PacientesActivity;
import com.example.farmaciasrx.ui.recetas.RecetasActivity;

public class MainActivity extends AppCompatActivity {

    private Button btnMedicos;
    private Button btnPacientes;
    private Button btnRecetas;
    private Button btnCerrarSesion;

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(
                getApplicationContext()
        );

        if (!sessionManager.isSessionActive()) {
            regresarLogin();
            return;
        }

        setContentView(R.layout.activity_main);

        inicializarVistas();
        configurarEventos();
    }

    private void inicializarVistas() {

        btnMedicos = findViewById(R.id.btnMedicos);
        btnPacientes = findViewById(R.id.btnPacientes);
        btnRecetas = findViewById(R.id.btnRecetas);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
    }

    private void configurarEventos() {

        btnMedicos.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    MedicosActivity.class
            );

            startActivity(intent);
        });

        btnPacientes.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    PacientesActivity.class
            );

            startActivity(intent);
        });

        btnRecetas.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    RecetasActivity.class
            );

            startActivity(intent);
        });

        btnCerrarSesion.setOnClickListener(v -> cerrarSesion());
    }

    private void cerrarSesion() {

        sessionManager.clearSession();

        Toast.makeText(
                this,
                "Sesión cerrada correctamente.",
                Toast.LENGTH_SHORT
        ).show();

        regresarLogin();
    }

    private void regresarLogin() {

        Intent intent = new Intent(
                MainActivity.this,
                com.example.farmaciasrx.ui.auth.LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
