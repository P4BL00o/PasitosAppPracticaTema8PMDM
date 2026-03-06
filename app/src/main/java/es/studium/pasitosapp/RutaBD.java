package es.studium.pasitosapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class RutaBD extends SQLiteOpenHelper {

    private static final String DB_NAME = "ruta.db";
    private static final int DB_VERSION = 1;

    public RutaBD(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE puntos (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "lat REAL, " +
                        "lon REAL, " +
                        "hora TEXT, " +
                        "bateria INTEGER)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS puntos");
        onCreate(db);
    }

    // Insertar un punto
    public void insertarPunto(double lat, double lon, String hora, int bateria) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("lat", lat);
        values.put("lon", lon);
        values.put("hora", hora);
        values.put("bateria", bateria);
        db.insert("puntos", null, values);
    }

    // Obtener todos los puntos
    public Cursor obtenerPuntos() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM puntos ORDER BY id ASC", null);
    }
}