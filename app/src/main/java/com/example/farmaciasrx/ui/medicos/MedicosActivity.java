package com.example.farmaciasrx.ui.medicos;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.farmaciasrx.R;
import com.example.farmaciasrx.model.Medico;
import com.example.farmaciasrx.model.MedicoListResponse;
import com.example.farmaciasrx.repository.MedicoRepository;
import com.example.farmaciasrx.model.ApiResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MedicosActivity extends AppCompatActivity {

    private RecyclerView rvMedicos;
    private TextView txtTotalMedicos;
    private EditText txtBuscarMedico;
    private Button btnNuevoMedico;

    private MedicoAdapter medicoAdapter;
    private MedicoRepository medicoRepository;

    private final List<Medico> listaCompleta = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medicos);

        inicializarVistas();
        configurarRecyclerView();
        inicializarRepository();
        configurarBusqueda();
        configurarEventos();
    }

    private void inicializarVistas() {

        rvMedicos = findViewById(R.id.rvMedicos);

        txtTotalMedicos = findViewById(R.id.txtTotalMedicos);

        txtBuscarMedico = findViewById(R.id.txtBuscarMedico);

        btnNuevoMedico = findViewById(R.id.btnNuevoMedico);
    }

    private void configurarRecyclerView() {

        medicoAdapter = new MedicoAdapter(
                new MedicoAdapter.OnMedicoActionListener() {

                    @Override
                    public void onVer(Medico medico) {

                        Intent intent = new Intent(
                                MedicosActivity.this,
                                VerMedicoActivity.class
                        );

                        intent.putExtra("idMedico", medico.getIdMedico());

                        startActivity(intent);
                    }

                    @Override
                    public void onEditar(Medico medico) {

                        Intent intent = new Intent(
                                MedicosActivity.this,
                                EditarMedicoActivity.class
                        );

                        intent.putExtra("idMedico", medico.getIdMedico());
                        intent.putExtra("ssn", medico.getSsn());
                        intent.putExtra("nombre", medico.getNombre());
                        intent.putExtra("primerAp", medico.getPrimerAp());
                        intent.putExtra("segundoApe", medico.getSegundoApe());
                        intent.putExtra("especialidad", medico.getEspecialidad());
                        intent.putExtra("aniosExperiencia", medico.getAniosExperiencia());
                        //intent.putExtra("version", medico.getVersion());

                        startActivity(intent);
                    }

                    @Override
                    public void onEliminar(Medico medico) {
                        confirmarEliminacion(medico);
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

        medicoRepository = new MedicoRepository(
                getApplicationContext()
        );
    }

    private void configurarBusqueda() {

        txtBuscarMedico.addTextChangedListener(
                new TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count) {

                        filtrarMedicos(s.toString());
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                    }
                }
        );
    }

    private void filtrarMedicos(String texto) {
        List<Medico> resultados = new ArrayList<>();

        String busqueda = texto == null
                ? ""
                : texto.trim().toLowerCase(Locale.ROOT);

        for (Medico medico : listaCompleta) {

            String id = String.valueOf(medico.getIdMedico());
            String ssn = obtenerTexto(medico.getSsn());
            String nombre = obtenerTexto(medico.getNombre());
            String primerApellido = obtenerTexto(medico.getPrimerAp());
            String segundoApellido = obtenerTexto(medico.getSegundoApe());
            String especialidad = obtenerTexto(medico.getEspecialidad());
            String experiencia = String.valueOf(medico.getAniosExperiencia());
            String version = String.valueOf(medico.getVersion());

            String camposMedico = (
                    id + " " +
                            ssn + " " +
                            nombre + " " +
                            primerApellido + " " +
                            segundoApellido + " " +
                            especialidad + " " +
                            experiencia + " " +
                            version
            ).toLowerCase(Locale.ROOT);

            if (camposMedico.contains(busqueda)) {
                resultados.add(medico);
            }
        }

        medicoAdapter.actualizarLista(resultados);

        txtTotalMedicos.setText(
                "Mostrando " + resultados.size() +
                        " de " + listaCompleta.size() + " médicos"
        );
    }

    private String obtenerTexto(String texto) {

        return texto == null ? "" : texto;
    }

    private void configurarEventos() {

        btnNuevoMedico.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MedicosActivity.this,
                    RegistrarMedicoActivity.class
            );

            startActivity(intent);
        });
    }

    private void eliminarMedico(Medico medico) {

        medicoRepository.eliminarMedico(
                medico.getIdMedico(),
                medico.getVersion(),
                new Callback<ApiResponse>() {

                    @Override
                    public void onResponse(
                            Call<ApiResponse> call,
                            Response<ApiResponse> response) {

                        if (response.isSuccessful()
                                && response.body() != null) {

                            ApiResponse resultado = response.body();

                            if (resultado.isOk()) {

                                Toast.makeText(
                                        MedicosActivity.this,
                                        resultado.getMensaje(),
                                        Toast.LENGTH_LONG
                                ).show();

                                cargarMedicos();

                            } else {

                                Toast.makeText(
                                        MedicosActivity.this,
                                        resultado.getMensaje(),
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } else {

                            String mensaje;

                            switch (response.code()) {
                                case 401:
                                    mensaje = "Tu sesión ha expirado. Inicia sesión nuevamente.";
                                    break;

                                case 403:
                                    mensaje = "No tienes permisos para eliminar médicos. Esta acción es exclusiva del Administrador.";
                                    break;

                                case 404:
                                    mensaje = "El médico ya no existe o fue eliminado.";
                                    break;

                                case 409:
                                    mensaje = "El registro fue modificado o no puede eliminarse. Actualiza la lista.";
                                    break;

                                default:
                                    mensaje = "No se pudo eliminar el médico. Código: "
                                            + response.code();
                                    break;
                            }

                            Toast.makeText(
                                    MedicosActivity.this,
                                    mensaje,
                                    Toast.LENGTH_LONG
                            ).show();

                            cargarMedicos();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ApiResponse> call,
                            Throwable t) {

                        Toast.makeText(
                                MedicosActivity.this,
                                "Error de conexión al intentar eliminar el médico.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void confirmarEliminacion(Medico medico) {

        String nombreCompleto = medico.getNombre() + " "
                + medico.getPrimerAp() + " "
                + medico.getSegundoApe();

        new AlertDialog.Builder(this)
                .setTitle("Eliminar médico")
                .setMessage(
                        "¿Estás seguro de que deseas eliminar al médico "
                                + nombreCompleto.trim()
                                + "?\n\nEsta acción no se puede deshacer."
                )
                .setNegativeButton("Cancelar", (dialog, which) -> {
                    dialog.dismiss();
                })
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    eliminarMedico(medico);
                })
                .show();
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

                            listaCompleta.clear();

                            if (medicos != null) {
                                listaCompleta.addAll(medicos);
                            }

                            filtrarMedicos(
                                    txtBuscarMedico.getText().toString()
                            );

                            if (listaCompleta.isEmpty()) {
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
