package com.example.farmaciasrx.model;

import com.google.gson.annotations.SerializedName;

public class RecetaDeleteRequest {

    @SerializedName("version")
    private String version;

    public RecetaDeleteRequest(String version) {
        this.version = version;
    }
}
