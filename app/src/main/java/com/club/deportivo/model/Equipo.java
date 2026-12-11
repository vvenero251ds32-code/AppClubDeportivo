package com.club.deportivo.model;

public class Equipo {
    public long idEquipo;
    public String dniDelegado;
    public String nombre;
    public String logotipoUrl;
    public EstadoEquipo estado = EstadoEquipo.ACTIVO;

    /** Nombre del delegado (calculado con JOIN con la tabla persona). */
    public String nombreDelegado;
}
