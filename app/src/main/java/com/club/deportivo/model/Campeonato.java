package com.club.deportivo.model;

public class Campeonato {
    public long idCampeonato;
    public String denominacion;
    public String temporada;
    public int anio;
    public String fechaInicio;
    public String fechaFin;
    public int puntosVictoria = 3;
    public int puntosEmpate = 1;
    public EstadoCampeonato estado = EstadoCampeonato.EN_PLANIFICACION;

    public String tituloCompleto() {
        return denominacion + " (" + temporada + " " + anio + ")";
    }
}
