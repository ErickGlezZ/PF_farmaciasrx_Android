package com.example.farmaciasrx.model;

import com.google.gson.annotations.SerializedName;

public class PacienteRequest {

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

    public PacienteRequest(
            String ssn,
            String nombre,
            String primerApe,
            String segundoApe,
            int edad,
            Integer idMedicoCabecera,
            String calle,
            String numero,
            String colonia,
            String codigoPostal,
            String version
    ) {
        this.ssn = ssn;
        this.nombre = nombre;
        this.primerApe = primerApe;
        this.segundoApe = segundoApe;
        this.edad = edad;
        this.idMedicoCabecera = idMedicoCabecera;
        this.calle = calle;
        this.numero = numero;
        this.colonia = colonia;
        this.codigoPostal = codigoPostal;
        this.version = version;
    }
}
