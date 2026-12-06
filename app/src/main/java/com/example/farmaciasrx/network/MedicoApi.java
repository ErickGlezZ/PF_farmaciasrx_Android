package com.example.farmaciasrx.network;

import com.example.farmaciasrx.model.ApiResponse;
import com.example.farmaciasrx.model.MedicoDeleteRequest;
import com.example.farmaciasrx.model.MedicoListResponse;
import com.example.farmaciasrx.model.MedicoRequest;
import com.example.farmaciasrx.model.MedicoResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.HTTP;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface MedicoApi {

    // Consultar todos los médicos.
    @GET("medicos")
    Call<MedicoListResponse> listarMedicos();

    // Consultar un médico por su ID.
    @GET("medicos/{id}")
    Call<MedicoResponse> consultarMedico(
            @Path("id") int id
    );

    // Registrar un médico.
    @POST("medicos")
    Call<MedicoResponse> registrarMedico(
            @Body MedicoRequest medico
    );

    // Actualizar un médico.
    @PUT("medicos/{id}")
    Call<MedicoResponse> actualizarMedico(
            @Path("id") int id,
            @Body MedicoRequest medico
    );

    // Eliminar un médico enviando su versión.
    @HTTP(method = "DELETE", path = "medicos/{id}", hasBody = true)
    Call<ApiResponse> eliminarMedico(
            @Path("id") int id,
            @Body MedicoDeleteRequest request
    );
}
