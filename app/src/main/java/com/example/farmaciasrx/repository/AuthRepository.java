package com.example.farmaciasrx.repository;

import android.content.Context;

import com.example.farmaciasrx.data.SessionManager;
import com.example.farmaciasrx.model.LoginRequest;
import com.example.farmaciasrx.model.LoginResponse;
import com.example.farmaciasrx.network.ApiClient;
import com.example.farmaciasrx.network.AuthApi;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {

    private final AuthApi authApi;
    private final SessionManager sessionManager;

    public AuthRepository(Context context) {
        authApi = ApiClient.getAuthApi();
        sessionManager = new SessionManager(context);
    }

    public void login(
            String usuario,
            String password,
            Callback<LoginResponse> callback) {

        LoginRequest request = new LoginRequest(usuario, password);

        Call<LoginResponse> llamada = authApi.login(request);

        llamada.enqueue(new Callback<LoginResponse>() {

            @Override
            public void onResponse(
                    Call<LoginResponse> call,
                    Response<LoginResponse> response) {

                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().isOk()) {

                    LoginResponse resultado = response.body();

                    try {
                        sessionManager.saveSession(
                                resultado.getAccessToken(),
                                resultado.getExpiresIn()
                        );

                        callback.onResponse(call, response);

                    } catch (Exception e) {
                        callback.onFailure(call, e);
                    }

                } else {
                    callback.onResponse(call, response);
                }
            }

            @Override
            public void onFailure(
                    Call<LoginResponse> call,
                    Throwable t) {

                callback.onFailure(call, t);
            }
        });
    }

    public void cerrarSesion() {
        sessionManager.clearSession();
    }

    public boolean haySesionActiva() {
        return sessionManager.isSessionActive();
    }

    public String obtenerToken() {
        return sessionManager.getToken();
    }
}
