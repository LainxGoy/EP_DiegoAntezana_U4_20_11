package com.example.ep_diegoantezana_u4_20_11.data.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.ep_diegoantezana_u4_20_11.data.model.Empresa;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "empresas_db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_EMPRESAS = "empresas";
    private static final String COL_ID_EMPRESA = "idEmpresa";
    private static final String COL_NOMBRE = "nombre";
    private static final String COL_TELEFONOS = "telefonos";
    private static final String COL_DOMICILIO = "domicilio";
    private static final String COL_OBSERVACIONES = "observaciones";
    private static final String COL_CONTACTO = "contacto";
    private static final String COL_ABREVIATURA = "abreviatura";
    private static final String COL_IS_PENDING_SYNC = "isPendingSync";
    private static final String COL_IS_DELETED = "isDeleted";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createEmpresasTable = "CREATE TABLE " + TABLE_EMPRESAS + " (" +
                COL_ID_EMPRESA + " INTEGER PRIMARY KEY, " +
                COL_NOMBRE + " TEXT NOT NULL, " +
                COL_TELEFONOS + " TEXT NOT NULL, " +
                COL_DOMICILIO + " TEXT NOT NULL, " +
                COL_OBSERVACIONES + " TEXT NOT NULL, " +
                COL_CONTACTO + " TEXT NOT NULL, " +
                COL_ABREVIATURA + " TEXT NOT NULL, " +
                COL_IS_PENDING_SYNC + " INTEGER DEFAULT 0, " +
                COL_IS_DELETED + " INTEGER DEFAULT 0" +
                ")";

        db.execSQL(createEmpresasTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EMPRESAS);
        onCreate(db);
    }

    public long insertEmpresa(Empresa empresa) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        if (empresa.getIdEmpresa() != null) {
            values.put(COL_ID_EMPRESA, empresa.getIdEmpresa());
        }
        values.put(COL_NOMBRE, empresa.getNombre());
        values.put(COL_TELEFONOS, empresa.getTelefonos());
        values.put(COL_DOMICILIO, empresa.getDomicilio());
        values.put(COL_OBSERVACIONES, empresa.getObservaciones());
        values.put(COL_CONTACTO, empresa.getContacto());
        values.put(COL_ABREVIATURA, empresa.getAbreviatura());
        values.put(COL_IS_PENDING_SYNC, empresa.isPendingSync() ? 1 : 0);
        values.put(COL_IS_DELETED, empresa.isDeleted() ? 1 : 0);
        return db.insertWithOnConflict(TABLE_EMPRESAS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public List<Empresa> getAllEmpresas() {
        List<Empresa> empresas = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_EMPRESAS, null, COL_IS_DELETED + " = 0",
                null, null, null, COL_NOMBRE + " ASC");

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Empresa empresa = new Empresa(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID_EMPRESA)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NOMBRE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TELEFONOS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_DOMICILIO)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_OBSERVACIONES)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACTO)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_ABREVIATURA)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_PENDING_SYNC)) == 1,
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_DELETED)) == 1
                );
                empresas.add(empresa);
            }
            cursor.close();
        }
        return empresas;
    }

    public Empresa getEmpresaById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_EMPRESAS, null, COL_ID_EMPRESA + " = ? AND " + COL_IS_DELETED + " = 0",
                new String[]{String.valueOf(id)}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            Empresa empresa = new Empresa(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID_EMPRESA)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_NOMBRE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TELEFONOS)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DOMICILIO)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_OBSERVACIONES)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACTO)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_ABREVIATURA)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_PENDING_SYNC)) == 1,
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_DELETED)) == 1
            );
            cursor.close();
            return empresa;
        }
        if (cursor != null) {
            cursor.close();
        }
        return null;
    }

    public int updateEmpresa(Empresa empresa) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOMBRE, empresa.getNombre());
        values.put(COL_TELEFONOS, empresa.getTelefonos());
        values.put(COL_DOMICILIO, empresa.getDomicilio());
        values.put(COL_OBSERVACIONES, empresa.getObservaciones());
        values.put(COL_CONTACTO, empresa.getContacto());
        values.put(COL_ABREVIATURA, empresa.getAbreviatura());
        values.put(COL_IS_PENDING_SYNC, empresa.isPendingSync() ? 1 : 0);
        values.put(COL_IS_DELETED, empresa.isDeleted() ? 1 : 0);
        return db.update(TABLE_EMPRESAS, values, COL_ID_EMPRESA + " = ?",
                new String[]{String.valueOf(empresa.getIdEmpresa())});
    }

    public void deleteEmpresa(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_EMPRESAS, COL_ID_EMPRESA + " = ?", new String[]{String.valueOf(id)});
    }

    public void markEmpresaAsDeleted(int id) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_IS_DELETED, 1);
        values.put(COL_IS_PENDING_SYNC, 1);
        db.update(TABLE_EMPRESAS, values, COL_ID_EMPRESA + " = ?", new String[]{String.valueOf(id)});
    }

    public List<Empresa> getPendingSyncEmpresas() {
        List<Empresa> empresas = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_EMPRESAS, null, COL_IS_PENDING_SYNC + " = 1 AND " + COL_IS_DELETED + " = 0",
                null, null, null, null);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Empresa empresa = new Empresa(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID_EMPRESA)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NOMBRE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TELEFONOS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_DOMICILIO)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_OBSERVACIONES)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACTO)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_ABREVIATURA)),
                        true,
                        false
                );
                empresas.add(empresa);
            }
            cursor.close();
        }
        return empresas;
    }

    public List<Empresa> getPendingDeleteEmpresas() {
        List<Empresa> empresas = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_EMPRESAS, null, COL_IS_DELETED + " = 1",
                null, null, null, null);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Empresa empresa = new Empresa(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID_EMPRESA)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NOMBRE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TELEFONOS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_DOMICILIO)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_OBSERVACIONES)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACTO)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_ABREVIATURA)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_PENDING_SYNC)) == 1,
                        true
                );
                empresas.add(empresa);
            }
            cursor.close();
        }
        return empresas;
    }

    public void clearPendingSyncEmpresa(int id) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_IS_PENDING_SYNC, 0);
        db.update(TABLE_EMPRESAS, values, COL_ID_EMPRESA + " = ?", new String[]{String.valueOf(id)});
    }
}

