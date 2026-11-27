package com.example.cultivos_orquideas;

import android.provider.BaseColumns;

/**
 * Define el esquema de tablas y columnas de la base de datos SQLite local.
 */
public final class Cultivos {

    private Cultivos() {
    }

    public static final class UsuarioEntry implements BaseColumns {
        public static final String TABLE_NAME = "usuarios";
        public static final String COLUMN_USERNAME = "username";
        public static final String COLUMN_PASSWORD = "password";
        public static final String COLUMN_ROLE = "role";
    }

    public static final class RegistroEntry implements BaseColumns {
        public static final String TABLE_NAME = "registros";
        public static final String COLUMN_NOMBRE = "nombre";
        public static final String COLUMN_ESPECIE = "especie";
        public static final String COLUMN_LUZ = "luz";
        public static final String COLUMN_RIEGO = "riego";
        public static final String COLUMN_ESTADO = "estado";
    }
}