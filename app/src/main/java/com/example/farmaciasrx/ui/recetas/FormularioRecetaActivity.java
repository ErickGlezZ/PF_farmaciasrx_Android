package com.example.farmaciasrx.ui.recetas;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.farmaciasrx.R;
import com.example.farmaciasrx.model.Medico;
import com.example.farmaciasrx.model.MedicoListResponse;
import com.example.farmaciasrx.model.Paciente;
import com.example.farmaciasrx.model.PacienteListResponse;
import com.example.farmaciasrx.model.Receta;
import com.example.farmaciasrx.model.RecetaRequest;
import com.example.farmaciasrx.model.RecetaResponse;
import com.example.farmaciasrx.repository.MedicoRepository;
import com.example.farmaciasrx.repository.PacienteRepository;
import com.example.farmaciasrx.repository.RecetaRepository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FormularioRecetaActivity extends AppCompatActivity {

    private EditText txtMedicamento;
    private EditText txtFecha;
    private EditText txtCantidad;
    private EditText txtIndicaciones;

    private Spinner spMedico;
    private Spinner spPaciente;
    private Spinner spUnidad;

    private Button btnGuardar;
    private Button btnCancelar;

    private RecetaRepository recetaRepository;
    private MedicoRepository medicoRepository;
    private PacienteRepository pacienteRepository;

    private final List<Medico> medicos = new ArrayList<>();
    private final List<Paciente> pacientes = new ArrayList<>();

    private int idReceta = -1;
    private String versionReceta;

    private final String[] unidades = {
            "Selecciona una unidad",
            "Tabletas",
            "Cápsulas",
            "Mililitros (ml)",
            "Miligramos (mg)",
            "Gramos (g)",
            "Inyecciones",
            "Disparadores",
            "Gotas",
            "Piezas",
            "Sobres",
            "Aplicaciones"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario_receta);

        txtMedicamento = findViewById(R.id.txtMedicamentoFormulario);
        txtFecha = findViewById(R.id.txtFechaFormulario);
        txtCantidad = findViewById(R.id.txtCantidadFormulario);
        txtIndicaciones = findViewById(R.id.txtIndicacionesFormulario);

        spMedico = findViewById(R.id.spMedicoReceta);
        spPaciente = findViewById(R.id.spPacienteReceta);
        spUnidad = findViewById(R.id.spUnidadReceta);

        btnGuardar = findViewById(R.id.btnGuardarReceta);
        btnCancelar = findViewById(R.id.btnCancelarReceta);

        recetaRepository = new RecetaRepository(this);
        medicoRepository = new MedicoRepository(this);
        pacienteRepository = new PacienteRepository(this);

        idReceta = getIntent().getIntExtra("idReceta", -1);

        configurarUnidades();

        txtFecha.setFocusable(false);
        txtFecha.setOnClickListener(v -> mostrarCalendario());

        btnCancelar.setOnClickListener(v -> finish());
        btnGuardar.setOnClickListener(v -> guardarReceta());

        if (idReceta == -1) {
            setTitle("Registrar receta");
        } else {
            setTitle("Editar receta");
            btnGuardar.setText("Guardar cambios");
        }

        cargarMedicos();
    }

    private void configurarUnidades() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                unidades
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spUnidad.setAdapter(adapter);
    }

    private void cargarMedicos() {
        medicoRepository.listarMedicos(
                new Callback<MedicoListResponse>() {
                    @Override
                    public void onResponse(
                            Call<MedicoListResponse> call,
                            Response<MedicoListResponse> response
                    ) {
                        if (!response.isSuccessful()
                                || response.body() == null
                                || response.body().getMedicos() == null) {

                            mostrarError("No se pudieron cargar los médicos.");
                            return;
                        }

                        medicos.clear();
                        medicos.addAll(response.body().getMedicos());

                        List<String> nombres = new ArrayList<>();
                        nombres.add("Selecciona un médico");

                        for (Medico medico : medicos) {
                            nombres.add(
                                    medico.getNombre() + " "
                                            + medico.getPrimerAp() + " "
                                            + medico.getSegundoApe()
                                            + " (ID: " + medico.getIdMedico() + ")"
                            );
                        }

                        ArrayAdapter<String> adapter =
                                new ArrayAdapter<>(
                                        FormularioRecetaActivity.this,
                                        android.R.layout.simple_spinner_item,
                                        nombres
                                );

                        adapter.setDropDownViewResource(
                                android.R.layout.simple_spinner_dropdown_item
                        );

                        spMedico.setAdapter(adapter);

                        cargarPacientes();
                    }

                    @Override
                    public void onFailure(
                            Call<MedicoListResponse> call,
                            Throwable t
                    ) {
                        mostrarError("Error de conexión al cargar médicos.");
                    }
                }
        );
    }

    private void cargarPacientes() {
        pacienteRepository.listarPacientes(
                new Callback<PacienteListResponse>() {
                    @Override
                    public void onResponse(
                            Call<PacienteListResponse> call,
                            Response<PacienteListResponse> response
                    ) {
                        if (!response.isSuccessful()
                                || response.body() == null
                                || response.body().getDatos() == null) {

                            mostrarError("No se pudieron cargar los pacientes.");
                            return;
                        }

                        pacientes.clear();
                        pacientes.addAll(response.body().getDatos());

                        List<String> nombres = new ArrayList<>();
                        nombres.add("Selecciona un paciente");

                        for (Paciente paciente : pacientes) {
                            nombres.add(
                                    paciente.getNombreCompleto()
                                            + " (ID: " + paciente.getIdPaciente() + ")"
                            );
                        }

                        ArrayAdapter<String> adapter =
                                new ArrayAdapter<>(
                                        FormularioRecetaActivity.this,
                                        android.R.layout.simple_spinner_item,
                                        nombres
                                );

                        adapter.setDropDownViewResource(
                                android.R.layout.simple_spinner_dropdown_item
                        );

                        spPaciente.setAdapter(adapter);

                        if (idReceta != -1) {
                            cargarRecetaParaEditar();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<PacienteListResponse> call,
                            Throwable t
                    ) {
                        mostrarError("Error de conexión al cargar pacientes.");
                    }
                }
        );
    }

    private void cargarRecetaParaEditar() {
        recetaRepository.consultarReceta(
                idReceta,
                new Callback<RecetaResponse>() {
                    @Override
                    public void onResponse(
                            Call<RecetaResponse> call,
                            Response<RecetaResponse> response
                    ) {
                        if (!response.isSuccessful()
                                || response.body() == null
                                || response.body().getDatos() == null) {

                            mostrarError("No se pudo consultar la receta.");
                            finish();
                            return;
                        }

                        Receta receta = response.body().getDatos();

                        txtMedicamento.setText(receta.getMedicamento());
                        txtFecha.setText(receta.getFecha());
                        txtCantidad.setText(
                                String.valueOf(receta.getCantidad())
                        );
                        txtIndicaciones.setText(receta.getIndicaciones());

                        versionReceta = receta.getVersion();

                        seleccionarMedico(receta.getIdMedico());
                        seleccionarPaciente(receta.getIdPaciente());

                        int posicionUnidad = -1;

                        for (int i = 1; i < unidades.length; i++) {
                            if (unidades[i].equals(receta.getUnidad())) {
                                posicionUnidad = i;
                                break;
                            }
                        }

                        if (posicionUnidad != -1) {
                            spUnidad.setSelection(posicionUnidad);
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<RecetaResponse> call,
                            Throwable t
                    ) {
                        mostrarError("Error de conexión al consultar receta.");
                        finish();
                    }
                }
        );
    }

    private void seleccionarMedico(int id) {
        for (int i = 0; i < medicos.size(); i++) {
            if (medicos.get(i).getIdMedico() == id) {
                spMedico.setSelection(i + 1);
                return;
            }
        }
    }

    private void seleccionarPaciente(int id) {
        for (int i = 0; i < pacientes.size(); i++) {
            if (pacientes.get(i).getIdPaciente() == id) {
                spPaciente.setSelection(i + 1);
                return;
            }
        }
    }

    private void mostrarCalendario() {
        Calendar calendario = Calendar.getInstance();

        Calendar minimo = (Calendar) calendario.clone();
        minimo.add(Calendar.YEAR, -5);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar seleccionada = Calendar.getInstance();
                    seleccionada.set(year, month, dayOfMonth);

                    SimpleDateFormat formato =
                            new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);

                    txtFecha.setText(formato.format(seleccionada.getTime()));
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
        );

        dialog.getDatePicker().setMaxDate(calendario.getTimeInMillis());
        dialog.getDatePicker().setMinDate(minimo.getTimeInMillis());

        dialog.show();
    }

    private void guardarReceta() {
        String medicamento = txtMedicamento.getText().toString().trim();
        String fecha = txtFecha.getText().toString().trim();
        String cantidadTexto = txtCantidad.getText().toString().trim();
        String indicaciones = txtIndicaciones.getText().toString().trim();

        if (spMedico.getSelectedItemPosition() == 0) {
            mostrarError("Selecciona un médico.");
            return;
        }

        if (spPaciente.getSelectedItemPosition() == 0) {
            mostrarError("Selecciona un paciente.");
            return;
        }

        if (medicamento.isEmpty()
                || !Pattern.matches("[\\p{L} ]{1,100}", medicamento)) {
            txtMedicamento.setError(
                    "Ingresa un medicamento válido (solo letras y espacios)."
            );
            txtMedicamento.requestFocus();
            return;
        }

        if (fecha.isEmpty() || !fechaValida(fecha)) {
            mostrarError("Selecciona una fecha válida dentro de los últimos cinco años.");
            return;
        }

        int cantidad;

        try {
            cantidad = Integer.parseInt(cantidadTexto);
        } catch (NumberFormatException e) {
            txtCantidad.setError("Ingresa una cantidad válida.");
            txtCantidad.requestFocus();
            return;
        }

        if (cantidad <= 0) {
            txtCantidad.setError("La cantidad debe ser mayor que cero.");
            txtCantidad.requestFocus();
            return;
        }

        if (spUnidad.getSelectedItemPosition() == 0) {
            mostrarError("Selecciona una unidad.");
            return;
        }

        if (indicaciones.isEmpty()
                || !Pattern.matches("[\\p{L}0-9 ]{1,100}", indicaciones)) {
            txtIndicaciones.setError(
                    "Usa únicamente letras, números y espacios (máximo 100)."
            );
            txtIndicaciones.requestFocus();
            return;
        }

        int idMedico = medicos.get(
                spMedico.getSelectedItemPosition() - 1
        ).getIdMedico();

        int idPaciente = pacientes.get(
                spPaciente.getSelectedItemPosition() - 1
        ).getIdPaciente();

        String unidad = spUnidad.getSelectedItem().toString();

        RecetaRequest request = new RecetaRequest(
                idMedico,
                idPaciente,
                medicamento,
                fecha,
                cantidad,
                unidad,
                indicaciones
        );

        if (idReceta != -1) {
            if (versionReceta == null || versionReceta.isEmpty()) {
                mostrarError("No se pudo obtener la versión de la receta.");
                return;
            }

            request.setVersion(versionReceta);
            actualizar(request);
        } else {
            registrar(request);
        }
    }

    private boolean fechaValida(String fecha) {
        try {
            SimpleDateFormat formato =
                    new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);

            formato.setLenient(false);

            java.util.Date seleccionada = formato.parse(fecha);

            if (seleccionada == null) {
                return false;
            }

            Calendar fechaMinima = Calendar.getInstance();
            fechaMinima.add(Calendar.YEAR, -5);

            Calendar hoy = Calendar.getInstance();

            return !seleccionada.before(
                    fechaMinima.getTime()
            ) && !seleccionada.after(
                    hoy.getTime()
            );

        } catch (Exception e) {
            return false;
        }
    }

    private void registrar(RecetaRequest request) {
        btnGuardar.setEnabled(false);

        recetaRepository.registrarReceta(
                request,
                new Callback<RecetaResponse>() {
                    @Override
                    public void onResponse(
                            Call<RecetaResponse> call,
                            Response<RecetaResponse> response
                    ) {
                        btnGuardar.setEnabled(true);

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isOk()) {

                            Toast.makeText(
                                    FormularioRecetaActivity.this,
                                    response.body().getMensaje(),
                                    Toast.LENGTH_LONG
                            ).show();

                            finish();

                        } else {
                            mostrarError(
                                    "No se pudo registrar la receta. Código: "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<RecetaResponse> call,
                            Throwable t
                    ) {
                        btnGuardar.setEnabled(true);
                        mostrarError("Error de conexión al registrar.");
                    }
                }
        );
    }

    private void actualizar(RecetaRequest request) {
        btnGuardar.setEnabled(false);

        recetaRepository.actualizarReceta(
                idReceta,
                request,
                new Callback<RecetaResponse>() {
                    @Override
                    public void onResponse(
                            Call<RecetaResponse> call,
                            Response<RecetaResponse> response
                    ) {
                        btnGuardar.setEnabled(true);

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isOk()) {

                            Toast.makeText(
                                    FormularioRecetaActivity.this,
                                    response.body().getMensaje(),
                                    Toast.LENGTH_LONG
                            ).show();

                            finish();

                        } else if (response.code() == 409) {
                            mostrarError(
                                    "La receta fue modificada por otro usuario. "
                                            + "Vuelve a consultarla."
                            );

                        } else {
                            mostrarError(
                                    "No se pudo actualizar la receta. Código: "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<RecetaResponse> call,
                            Throwable t
                    ) {
                        btnGuardar.setEnabled(true);
                        mostrarError("Error de conexión al actualizar.");
                    }
                }
        );
    }

    private void mostrarError(String mensaje) {
        Toast.makeText(
                this,
                mensaje,
                Toast.LENGTH_LONG
        ).show();
    }
}
