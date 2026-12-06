package com.example.farmaciasrx.network;

import retrofit2.Retrofit;

public class ApiClient {

    private static AuthApi authApi;

    private ApiClient() {
        // Evita crear instancias de esta clase.
    }

    public static AuthApi getAuthApi() {

        if (authApi == null) {
            authApi = RetrofitClient.getClient()
                    .create(AuthApi.class);
        }

        return authApi;
    }
}
