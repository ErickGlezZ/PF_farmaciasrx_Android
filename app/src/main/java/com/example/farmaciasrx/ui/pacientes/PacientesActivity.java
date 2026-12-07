package com.example.farmaciasrx.ui.pacientes;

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
import com.example.farmaciasrx.model.Paciente;
import com.example.farmaciasrx.model.PacienteDeleteResponse;
import com.example.farmaciasrx.model.PacienteListResponse;
import com.example.farmaciasrx.repository.PacienteRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PacientesActivity extends AppCompatActivity
        implements PacienteAdapter.OnPacienteActionListener {

    private RecyclerView rvPacientes;
    private EditText txtBuscarPaciente;
    private TextView txtTotalPacientes;
    private Button btnNuevoPaciente;

    private PacienteAdapter adapter;
    private PacienteRepository repository;

    private final List<Paciente> listaCompleta = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pacientes);

        repository = new PacienteRepository(this);

        inicializarVistas();
        configurarRecyclerView();
        configurarEventos();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (repository != null) {
            cargarPacientes();
        }
    }

    private void inicializarVistas() {
        rvPacientes = findViewById(R.id.rvPacientes);
        txtBuscarPaciente = findViewById(R.id.txtBuscarPaciente);
        txtTotalPacientes = findViewById(R.id.txtTotalPacientes);
        btnNuevoPaciente = findViewById(R.id.btnNuevoPaciente);
    }

    private void configurarRecyclerView() {
        adapter = new PacienteAdapter(this);

        rvPacientes.setLayoutManager(
                new LinearLayoutManager(this)
        );

        rvPacientes.setAdapter(adapter);
    }

    private void configurarEventos() {

        btnNuevoPaciente.setOnClickListener(v -> {
            startActivity(
                    new Intent(
                            this,
                            RegistrarPacienteActivity.class
                    )
            );
        });

        txtBuscarPaciente.addTextChangedListener(
                new TextWatcher() {
                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after
                    ) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count
                    ) {
                        filtrarPacientes(s.toString());
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                    }
                }
        );
    }

    private void cargarPacientes() {

        repository.listarPacientes(
                new Callback<PacienteListResponse>() {
                    @Override
                    public void onResponse(
                            Call<PacienteListResponse> call,
                            Response<PacienteListResponse> response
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

                            filtrarPacientes(
                                    txtBuscarPaciente.getText().toString()
                            );

                        } else {
                            mostrarErrorHttp(response.code());
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<PacienteListResponse> call,
                            Throwable t
                    ) {
                        Toast.makeText(
                                PacientesActivity.this,
                                "No se pudo conectar con el servidor.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void filtrarPacientes(String termino) {

        String busqueda = termino
                .trim()
                .toLowerCase(Locale.ROOT);

        List<Paciente> filtrados = new ArrayList<>();

        for (Paciente p : listaCompleta) {

            String contenido = (
                    p.getIdPaciente() + " " +
                            valor(p.getSsn()) + " " +
                            valor(p.getNombre()) + " " +
                            valor(p.getPrimerApe()) + " " +
                            valor(p.getSegundoApe()) + " " +
                            p.getEdad() + " " +
                            valor(p.getIdMedicoCabecera()) + " " +
                            valor(p.getCalle()) + " " +
                            valor(p.getNumero()) + " " +
                            valor(p.getColonia()) + " " +
                            valor(p.getCodigoPostal()) + " " +
                            valor(p.getVersion())
            ).toLowerCase(Locale.ROOT);

            if (contenido.contains(busqueda)) {
                filtrados.add(p);
            }
        }

        adapter.actualizarLista(filtrados);

        txtTotalPacientes.setText(
                "Pacientes encontrados: " + filtrados.size()
        );
    }

    private String valor(Object valor) {
        return valor == null ? "" : valor.toString();
    }

    @Override
    public void onVer(Paciente paciente) {

        Intent intent = new Intent(
                this,
                VerPacienteActivity.class
        );

        intent.putExtra(
                "idPaciente",
                paciente.getIdPaciente()
        );

        startActivity(intent);
    }

    @Override
    public void onEditar(Paciente paciente) {

        Intent intent = new Intent(
                this,
                EditarPacienteActivity.class
        );

        intent.putExtra(
                "idPaciente",
                paciente.getIdPaciente()
        );

        startActivity(intent);
    }

    @Override
    public void onEliminar(Paciente paciente) {

        new AlertDialog.Builder(this)
                .setTitle("Eliminar paciente")
                .setMessage(
                        "¿Estás seguro de que deseas eliminar a " +
                                paciente.getNombreCompleto() +
                                "?\n\nEsta operación también eliminará sus recetas asociadas."
                )
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Eliminar", (dialog, which) ->
                        eliminarPaciente(paciente)
                )
                .show();
    }

    private void eliminarPaciente(Paciente paciente) {

        repository.eliminarPaciente(
                paciente.getIdPaciente(),
                paciente.getVersion(),
                new Callback<PacienteDeleteResponse>() {

                    @Override
                    public void onResponse(
                            Call<PacienteDeleteResponse> call,
                            Response<PacienteDeleteResponse> response
                    ) {

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isOk()) {

                            Toast.makeText(
                                    PacientesActivity.this,
                                    response.body().getMensaje(),
                                    Toast.LENGTH_LONG
                            ).show();

                            cargarPacientes();

                        } else {
                            mostrarErrorHttp(response.code());
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<PacienteDeleteResponse> call,
                            Throwable t
                    ) {
                        Toast.makeText(
                                PacientesActivity.this,
                                "No se pudo conectar con el servidor.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void mostrarErrorHttp(int codigo) {

        String mensaje;

        switch (codigo) {
            case 401:
                mensaje = "Tu sesión ha expirado. Inicia sesión nuevamente.";
                break;

            case 403:
                mensaje = "No tienes permisos para realizar esta operación. Se requiere el rol Administrador.";
                break;

            case 404:
                mensaje = "El paciente solicitado ya no existe.";
                break;

            case 409:
                mensaje = "El paciente fue modificado por otro usuario. Recarga la información.";
                break;

            default:
                mensaje = "Ocurrió un error al comunicarse con el servidor. Código: " + codigo;
                break;
        }

        Toast.makeText(
                this,
                mensaje,
                Toast.LENGTH_LONG
        ).show();
    }
}
