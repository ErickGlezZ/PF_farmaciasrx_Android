package com.example.farmaciasrx.ui.medicos;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.farmaciasrx.R;
import com.example.farmaciasrx.model.Medico;
import com.example.farmaciasrx.model.MedicoResponse;
import com.example.farmaciasrx.repository.MedicoRepository;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VerMedicoActivity extends AppCompatActivity {

    private TextView txtVerId;
    private TextView txtVerSSN;
    private TextView txtVerNombre;
    private TextView txtVerPrimerAp;
    private TextView txtVerSegundoApe;
    private TextView txtVerEspecialidad;
    private TextView txtVerExperiencia;


    private Button btnCerrarDetalle;

    private MedicoRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver_medico);

        inicializarVistas();

        repository = new MedicoRepository(this);

        btnCerrarDetalle.setOnClickListener(v -> finish());

        int idMedico = getIntent().getIntExtra("idMedico", -1);

        if (idMedico == -1) {
            Toast.makeText(
                    this,
                    "No se recibió el identificador del médico.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        consultarMedico(idMedico);
    }

    private void inicializarVistas() {

        txtVerId = findViewById(R.id.txtVerId);
        txtVerSSN = findViewById(R.id.txtVerSSN);
        txtVerNombre = findViewById(R.id.txtVerNombre);
        txtVerPrimerAp = findViewById(R.id.txtVerPrimerAp);
        txtVerSegundoApe = findViewById(R.id.txtVerSegundoApe);
        txtVerEspecialidad = findViewById(R.id.txtVerEspecialidad);
        txtVerExperiencia = findViewById(R.id.txtVerExperiencia);
        //txtVerVersion = findViewById(R.id.txtVerVersion);

        btnCerrarDetalle = findViewById(R.id.btnCerrarDetalle);
    }

    private void consultarMedico(int id) {

        repository.consultarMedico(
                id,
                new Callback<MedicoResponse>() {

                    @Override
                    public void onResponse(
                            Call<MedicoResponse> call,
                            Response<MedicoResponse> response) {

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isOk()) {

                            Medico medico = response.body().getMedico();

                            if (medico == null) {
                                mostrarError("No se encontró la información del médico.");
                                return;
                            }

                            mostrarDatos(medico);

                        } else {

                            mostrarError(
                                    "No se pudo consultar el médico. Código: "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<MedicoResponse> call,
                            Throwable t) {

                        mostrarError(
                                "Error de conexión al consultar el médico."
                        );
                    }
                }
        );
    }

    private void mostrarDatos(Medico medico) {

        txtVerId.setText(String.valueOf(medico.getIdMedico()));
        txtVerSSN.setText(obtenerTexto(medico.getSsn()));
        txtVerNombre.setText(obtenerTexto(medico.getNombre()));
        txtVerPrimerAp.setText(obtenerTexto(medico.getPrimerAp()));
        txtVerSegundoApe.setText(obtenerTexto(medico.getSegundoApe()));
        txtVerEspecialidad.setText(obtenerTexto(medico.getEspecialidad()));

        txtVerExperiencia.setText(
                medico.getAniosExperiencia() + " años"
        );

        //txtVerVersion.setText String.valueOf(medico.getVersion()));
    }

    private String obtenerTexto(String valor) {
        return valor == null || valor.trim().isEmpty()
                ? "No especificado"
                : valor;
    }

    private void mostrarError(String mensaje) {

        Toast.makeText(
                this,
                mensaje,
                Toast.LENGTH_LONG
        ).show();

        finish();
    }
}
