package com.example.farmaciasrx.network;

import android.content.Context;

import com.example.farmaciasrx.data.SessionManager;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String BASE_URL = "http://farmaciasr-x.atwebpages.com/api/";

    private static Retrofit retrofitPublico;
    private static Retrofit retrofitAutenticado;

    private RetrofitClient() {
        // Evita crear instancias.
    }

    // Cliente público: utilizado para iniciar sesión.
    public static Retrofit getClient() {

        if (retrofitPublico == null) {
            retrofitPublico = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofitPublico;
    }

    // Cliente autenticado: utilizado para Médicos,
    // Pacientes y Recetas.
    public static Retrofit getAuthenticatedClient(Context context) {

        if (retrofitAutenticado == null) {

            SessionManager sessionManager =
                    new SessionManager(context);

            OkHttpClient httpClient = new OkHttpClient.Builder()
                    .addInterceptor(new AuthInterceptor(sessionManager))
                    .build();

            retrofitAutenticado = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(httpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofitAutenticado;
    }
}
