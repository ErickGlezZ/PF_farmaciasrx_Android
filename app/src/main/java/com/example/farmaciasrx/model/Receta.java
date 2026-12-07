package com.example.farmaciasrx.model;

import com.google.gson.annotations.SerializedName;

public class Receta {

    @SerializedName("ID_Receta")
    private int idReceta;

    @SerializedName("id_Medico")
    private int idMedico;

    @SerializedName("id_Paciente")
    private int idPaciente;

    @SerializedName("Medicamento")
    private String medicamento;

    @SerializedName("Fecha")
    private String fecha;

    @SerializedName("Cantidad")
    private int cantidad;

    @SerializedName("Unidad")
    private String unidad;

    @SerializedName("Indicaciones")
    private String indicaciones;

    @SerializedName("version")
    private String version;

    public int getIdReceta() {
        return idReceta;
    }

    public int getIdMedico() {
        return idMedico;
    }

    public int getIdPaciente() {
        return idPaciente;
    }

    public String getMedicamento() {
        return medicamento;
    }

    public String getFecha() {
        return fecha;
    }

    public int getCantidad() {
        return cantidad;
    }

    public String getUnidad() {
        return unidad;
    }

    public String getIndicaciones() {
        return indicaciones;
    }

    public String getVersion() {
        return version;
    }
}
