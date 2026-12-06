package com.example.farmaciasrx.network;

import com.example.farmaciasrx.model.LoginRequest;
import com.example.farmaciasrx.model.LoginResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthApi {

    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest datos);
}
