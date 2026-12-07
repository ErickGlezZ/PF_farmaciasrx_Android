package com.example.farmaciasrx.network;

import com.example.farmaciasrx.model.PacienteDeleteRequest;
import com.example.farmaciasrx.model.PacienteDeleteResponse;
import com.example.farmaciasrx.model.PacienteListResponse;
import com.example.farmaciasrx.model.PacienteRequest;
import com.example.farmaciasrx.model.PacienteResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.HTTP;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface PacienteApi {

    @GET("pacientes")
    Call<PacienteListResponse> listarPacientes();

    @GET("pacientes/{id}")
    Call<PacienteResponse> consultarPaciente(
            @Path("id") int id
    );

    @POST("pacientes")
    Call<PacienteResponse> registrarPaciente(
            @Body PacienteRequest paciente
    );

    @PUT("pacientes/{id}")
    Call<PacienteResponse> actualizarPaciente(
            @Path("id") int id,
            @Body PacienteRequest paciente
    );

    @HTTP(
            method = "DELETE",
            path = "pacientes/{id}",
            hasBody = true
    )
    Call<PacienteDeleteResponse> eliminarPaciente(
            @Path("id") int id,
            @Body PacienteDeleteRequest request
    );
}
