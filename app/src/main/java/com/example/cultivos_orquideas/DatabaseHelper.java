package com.example.cultivos_orquideas;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Gestiona la creación, actualización y operaciones CRUD de la base de datos SQLite (cultivo.db).
 *
 * @author Gonzalo Aedo
 * @version 3.1
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "cultivo.db";
    private static final int DB_VERSION = 3;

    /**
     * Constructor estándar del helper de base de datos.
     *
     * @param context Contexto de la aplicación o actividad actual.
     */
    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + Cultivos.UsuarioEntry.TABLE_NAME + " (" +
                Cultivos.UsuarioEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                Cultivos.UsuarioEntry.COLUMN_USERNAME + " TEXT, " +
                Cultivos.UsuarioEntry.COLUMN_PASSWORD + " TEXT, " +
                Cultivos.UsuarioEntry.COLUMN_ROLE + " TEXT, " +
                "uid TEXT)");

        db.execSQL("CREATE TABLE " + Cultivos.RegistroEntry.TABLE_NAME + " (" +
                Cultivos.RegistroEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                Cultivos.RegistroEntry.COLUMN_NOMBRE + " TEXT, " +
                Cultivos.RegistroEntry.COLUMN_ESPECIE + " TEXT, " +
                Cultivos.RegistroEntry.COLUMN_LUZ + " TEXT, " +
                Cultivos.RegistroEntry.COLUMN_RIEGO + " TEXT, " +
                Cultivos.RegistroEntry.COLUMN_ESTADO + " TEXT)");
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + Cultivos.UsuarioEntry.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + Cultivos.RegistroEntry.TABLE_NAME);
        onCreate(db);
    }

    /**
     * Inserta un nuevo registro de planta de orquídea mediante ContentValues.
     *
     * @param nombre Nombre asignado a la planta.
     * @param especie Especie botánica de la orquídea.
     * @param luz Nivel de luz requerido.
     * @param riego Frecuencia de riego recomendada.
     * @param estado Estado de salud actual de la planta.
     * @return true si el registro fue insertado con éxito, false en caso contrario.
     */
    public boolean insertarRegistroPlanta(String nombre, String especie, String luz, String riego, String estado) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Cultivos.RegistroEntry.COLUMN_NOMBRE, nombre);
        values.put(Cultivos.RegistroEntry.COLUMN_ESPECIE, especie);
        values.put(Cultivos.RegistroEntry.COLUMN_LUZ, luz);
        values.put(Cultivos.RegistroEntry.COLUMN_RIEGO, riego);
        values.put(Cultivos.RegistroEntry.COLUMN_ESTADO, estado);

        long resultado = db.insert(Cultivos.RegistroEntry.TABLE_NAME, null, values);
        return resultado != -1;
    }

    /**
     * Obtiene todos los registros almacenados para mostrarlos en reportes o adaptadores.
     *
     * @return Cursor con los registros ordenados por identificador.
     */
    public Cursor obtenerTodosLosRegistros() {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] projection = {
                Cultivos.RegistroEntry._ID,
                Cultivos.RegistroEntry.COLUMN_NOMBRE,
                Cultivos.RegistroEntry.COLUMN_ESPECIE,
                Cultivos.RegistroEntry.COLUMN_LUZ,
                Cultivos.RegistroEntry.COLUMN_RIEGO,
                Cultivos.RegistroEntry.COLUMN_ESTADO
        };
        return db.query(
                Cultivos.RegistroEntry.TABLE_NAME,
                projection,
                null,
                null,
                null,
                null,
                Cultivos.RegistroEntry._ID + " DESC"
        );
    }

    /**
     * Busca registros filtrando por especie mediante consulta parametrizada.
     *
     * @param especieBuscada Nombre de la especie a consultar.
     * @return Cursor con las filas coincidentes.
     */
    public Cursor buscarRegistroPorEspecie(String especieBuscada) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] projection = {
                Cultivos.RegistroEntry._ID,
                Cultivos.RegistroEntry.COLUMN_NOMBRE,
                Cultivos.RegistroEntry.COLUMN_ESPECIE,
                Cultivos.RegistroEntry.COLUMN_ESTADO
        };
        String selection = Cultivos.RegistroEntry.COLUMN_ESPECIE + " = ?";
        String[] selectionArgs = {especieBuscada};

        return db.query(
                Cultivos.RegistroEntry.TABLE_NAME,
                projection,
                selection,
                selectionArgs,
                null,
                null,
                null
        );
    }

    /**
     * Actualiza los datos de un registro existente identificado por su ID.
     *
     * @param id Identificador del registro en SQLite.
     * @param nombre Nuevo nombre de la planta.
     * @param especie Nueva especie botánica.
     * @param luz Nuevo nivel de luz.
     * @param riego Nueva frecuencia de riego.
     * @param estado Nuevo estado de salud.
     * @return true si se actualizó al menos una fila, false en caso contrario.
     */
    public boolean actualizarRegistroPlanta(long id, String nombre, String especie, String luz, String riego, String estado) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Cultivos.RegistroEntry.COLUMN_NOMBRE, nombre);
        values.put(Cultivos.RegistroEntry.COLUMN_ESPECIE, especie);
        values.put(Cultivos.RegistroEntry.COLUMN_LUZ, luz);
        values.put(Cultivos.RegistroEntry.COLUMN_RIEGO, riego);
        values.put(Cultivos.RegistroEntry.COLUMN_ESTADO, estado);

        String whereClause = Cultivos.RegistroEntry._ID + " = ?";
        String[] whereArgs = {String.valueOf(id)};
        int filasAfectadas = db.update(Cultivos.RegistroEntry.TABLE_NAME, values, whereClause, whereArgs);
        return filasAfectadas > 0;
    }

    /**
     * Elimina un registro de planta de forma parametrizada según su ID.
     *
     * @param id Identificador del registro a eliminar.
     * @return true si se eliminó al menos una fila, false en caso contrario.
     */
    public boolean eliminarRegistroPlanta(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        String whereClause = Cultivos.RegistroEntry._ID + " = ?";
        String[] whereArgs = {String.valueOf(id)};
        int filasEliminadas = db.delete(Cultivos.RegistroEntry.TABLE_NAME, whereClause, whereArgs);
        return filasEliminadas > 0;
    }
    public long insertarUsuario(String email, String role, String uid) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", email);
        values.put("role", role);
        values.put("uid", uid);
        long resultado = -1;
        try {
            resultado = db.insert("usuarios", null, values);
        } finally {
            db.close();
        }
        return resultado;
    }
}