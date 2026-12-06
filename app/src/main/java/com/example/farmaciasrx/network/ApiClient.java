package com.example.farmaciasrx.network;

import android.content.Context;

import retrofit2.Retrofit;

public class ApiClient {

    private static AuthApi authApi;

    private ApiClient() {
        // Evita crear instancias de esta clase.
    }

    // Servicio público de autenticación.
    public static AuthApi getAuthApi() {

        if (authApi == null) {
            authApi = RetrofitClient.getClient()
                    .create(AuthApi.class);
        }

        return authApi;
    }

    // Cliente para los servicios que requieren JWT.
    public static Retrofit getAuthenticatedClient(Context context) {

        return RetrofitClient.getAuthenticatedClient(context);
    }
}
