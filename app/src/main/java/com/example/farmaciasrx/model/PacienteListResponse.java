package com.example.farmaciasrx.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class PacienteListResponse {

    @SerializedName("ok")
    private boolean ok;

    @SerializedName("mensaje")
    private String mensaje;

    @SerializedName("datos")
    private List<Paciente> datos;

    public boolean isOk() {
        return ok;
    }

    public String getMensaje() {
        return mensaje;
    }

    public List<Paciente> getDatos() {
        return datos;
    }
}
