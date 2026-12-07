package com.example.farmaciasrx.ui.recetas;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.farmaciasrx.R;
import com.example.farmaciasrx.model.Medico;
import com.example.farmaciasrx.model.MedicoListResponse;
import com.example.farmaciasrx.model.Paciente;
import com.example.farmaciasrx.model.PacienteListResponse;
import com.example.farmaciasrx.model.Receta;
import com.example.farmaciasrx.model.RecetaDeleteResponse;
import com.example.farmaciasrx.model.RecetaListResponse;
import com.example.farmaciasrx.repository.MedicoRepository;
import com.example.farmaciasrx.repository.PacienteRepository;
import com.example.farmaciasrx.repository.RecetaRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecetasActivity extends AppCompatActivity
        implements RecetaAdapter.OnRecetaActionListener {

    private RecyclerView rvRecetas;
    private EditText txtBuscar;
    private TextView txtTotal;

    private RecetaAdapter adapter;

    private RecetaRepository recetaRepository;
    private MedicoRepository medicoRepository;
    private PacienteRepository pacienteRepository;

    private final List<Receta> listaCompleta = new ArrayList<>();

    private final Map<Integer, String> nombresMedicos = new HashMap<>();
    private final Map<Integer, String> nombresPacientes = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recetas);

        rvRecetas = findViewById(R.id.rvRecetas);
        txtBuscar = findViewById(R.id.txtBuscarReceta);
        txtTotal = findViewById(R.id.txtTotalRecetas);

        Button btnNueva = findViewById(R.id.btnNuevaReceta);

        recetaRepository = new RecetaRepository(this);
        medicoRepository = new MedicoRepository(this);
        pacienteRepository = new PacienteRepository(this);

        adapter = new RecetaAdapter(this);

        rvRecetas.setLayoutManager(new LinearLayoutManager(this));
        rvRecetas.setAdapter(adapter);

        btnNueva.setOnClickListener(v -> {
            startActivity(new Intent(
                    this,
                    FormularioRecetaActivity.class
            ));
        });

        configurarBusqueda();
        cargarRelaciones();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (recetaRepository != null) {
            cargarRecetas();
        }
    }

    private void configurarBusqueda() {
        txtBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after
            ) {}

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count
            ) {
                filtrarRecetas(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void cargarRelaciones() {
        medicoRepository.listarMedicos(
                new Callback<MedicoListResponse>() {
                    @Override
                    public void onResponse(
                            Call<MedicoListResponse> call,
                            Response<MedicoListResponse> response
                    ) {
                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().getMedicos() != null) {

                            for (Medico medico : response.body().getMedicos()) {
                                String nombre = medico.getNombre()
                                        + " " + medico.getPrimerAp()
                                        + " " + medico.getSegundoApe();

                                nombresMedicos.put(
                                        medico.getIdMedico(),
                                        nombre.trim()
                                );
                            }

                            adapter.establecerRelaciones(
                                    nombresMedicos,
                                    nombresPacientes
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<MedicoListResponse> call,
                            Throwable t
                    ) {
                        // El listado sigue mostrando el identificador.
                    }
                }
        );

        pacienteRepository.listarPacientes(
                new Callback<PacienteListResponse>() {
                    @Override
                    public void onResponse(
                            Call<PacienteListResponse> call,
                            Response<PacienteListResponse> response
                    ) {
                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().getDatos() != null) {

                            for (Paciente paciente : response.body().getDatos()) {
                                nombresPacientes.put(
                                        paciente.getIdPaciente(),
                                        paciente.getNombreCompleto().trim()
                                );
                            }

                            adapter.establecerRelaciones(
                                    nombresMedicos,
                                    nombresPacientes
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<PacienteListResponse> call,
                            Throwable t
                    ) {
                        // El listado sigue mostrando el identificador.
                    }
                }
        );
    }

    private void cargarRecetas() {
        recetaRepository.listarRecetas(
                new Callback<RecetaListResponse>() {
                    @Override
                    public void onResponse(
                            Call<RecetaListResponse> call,
                            Response<RecetaListResponse> response
                    ) {
                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isOk()) {

                            listaCompleta.clear();

                            if (response.body().getDatos() != null) {
                                listaCompleta.addAll(
                                        response.body().getDatos()
                                );
                            }

                            filtrarRecetas(txtBuscar.getText().toString());

                        } else {
                            Toast.makeText(
                                    RecetasActivity.this,
                                    "No se pudieron cargar las recetas.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<RecetaListResponse> call,
                            Throwable t
                    ) {
                        Toast.makeText(
                                RecetasActivity.this,
                                "Error de conexión al cargar recetas.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    private void filtrarRecetas(String texto) {
        String busqueda = texto.toLowerCase(Locale.ROOT).trim();

        List<Receta> filtradas = new ArrayList<>();

        for (Receta receta : listaCompleta) {
            String medico = nombresMedicos.getOrDefault(
                    receta.getIdMedico(),
                    ""
            );

            String paciente = nombresPacientes.getOrDefault(
                    receta.getIdPaciente(),
                    ""
            );

            String contenido = (
                    receta.getIdReceta() + " " +
                            receta.getIdMedico() + " " +
                            receta.getIdPaciente() + " " +
                            medico + " " +
                            paciente + " " +
                            receta.getMedicamento() + " " +
                            receta.getFecha() + " " +
                            receta.getCantidad() + " " +
                            receta.getUnidad() + " " +
                            receta.getIndicaciones() + " " +
                            receta.getVersion()
            ).toLowerCase(Locale.ROOT);

            if (contenido.contains(busqueda)) {
                filtradas.add(receta);
            }
        }

        adapter.actualizarLista(filtradas);
        txtTotal.setText("Total de recetas: " + filtradas.size());
    }

    @Override
    public void onVer(Receta receta) {
        Intent intent = new Intent(this, VerRecetaActivity.class);
        intent.putExtra("idReceta", receta.getIdReceta());
        startActivity(intent);
    }

    @Override
    public void onEditar(Receta receta) {
        Intent intent = new Intent(
                this,
                FormularioRecetaActivity.class
        );

        intent.putExtra("idReceta", receta.getIdReceta());
        startActivity(intent);
    }

    @Override
    public void onEliminar(Receta receta) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar receta")
                .setMessage(
                        "¿Estás seguro de que deseas eliminar la receta #"
                                + receta.getIdReceta() + "?"
                )
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Eliminar", (dialog, which) ->
                        eliminarReceta(receta)
                )
                .show();
    }

    private void eliminarReceta(Receta receta) {
        recetaRepository.eliminarReceta(
                receta.getIdReceta(),
                receta.getVersion(),
                new Callback<RecetaDeleteResponse>() {
                    @Override
                    public void onResponse(
                            Call<RecetaDeleteResponse> call,
                            Response<RecetaDeleteResponse> response
                    ) {
                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isOk()) {

                            Toast.makeText(
                                    RecetasActivity.this,
                                    response.body().getMensaje(),
                                    Toast.LENGTH_SHORT
                            ).show();

                            cargarRecetas();

                        } else if (response.code() == 403) {
                            Toast.makeText(
                                    RecetasActivity.this,
                                    "Solo un Administrador puede eliminar recetas.",
                                    Toast.LENGTH_LONG
                            ).show();

                        } else if (response.code() == 409) {
                            Toast.makeText(
                                    RecetasActivity.this,
                                    "La receta fue modificada. Actualiza el listado.",
                                    Toast.LENGTH_LONG
                            ).show();

                            cargarRecetas();

                        } else {
                            Toast.makeText(
                                    RecetasActivity.this,
                                    "No se pudo eliminar la receta. Código: "
                                            + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<RecetaDeleteResponse> call,
                            Throwable t
                    ) {
                        Toast.makeText(
                                RecetasActivity.this,
                                "Error de conexión al eliminar.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }
}
