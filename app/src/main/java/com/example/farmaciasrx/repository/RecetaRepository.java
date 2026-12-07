package com.example.farmaciasrx.repository;

import android.content.Context;

import com.example.farmaciasrx.model.RecetaDeleteRequest;
import com.example.farmaciasrx.model.RecetaDeleteResponse;
import com.example.farmaciasrx.model.RecetaListResponse;
import com.example.farmaciasrx.model.RecetaRequest;
import com.example.farmaciasrx.model.RecetaResponse;
import com.example.farmaciasrx.network.ApiClient;
import com.example.farmaciasrx.network.RecetaApi;

import retrofit2.Callback;

public class RecetaRepository {

    private final RecetaApi api;

    public RecetaRepository(Context context) {
        api = ApiClient
                .getAuthenticatedClient(context)
                .create(RecetaApi.class);
    }

    public void listarRecetas(
            Callback<RecetaListResponse> callback
    ) {
        api.listarRecetas().enqueue(callback);
    }

    public void consultarReceta(
            int id,
            Callback<RecetaResponse> callback
    ) {
        api.consultarReceta(id).enqueue(callback);
    }

    public void registrarReceta(
            RecetaRequest receta,
            Callback<RecetaResponse> callback
    ) {
        api.registrarReceta(receta).enqueue(callback);
    }

    public void actualizarReceta(
            int id,
            RecetaRequest receta,
            Callback<RecetaResponse> callback
    ) {
        api.actualizarReceta(id, receta).enqueue(callback);
    }

    public void eliminarReceta(
            int id,
            String version,
            Callback<RecetaDeleteResponse> callback
    ) {
        RecetaDeleteRequest request =
                new RecetaDeleteRequest(version);

        api.eliminarReceta(id, request).enqueue(callback);
    }
}
