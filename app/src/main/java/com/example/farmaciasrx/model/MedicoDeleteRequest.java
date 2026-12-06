package com.example.farmaciasrx.model;

import com.google.gson.annotations.SerializedName;

public class MedicoDeleteRequest {

    @SerializedName("version")
    private String version;

    public MedicoDeleteRequest(String version) {
        this.version = version;
    }

    public String getVersion() {
        return version;
    }
}
