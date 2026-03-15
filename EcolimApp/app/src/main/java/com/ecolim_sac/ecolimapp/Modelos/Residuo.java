package com.ecolim_sac.ecolimapp.Modelos;

public class Residuo {
    String tipo, peso, fecha, operario_uid;

    public Residuo() {} // Requerido por Firebase

    public String getTipo() { return tipo; }
    public String getPeso() { return peso; }
    public String getFecha() { return fecha; }
    public String getOperario_uid() { return operario_uid; }
}