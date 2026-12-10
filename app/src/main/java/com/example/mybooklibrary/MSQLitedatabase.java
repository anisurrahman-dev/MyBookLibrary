package com.example.mybooklibrary;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class MSQLitedatabase extends SQLiteOpenHelper {


    public MSQLitedatabase(Context context) {
        super(context,"My_database1",null,2 );
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("create table Books1(id INTEGER primary key autoincrement,title TEXT,author TEXT,category TEXT,published_year INTEGER,description TEXT,cover_image BLOB,is_read INTEGER,is_favorite INTEGER,date_added INTEGER)");

    }



    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("drop table if exists Books1");

    }



    public void insertBook(
            String title,
            String author,
            String category,
            int publishedYear,
            String description,
            byte[] coverImage
    ) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("title", title);
        values.put("author", author);
        values.put("category", category);
        values.put("published_year", publishedYear);
        values.put("description", description);
        values.put("cover_image", coverImage);
        values.put("is_read", 0);
        values.put("is_favorite", 0);
        values.put("date_added", System.currentTimeMillis());

        db.insert("Books1", null, values);

        db.close();
    }


    public Cursor getBooks(){

        SQLiteDatabase database=this.getReadableDatabase();
        Cursor cursor=database.rawQuery("select * from Books1",null);

        return cursor;

    }


    public void deleteById(String id){

        SQLiteDatabase database =this.getWritableDatabase();
        database.execSQL("delete from Books1 where id="+id);


    }

    public Cursor searchbooks(String title){

        SQLiteDatabase database=this.getReadableDatabase();
        Cursor cursor=database.rawQuery("select * from Books1 where title LIKE'%"+title+"%'",null);
        return cursor;


    }

    public Cursor recentallBooks(){

        SQLiteDatabase database=this.getReadableDatabase();
        Cursor cursor=database.rawQuery("select * from Books1 ORDER BY id DESC LIMIT 2",null);


        return cursor;

    }

    public void updateFavorite(String id, int favorite) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("is_favorite", favorite);

        db.update("Books1", values, "id=?", new String[]{id});
    }


    public void restoreDatabase(Uri uri, Context context) throws Exception {

        File tempFile = new File(
                context.getCacheDir(),
                "restore_temp.db"
        );

        // Backup ফাইল Temporary ফাইলে কপি
        try (InputStream input = context.getContentResolver()
                .openInputStream(uri);
             FileOutputStream output = new FileOutputStream(tempFile)) {

            if (input == null) {
                throw new Exception("Cannot open backup file");
            }

            byte[] buffer = new byte[8192];
            int length;

            while ((length = input.read(buffer)) > 0) {
                output.write(buffer, 0, length);
            }

            output.flush();
        }

        SQLiteDatabase backupDB = null;
        Cursor cursor = null;

        try {

            // Backup Database খোলা
            backupDB = SQLiteDatabase.openDatabase(
                    tempFile.getAbsolutePath(),
                    null,
                    SQLiteDatabase.OPEN_READONLY
            );

            // Database ঠিক আছে কিনা পরীক্ষা
            Cursor check = backupDB.rawQuery(
                    "PRAGMA integrity_check", null
            );

            boolean valid = check.moveToFirst()
                    && "ok".equalsIgnoreCase(check.getString(0));

            check.close();

            if (!valid) {
                throw new Exception("Invalid backup file");
            }

            // Books1 Table থেকে ডেটা পড়া
            cursor = backupDB.rawQuery(
                    "SELECT * FROM Books1", null
            );

            SQLiteDatabase db = this.getWritableDatabase();

            db.beginTransaction();

            try {

                // পুরোনো বই মুছে ফেলা
                db.delete("Books1", null, null);

                while (cursor.moveToNext()) {

                    ContentValues values = new ContentValues();

                    values.put("id", cursor.getInt(0));
                    values.put("title", cursor.getString(1));
                    values.put("author", cursor.getString(2));
                    values.put("category", cursor.getString(3));
                    values.put("published_year", cursor.getInt(4));
                    values.put("description", cursor.getString(5));

                    if (cursor.isNull(6)) {
                        values.putNull("cover_image");
                    } else {
                        values.put("cover_image", cursor.getBlob(6));
                    }

                    values.put("is_read", cursor.getInt(7));
                    values.put("is_favorite", cursor.getInt(8));
                    values.put("date_added", cursor.getLong(9));

                    db.insertOrThrow("Books1", null, values);
                }

                db.setTransactionSuccessful();

            } finally {
                db.endTransaction();
            }

        } finally {

            if (cursor != null) {
                cursor.close();
            }

            if (backupDB != null) {
                backupDB.close();
            }

            tempFile.delete();
        }
    }

    public void backupDatabase(Uri uri, Context context) throws Exception {

        SQLiteDatabase db = this.getWritableDatabase();

        // WAL-এর পরিবর্তন মূল Database-এ সংরক্ষণ
        Cursor cursor = db.rawQuery(
                "PRAGMA wal_checkpoint(TRUNCATE)", null
        );

        boolean success = false;

        if (cursor.moveToFirst()) {
            success = cursor.getInt(0) == 0;
        }

        cursor.close();

        if (!success) {
            throw new Exception("Database checkpoint failed");
        }

        // Database বন্ধ
        this.close();

        // Database ফাইলের অবস্থান
        File dbFile = context.getDatabasePath("My_database1");

        // Backup ফাইল তৈরি
        try (FileInputStream input = new FileInputStream(dbFile);
             OutputStream output = context.getContentResolver()
                     .openOutputStream(uri)) {

            if (output == null) {
                throw new Exception("Cannot create backup file");
            }

            byte[] buffer = new byte[8192];
            int length;

            while ((length = input.read(buffer)) > 0) {
                output.write(buffer, 0, length);
            }

            output.flush();
        }
    }

}
