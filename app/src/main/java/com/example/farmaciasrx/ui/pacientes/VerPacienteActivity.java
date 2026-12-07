package com.example.farmaciasrx.ui.pacientes;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.farmaciasrx.R;
import com.example.farmaciasrx.model.Paciente;
import com.example.farmaciasrx.model.PacienteResponse;
import com.example.farmaciasrx.repository.PacienteRepository;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VerPacienteActivity extends AppCompatActivity {

    private TextView txtId;
    private TextView txtSSN;
    private TextView txtNombre;
    private TextView txtEdad;
    private TextView txtMedico;
    private TextView txtCalle;
    private TextView txtNumero;
    private TextView txtColonia;
    private TextView txtCodigoPostal;

    private PacienteRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver_paciente);

        repository = new PacienteRepository(this);

        inicializarVistas();

        int id = getIntent().getIntExtra("idPaciente", -1);

        if (id <= 0) {
            Toast.makeText(
                    this,
                    "ID de paciente inválido.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        consultarPaciente(id);
    }

    private void inicializarVistas() {

        txtId = findViewById(R.id.txtVerIdPaciente);
        txtSSN = findViewById(R.id.txtVerSSN);
        txtNombre = findViewById(R.id.txtVerNombre);
        txtEdad = findViewById(R.id.txtVerEdad);
        txtMedico = findViewById(R.id.txtVerMedico);
        txtCalle = findViewById(R.id.txtVerCalle);
        txtNumero = findViewById(R.id.txtVerNumero);
        txtColonia = findViewById(R.id.txtVerColonia);
        txtCodigoPostal = findViewById(R.id.txtVerCodigoPostal);


    }

    private void consultarPaciente(int id) {

        repository.consultarPaciente(
                id,
                new Callback<PacienteResponse>() {

                    @Override
                    public void onResponse(
                            Call<PacienteResponse> call,
                            Response<PacienteResponse> response
                    ) {

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isOk()
                                && response.body().getDatos() != null) {

                            mostrarPaciente(response.body().getDatos());

                        } else {
                            Toast.makeText(
                                    VerPacienteActivity.this,
                                    "No se pudo consultar el paciente.",
                                    Toast.LENGTH_LONG
                            ).show();

                            finish();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<PacienteResponse> call,
                            Throwable t
                    ) {
                        Toast.makeText(
                                VerPacienteActivity.this,
                                "Error de conexión.",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();
                    }
                }
        );
    }

    private void mostrarPaciente(Paciente p) {

        txtId.setText(String.valueOf(p.getIdPaciente()));
        txtSSN.setText(p.getSsn());
        txtNombre.setText(p.getNombreCompleto());
        txtEdad.setText(p.getEdad() + " años");

        txtMedico.setText(
                p.getIdMedicoCabecera() == null
                        ? "Sin médico de cabecera"
                        : "ID del médico: " + p.getIdMedicoCabecera()
        );

        txtCalle.setText(p.getCalle());
        txtNumero.setText(p.getNumero());
        txtColonia.setText(p.getColonia());
        txtCodigoPostal.setText(p.getCodigoPostal());
    }
}
