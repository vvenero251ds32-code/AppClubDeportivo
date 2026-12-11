package com.club.deportivo.data;

/**
 * Nombres de tablas y columnas, y sentencias SQL de creación.
 * Centralizarlos aquí evita errores de tipeo en las consultas.
 */
public final class DbContract {

    public static final String DB_NOMBRE = "club.db";
    /** Subir este número cuando cambie el esquema (ver DbHelper.onUpgrade). */
    public static final int DB_VERSION = 2;

    private DbContract() { }

    public static final class PersonaT {
        public static final String TABLA = "persona";
        public static final String ID = "id";
        public static final String DNI = "dni";
        public static final String NOMBRE = "nombre";
        public static final String APELLIDOS = "apellidos";
        public static final String FECHA_NACIMIENTO = "fecha_nacimiento";
        public static final String ACTIVO = "activo";
        public static final String ES_JUGADOR = "es_jugador";
        public static final String ES_DELEGADO = "es_delegado";
        public static final String POSICION = "posicion";
        public static final String FOTO = "foto";
        public static final String TELEFONO = "telefono";
        public static final String CORREO = "correo";
        public static final String CONSENTIMIENTO = "consentimiento_adulto";
        public static final String FECHA_REGISTRO = "fecha_registro";

        private PersonaT() { }
    }

    public static final class UsuarioT {
        public static final String TABLA = "usuario";
        public static final String ID = "id";
        public static final String EMAIL = "email";
        public static final String PASSWORD_HASH = "password_hash";
        public static final String PASSWORD_SALT = "password_salt";
        public static final String ROL = "rol";
        public static final String ACTIVO = "activo";
        public static final String DEBE_CAMBIAR_CLAVE = "debe_cambiar_clave";
        public static final String PERSONA_ID = "persona_id";
        public static final String FECHA_REGISTRO = "fecha_registro";

        private UsuarioT() { }
    }

    public static final class EquipoT {
        public static final String TABLA = "equipo";
        public static final String ID = "id_equipo";
        public static final String DNI_DELEGADO = "dni_delegado";
        public static final String NOMBRE = "nombre";
        public static final String LOGOTIPO_URL = "logotipo_url";
        public static final String ESTADO = "estado";

        private EquipoT() { }
    }

    public static final class CampeonatoT {
        public static final String TABLA = "campeonato";
        public static final String ID = "id_campeonato";
        public static final String DENOMINACION = "denominacion";
        public static final String TEMPORADA = "temporada";
        public static final String ANIO = "anio";
        public static final String FECHA_INICIO = "fecha_inicio";
        public static final String FECHA_FIN = "fecha_fin";
        public static final String PUNTOS_VICTORIA = "puntos_victoria";
        public static final String PUNTOS_EMPATE = "puntos_empate";
        public static final String ESTADO = "estado";

        private CampeonatoT() { }
    }

    public static final class InscripcionEquipoT {
        public static final String TABLA = "inscripcion_equipo";
        public static final String ID_CAMPEONATO = "id_campeonato";
        public static final String ID_EQUIPO = "id_equipo";
        public static final String FECHA_INSCRIPCION = "fecha_inscripcion";
        public static final String REGISTRADO_POR = "registrado_por";

        private InscripcionEquipoT() { }
    }

    static final String SQL_CREAR_PERSONA =
            "CREATE TABLE " + PersonaT.TABLA + " (" +
            PersonaT.ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            PersonaT.DNI + " TEXT NOT NULL UNIQUE CHECK (length(" + PersonaT.DNI + ") = 8), " +
            PersonaT.NOMBRE + " TEXT NOT NULL, " +
            PersonaT.APELLIDOS + " TEXT NOT NULL, " +
            PersonaT.FECHA_NACIMIENTO + " TEXT NOT NULL, " +
            PersonaT.ACTIVO + " INTEGER NOT NULL DEFAULT 1 CHECK (" + PersonaT.ACTIVO + " IN (0,1)), " +
            PersonaT.ES_JUGADOR + " INTEGER NOT NULL DEFAULT 0 CHECK (" + PersonaT.ES_JUGADOR + " IN (0,1)), " +
            PersonaT.ES_DELEGADO + " INTEGER NOT NULL DEFAULT 0 CHECK (" + PersonaT.ES_DELEGADO + " IN (0,1)), " +
            PersonaT.POSICION + " TEXT CHECK (" + PersonaT.POSICION + " IS NULL OR " + PersonaT.POSICION + " IN ('PORTERO','DEFENSA','MEDIOCAMPISTA','DELANTERO')), " +
            PersonaT.FOTO + " TEXT, " +
            PersonaT.TELEFONO + " TEXT, " +
            PersonaT.CORREO + " TEXT, " +
            PersonaT.CONSENTIMIENTO + " INTEGER NOT NULL DEFAULT 0 CHECK (" + PersonaT.CONSENTIMIENTO + " IN (0,1)), " +
            PersonaT.FECHA_REGISTRO + " TEXT NOT NULL DEFAULT (datetime('now','localtime')), " +
            "CHECK (" + PersonaT.ES_JUGADOR + " = 1 OR " + PersonaT.ES_DELEGADO + " = 1)" +
            ");";

