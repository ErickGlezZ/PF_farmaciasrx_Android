package com.example.farmaciasrx.model;

import com.google.gson.annotations.SerializedName;

public class RecetaRequest {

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

    public RecetaRequest(
            int idMedico,
            int idPaciente,
            String medicamento,
            String fecha,
            int cantidad,
            String unidad,
            String indicaciones
    ) {
        this.idMedico = idMedico;
        this.idPaciente = idPaciente;
        this.medicamento = medicamento;
        this.fecha = fecha;
        this.cantidad = cantidad;
        this.unidad = unidad;
        this.indicaciones = indicaciones;
    }

    public void setVersion(String version) {
        this.version = version;
    }
}
