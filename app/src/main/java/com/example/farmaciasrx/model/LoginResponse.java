package com.example.farmaciasrx.model;

public class LoginResponse {

    private boolean ok;
    private String mensaje;
    private String access_token;
    private String token_type;
    private int expires_in;
    private UsuarioResponse usuario;

    public boolean isOk() {
        return ok;
    }

    public String getMensaje() {
        return mensaje;
    }

    public String getAccessToken() {
        return access_token;
    }

    public String getTokenType() {
        return token_type;
    }

    public int getExpiresIn() {
        return expires_in;
    }

    public UsuarioResponse getUsuario() {
        return usuario;
    }
}
