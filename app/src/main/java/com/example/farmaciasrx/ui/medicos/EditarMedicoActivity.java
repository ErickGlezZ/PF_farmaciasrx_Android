package com.example.farmaciasrx.ui.medicos;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.farmaciasrx.R;
import com.example.farmaciasrx.model.MedicoRequest;
import com.example.farmaciasrx.model.MedicoResponse;
import com.example.farmaciasrx.repository.MedicoRepository;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditarMedicoActivity extends AppCompatActivity {

    private EditText edtSSN;
    private EditText edtNombre;
    private EditText edtPrimerAp;
    private EditText edtSegundoApe;
    private EditText edtAniosExperiencia;

    private Spinner spEspecialidad;
    private TextView txtErrorEspecialidad;

    private Button btnActualizarMedico;
    private Button btnCancelarEdicion;

    private MedicoRepository repository;

    private int idMedico;
    private String ssnOriginal;
    private String versionOriginal;

    private final List<String> especialidades = Arrays.asList(
            "Selecciona una especialidad",
            "Medicina General",
            "Cardiología",
            "Dermatología",
            "Pediatría",
            "Ginecología y Obstetricia",
            "Neurología",
            "Oftalmología",
            "Traumatología y Ortopedia",
            "Psiquiatría",
            "Urología",
            "Gastroenterología",
            "Oncología",
            "Neumología",
            "Nefrología",
            "Otorrinolaringología",
            "Cirugía General",
            "Medicina Interna"
    );

    private final Pattern patronNombre =
            Pattern.compile("^[\\p{L}\\s]+$");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_medico);

        inicializarVistas();

        repository = new MedicoRepository(this);

        if (!recibirDatos()) {
            Toast.makeText(
                    this,
                    "No se recibieron los datos del médico.",
                    Toast.LENGTH_LONG
            ).show();
            finish();
            return;
        }

        configurarEspecialidades();
        cargarDatos();
        configurarValidaciones();

        btnActualizarMedico.setOnClickListener(
                v -> actualizarMedico()
        );

        btnCancelarEdicion.setOnClickListener(v -> finish());
    }

    private void inicializarVistas() {

        edtSSN = findViewById(R.id.edtSSN);
        edtNombre = findViewById(R.id.edtNombre);
        edtPrimerAp = findViewById(R.id.edtPrimerAp);
        edtSegundoApe = findViewById(R.id.edtSegundoApe);
        edtAniosExperiencia = findViewById(R.id.edtAniosExperiencia);

        spEspecialidad = findViewById(R.id.spEspecialidad);
        txtErrorEspecialidad = findViewById(R.id.txtErrorEspecialidad);

        btnActualizarMedico = findViewById(R.id.btnActualizarMedico);
        btnCancelarEdicion = findViewById(R.id.btnCancelarEdicion);

        // El SSN se muestra, pero no puede modificarse.
        edtSSN.setKeyListener(null);
        edtSSN.setFocusable(false);
        edtSSN.setClickable(false);
        edtSSN.setCursorVisible(false);
    }

    private boolean recibirDatos() {

        if (!getIntent().hasExtra("idMedico")
                || !getIntent().hasExtra("version")) {
            return false;
        }

        idMedico = getIntent().getIntExtra("idMedico", -1);
        ssnOriginal = getIntent().getStringExtra("ssn");
        versionOriginal = getIntent().getStringExtra("version");

        return idMedico > 0
                && ssnOriginal != null
                && versionOriginal != null;
    }

    private void configurarEspecialidades() {

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                especialidades
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spEspecialidad.setAdapter(adapter);
    }

    private void cargarDatos() {

        edtSSN.setText(ssnOriginal);

        edtNombre.setText(
                getIntent().getStringExtra("nombre")
        );

        edtPrimerAp.setText(
                getIntent().getStringExtra("primerAp")
        );

        edtSegundoApe.setText(
                getIntent().getStringExtra("segundoApe")
        );

        edtAniosExperiencia.setText(
                String.valueOf(
                        getIntent().getIntExtra("aniosExperiencia", 0)
                )
        );

        String especialidadActual =
                getIntent().getStringExtra("especialidad");

        int posicion = especialidades.indexOf(especialidadActual);

        if (posicion >= 0) {
            spEspecialidad.setSelection(posicion);
        } else {
            spEspecialidad.setSelection(0);
        }
    }

    // ==========================================
    // VALIDACIONES
    // ==========================================

    private void configurarValidaciones() {

        agregarValidacionTexto(edtNombre, "El nombre");
        agregarValidacionTexto(edtPrimerAp, "El primer apellido");
        agregarValidacionTexto(edtSegundoApe, "El segundo apellido");

        edtAniosExperiencia.addTextChangedListener(
                crearTextWatcher(this::validarExperiencia)
        );

        edtAniosExperiencia.setOnFocusChangeListener((v, tieneFoco) -> {
            if (!tieneFoco) {
                validarExperiencia();
            }
        });
    }

    private void agregarValidacionTexto(
            EditText campo,
            String nombreCampo) {

        campo.addTextChangedListener(
                crearTextWatcher(() ->
                        validarTexto(campo, nombreCampo))
        );

        campo.setOnFocusChangeListener((v, tieneFoco) -> {
            if (!tieneFoco) {
                validarTexto(campo, nombreCampo);
            }
        });
    }

    private TextWatcher crearTextWatcher(Runnable validacion) {

        return new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                validacion.run();
            }
        };
    }

    private boolean validarTexto(
            EditText campo,
            String nombreCampo) {

        String valor = campo.getText().toString().trim();

        if (valor.isEmpty()) {
            campo.setError(nombreCampo + " es obligatorio.");
            return false;
        }

        if (!patronNombre.matcher(valor).matches()) {
            campo.setError(
                    nombreCampo + " solo debe contener letras y espacios."
            );
            return false;
        }

        campo.setError(null);
        return true;
    }

    private boolean validarEspecialidad() {

        if (spEspecialidad.getSelectedItemPosition() == 0) {

            txtErrorEspecialidad.setText(
                    "Selecciona una especialidad."
            );

            txtErrorEspecialidad.setVisibility(View.VISIBLE);
            return false;
        }

        txtErrorEspecialidad.setVisibility(View.GONE);
        return true;
    }

    private boolean validarExperiencia() {

        String valor = edtAniosExperiencia
                .getText().toString().trim();

        if (valor.isEmpty()) {
            edtAniosExperiencia.setError(
                    "Los años de experiencia son obligatorios."
            );
            return false;
        }

        try {

            int anios = Integer.parseInt(valor);

            if (anios < 1 || anios > 80) {
                edtAniosExperiencia.setError(
                        "Debe ser un número entero entre 1 y 80."
                );
                return false;
            }

        } catch (NumberFormatException e) {

            edtAniosExperiencia.setError(
                    "Ingresa un número válido."
            );
            return false;
        }

        edtAniosExperiencia.setError(null);
        return true;
    }

    // ==========================================
    // ACTUALIZAR MÉDICO
    // ==========================================

    private void actualizarMedico() {

        boolean nombreValido =
                validarTexto(edtNombre, "El nombre");

        boolean primerApellidoValido =
                validarTexto(edtPrimerAp, "El primer apellido");

        boolean segundoApellidoValido =
                validarTexto(edtSegundoApe, "El segundo apellido");

        boolean especialidadValida = validarEspecialidad();

        boolean experienciaValida = validarExperiencia();

        if (!nombreValido || !primerApellidoValido
                || !segundoApellidoValido
                || !especialidadValida || !experienciaValida) {

            Toast.makeText(
                    this,
                    "Revisa los campos del formulario.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String nombre = edtNombre.getText().toString().trim();
        String primerAp = edtPrimerAp.getText().toString().trim();
        String segundoApe = edtSegundoApe.getText().toString().trim();

        String especialidad =
                spEspecialidad.getSelectedItem().toString();

        int aniosExperiencia = Integer.parseInt(
                edtAniosExperiencia.getText().toString().trim()
        );

        // Se conserva el SSN original y la versión del registro.
        MedicoRequest medico = new MedicoRequest(
                ssnOriginal,
                nombre,
                primerAp,
                segundoApe,
                especialidad,
                aniosExperiencia
        );

        medico.setVersion(versionOriginal);

        btnActualizarMedico.setEnabled(false);
        btnActualizarMedico.setText("Guardando cambios...");

        repository.actualizarMedico(
                idMedico,
                medico,
                new Callback<MedicoResponse>() {

                    @Override
                    public void onResponse(
                            Call<MedicoResponse> call,
                            Response<MedicoResponse> response) {

                        btnActualizarMedico.setEnabled(true);
                        btnActualizarMedico.setText("Guardar cambios");

                        if (response.isSuccessful()
                                && response.body() != null) {

                            MedicoResponse resultado = response.body();

                            if (resultado.isOk()) {

                                Toast.makeText(
                                        EditarMedicoActivity.this,
                                        resultado.getMensaje(),
                                        Toast.LENGTH_LONG
                                ).show();

                                setResult(RESULT_OK);
                                finish();

                            } else {

                                Toast.makeText(
                                        EditarMedicoActivity.this,
                                        resultado.getMensaje(),
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } else {

                            Toast.makeText(
                                    EditarMedicoActivity.this,
                                    "No se pudieron guardar los cambios. Código: "
                                            + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<MedicoResponse> call,
                            Throwable t) {

                        btnActualizarMedico.setEnabled(true);
                        btnActualizarMedico.setText("Guardar cambios");

                        Toast.makeText(
                                EditarMedicoActivity.this,
                                "Error de conexión con el servidor.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }
}
