package com.example.tp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "companies.db";
    private static final int DATABASE_VERSION = 4;
    private static final String TABLE_COMPANIES = "companies";
    public static final String TABLE_FAVORITES = "favorites";
    private static final String TABLE_USERS = "users";
    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_SERVICES = "services";
    private static final String COL_PHONE = "telephone";
    private static final String COL_EMAIL = "email";
    private static final String COL_SITE = "siteWeb";
    private static final String COL_LOCALISATION = "localisation";
    private static final String COL_IMAGE = "imageResId";
    private static final String COL_IMAGE_URI = "imageUri";




    public static final String COL_USER_ID = "id";
    public static final String COL_USER_NAME = "name";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_PASSWORD = "password";
    public static final String COL_USER_ROLE = "role";



    public static final String COL_FAV_ID = "id";
    public static final String COL_FAV_USER_EMAIL = "user_email";
    public static final String COL_FAV_COMPANY_ID = "company_id";






    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_COMPANIES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT, " +
                COL_SERVICES + " TEXT, " +
                COL_PHONE + " TEXT, " +
                COL_EMAIL + " TEXT, " +
                COL_SITE + " TEXT, " +
                COL_LOCALISATION + " TEXT, " +
                COL_IMAGE + " INTEGER, " +
                COL_IMAGE_URI + " TEXT)";
        db.execSQL(createTable);

        // -------------------- USERS TABLE --------------------
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "email TEXT UNIQUE, " +
                "password TEXT, " +
                "role TEXT)");

        // -------------------- DEFAULT ADMIN --------------------
        ContentValues admin = new ContentValues();
        admin.put("name", "admin");
        admin.put("email", "admin@admin.com");
        admin.put("password", hashPassword("admin123"));
        admin.put("role", "ADMIN");

        db.insert(TABLE_USERS, null, admin);

        // -------------------- FAVORITES TABLE --------------------
        db.execSQL("CREATE TABLE " + TABLE_FAVORITES + " (" +
                COL_FAV_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FAV_USER_EMAIL + " TEXT, " +
                COL_FAV_COMPANY_ID + " INTEGER)");

    }

   /* @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);

        onCreate(db);
    }*/

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMPANIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
        onCreate(db);
    }

    public boolean addUser(String name, String email, String password, String role) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("email", email);
        cv.put("password", hashPassword(password));
        cv.put("role", role);

        long result = db.insert(TABLE_USERS, null, cv);
        db.close();

        return result != -1; // false if email exists
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM " + TABLE_USERS + " WHERE email=? AND password=?",
                new String[]{email, hashPassword(password)}
        );

        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public List<UserModel> getAllUsers() {
        List<UserModel> users = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, null, null, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                UserModel user = new UserModel(
                        cursor.getLong(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PASSWORD)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_ROLE))
                );
                users.add(user);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return users;
    }
    public UserModel getUserById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_USERS, null,
                COL_USER_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null);

        UserModel user = null;
        if (c.moveToFirst()) {
            user = new UserModel(
                    c.getLong(c.getColumnIndexOrThrow(COL_USER_ID)),
                    c.getString(c.getColumnIndexOrThrow(COL_USER_NAME)),
                    c.getString(c.getColumnIndexOrThrow(COL_USER_PASSWORD)),
                    c.getString(c.getColumnIndexOrThrow(COL_USER_EMAIL)),
                    c.getString(c.getColumnIndexOrThrow(COL_USER_ROLE))
            );
        }
        c.close();
        db.close();
        return user;
    }

    public boolean updateUser(long id, String email, String password, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put(COL_USER_EMAIL, email);
        cv.put(COL_USER_PASSWORD, hashPassword(password));
        cv.put(COL_USER_ROLE, role);

        int rows = db.update(TABLE_USERS, cv,
                COL_USER_ID + "=?",
                new String[]{String.valueOf(id)});

        db.close();
        return rows > 0;
    }

    public void deleteUser(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_USERS, COL_USER_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }


    public boolean isUserAdmin(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_USERS,
                new String[]{COL_USER_ROLE},
                COL_USER_EMAIL + "=?",
                new String[]{email},
                null, null, null);

        boolean isAdmin = false;
        if (c.moveToFirst()) {
            isAdmin = "ADMIN".equals(c.getString(0));
        }

        c.close();
        db.close();
        return isAdmin;
    }



    public boolean insertCompany(Company c) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COL_NAME, c.getName());
        values.put(COL_SERVICES, c.getServices());
        values.put(COL_PHONE, c.getTelephone());
        values.put(COL_EMAIL, c.getEmail());
        values.put(COL_SITE, c.getSiteWeb());
        values.put(COL_LOCALISATION, c.getLocalisation());
        values.put(COL_IMAGE, c.getImageResId());
        values.put(COL_IMAGE_URI, c.getImageUri());

        long result = db.insert(TABLE_COMPANIES, null, values);
        return result != -1;
    }

    public ArrayList<Company> getAllCompanies() {
        ArrayList<Company> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_COMPANIES, null);

        if (cursor.moveToFirst()) {
            do {
                Company c = new Company(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6),
                        cursor.getInt(7),
                        cursor.getString(8)
                );
                list.add(c);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    public void deleteCompany(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_COMPANIES, COL_ID + "=?", new String[]{String.valueOf(id)});
    }
    public Company getCompanyById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_COMPANIES + " WHERE " + COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        if (cursor.moveToFirst()) {
            Company c = new Company(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getString(5),
                    cursor.getString(6),
                    cursor.getInt(7),
                    cursor.getString(8)
            );
            cursor.close();
            return c;
        }
        cursor.close();
        return null;
    }
    public void updateCompany(Company c) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COL_NAME, c.getName());
        values.put(COL_SERVICES, c.getServices());
        values.put(COL_PHONE, c.getTelephone());
        values.put(COL_EMAIL, c.getEmail());
        values.put(COL_SITE, c.getSiteWeb());
        values.put(COL_LOCALISATION, c.getLocalisation());
        values.put(COL_IMAGE, c.getImageResId());
        values.put(COL_IMAGE_URI, c.getImageUri());

        db.update(TABLE_COMPANIES, values, COL_ID + "=?",
                new String[]{String.valueOf(c.getId())});
    }




    public boolean addFavorite(String userEmail, int companyId) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor c = db.rawQuery(
                "SELECT * FROM " + TABLE_FAVORITES +
                        " WHERE user_email=? AND company_id=?",
                new String[]{userEmail, String.valueOf(companyId)}
        );

        if (c.moveToFirst()) {
            c.close();
            return false; // already favorite
        }
        c.close();

        ContentValues cv = new ContentValues();
        cv.put(COL_FAV_USER_EMAIL, userEmail);
        cv.put(COL_FAV_COMPANY_ID, companyId);

        return db.insert(TABLE_FAVORITES, null, cv) != -1;
    }

    public void removeFavorite(String userEmail, int companyId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_FAVORITES,
                "user_email=? AND company_id=?",
                new String[]{userEmail, String.valueOf(companyId)});
    }
    public boolean isFavorite(String userEmail, int companyId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id FROM favorites WHERE user_email=? AND company_id=?",
                new String[]{userEmail, String.valueOf(companyId)}
        );
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    public List<Company> getFavoriteCompanies(String userEmail) {
        List<Company> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT c.* FROM companies c " +
                        "INNER JOIN favorites f ON c.id = f.company_id " +
                        "WHERE f.user_email=?",
                new String[]{userEmail}
        );

        if (c.moveToFirst()) {
            do {
                list.add(new Company(
                        c.getInt(0),
                        c.getString(1),
                        c.getString(2),
                        c.getString(3),
                        c.getString(4),
                        c.getString(5),
                        c.getString(6),
                        c.getInt(7),
                        c.getString(8)
                ));
            } while (c.moveToNext());
        }

        c.close();
        return list;
    }








}
