package com.example.farmaciasrx.ui.pacientes;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.example.farmaciasrx.model.PacienteRequest;
import com.example.farmaciasrx.model.PacienteResponse;
import com.example.farmaciasrx.network.ApiClient;
import com.example.farmaciasrx.network.MedicoApi;
import com.example.farmaciasrx.repository.PacienteRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public abstract class PacienteFormActivity extends AppCompatActivity {

    private EditText txtSSN;
    private EditText txtNombre;
    private EditText txtPrimerApe;
    private EditText txtSegundoApe;
    private EditText txtEdad;
    private EditText txtCalle;
    private EditText txtNumero;
    private EditText txtColonia;
    private EditText txtCodigoPostal;

    private Spinner spMedicoCabecera;

    private Button btnGuardarPaciente;
    private Button btnCancelarPaciente;

    private PacienteRepository repository;

    private final List<Medico> medicos = new ArrayList<>();
    private final List<Integer> idsMedicos = new ArrayList<>();

    private boolean modoEdicion;
    private boolean datosCargados;
    private int idPaciente;
    private Integer medicoPendiente;
    private String versionPaciente;

    private final Pattern letras =
            Pattern.compile("^[\\p{L}\\s]+$");

    private final Pattern coloniaPattern =
            Pattern.compile("^[\\p{L}\\s.]+$");

    private final Pattern numeroPattern =
            Pattern.compile("^[0-9]+(?:-[a-zA-Z0-9]+| [a-zA-Z]+)?$");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_paciente_form);

        repository = new PacienteRepository(this);

        modoEdicion = esEdicion();

        inicializarVistas();
        configurarEventos();
        configurarSSN();

        txtSSN.setEnabled(!modoEdicion);

        if (modoEdicion) {
            idPaciente = getIntent().getIntExtra(
                    "idPaciente",
                    -1
            );

            if (idPaciente <= 0) {
                Toast.makeText(
                        this,
                        "ID de paciente inválido.",
                        Toast.LENGTH_LONG
                ).show();

                finish();
                return;
            }

            cargarPaciente();
        }

        cargarMedicos();
    }

    protected abstract boolean esEdicion();

    private void inicializarVistas() {

        txtSSN = findViewById(R.id.txtSSN);
        txtNombre = findViewById(R.id.txtNombre);
        txtPrimerApe = findViewById(R.id.txtPrimerApe);
        txtSegundoApe = findViewById(R.id.txtSegundoApe);
        txtEdad = findViewById(R.id.txtEdad);
        txtCalle = findViewById(R.id.txtCalle);
        txtNumero = findViewById(R.id.txtNumero);
        txtColonia = findViewById(R.id.txtColonia);
        txtCodigoPostal = findViewById(R.id.txtCodigoPostal);

        spMedicoCabecera = findViewById(R.id.spMedicoCabecera);

        btnGuardarPaciente = findViewById(R.id.btnGuardarPaciente);
        btnCancelarPaciente = findViewById(R.id.btnCancelarPaciente);
    }

    private void configurarEventos() {

        btnGuardarPaciente.setText(
                modoEdicion ? "Guardar cambios" : "Registrar paciente"
        );

        btnGuardarPaciente.setOnClickListener(v -> guardarPaciente());

        btnCancelarPaciente.setOnClickListener(v -> finish());
    }

    private void configurarSSN() {

        txtSSN.addTextChangedListener(new TextWatcher() {

            private boolean modificando;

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
            }

            @Override
            public void afterTextChanged(Editable editable) {

                if (modificando || modoEdicion) {
                    return;
                }

                modificando = true;

                String digitos = editable.toString()
                        .replaceAll("[^0-9]", "");

                if (digitos.length() > 9) {
                    digitos = digitos.substring(0, 9);
                }

                StringBuilder formato = new StringBuilder();

                for (int i = 0; i < digitos.length(); i++) {

                    if (i == 3 || i == 6) {
                        formato.append("-");
                    }

                    formato.append(digitos.charAt(i));
                }

                txtSSN.setText(formato.toString());
                txtSSN.setSelection(formato.length());

                modificando = false;
            }
        });
    }

    private void cargarMedicos() {

        MedicoApi medicoApi = ApiClient
                .getAuthenticatedClient(this)
                .create(MedicoApi.class);

        medicoApi.listarMedicos().enqueue(
                new Callback<MedicoListResponse>() {

                    @Override
                    public void onResponse(
                            Call<MedicoListResponse> call,
                            Response<MedicoListResponse> response
                    ) {

                        if (!response.isSuccessful()
                                || response.body() == null
                                || !response.body().isOk()) {

                            Toast.makeText(
                                    PacienteFormActivity.this,
                                    "No se pudieron cargar los médicos.",
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        List<String> nombres = new ArrayList<>();

                        idsMedicos.clear();
                        medicos.clear();

                        nombres.add("Sin médico de cabecera");
                        idsMedicos.add(null);

                        if (response.body().getMedicos() != null) {

                            medicos.addAll(
                                    response.body().getMedicos()
                            );

                            for (Medico medico : medicos) {

                                nombres.add(
                                        medico.getNombre() + " " +
                                                medico.getPrimerAp() + " " +
                                                medico.getSegundoApe()
                                );

                                idsMedicos.add(
                                        medico.getIdMedico()
                                );
                            }
                        }

                        ArrayAdapter<String> adapter =
                                new ArrayAdapter<>(
                                        PacienteFormActivity.this,
                                        android.R.layout.simple_spinner_item,
                                        nombres
                                );

                        adapter.setDropDownViewResource(
                                android.R.layout.simple_spinner_dropdown_item
                        );

                        spMedicoCabecera.setAdapter(adapter);

                        if (medicoPendiente != null) {
                            seleccionarMedico(medicoPendiente);
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<MedicoListResponse> call,
                            Throwable t
                    ) {
                        Toast.makeText(
                                PacienteFormActivity.this,
                                "Error al cargar los médicos.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void seleccionarMedico(Integer idMedico) {

        if (idMedico == null) {
            spMedicoCabecera.setSelection(0);
            return;
        }

        for (int i = 0; i < idsMedicos.size(); i++) {

            if (idMedico.equals(idsMedicos.get(i))) {
                spMedicoCabecera.setSelection(i);
                return;
            }
        }

        spMedicoCabecera.setSelection(0);
    }

    private Integer obtenerMedicoSeleccionado() {

        int posicion = spMedicoCabecera.getSelectedItemPosition();

        if (posicion < 0 || posicion >= idsMedicos.size()) {
            return null;
        }

        return idsMedicos.get(posicion);
    }

    private void cargarPaciente() {

        repository.consultarPaciente(
                idPaciente,
                new Callback<PacienteResponse>() {

                    @Override
                    public void onResponse(
                            Call<PacienteResponse> call,
                            Response<PacienteResponse> response
                    ) {

                        if (!response.isSuccessful()
                                || response.body() == null
                                || !response.body().isOk()
                                || response.body().getDatos() == null) {

                            Toast.makeText(
                                    PacienteFormActivity.this,
                                    "No se pudo consultar el paciente.",
                                    Toast.LENGTH_LONG
                            ).show();

                            finish();
                            return;
                        }

                        mostrarDatos(response.body().getDatos());
                    }

                    @Override
                    public void onFailure(
                            Call<PacienteResponse> call,
                            Throwable t
                    ) {
                        Toast.makeText(
                                PacienteFormActivity.this,
                                "Error de conexión al consultar el paciente.",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();
                    }
                }
        );
    }

    private void mostrarDatos(Paciente p) {

        txtSSN.setText(p.getSsn());
        txtNombre.setText(p.getNombre());
        txtPrimerApe.setText(p.getPrimerApe());
        txtSegundoApe.setText(p.getSegundoApe());
        txtEdad.setText(String.valueOf(p.getEdad()));

        txtCalle.setText(p.getCalle());
        txtNumero.setText(p.getNumero());
        txtColonia.setText(p.getColonia());
        txtCodigoPostal.setText(p.getCodigoPostal());

        versionPaciente = p.getVersion();
        medicoPendiente = p.getIdMedicoCabecera();

        datosCargados = true;

        if (spMedicoCabecera.getAdapter() != null) {
            seleccionarMedico(medicoPendiente);
        }
    }

    private void guardarPaciente() {

        if (modoEdicion && !datosCargados) {
            Toast.makeText(
                    this,
                    "Espera a que se carguen los datos del paciente.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String ssn = txtSSN.getText().toString().trim();
        String nombre = txtNombre.getText().toString().trim();
        String primerApe = txtPrimerApe.getText().toString().trim();
        String segundoApe = txtSegundoApe.getText().toString().trim();
        String edadTexto = txtEdad.getText().toString().trim();

        String calle = txtCalle.getText().toString().trim();
        String numero = txtNumero.getText().toString().trim();
        String colonia = txtColonia.getText().toString().trim();
        String codigoPostal = txtCodigoPostal.getText().toString().trim();

        if (!modoEdicion && !ssn.matches("^\\d{3}-\\d{3}-\\d{3}$")) {
            txtSSN.setError("El SSN debe tener el formato XXX-XXX-XXX");
            txtSSN.requestFocus();
            return;
        }

        if (!validarTexto(txtNombre, nombre, 50, letras)) return;
        if (!validarTexto(txtPrimerApe, primerApe, 50, letras)) return;
        if (!validarTexto(txtSegundoApe, segundoApe, 50, letras)) return;

        if (edadTexto.isEmpty()) {
            txtEdad.setError("Ingresa la edad.");
            txtEdad.requestFocus();
            return;
        }

        int edad;

        try {
            edad = Integer.parseInt(edadTexto);
        } catch (NumberFormatException e) {
            txtEdad.setError("Ingresa una edad válida.");
            txtEdad.requestFocus();
            return;
        }

        if (edad < 1 || edad > 120) {
            txtEdad.setError("La edad debe estar entre 1 y 120.");
            txtEdad.requestFocus();
            return;
        }

        if (!validarTexto(txtCalle, calle, 100, letras)) return;

        if (numero.isEmpty()
                || numero.length() > 10
                || !numeroPattern.matcher(numero).matches()) {

            txtNumero.setError("Número inválido. Ejemplos: 14-A o 205 Bis.");
            txtNumero.requestFocus();
            return;
        }

        if (!validarTexto(txtColonia, colonia, 50, coloniaPattern)) return;

        if (!codigoPostal.matches("^\\d{5}$")) {
            txtCodigoPostal.setError("El código postal debe tener 5 dígitos.");
            txtCodigoPostal.requestFocus();
            return;
        }

        if (modoEdicion
                && (versionPaciente == null || versionPaciente.trim().isEmpty())) {

            Toast.makeText(
                    this,
                    "No se recibió la versión del paciente. Vuelve a consultar.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        PacienteRequest request = new PacienteRequest(
                modoEdicion ? null : ssn,
                nombre,
                primerApe,
                segundoApe,
                edad,
                obtenerMedicoSeleccionado(),
                calle,
                numero,
                colonia,
                codigoPostal,
                modoEdicion ? versionPaciente : null
        );

        if (modoEdicion) {
            actualizar(request);
        } else {
            registrar(request);
        }
    }

    private boolean validarTexto(
            EditText campo,
            String valor,
            int maximo,
            Pattern patron
    ) {

        if (valor.isEmpty()) {
            campo.setError("Este campo es obligatorio.");
            campo.requestFocus();
            return false;
        }

        if (valor.length() > maximo) {
            campo.setError("Máximo " + maximo + " caracteres.");
            campo.requestFocus();
            return false;
        }

        if (!patron.matcher(valor).matches()) {
            campo.setError("El formato ingresado no es válido.");
            campo.requestFocus();
            return false;
        }

        return true;
    }

    private void registrar(PacienteRequest request) {

        repository.registrarPaciente(
                request,
                new Callback<PacienteResponse>() {

                    @Override
                    public void onResponse(
                            Call<PacienteResponse> call,
                            Response<PacienteResponse> response
                    ) {

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isOk()) {

                            Toast.makeText(
                                    PacienteFormActivity.this,
                                    response.body().getMensaje(),
                                    Toast.LENGTH_LONG
                            ).show();

                            finish();

                        } else if (response.code() == 409) {

                            Toast.makeText(
                                    PacienteFormActivity.this,
                                    "Ya existe un paciente con ese SSN.",
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {
                            mostrarError(response.code());
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<PacienteResponse> call,
                            Throwable t
                    ) {
                        Toast.makeText(
                                PacienteFormActivity.this,
                                "No se pudo conectar con el servidor.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void actualizar(PacienteRequest request) {

        repository.actualizarPaciente(
                idPaciente,
                request,
                new Callback<PacienteResponse>() {

                    @Override
                    public void onResponse(
                            Call<PacienteResponse> call,
                            Response<PacienteResponse> response
                    ) {

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isOk()) {

                            Toast.makeText(
                                    PacienteFormActivity.this,
                                    response.body().getMensaje(),
                                    Toast.LENGTH_LONG
                            ).show();

                            finish();

                        } else if (response.code() == 409) {

                            Toast.makeText(
                                    PacienteFormActivity.this,
                                    "Otro usuario modificó este paciente. Vuelve a consultar los datos.",
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {
                            mostrarError(response.code());
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<PacienteResponse> call,
                            Throwable t
                    ) {
                        Toast.makeText(
                                PacienteFormActivity.this,
                                "No se pudo conectar con el servidor.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void mostrarError(int codigo) {

        String mensaje;

        if (codigo == 401) {
            mensaje = "Tu sesión ha expirado.";
        } else if (codigo == 404) {
            mensaje = "El paciente no existe.";
        } else if (codigo == 400) {
            mensaje = "Verifica los datos ingresados.";
        } else {
            mensaje = "Ocurrió un error. Código: " + codigo;
        }

        Toast.makeText(
                this,
                mensaje,
                Toast.LENGTH_LONG
        ).show();
    }
}