    static final String SQL_CREAR_USUARIO =
            "CREATE TABLE " + UsuarioT.TABLA + " (" +
            UsuarioT.ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            UsuarioT.EMAIL + " TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
            UsuarioT.PASSWORD_HASH + " TEXT NOT NULL, " +
            UsuarioT.PASSWORD_SALT + " TEXT NOT NULL, " +
            UsuarioT.ROL + " TEXT NOT NULL CHECK (" + UsuarioT.ROL + " IN ('ADMIN','DELEGADO','JUGADOR')), " +
            UsuarioT.ACTIVO + " INTEGER NOT NULL DEFAULT 1 CHECK (" + UsuarioT.ACTIVO + " IN (0,1)), " +
            UsuarioT.DEBE_CAMBIAR_CLAVE + " INTEGER NOT NULL DEFAULT 0 CHECK (" + UsuarioT.DEBE_CAMBIAR_CLAVE + " IN (0,1)), " +
            UsuarioT.PERSONA_ID + " INTEGER UNIQUE REFERENCES " + PersonaT.TABLA + "(" + PersonaT.ID + ") ON DELETE SET NULL, " +
            UsuarioT.FECHA_REGISTRO + " TEXT NOT NULL DEFAULT (datetime('now','localtime'))" +
            ");";

    static final String SQL_CREAR_EQUIPO =
            "CREATE TABLE " + EquipoT.TABLA + " (" +
            EquipoT.ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            EquipoT.DNI_DELEGADO + " TEXT NOT NULL UNIQUE REFERENCES " + PersonaT.TABLA + "(" + PersonaT.DNI + "), " +
            EquipoT.NOMBRE + " TEXT NOT NULL UNIQUE, " +
            EquipoT.LOGOTIPO_URL + " TEXT, " +
            EquipoT.ESTADO + " TEXT NOT NULL DEFAULT 'ACTIVO' CHECK (" + EquipoT.ESTADO + " IN ('ACTIVO','INACTIVO'))" +
            ");";

    static final String SQL_CREAR_CAMPEONATO =
            "CREATE TABLE " + CampeonatoT.TABLA + " (" +
            CampeonatoT.ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            CampeonatoT.DENOMINACION + " TEXT NOT NULL, " +
            CampeonatoT.TEMPORADA + " TEXT NOT NULL, " +
            CampeonatoT.ANIO + " INTEGER NOT NULL, " +
            CampeonatoT.FECHA_INICIO + " TEXT NOT NULL, " +
            CampeonatoT.FECHA_FIN + " TEXT NOT NULL, " +
            CampeonatoT.PUNTOS_VICTORIA + " INTEGER NOT NULL DEFAULT 3, " +
            CampeonatoT.PUNTOS_EMPATE + " INTEGER NOT NULL DEFAULT 1, " +
            CampeonatoT.ESTADO + " TEXT NOT NULL DEFAULT 'EN_PLANIFICACION' CHECK (" + CampeonatoT.ESTADO + " IN ('EN_PLANIFICACION','EN_CURSO','FINALIZADO'))" +
            ");";

    static final String SQL_CREAR_INSCRIPCION_EQUIPO =
            "CREATE TABLE " + InscripcionEquipoT.TABLA + " (" +
            InscripcionEquipoT.ID_CAMPEONATO + " INTEGER NOT NULL REFERENCES " + CampeonatoT.TABLA + "(" + CampeonatoT.ID + ") ON DELETE CASCADE, " +
            InscripcionEquipoT.ID_EQUIPO + " INTEGER NOT NULL REFERENCES " + EquipoT.TABLA + "(" + EquipoT.ID + ") ON DELETE CASCADE, " +
            InscripcionEquipoT.FECHA_INSCRIPCION + " TEXT NOT NULL DEFAULT (datetime('now','localtime')), " +
            InscripcionEquipoT.REGISTRADO_POR + " INTEGER NOT NULL REFERENCES " + UsuarioT.TABLA + "(" + UsuarioT.ID + "), " +
            "PRIMARY KEY (" + InscripcionEquipoT.ID_CAMPEONATO + ", " + InscripcionEquipoT.ID_EQUIPO + ")" +
            ");";

    static final String SQL_INDICE_PERSONA_NOMBRE =
            "CREATE INDEX idx_persona_apellidos ON persona (apellidos, nombre)";
}
