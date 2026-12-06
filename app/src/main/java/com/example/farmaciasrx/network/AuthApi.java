package com.example.farmaciasrx.network;

import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthApi {

    @POST("auth/login")
    Call<JsonObject> login(@Body JsonObject datos);
}
