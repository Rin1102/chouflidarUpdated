package chouflidar;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "chouflidar.db";
    private static final int DB_VERSION = 2;

    public static class Logement {
        public long id;
        public String cin;
        public String price;
        public String surface;
        public String description;
        public String postulationDate;
        public String phoneNumber;
        public String city;
        public String rooms;
        public String photoUri;

        public Logement(long id, String cin, String price, String surface, String description, String postulationDate, String phoneNumber, String city, String rooms, String photoUri) {
            this.id = id;
            this.cin = cin;
            this.price = price;
            this.surface = surface;
            this.description = description;
            this.postulationDate = postulationDate;
            this.phoneNumber = phoneNumber;
            this.city = city;
            this.rooms = rooms;
            this.photoUri = photoUri;
        }
    }

    public DatabaseHelper(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE utilisateurs (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "full_name TEXT NOT NULL, " +
                "cin TEXT NOT NULL, " +
                "email TEXT NOT NULL, " +
                "password TEXT NOT NULL, " +
                "birthday TEXT NOT NULL, " +
                "gender TEXT NOT NULL)");

        db.execSQL("CREATE TABLE logements (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "cin TEXT NOT NULL, " +
                "price TEXT NOT NULL, " +
                "surface TEXT NOT NULL, " +
                "description TEXT NOT NULL, " +
                "postulation_date TEXT NOT NULL, " +
                "phone_number TEXT NOT NULL, " +
                "city TEXT NOT NULL, " +
                "rooms TEXT NOT NULL, " +
                "photo_uri TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE logements ADD COLUMN photo_uri TEXT NOT NULL DEFAULT ''");
        }
    }

    // Private helper method to build ContentValues for utilisateur
    private ContentValues valeursUtilisateur(String fullName, String cin, String email, String password, String birthday, String gender) {
        ContentValues cv = new ContentValues();
        cv.put("full_name", fullName);
        cv.put("cin", cin);
        cv.put("email", email);
        cv.put("password", password);
        cv.put("birthday", birthday);
        cv.put("gender", gender);
        return cv;
    }

    // Private helper method to build ContentValues for logement
    private ContentValues valeursLogement(String cin, String price, String surface, String description, String postulationDate, String phoneNumber, String city, String rooms, String photoUri) {
        ContentValues cv = new ContentValues();
        cv.put("cin", cin);
        cv.put("price", price);
        cv.put("surface", surface);
        cv.put("description", description);
        cv.put("postulation_date", postulationDate);
        cv.put("phone_number", phoneNumber);
        cv.put("city", city);
        cv.put("rooms", rooms);
        cv.put("photo_uri", photoUri);
        return cv;
    }

    // --- Utilisateurs Operations ---

    public long ajouterUtilisateur(String fullName, String cin, String email, String password, String birthday, String gender) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert("utilisateurs", null, valeursUtilisateur(fullName, cin, email, password, birthday, gender));
    }

    public boolean authentifierUtilisateur(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT id FROM utilisateurs WHERE email = ? AND password = ?", new String[]{email, password})) {
            return c.moveToNext();
        }
    }

    public String listerUtilisateurs() {
        SQLiteDatabase db = getReadableDatabase();
        StringBuilder sb = new StringBuilder();
        try (Cursor c = db.rawQuery("SELECT id, full_name, cin, email, birthday, gender FROM utilisateurs", null)) {
            if (!c.moveToNext()) {
                return "Aucun utilisateur enregistre.";
            }
            do {
                long id = c.getLong(c.getColumnIndexOrThrow("id"));
                String fullName = c.getString(c.getColumnIndexOrThrow("full_name"));
                String cin = c.getString(c.getColumnIndexOrThrow("cin"));
                String email = c.getString(c.getColumnIndexOrThrow("email"));
                sb.append("ID: ").append(id)
                        .append(" - ").append(fullName)
                        .append(" (CIN: ").append(cin)
                        .append(", Email: ").append(email).append(")\n");
            } while (c.moveToNext());
        }
        return sb.toString();
    }

    public int modifierUtilisateur(long id, String fullName, String cin, String email, String password, String birthday, String gender) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update("utilisateurs", valeursUtilisateur(fullName, cin, email, password, birthday, gender), "id = ?", new String[]{String.valueOf(id)});
    }

    public int supprimerUtilisateur(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("utilisateurs", "id = ?", new String[]{String.valueOf(id)});
    }

    // --- Logements Operations ---

    public long ajouterLogement(String cin, String price, String surface, String description, String postulationDate, String phoneNumber, String city, String rooms, String photoUri) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert("logements", null, valeursLogement(cin, price, surface, description, postulationDate, phoneNumber, city, rooms, photoUri));
    }

    public List<Logement> listerLogementObjets() {
        List<Logement> liste = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT id, cin, price, surface, description, postulation_date, phone_number, city, rooms, photo_uri FROM logements", null)) {
            while (c.moveToNext()) {
                long id = c.getLong(c.getColumnIndexOrThrow("id"));
                String cin = c.getString(c.getColumnIndexOrThrow("cin"));
                String price = c.getString(c.getColumnIndexOrThrow("price"));
                String surface = c.getString(c.getColumnIndexOrThrow("surface"));
                String description = c.getString(c.getColumnIndexOrThrow("description"));
                String postulationDate = c.getString(c.getColumnIndexOrThrow("postulation_date"));
                String phoneNumber = c.getString(c.getColumnIndexOrThrow("phone_number"));
                String city = c.getString(c.getColumnIndexOrThrow("city"));
                String rooms = c.getString(c.getColumnIndexOrThrow("rooms"));
                String photoUri = c.getString(c.getColumnIndexOrThrow("photo_uri"));

                liste.add(new Logement(id, cin, price, surface, description, postulationDate, phoneNumber, city, rooms, photoUri));
            }
        }
        return liste;
    }

    public String listerLogements() {
        SQLiteDatabase db = getReadableDatabase();
        StringBuilder sb = new StringBuilder();
        try (Cursor c = db.rawQuery("SELECT id, cin, price, surface, description, postulation_date, phone_number, city, rooms, photo_uri FROM logements", null)) {
            if (!c.moveToNext()) {
                return "Aucun logement enregistre.\nCliquez sur '+' pour ajouter un nouveau logement.";
            }
            do {
                long id = c.getLong(c.getColumnIndexOrThrow("id"));
                String cin = c.getString(c.getColumnIndexOrThrow("cin"));
                String price = c.getString(c.getColumnIndexOrThrow("price"));
                String surface = c.getString(c.getColumnIndexOrThrow("surface"));
                String description = c.getString(c.getColumnIndexOrThrow("description"));
                String postulationDate = c.getString(c.getColumnIndexOrThrow("postulation_date"));
                String phoneNumber = c.getString(c.getColumnIndexOrThrow("phone_number"));
                String city = c.getString(c.getColumnIndexOrThrow("city"));
                String rooms = c.getString(c.getColumnIndexOrThrow("rooms"));
                String photoUri = c.getString(c.getColumnIndexOrThrow("photo_uri"));

                sb.append("🏠 LOGEMENT #").append(id).append("\n")
                        .append("City: ").append(city).append("\n")
                        .append("Price: ").append(price).append(" DT\n")
                        .append("Surface: ").append(surface).append(" m²\n")
                        .append("Rooms: ").append(rooms).append("\n")
                        .append("Description: ").append(description).append("\n")
                        .append("Date: ").append(postulationDate).append("\n")
                        .append("Phone: ").append(phoneNumber).append("\n")
                        .append("CIN: ").append(cin).append("\n")
                        .append("Photo URI: ").append(photoUri).append("\n")
                        .append("----------------------------------------\n\n");
            } while (c.moveToNext());
        }
        return sb.toString();
    }

    public int modifierLogement(long id, String cin, String price, String surface, String description, String postulationDate, String phoneNumber, String city, String rooms, String photoUri) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update("logements", valeursLogement(cin, price, surface, description, postulationDate, phoneNumber, city, rooms, photoUri), "id = ?", new String[]{String.valueOf(id)});
    }

    public int modifierLogementAvecCin(long id, String ownerCin, String price, String surface, String description, String postulationDate, String phoneNumber, String city, String rooms, String photoUri) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update("logements", valeursLogement(ownerCin, price, surface, description, postulationDate, phoneNumber, city, rooms, photoUri), "id = ? AND cin = ?", new String[]{String.valueOf(id), ownerCin});
    }

    public int supprimerLogement(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("logements", "id = ?", new String[]{String.valueOf(id)});
    }

    public int supprimerLogementAvecCin(long id, String ownerCin) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("logements", "id = ? AND cin = ?", new String[]{String.valueOf(id), ownerCin});
    }


}
