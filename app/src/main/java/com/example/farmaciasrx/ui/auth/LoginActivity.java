package com.example.farmaciasrx.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.farmaciasrx.R;
import com.example.farmaciasrx.model.LoginResponse;
import com.example.farmaciasrx.repository.AuthRepository;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText edtUsuario;
    private EditText edtPassword;
    private CheckBox chkMostrarPassword;
    private Button btnIniciarSesion;

    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        inicializarVistas();
        inicializarRepository();
        configurarEventos();
    }

    private void inicializarVistas() {

        edtUsuario = findViewById(R.id.edtUsuario);

        edtPassword = findViewById(R.id.edtPassword);

        chkMostrarPassword =
                findViewById(R.id.chkMostrarPassword);

        btnIniciarSesion =
                findViewById(R.id.btnIniciarSesion);
    }

    private void inicializarRepository() {

        authRepository = new AuthRepository(
                getApplicationContext()
        );
    }

    private void configurarEventos() {

        btnIniciarSesion.setOnClickListener(v -> iniciarSesion());

        chkMostrarPassword.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    int posicion =
                            edtPassword.getSelectionStart();

                    if (isChecked) {

                        edtPassword.setTransformationMethod(
                                HideReturnsTransformationMethod.getInstance()
                        );

                    } else {

                        edtPassword.setTransformationMethod(
                                PasswordTransformationMethod.getInstance()
                        );
                    }

                    edtPassword.setSelection(
                            Math.max(0, posicion)
                    );
                }
        );
    }

    private void iniciarSesion() {

        String usuario = edtUsuario.getText()
                .toString().trim();

        String password = edtPassword.getText()
                .toString();

        // Validar campos vacíos.
        if (usuario.isEmpty()) {

            edtUsuario.setError("Ingresa tu usuario");
            edtUsuario.requestFocus();
            return;
        }

        if (password.isEmpty()) {

            edtPassword.setError("Ingresa tu contraseña");
            edtPassword.requestFocus();
            return;
        }

        // Evitar múltiples solicitudes.
        cambiarEstadoBoton(true);

        authRepository.login(
                usuario,
                password,
                new Callback<LoginResponse>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<LoginResponse> call,
                            @NonNull Response<LoginResponse> response) {

                        cambiarEstadoBoton(false);

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isOk()) {

                            LoginResponse resultado =
                                    response.body();

                            Toast.makeText(
                                    LoginActivity.this,
                                    "Bienvenido, "
                                            + resultado.getUsuario().getNombre(),
                                    Toast.LENGTH_LONG
                            ).show();

                            Intent intent = new Intent(
                                    LoginActivity.this,
                                    com.example.farmaciasrx.MainActivity.class
                            );

                            intent.setFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK |
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                            );

                            startActivity(intent);
                            finish();

                        } else {

                            mostrarErrorLogin(response.code());
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<LoginResponse> call,
                            @NonNull Throwable t) {

                        cambiarEstadoBoton(false);
                        android.util.Log.e("LoginActivity", "Error en login (red o deserialización JSON)", t);

                        String detalle = t.getLocalizedMessage() != null ? t.getLocalizedMessage() : t.getMessage();
                        String mensaje = "No fue posible conectar con el servidor.";
                        if (detalle != null) {
                            mensaje += "\nDetalle: " + detalle;
                        }

                        Toast.makeText(
                                LoginActivity.this,
                                mensaje,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void cambiarEstadoBoton(boolean cargando) {

        btnIniciarSesion.setEnabled(!cargando);

        btnIniciarSesion.setText(
                cargando
                        ? "Validando..."
                        : "Iniciar sesión"
        );
    }

    private void mostrarErrorLogin(int codigo) {

        String mensaje;

        switch (codigo) {

            case 400:
                mensaje = "Verifica los datos ingresados.";
                break;

            case 401:
                mensaje = "Usuario o contraseña incorrectos.";
                break;

            case 403:
                mensaje = "Tu cuenta no tiene acceso.";
                break;

            case 500:
                mensaje = "Error interno del servidor.";
                break;

            default:
                mensaje = "No se pudo iniciar sesión. Código: " + codigo;
                break;
        }

        Toast.makeText(
                this,
                mensaje,
                Toast.LENGTH_LONG
        ).show();
    }
}
