package com.example.farmaciasrx.repository;

import android.content.Context;

import com.example.farmaciasrx.model.PacienteDeleteRequest;
import com.example.farmaciasrx.model.PacienteDeleteResponse;
import com.example.farmaciasrx.model.PacienteListResponse;
import com.example.farmaciasrx.model.PacienteRequest;
import com.example.farmaciasrx.model.PacienteResponse;
import com.example.farmaciasrx.network.PacienteApi;
import com.example.farmaciasrx.network.ApiClient;

import retrofit2.Call;
import retrofit2.Callback;

public class PacienteRepository {

    private final PacienteApi api;

    public PacienteRepository(Context context) {
        api = ApiClient
                .getAuthenticatedClient(context)
                .create(PacienteApi.class);
    }

    public void listarPacientes(
            Callback<PacienteListResponse> callback
    ) {
        api.listarPacientes().enqueue(callback);
    }

    public void consultarPaciente(
            int id,
            Callback<PacienteResponse> callback
    ) {
        api.consultarPaciente(id).enqueue(callback);
    }

    public void registrarPaciente(
            PacienteRequest paciente,
            Callback<PacienteResponse> callback
    ) {
        api.registrarPaciente(paciente).enqueue(callback);
    }

    public void actualizarPaciente(
            int id,
            PacienteRequest paciente,
            Callback<PacienteResponse> callback
    ) {
        api.actualizarPaciente(id, paciente).enqueue(callback);
    }

    public void eliminarPaciente(
            int id,
            String version,
            Callback<PacienteDeleteResponse> callback
    ) {
        PacienteDeleteRequest request =
                new PacienteDeleteRequest(version);

        api.eliminarPaciente(id, request).enqueue(callback);
    }
}
