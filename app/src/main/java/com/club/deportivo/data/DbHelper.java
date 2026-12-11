package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.club.deportivo.data.DbContract.CampeonatoT;
import com.club.deportivo.data.DbContract.EquipoT;
import com.club.deportivo.data.DbContract.InscripcionEquipoT;
import com.club.deportivo.data.DbContract.PersonaT;
import com.club.deportivo.data.DbContract.UsuarioT;
import com.club.deportivo.model.EstadoCampeonato;
import com.club.deportivo.model.EstadoEquipo;
import com.club.deportivo.model.Rol;
import com.club.deportivo.util.PasswordUtils;

/**
 * Crea y versiona la base de datos SQLite.
 * Se usa como singleton para compartir una sola conexión en toda la app.
 */
public class DbHelper extends SQLiteOpenHelper {

    /** Cambiar a false para que la BD se cree solo con el administrador. */
    private static final boolean CARGAR_DATOS_DE_PRUEBA = true;

    public static final String ADMIN_EMAIL = "admin@club.pe";
    public static final String ADMIN_CLAVE_INICIAL = "Admin123";

    private static volatile DbHelper instancia;

    public static DbHelper get(Context context) {
        if (instancia == null) {
            synchronized (DbHelper.class) {
                if (instancia == null) {
                    instancia = new DbHelper(context.getApplicationContext());
                }
            }
        }
        return instancia;
    }

