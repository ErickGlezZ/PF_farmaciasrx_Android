package com.example.farmaciasrx.repository;

import android.content.Context;

import com.example.farmaciasrx.model.ApiResponse;
import com.example.farmaciasrx.model.MedicoDeleteRequest;
import com.example.farmaciasrx.model.MedicoListResponse;
import com.example.farmaciasrx.model.MedicoRequest;
import com.example.farmaciasrx.model.MedicoResponse;
import com.example.farmaciasrx.network.ApiClient;
import com.example.farmaciasrx.network.MedicoApi;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;

public class MedicoRepository {

    private final MedicoApi medicoApi;

    public MedicoRepository(Context context) {

        Retrofit retrofit =
                ApiClient.getAuthenticatedClient(context);

        medicoApi = retrofit.create(MedicoApi.class);
    }

    // Consultar todos los médicos.
    public void listarMedicos(
            Callback<MedicoListResponse> callback) {

        Call<MedicoListResponse> llamada =
                medicoApi.listarMedicos();

        llamada.enqueue(callback);
    }

    // Consultar un médico por ID.
    public void consultarMedico(
            int id,
            Callback<MedicoResponse> callback) {

        Call<MedicoResponse> llamada =
                medicoApi.consultarMedico(id);

        llamada.enqueue(callback);
    }

    // Registrar un médico.
    public void registrarMedico(
            MedicoRequest medico,
            Callback<MedicoResponse> callback) {

        Call<MedicoResponse> llamada =
                medicoApi.registrarMedico(medico);

        llamada.enqueue(callback);
    }

    // Actualizar un médico.
    public void actualizarMedico(
            int id,
            MedicoRequest medico,
            Callback<MedicoResponse> callback) {

        Call<MedicoResponse> llamada =
                medicoApi.actualizarMedico(id, medico);

        llamada.enqueue(callback);
    }

    // Eliminar un médico.
    public void eliminarMedico(
            int id,
            String version,
            Callback<ApiResponse> callback) {

        MedicoDeleteRequest request =
                new MedicoDeleteRequest(version);

        Call<ApiResponse> llamada =
                medicoApi.eliminarMedico(id, request);

        llamada.enqueue(callback);
    }
}
