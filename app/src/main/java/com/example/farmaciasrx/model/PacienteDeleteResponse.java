package com.example.farmaciasrx.model;

import com.google.gson.annotations.SerializedName;

public class PacienteDeleteResponse {

    @SerializedName("ok")
    private boolean ok;

    @SerializedName("mensaje")
    private String mensaje;

    public boolean isOk() {
        return ok;
    }

    public String getMensaje() {
        return mensaje;
    }
}
