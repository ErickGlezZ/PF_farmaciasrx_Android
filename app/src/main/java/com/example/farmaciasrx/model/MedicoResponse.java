package com.example.farmaciasrx.model;

public class MedicoResponse {

    private boolean ok;
    private String mensaje;
    private Medico medico;

    public boolean isOk() {
        return ok;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Medico getMedico() {
        return medico;
    }
}
