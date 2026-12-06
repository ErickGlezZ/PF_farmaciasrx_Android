package com.example.farmaciasrx.ui.medicos;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.farmaciasrx.R;
import com.example.farmaciasrx.model.Medico;
import com.example.farmaciasrx.model.MedicoListResponse;
import com.example.farmaciasrx.repository.MedicoRepository;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MedicosActivity extends AppCompatActivity {

    private RecyclerView rvMedicos;
    private TextView txtTotalMedicos;

    private MedicoAdapter medicoAdapter;
    private MedicoRepository medicoRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medicos);

        inicializarVistas();
        configurarRecyclerView();
        inicializarRepository();

        cargarMedicos();
    }

    private void inicializarVistas() {

        rvMedicos = findViewById(R.id.rvMedicos);

        txtTotalMedicos =
                findViewById(R.id.txtTotalMedicos);
    }

    private void configurarRecyclerView() {

        medicoAdapter = new MedicoAdapter(
                new MedicoAdapter.OnMedicoActionListener() {

                    @Override
                    public void onVer(Medico medico) {
                        Toast.makeText(
                                MedicosActivity.this,
                                "Médico: " + medico.getNombre(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    @Override
                    public void onEditar(Medico medico) {
                        Toast.makeText(
                                MedicosActivity.this,
                                "Editar médico: " + medico.getNombre(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    @Override
                    public void onEliminar(Medico medico) {
                        Toast.makeText(
                                MedicosActivity.this,
                                "Eliminar médico: " + medico.getNombre(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );

        rvMedicos.setLayoutManager(
                new LinearLayoutManager(this)
        );

        rvMedicos.setAdapter(medicoAdapter);

        rvMedicos.setHasFixedSize(true);
    }

    private void inicializarRepository() {

        medicoRepository =
                new MedicoRepository(getApplicationContext());
    }

    private void cargarMedicos() {

        medicoRepository.listarMedicos(
                new Callback<MedicoListResponse>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<MedicoListResponse> call,
                            @NonNull Response<MedicoListResponse> response) {

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isOk()) {

                            List<Medico> medicos =
                                    response.body().getMedicos();

                            if (medicos == null) {
                                medicos = new ArrayList<>();
                            }

                            medicoAdapter.actualizarLista(medicos);

                            txtTotalMedicos.setText(
                                    "Total de médicos: "
                                            + medicos.size()
                            );

                            if (medicos.isEmpty()) {
                                Toast.makeText(
                                        MedicosActivity.this,
                                        "No hay médicos registrados.",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }

                        } else {

                            mostrarError(response.code());
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<MedicoListResponse> call,
                            @NonNull Throwable t) {

                        Toast.makeText(
                                MedicosActivity.this,
                                "Error de conexión: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void mostrarError(int codigo) {

        String mensaje;

        switch (codigo) {

            case 401:
                mensaje = "La sesión expiró. Inicia sesión nuevamente.";
                break;

            case 403:
                mensaje = "No tienes permiso para realizar esta operación.";
                break;

            case 404:
                mensaje = "No se encontró el recurso solicitado.";
                break;

            case 500:
                mensaje = "Error interno del servidor.";
                break;

            default:
                mensaje = "Error al consultar médicos. Código: " + codigo;
                break;
        }

        Toast.makeText(
                this,
                mensaje,
                Toast.LENGTH_LONG
        ).show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (medicoRepository != null) {
            cargarMedicos();
        }
    }
}
