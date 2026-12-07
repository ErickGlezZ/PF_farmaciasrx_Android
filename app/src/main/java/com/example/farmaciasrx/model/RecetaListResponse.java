package com.example.farmaciasrx.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RecetaListResponse {

    @SerializedName("ok")
    private boolean ok;

    @SerializedName("mensaje")
    private String mensaje;

    @SerializedName("datos")
    private List<Receta> datos;

    public boolean isOk() {
        return ok;
    }

    public String getMensaje() {
        return mensaje;
    }

    public List<Receta> getDatos() {
        return datos;
    }
}