    private DbHelper(Context context) {
        super(context, DbContract.DB_NOMBRE, null, DbContract.DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(DbContract.SQL_CREAR_PERSONA);
        db.execSQL(DbContract.SQL_CREAR_USUARIO);
        db.execSQL(DbContract.SQL_CREAR_EQUIPO);
        db.execSQL(DbContract.SQL_CREAR_CAMPEONATO);
        db.execSQL(DbContract.SQL_CREAR_INSCRIPCION_EQUIPO);
        db.execSQL(DbContract.SQL_INDICE_PERSONA_NOMBRE);

        insertarUsuario(db, ADMIN_EMAIL, ADMIN_CLAVE_INICIAL, Rol.ADMIN, null, true);

        if (CARGAR_DATOS_DE_PRUEBA) {
            cargarDatosDePrueba(db);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + InscripcionEquipoT.TABLA);
        db.execSQL("DROP TABLE IF EXISTS " + EquipoT.TABLA);
        db.execSQL("DROP TABLE IF EXISTS " + CampeonatoT.TABLA);
        db.execSQL("DROP TABLE IF EXISTS " + UsuarioT.TABLA);
        db.execSQL("DROP TABLE IF EXISTS " + PersonaT.TABLA);
        onCreate(db);
    }

    // ---------------------------------------------------------------- datos iniciales

    private void cargarDatosDePrueba(SQLiteDatabase db) {
        long p1 = insertarPersona(db, "45781236", "Carlos", "Ramírez Torres", "1998-03-14", true, false, "PORTERO", null, null, false);
        long p2 = insertarPersona(db, "47125896", "Luis", "Fernández Quispe", "2000-07-22", true, false, "DEFENSA", null, null, false);
        insertarPersona(db, "48963214", "Miguel", "Castillo Rojas", "1999-11-05", true, false, "MEDIOCAMPISTA", null, null, false);
        // Menor de edad: la fecha se calcula para que siempre tenga 15 años
        String fechaMenor = java.time.LocalDate.now().minusYears(15).minusMonths(2).toString();
        insertarPersona(db, "72365418", "Diego", "Huamán Flores", fechaMenor, true, false, "DELANTERO", null, null, true);
        insertarPersona(db, "46325871", "Jorge", "Salazar Vega", "1997-09-30", true, false, "DEFENSA", null, null, false);
        long p6 = insertarPersona(db, "41236987", "Rosa", "Mendoza Paredes", "1985-05-12", false, true, null, "987654321", "rosa.mendoza@correo.pe", false);
        long p7 = insertarPersona(db, "40125478", "Pedro", "Gutiérrez Lara", "1982-01-25", true, true, "MEDIOCAMPISTA", "912345678", "pedro.gutierrez@correo.pe", false);

        // Inactivo, para probar los filtros
        long p8 = insertarPersona(db, "45896321", "Andrés", "Vargas Ríos", "1996-12-08", true, false, "DELANTERO", null, null, false);
        ContentValues inactivo = new ContentValues();
        inactivo.put(PersonaT.ACTIVO, 0);
        db.update(PersonaT.TABLA, inactivo, PersonaT.ID + " = ?", new String[]{String.valueOf(p8)});

        // Usuarios de prueba (no se les obliga a cambiar la clave para facilitar las pruebas)
        insertarUsuario(db, "delegado@club.pe", "Delegado123", Rol.DELEGADO, p6, false);
        insertarUsuario(db, "jugador@club.pe", "Jugador123", Rol.JUGADOR, p1, false);

        // Equipos de prueba (usando DNI de los delegados registrados)
        long e1 = insertarEquipo(db, "41236987", "Real Deportivo Rosa", null, EstadoEquipo.ACTIVO);
        long e2 = insertarEquipo(db, "40125478", "Deportivo Gutiérrez", null, EstadoEquipo.ACTIVO);

        // Campeonatos de prueba
        long c1 = insertarCampeonato(db, "Copa Apertura 2026", "Apertura", 2026, "2026-03-01", "2026-07-15", 3, 1, EstadoCampeonato.EN_CURSO);
        long c2 = insertarCampeonato(db, "Torneo Clausura 2026", "Clausura", 2026, "2026-08-01", "2026-12-15", 3, 1, EstadoCampeonato.EN_PLANIFICACION);

        // Inscripciones de equipos en campeonato
        insertarInscripcionEquipo(db, c1, e1, 1);
        insertarInscripcionEquipo(db, c1, e2, 1);
    }

    private long insertarPersona(SQLiteDatabase db, String dni, String nombre, String apellidos,
                                 String fechaNac, boolean jugador, boolean delegado, String posicion,
                                 String telefono, String correo, boolean consentimiento) {
        ContentValues v = new ContentValues();
        v.put(PersonaT.DNI, dni);
        v.put(PersonaT.NOMBRE, nombre);
        v.put(PersonaT.APELLIDOS, apellidos);
        v.put(PersonaT.FECHA_NACIMIENTO, fechaNac);
        v.put(PersonaT.ES_JUGADOR, jugador ? 1 : 0);
        v.put(PersonaT.ES_DELEGADO, delegado ? 1 : 0);
        if (posicion != null) v.put(PersonaT.POSICION, posicion);
        if (telefono != null) v.put(PersonaT.TELEFONO, telefono);
        if (correo != null) v.put(PersonaT.CORREO, correo);
        v.put(PersonaT.CONSENTIMIENTO, consentimiento ? 1 : 0);
        return db.insertOrThrow(PersonaT.TABLA, null, v);
    }

    private void insertarUsuario(SQLiteDatabase db, String email, String clave, String rol,
                                 Long personaId, boolean debeCambiar) {
        String salt = PasswordUtils.generarSalt();
        ContentValues v = new ContentValues();
        v.put(UsuarioT.EMAIL, email);
        v.put(UsuarioT.PASSWORD_SALT, salt);
        v.put(UsuarioT.PASSWORD_HASH, PasswordUtils.hash(clave, salt));
        v.put(UsuarioT.ROL, rol);
        v.put(UsuarioT.DEBE_CAMBIAR_CLAVE, debeCambiar ? 1 : 0);
        if (personaId == null) {
            v.putNull(UsuarioT.PERSONA_ID);
        } else {
            v.put(UsuarioT.PERSONA_ID, personaId);
        }
        db.insertOrThrow(UsuarioT.TABLA, null, v);
    }

    private long insertarEquipo(SQLiteDatabase db, String dniDelegado, String nombre, String logotipoUrl, EstadoEquipo estado) {
        ContentValues v = new ContentValues();
        v.put(EquipoT.DNI_DELEGADO, dniDelegado);
        v.put(EquipoT.NOMBRE, nombre);
        if (logotipoUrl != null) v.put(EquipoT.LOGOTIPO_URL, logotipoUrl);
        v.put(EquipoT.ESTADO, estado.name());
        return db.insertOrThrow(EquipoT.TABLA, null, v);
    }

    private long insertarCampeonato(SQLiteDatabase db, String denominacion, String temporada, int anio,
                                    String fechaInicio, String fechaFin, int puntosVictoria, int puntosEmpate,
                                    EstadoCampeonato estado) {
        ContentValues v = new ContentValues();
        v.put(CampeonatoT.DENOMINACION, denominacion);
        v.put(CampeonatoT.TEMPORADA, temporada);
        v.put(CampeonatoT.ANIO, anio);
        v.put(CampeonatoT.FECHA_INICIO, fechaInicio);
        v.put(CampeonatoT.FECHA_FIN, fechaFin);
        v.put(CampeonatoT.PUNTOS_VICTORIA, puntosVictoria);
        v.put(CampeonatoT.PUNTOS_EMPATE, puntosEmpate);
        v.put(CampeonatoT.ESTADO, estado.name());
        return db.insertOrThrow(CampeonatoT.TABLA, null, v);
    }

    private void insertarInscripcionEquipo(SQLiteDatabase db, long idCampeonato, long idEquipo, long usuarioId) {
        ContentValues v = new ContentValues();
        v.put(InscripcionEquipoT.ID_CAMPEONATO, idCampeonato);
        v.put(InscripcionEquipoT.ID_EQUIPO, idEquipo);
        v.put(InscripcionEquipoT.REGISTRADO_POR, usuarioId);
        db.insertOrThrow(InscripcionEquipoT.TABLA, null, v);
    }
}
