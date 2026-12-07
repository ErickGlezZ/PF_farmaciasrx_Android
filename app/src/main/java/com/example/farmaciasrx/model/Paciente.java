package com.example.farmaciasrx.model;

import com.google.gson.annotations.SerializedName;

public class Paciente {

    @SerializedName("id_Paciente")
    private int idPaciente;

    @SerializedName("SSN")
    private String ssn;

    @SerializedName("Nombre")
    private String nombre;

    @SerializedName("Primer_Ape")
    private String primerApe;

    @SerializedName("Segundo_Ape")
    private String segundoApe;

    @SerializedName("Edad")
    private int edad;

    @SerializedName("id_Medico_Cabecera")
    private Integer idMedicoCabecera;

    @SerializedName("Calle")
    private String calle;

    @SerializedName("Numero")
    private String numero;

    @SerializedName("Colonia")
    private String colonia;

    @SerializedName("Codigo_Postal")
    private String codigoPostal;

    @SerializedName("version")
    private String version;

    public Paciente() {
    }

    public int getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(int idPaciente) {
        this.idPaciente = idPaciente;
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

    public String getPrimerApe() {
        return primerApe;
    }

    public void setPrimerApe(String primerApe) {
        this.primerApe = primerApe;
    }

    public String getSegundoApe() {
        return segundoApe;
    }

    public void setSegundoApe(String segundoApe) {
        this.segundoApe = segundoApe;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public Integer getIdMedicoCabecera() {
        return idMedicoCabecera;
    }

    public void setIdMedicoCabecera(Integer idMedicoCabecera) {
        this.idMedicoCabecera = idMedicoCabecera;
    }

    public String getCalle() {
        return calle;
    }

    public void setCalle(String calle) {
        this.calle = calle;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getColonia() {
        return colonia;
    }

    public void setColonia(String colonia) {
        this.colonia = colonia;
    }

    public String getCodigoPostal() {
        return codigoPostal;
    }

    public void setCodigoPostal(String codigoPostal) {
        this.codigoPostal = codigoPostal;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getNombreCompleto() {
        return nombre + " " + primerApe + " " + segundoApe;
    }
}
