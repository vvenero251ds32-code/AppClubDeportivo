package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.club.deportivo.data.DbContract.EquipoT;
import com.club.deportivo.data.DbContract.InscripcionEquipoT;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.EstadoEquipo;
import com.club.deportivo.model.InscripcionEquipo;

import java.util.ArrayList;
import java.util.List;

public class InscripcionEquipoDao {

    private static final String SELECT_BASE =
            "SELECT ie.*, c.denominacion AS campeonato_nombre, e.nombre AS equipo_nombre, e.logotipo_url, e.dni_delegado, " +
            "(p.nombre || ' ' || p.apellidos) AS nombre_delegado, u.email AS registrado_por_email " +
            "FROM inscripcion_equipo ie " +
            "JOIN campeonato c ON c.id_campeonato = ie.id_campeonato " +
            "JOIN equipo e ON e.id_equipo = ie.id_equipo " +
            "LEFT JOIN persona p ON p.dni = e.dni_delegado " +
            "LEFT JOIN usuario u ON u.id = ie.registrado_por ";

    private final DbHelper helper;

    public InscripcionEquipoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public boolean estaInscrito(long idCampeonato, long idEquipo) {
        String sql = "SELECT 1 FROM inscripcion_equipo WHERE id_campeonato = ? AND id_equipo = ? LIMIT 1";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato), String.valueOf(idEquipo)})) {
            return c.moveToFirst();
        }
    }

    public long inscribir(long idCampeonato, long idEquipo, long registradoPor) {
        ContentValues v = new ContentValues();
        v.put(InscripcionEquipoT.ID_CAMPEONATO, idCampeonato);
        v.put(InscripcionEquipoT.ID_EQUIPO, idEquipo);
        v.put(InscripcionEquipoT.REGISTRADO_POR, registradoPor);
        return helper.getWritableDatabase().insertOrThrow(InscripcionEquipoT.TABLA, null, v);
    }

    public void desinscribir(long idCampeonato, long idEquipo) {
        helper.getWritableDatabase().delete(InscripcionEquipoT.TABLA,
                InscripcionEquipoT.ID_CAMPEONATO + " = ? AND " + InscripcionEquipoT.ID_EQUIPO + " = ?",
                new String[]{String.valueOf(idCampeonato), String.valueOf(idEquipo)});
    }

    public List<InscripcionEquipo> listarPorCampeonato(long idCampeonato) {
        String sql = SELECT_BASE + "WHERE ie.id_campeonato = ? ORDER BY e.nombre COLLATE NOCASE";
        return leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato)}));
    }

    /** Equipos activos que no están aún inscritos en este campeonato. */
    public List<Equipo> listarEquiposDisponibles(long idCampeonato) {
        String sql = "SELECT e.*, (p.nombre || ' ' || p.apellidos) AS nombre_delegado " +
                "FROM equipo e LEFT JOIN persona p ON p.dni = e.dni_delegado " +
                "WHERE e.estado = 'ACTIVO' AND e.id_equipo NOT IN " +
                "(SELECT ie.id_equipo FROM inscripcion_equipo ie WHERE ie.id_campeonato = ?) " +
                "ORDER BY e.nombre COLLATE NOCASE";

        List<Equipo> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato)})) {
            int iId = c.getColumnIndexOrThrow(EquipoT.ID);
            int iDni = c.getColumnIndexOrThrow(EquipoT.DNI_DELEGADO);
            int iNombre = c.getColumnIndexOrThrow(EquipoT.NOMBRE);
            int iLogo = c.getColumnIndexOrThrow(EquipoT.LOGOTIPO_URL);
            int iEstado = c.getColumnIndexOrThrow(EquipoT.ESTADO);
            int iNomDel = c.getColumnIndexOrThrow("nombre_delegado");

            while (c.moveToNext()) {
                Equipo eq = new Equipo();
                eq.idEquipo = c.getLong(iId);
                eq.dniDelegado = c.getString(iDni);
                eq.nombre = c.getString(iNombre);
                eq.logotipoUrl = c.getString(iLogo);
                eq.estado = EstadoEquipo.desdeBd(c.getString(iEstado));
                eq.nombreDelegado = c.getString(iNomDel);
                lista.add(eq);
            }
        }
        return lista;
    }

    private List<InscripcionEquipo> leerLista(Cursor c) {
        List<InscripcionEquipo> lista = new ArrayList<>();
        try {
            int iCampId = c.getColumnIndexOrThrow(InscripcionEquipoT.ID_CAMPEONATO);
            int iEqId = c.getColumnIndexOrThrow(InscripcionEquipoT.ID_EQUIPO);
            int iFecha = c.getColumnIndexOrThrow(InscripcionEquipoT.FECHA_INSCRIPCION);
            int iRegPor = c.getColumnIndexOrThrow(InscripcionEquipoT.REGISTRADO_POR);
            int iCampNom = c.getColumnIndexOrThrow("campeonato_nombre");
            int iEqNom = c.getColumnIndexOrThrow("equipo_nombre");
            int iLogo = c.getColumnIndexOrThrow("logotipo_url");
            int iDniDel = c.getColumnIndexOrThrow("dni_delegado");
            int iNomDel = c.getColumnIndexOrThrow("nombre_delegado");
            int iRegEmail = c.getColumnIndexOrThrow("registrado_por_email");

            while (c.moveToNext()) {
                InscripcionEquipo ie = new InscripcionEquipo();
                ie.idCampeonato = c.getLong(iCampId);
                ie.idEquipo = c.getLong(iEqId);
                ie.fechaInscripcion = c.getString(iFecha);
                ie.registradoPor = c.getLong(iRegPor);
                ie.campeonatoNombre = c.getString(iCampNom);
                ie.equipoNombre = c.getString(iEqNom);
                ie.logotipoUrl = c.getString(iLogo);
                ie.dniDelegado = c.getString(iDniDel);
                ie.nombreDelegado = c.getString(iNomDel);
                ie.registradoPorEmail = c.getString(iRegEmail);
                lista.add(ie);
            }
        } finally {
            c.close();
        }
        return lista;
    }
}
