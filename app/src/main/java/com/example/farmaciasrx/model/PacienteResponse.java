package com.example.farmaciasrx.model;

import com.google.gson.annotations.SerializedName;

public class PacienteResponse {

    @SerializedName("ok")
    private boolean ok;

    @SerializedName("mensaje")
    private String mensaje;

    @SerializedName("datos")
    private Paciente datos;

    public boolean isOk() {
        return ok;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Paciente getDatos() {
        return datos;
    }
}
