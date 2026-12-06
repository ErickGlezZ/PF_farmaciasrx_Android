package com.example.farmaciasrx.model;

import com.google.gson.annotations.SerializedName;

public class Medico {

    @SerializedName("id_Medico")
    private int idMedico;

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

    public int getIdMedico() {
        return idMedico;
    }

    public void setIdMedico(int idMedico) {
        this.idMedico = idMedico;
    }

    public String getSsn() {
        return ssn;
    }

    public void setSsn(String ssn) {
        this.ssn = ssn;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getPrimerAp() {
        return primerAp;
    }

    public void setPrimerAp(String primerAp) {
        this.primerAp = primerAp;
    }

    public String getSegundoApe() {
        return segundoApe;
    }

    public void setSegundoApe(String segundoApe) {
        this.segundoApe = segundoApe;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public int getAniosExperiencia() {
        return aniosExperiencia;
    }

    public void setAniosExperiencia(int aniosExperiencia) {
        this.aniosExperiencia = aniosExperiencia;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }
}
