package com.example.farmaciasrx.ui.recetas;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.farmaciasrx.R;
import com.example.farmaciasrx.model.Receta;
import com.example.farmaciasrx.model.RecetaResponse;
import com.example.farmaciasrx.repository.RecetaRepository;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VerRecetaActivity extends AppCompatActivity {

    private TextView txtId;
    private TextView txtMedico;
    private TextView txtPaciente;
    private TextView txtMedicamento;
    private TextView txtFecha;
    private TextView txtCantidad;
    private TextView txtUnidad;
    private TextView txtIndicaciones;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver_receta);

        txtId = findViewById(R.id.txtDetalleIdReceta);
        txtMedico = findViewById(R.id.txtDetalleMedico);
        txtPaciente = findViewById(R.id.txtDetallePaciente);
        txtMedicamento = findViewById(R.id.txtDetalleMedicamento);
        txtFecha = findViewById(R.id.txtDetalleFecha);
        txtCantidad = findViewById(R.id.txtDetalleCantidad);
        txtUnidad = findViewById(R.id.txtDetalleUnidad);
        txtIndicaciones = findViewById(R.id.txtDetalleIndicaciones);

        int id = getIntent().getIntExtra("idReceta", -1);

        if (id == -1) {
            finish();
            return;
        }

        consultarReceta(id);
    }

    private void consultarReceta(int id) {
        RecetaRepository repository = new RecetaRepository(this);

        repository.consultarReceta(
                id,
                new Callback<RecetaResponse>() {
                    @Override
                    public void onResponse(
                            Call<RecetaResponse> call,
                            Response<RecetaResponse> response
                    ) {
                        if (!response.isSuccessful()
                                || response.body() == null
                                || response.body().getDatos() == null) {

                            Toast.makeText(
                                    VerRecetaActivity.this,
                                    "No se pudo consultar la receta.",
                                    Toast.LENGTH_SHORT
                            ).show();

                            finish();
                            return;
                        }

                        mostrarDatos(response.body().getDatos());
                    }

                    @Override
                    public void onFailure(
                            Call<RecetaResponse> call,
                            Throwable t
                    ) {
                        Toast.makeText(
                                VerRecetaActivity.this,
                                "Error de conexión.",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();
                    }
                }
        );
    }

    private void mostrarDatos(Receta receta) {
        txtId.setText(String.valueOf(receta.getIdReceta()));
        txtMedico.setText(String.valueOf(receta.getIdMedico()));
        txtPaciente.setText(String.valueOf(receta.getIdPaciente()));
        txtMedicamento.setText(receta.getMedicamento());
        txtFecha.setText(receta.getFecha());
        txtCantidad.setText(String.valueOf(receta.getCantidad()));
        txtUnidad.setText(receta.getUnidad());
        txtIndicaciones.setText(receta.getIndicaciones());
    }
}
