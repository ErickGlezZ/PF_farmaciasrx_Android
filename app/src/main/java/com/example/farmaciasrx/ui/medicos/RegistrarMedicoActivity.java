package com.example.farmaciasrx.ui.medicos;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.view.View;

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

public class RegistrarMedicoActivity extends AppCompatActivity {

    private EditText edtSSN;
    private EditText edtNombre;
    private EditText edtPrimerAp;
    private EditText edtSegundoApe;
    private EditText edtAniosExperiencia;

    private Spinner spEspecialidad;

    private TextView txtErrorSSN;
    private TextView txtErrorEspecialidad;

    private Button btnGuardarMedico;
    private Button btnCancelarRegistro;

    private MedicoRepository repository;

    private boolean modificandoSSN = false;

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

    private final Pattern patronSSN =
            Pattern.compile("^[0-9]{3}-[0-9]{3}-[0-9]{3}$");

    private final Pattern patronNombre =
            Pattern.compile("^[\\p{L}\\s]+$");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registrar_medico);

        inicializarVistas();

        repository = new MedicoRepository(this);

        configurarEspecialidades();
        configurarFormatoSSN();
        configurarValidaciones();

        btnGuardarMedico.setOnClickListener(v -> registrarMedico());

        btnCancelarRegistro.setOnClickListener(v -> finish());
    }

    private void inicializarVistas() {

        edtSSN = findViewById(R.id.edtSSN);
        edtNombre = findViewById(R.id.edtNombre);
        edtPrimerAp = findViewById(R.id.edtPrimerAp);
        edtSegundoApe = findViewById(R.id.edtSegundoApe);
        edtAniosExperiencia = findViewById(R.id.edtAniosExperiencia);

        spEspecialidad = findViewById(R.id.spEspecialidad);

        txtErrorSSN = findViewById(R.id.txtErrorSSN);
        txtErrorEspecialidad = findViewById(R.id.txtErrorEspecialidad);

        btnGuardarMedico = findViewById(R.id.btnGuardarMedico);
        btnCancelarRegistro = findViewById(R.id.btnCancelarRegistro);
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

        spEspecialidad.setSelection(0);
    }

    // ==========================================
    // FORMATO AUTOMÁTICO DEL SSN
    // ==========================================

    private void configurarFormatoSSN() {

        edtSSN.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable editable) {

                if (modificandoSSN) {
                    return;
                }

                modificandoSSN = true;

                String numeros = editable.toString()
                        .replaceAll("[^0-9]", "");

                if (numeros.length() > 9) {
                    numeros = numeros.substring(0, 9);
                }

                StringBuilder formato = new StringBuilder();

                for (int i = 0; i < numeros.length(); i++) {

                    if (i == 3 || i == 6) {
                        formato.append("-");
                    }

                    formato.append(numeros.charAt(i));
                }

                edtSSN.setText(formato.toString());
                edtSSN.setSelection(formato.length());

                modificandoSSN = false;

                validarSSN();
            }
        });
    }

    // ==========================================
    // VALIDACIONES DINÁMICAS
    // ==========================================

    private void configurarValidaciones() {

        agregarValidacionTexto(edtNombre, "El nombre");
        agregarValidacionTexto(edtPrimerAp, "El primer apellido");
        agregarValidacionTexto(edtSegundoApe, "El segundo apellido");

        edtSSN.setOnFocusChangeListener((v, tieneFoco) -> {
            if (!tieneFoco) {
                validarSSN();
            }
        });

        edtAniosExperiencia.addTextChangedListener(
                crearTextWatcher(this::validarExperiencia)
        );

        edtAniosExperiencia.setOnFocusChangeListener((v, tieneFoco) -> {
            if (!tieneFoco) {
                validarExperiencia();
            }
        });

        spEspecialidad.setOnFocusChangeListener((v, tieneFoco) -> {
            if (!tieneFoco) {
                validarEspecialidad();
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

    private boolean validarSSN() {

        String valor = edtSSN.getText().toString().trim();

        if (valor.isEmpty()) {
            mostrarErrorSSN("El SSN es obligatorio.");
            return false;
        }

        if (!patronSSN.matcher(valor).matches()) {
            mostrarErrorSSN(
                    "El SSN debe contener 9 números con el formato XXX-XXX-XXX."
            );
            return false;
        }

        ocultarErrorSSN();
        return true;
    }

    private void mostrarErrorSSN(String mensaje) {
        txtErrorSSN.setText(mensaje);
        txtErrorSSN.setVisibility(View.VISIBLE);
    }

    private void ocultarErrorSSN() {
        txtErrorSSN.setText("");
        txtErrorSSN.setVisibility(View.GONE);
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
    // REGISTRAR MÉDICO
    // ==========================================

    private void registrarMedico() {

        boolean ssnValido = validarSSN();

        boolean nombreValido =
                validarTexto(edtNombre, "El nombre");

        boolean primerApellidoValido =
                validarTexto(edtPrimerAp, "El primer apellido");

        boolean segundoApellidoValido =
                validarTexto(edtSegundoApe, "El segundo apellido");

        boolean especialidadValida = validarEspecialidad();

        boolean experienciaValida = validarExperiencia();

        if (!ssnValido || !nombreValido ||
                !primerApellidoValido || !segundoApellidoValido ||
                !especialidadValida || !experienciaValida) {

            Toast.makeText(
                    this,
                    "Revisa los campos del formulario.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String ssn = edtSSN.getText().toString().trim();
        String nombre = edtNombre.getText().toString().trim();
        String primerAp = edtPrimerAp.getText().toString().trim();
        String segundoApe = edtSegundoApe.getText().toString().trim();

        String especialidad =
                spEspecialidad.getSelectedItem().toString();

        int aniosExperiencia = Integer.parseInt(
                edtAniosExperiencia.getText().toString().trim()
        );

        MedicoRequest medico = new MedicoRequest(
                ssn,
                nombre,
                primerAp,
                segundoApe,
                especialidad,
                aniosExperiencia
        );

        btnGuardarMedico.setEnabled(false);
        btnGuardarMedico.setText("Guardando...");

        repository.registrarMedico(
                medico,
                new Callback<MedicoResponse>() {

                    @Override
                    public void onResponse(
                            Call<MedicoResponse> call,
                            Response<MedicoResponse> response) {

                        btnGuardarMedico.setEnabled(true);
                        btnGuardarMedico.setText("Guardar médico");

                        if (response.isSuccessful()
                                && response.body() != null) {

                            MedicoResponse resultado = response.body();

                            if (resultado.isOk()) {

                                Toast.makeText(
                                        RegistrarMedicoActivity.this,
                                        resultado.getMensaje(),
                                        Toast.LENGTH_LONG
                                ).show();

                                setResult(RESULT_OK);
                                finish();

                            } else {

                                Toast.makeText(
                                        RegistrarMedicoActivity.this,
                                        resultado.getMensaje(),
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } else {

                            Toast.makeText(
                                    RegistrarMedicoActivity.this,
                                    "No se pudo registrar el médico. Código: "
                                            + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<MedicoResponse> call,
                            Throwable t) {

                        btnGuardarMedico.setEnabled(true);
                        btnGuardarMedico.setText("Guardar médico");

                        Toast.makeText(
                                RegistrarMedicoActivity.this,
                                "Error de conexión con el servidor.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }
}
