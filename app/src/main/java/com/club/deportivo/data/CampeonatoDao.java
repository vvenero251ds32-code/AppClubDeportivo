package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import androidx.annotation.Nullable;

import com.club.deportivo.data.DbContract.CampeonatoT;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.EstadoCampeonato;

import java.util.ArrayList;
import java.util.List;

public class CampeonatoDao {

    private static final String SELECT_BASE = "SELECT c.* FROM campeonato c ";

    private final DbHelper helper;

    public CampeonatoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public List<Campeonato> listar() {
        String sql = SELECT_BASE + "ORDER BY c.anio DESC, c.denominacion COLLATE NOCASE";
        return leerLista(helper.getReadableDatabase().rawQuery(sql, null));
    }

    @Nullable
    public Campeonato obtener(long idCampeonato) {
        String sql = SELECT_BASE + "WHERE c.id_campeonato = ?";
        List<Campeonato> list = leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato)}));
        return list.isEmpty() ? null : list.get(0);
    }

    public long insertar(Campeonato c) {
        return helper.getWritableDatabase().insertOrThrow(CampeonatoT.TABLA, null, aValores(c));
    }

    public void actualizar(Campeonato c) {
        helper.getWritableDatabase().update(CampeonatoT.TABLA, aValores(c),
                CampeonatoT.ID + " = ?", new String[]{String.valueOf(c.idCampeonato)});
    }

    private ContentValues aValores(Campeonato c) {
        ContentValues v = new ContentValues();
        v.put(CampeonatoT.DENOMINACION, c.denominacion.trim());
        v.put(CampeonatoT.TEMPORADA, c.temporada.trim());
        v.put(CampeonatoT.ANIO, c.anio);
        v.put(CampeonatoT.FECHA_INICIO, c.fechaInicio);
        v.put(CampeonatoT.FECHA_FIN, c.fechaFin);
        v.put(CampeonatoT.PUNTOS_VICTORIA, c.puntosVictoria);
        v.put(CampeonatoT.PUNTOS_EMPATE, c.puntosEmpate);
        v.put(CampeonatoT.ESTADO, c.estado != null ? c.estado.name() : EstadoCampeonato.EN_PLANIFICACION.name());
        return v;
    }

    private List<Campeonato> leerLista(Cursor c) {
        List<Campeonato> lista = new ArrayList<>();
        try {
            int iId = c.getColumnIndexOrThrow(CampeonatoT.ID);
            int iDenom = c.getColumnIndexOrThrow(CampeonatoT.DENOMINACION);
            int iTemp = c.getColumnIndexOrThrow(CampeonatoT.TEMPORADA);
            int iAnio = c.getColumnIndexOrThrow(CampeonatoT.ANIO);
            int iInicio = c.getColumnIndexOrThrow(CampeonatoT.FECHA_INICIO);
            int iFin = c.getColumnIndexOrThrow(CampeonatoT.FECHA_FIN);
            int iPtsVic = c.getColumnIndexOrThrow(CampeonatoT.PUNTOS_VICTORIA);
            int iPtsEmp = c.getColumnIndexOrThrow(CampeonatoT.PUNTOS_EMPATE);
            int iEstado = c.getColumnIndexOrThrow(CampeonatoT.ESTADO);

            while (c.moveToNext()) {
                Campeonato cmp = new Campeonato();
                cmp.idCampeonato = c.getLong(iId);
                cmp.denominacion = c.getString(iDenom);
                cmp.temporada = c.getString(iTemp);
                cmp.anio = c.getInt(iAnio);
                cmp.fechaInicio = c.getString(iInicio);
                cmp.fechaFin = c.getString(iFin);
                cmp.puntosVictoria = c.getInt(iPtsVic);
                cmp.puntosEmpate = c.getInt(iPtsEmp);
                cmp.estado = EstadoCampeonato.desdeBd(c.getString(iEstado));
                lista.add(cmp);
            }
        } finally {
            c.close();
        }
        return lista;
    }
}
