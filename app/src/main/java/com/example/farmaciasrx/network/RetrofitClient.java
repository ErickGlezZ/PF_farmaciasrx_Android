package com.example.farmaciasrx.network;

import android.content.Context;

import com.example.farmaciasrx.data.SessionManager;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String BASE_URL =
            "http://farmaciasr-x.atwebpages.com/PF_Farmacia_WEB/api/";

    private static Retrofit retrofitPublico;
    private static Retrofit retrofitAutenticado;

    private RetrofitClient() {
        // Evita crear instancias.
    }

    // Cliente público: utilizado para iniciar sesión.
    public static Retrofit getClient() {

        if (retrofitPublico == null) {
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient httpClient = new OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .build();

            retrofitPublico = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(httpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofitPublico;
    }

    // Cliente autenticado: utilizado para servicios que requieren JWT.
    public static Retrofit getAuthenticatedClient(Context context) {

        if (retrofitAutenticado == null) {

            SessionManager sessionManager =
                    new SessionManager(context);

            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient httpClient = new OkHttpClient.Builder()
                    .addInterceptor(new AuthInterceptor(sessionManager))
                    .addInterceptor(loggingInterceptor)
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
