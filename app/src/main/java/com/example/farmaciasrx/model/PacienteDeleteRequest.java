package com.example.farmaciasrx.model;

import com.google.gson.annotations.SerializedName;

public class PacienteDeleteRequest {

    @SerializedName("version")
    private String version;

    public PacienteDeleteRequest(String version) {
        this.version = version;
    }
}
