package com.club.deportivo.model;

public class InscripcionEquipo {
    public long idCampeonato;
    public long idEquipo;
    public String fechaInscripcion;
    public long registradoPor;

    /** Datos calculados con JOINs para mostrar en la interfaz. */
    public String campeonatoNombre;
    public String equipoNombre;
    public String logotipoUrl;
    public String dniDelegado;
    public String nombreDelegado;
    public String registradoPorEmail;
}
