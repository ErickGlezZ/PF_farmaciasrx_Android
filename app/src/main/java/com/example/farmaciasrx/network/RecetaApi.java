package com.example.farmaciasrx.network;

import com.example.farmaciasrx.model.RecetaDeleteRequest;
import com.example.farmaciasrx.model.RecetaDeleteResponse;
import com.example.farmaciasrx.model.RecetaListResponse;
import com.example.farmaciasrx.model.RecetaRequest;
import com.example.farmaciasrx.model.RecetaResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.HTTP;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface RecetaApi {

    @GET("recetas")
    Call<RecetaListResponse> listarRecetas();

    @GET("recetas/{id}")
    Call<RecetaResponse> consultarReceta(
            @Path("id") int id
    );

    @POST("recetas")
    Call<RecetaResponse> registrarReceta(
            @Body RecetaRequest receta
    );

    @PUT("recetas/{id}")
    Call<RecetaResponse> actualizarReceta(
            @Path("id") int id,
            @Body RecetaRequest receta
    );

    @HTTP(method = "DELETE", path = "recetas/{id}", hasBody = true)
    Call<RecetaDeleteResponse> eliminarReceta(
            @Path("id") int id,
            @Body RecetaDeleteRequest request
    );
}
