package com.example.farmaciasrx.model;

import com.google.gson.annotations.SerializedName;

public class MedicoRequest {

    @SerializedName("SSN")
    private String ssn;

    @SerializedName("Nombre")
    private String nombre;

    @SerializedName("Primer_Ap")
    private String primerAp;

    @SerializedName("Segundo_Ape")
    private String segundoApe;

    @SerializedName("Especialidad")
    private String especialidad;

    @SerializedName("Años_Experiencia")
    private int aniosExperiencia;

    @SerializedName("version")
    private String version;

    public MedicoRequest(
            String ssn,
            String nombre,
            String primerAp,
            String segundoApe,
            String especialidad,
            int aniosExperiencia) {

        this.ssn = ssn;
        this.nombre = nombre;
        this.primerAp = primerAp;
        this.segundoApe = segundoApe;
        this.especialidad = especialidad;
        this.aniosExperiencia = aniosExperiencia;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getVersion() {
        return version;
    }
}
