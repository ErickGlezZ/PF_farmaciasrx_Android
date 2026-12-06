package com.example.farmaciasrx.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    // Dirección base de nuestra API Farmacias R-X.
    private static final String BASE_URL = "http://farmaciasr-x.atwebpages.com/api/";

    private static Retrofit retrofit;

    private RetrofitClient() {
        // Evita crear instancias desde otras clases.
    }

    public static Retrofit getClient() {

        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofit;
    }
}
