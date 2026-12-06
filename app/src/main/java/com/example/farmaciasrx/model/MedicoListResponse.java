package com.example.farmaciasrx.model;

import java.util.List;

public class MedicoListResponse {

    private boolean ok;
    private String mensaje;
    private int total;
    private List<Medico> medicos;

    public boolean isOk() {
        return ok;
    }

    public String getMensaje() {
        return mensaje;
    }

    public int getTotal() {
        return total;
    }

    public List<Medico> getMedicos() {
        return medicos;
    }
}
