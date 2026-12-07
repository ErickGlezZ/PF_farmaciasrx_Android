package com.example.farmaciasrx.model;

import com.google.gson.annotations.SerializedName;

public class RecetaResponse {

    @SerializedName("ok")
    private boolean ok;

    @SerializedName("mensaje")
    private String mensaje;

    @SerializedName("datos")
    private Receta datos;

    public boolean isOk() {
        return ok;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Receta getDatos() {
        return datos;
    }
}
