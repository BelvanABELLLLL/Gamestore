package com.example.gamestore;

import com.example.gamestore.model.Game;
import com.example.gamestore.model.User;
import com.example.gamestore.model.GameImage;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "GameStore.db";
    private static final int DATABASE_VERSION = 2;

    // Table Users
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_ROLE = "role";

    // Table Games
    private static final String TABLE_GAMES = "games";
    private static final String COLUMN_GAME_ID = "id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_DESCRIPTION = "description";
    private static final String COLUMN_GENRE = "genre";
    private static final String COLUMN_PRICE = "price";
    private static final String COLUMN_THUMBNAIL = "thumbnail";
    private static final String COLUMN_CREATED_BY = "created_by";

    // Table Game Images
    private static final String TABLE_GAME_IMAGES = "game_images";
    private static final String COLUMN_IMAGE_ID = "id";
    private static final String COLUMN_GAME_ID_FK = "game_id";
    private static final String COLUMN_IMAGE_PATH = "image_path";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create users table
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USERNAME + " TEXT UNIQUE,"
                + COLUMN_PASSWORD + " TEXT,"
                + COLUMN_EMAIL + " TEXT,"
                + COLUMN_ROLE + " TEXT DEFAULT 'user'" + ")";
        db.execSQL(CREATE_USERS_TABLE);

        // Create games table
        String CREATE_GAMES_TABLE = "CREATE TABLE " + TABLE_GAMES + "("
                + COLUMN_GAME_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TITLE + " TEXT,"
                + COLUMN_DESCRIPTION + " TEXT,"
                + COLUMN_GENRE + " TEXT,"
                + COLUMN_PRICE + " REAL,"
                + COLUMN_THUMBNAIL + " TEXT,"
                + COLUMN_CREATED_BY + " INTEGER,"
                + "FOREIGN KEY(" + COLUMN_CREATED_BY + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" + ")";
        db.execSQL(CREATE_GAMES_TABLE);

        // Create game_images table
        String CREATE_GAME_IMAGES_TABLE = "CREATE TABLE " + TABLE_GAME_IMAGES + "("
                + COLUMN_IMAGE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_GAME_ID_FK + " INTEGER,"
                + COLUMN_IMAGE_PATH + " TEXT,"
                + "FOREIGN KEY(" + COLUMN_GAME_ID_FK + ") REFERENCES " + TABLE_GAMES + "(" + COLUMN_GAME_ID + ")" + ")";
        db.execSQL(CREATE_GAME_IMAGES_TABLE);

        // Create default admin user
        createDefaultAdmin(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_GAME_IMAGES);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_GAMES);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
            onCreate(db);
        }
    }

    private void createDefaultAdmin(SQLiteDatabase db) {
        String query = "SELECT * FROM " + TABLE_USERS + " WHERE " + COLUMN_USERNAME + " = 'admin'";
        Cursor cursor = db.rawQuery(query, null);

        if (!cursor.moveToFirst()) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_USERNAME, "admin");
            values.put(COLUMN_PASSWORD, "admin123");
            values.put(COLUMN_EMAIL, "admin@gamestore.com");
            values.put(COLUMN_ROLE, "admin");
            db.insert(TABLE_USERS, null, values);
        }
        cursor.close();
    }

    // ============ USER OPERATIONS ============
    public boolean addUser(String username, String password, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_EMAIL, email);

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_USERNAME + " = ? AND " + COLUMN_PASSWORD + " = ?";
        String[] selectionArgs = {username, password};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public boolean isUsernameExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_USERNAME + " = ?";
        String[] selectionArgs = {username};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public int getUserIdByUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COLUMN_USER_ID + " FROM " + TABLE_USERS + " WHERE " + COLUMN_USERNAME + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{username});

        int userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID));
        }
        cursor.close();
        return userId;
    }

    public String getUserRole(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COLUMN_ROLE + " FROM " + TABLE_USERS + " WHERE " + COLUMN_USERNAME + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{username});

        String role = "user";
        if (cursor.moveToFirst()) {
            role = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROLE));
        }
        cursor.close();
        return role;
    }

    public User getUserByUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USERS + " WHERE " + COLUMN_USERNAME + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{username});

        User user = null;
        if (cursor.moveToFirst()) {
            user = new User();
            user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)));
            user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME)));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)));
            user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)));
            user.setRole(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROLE)));
        }
        cursor.close();
        return user;
    }

    public boolean updateUser(String username, String newEmail, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        if (newEmail != null && !newEmail.isEmpty()) {
            values.put(COLUMN_EMAIL, newEmail);
        }

        if (newPassword != null && !newPassword.isEmpty()) {
            values.put(COLUMN_PASSWORD, newPassword);
        }

        if (values.size() > 0) {
            int rowsAffected = db.update(TABLE_USERS, values,
                    COLUMN_USERNAME + " = ?",
                    new String[]{username});
            return rowsAffected > 0;
        }
        return false;
    }

    public boolean checkPassword(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COLUMN_PASSWORD + " FROM " + TABLE_USERS +
                " WHERE " + COLUMN_USERNAME + " = ? AND " + COLUMN_PASSWORD + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{username, password});

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // ============ GAME OPERATIONS ============
    public long addGame(String title, String description, String genre, double price, String thumbnail, int createdBy) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, title);
        values.put(COLUMN_DESCRIPTION, description);
        values.put(COLUMN_GENRE, genre);
        values.put(COLUMN_PRICE, price);
        values.put(COLUMN_THUMBNAIL, thumbnail);
        values.put(COLUMN_CREATED_BY, createdBy);

        return db.insert(TABLE_GAMES, null, values);
    }

    public List<Game> getAllGames() {
        List<Game> gameList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_GAMES + " ORDER BY " + COLUMN_TITLE + " ASC";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Game game = extractGameFromCursor(cursor);
                gameList.add(game);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return gameList;
    }

    public Game getGameById(int gameId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_GAMES + " WHERE " + COLUMN_GAME_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(gameId)});

        Game game = null;
        if (cursor.moveToFirst()) {
            game = extractGameFromCursor(cursor);
        }
        cursor.close();
        return game;
    }

    public boolean updateGame(int gameId, String title, String description, String genre, double price, String thumbnail) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, title);
        values.put(COLUMN_DESCRIPTION, description);
        values.put(COLUMN_GENRE, genre);
        values.put(COLUMN_PRICE, price);
        if (thumbnail != null && !thumbnail.isEmpty()) {
            values.put(COLUMN_THUMBNAIL, thumbnail);
        }

        int rowsAffected = db.update(TABLE_GAMES, values, COLUMN_GAME_ID + " = ?",
                new String[]{String.valueOf(gameId)});
        return rowsAffected > 0;
    }

    public boolean deleteGame(int gameId) {
        SQLiteDatabase db = this.getWritableDatabase();

        // First delete related images
        db.delete(TABLE_GAME_IMAGES, COLUMN_GAME_ID_FK + " = ?",
                new String[]{String.valueOf(gameId)});

        // Then delete the game
        int rowsAffected = db.delete(TABLE_GAMES, COLUMN_GAME_ID + " = ?",
                new String[]{String.valueOf(gameId)});
        return rowsAffected > 0;
    }

    public List<Game> searchGames(String query, String genre) {
        List<Game> gameList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String sqlQuery = "SELECT * FROM " + TABLE_GAMES + " WHERE 1=1";
        List<String> args = new ArrayList<>();

        if (query != null && !query.isEmpty()) {
            sqlQuery += " AND " + COLUMN_TITLE + " LIKE ?";
            args.add("%" + query + "%");
        }

        if (genre != null && !genre.isEmpty() && !genre.equals("All")) {
            sqlQuery += " AND " + COLUMN_GENRE + " = ?";
            args.add(genre);
        }

        sqlQuery += " ORDER BY " + COLUMN_TITLE + " ASC";

        Cursor cursor = db.rawQuery(sqlQuery, args.toArray(new String[0]));

        if (cursor.moveToFirst()) {
            do {
                Game game = extractGameFromCursor(cursor);
                gameList.add(game);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return gameList;
    }

    // ============ GAME IMAGES OPERATIONS ============
    public boolean addGameImage(int gameId, String imagePath) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_GAME_ID_FK, gameId);
        values.put(COLUMN_IMAGE_PATH, imagePath);

        long result = db.insert(TABLE_GAME_IMAGES, null, values);
        return result != -1;
    }

    public List<String> getGameImages(int gameId) {
        List<String> imageList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT " + COLUMN_IMAGE_PATH + " FROM " + TABLE_GAME_IMAGES +
                " WHERE " + COLUMN_GAME_ID_FK + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(gameId)});

        if (cursor.moveToFirst()) {
            do {
                imageList.add(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_PATH)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return imageList;
    }

    public boolean deleteGameImages(int gameId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = db.delete(TABLE_GAME_IMAGES, COLUMN_GAME_ID_FK + " = ?",
                new String[]{String.valueOf(gameId)});
        return rowsAffected > 0;
    }

    // ============ UTILITY METHODS ============
    public List<String> getAllGenres() {
        List<String> genres = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT DISTINCT " + COLUMN_GENRE + " FROM " + TABLE_GAMES +
                " WHERE " + COLUMN_GENRE + " IS NOT NULL AND " + COLUMN_GENRE + " != ''" +
                " ORDER BY " + COLUMN_GENRE + " ASC";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                genres.add(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GENRE)));
            } while (cursor.moveToNext());
        }
        cursor.close();

        // If no genres in database, add default ones
        if (genres.isEmpty()) {
            genres.add("Action");
            genres.add("Adventure");
            genres.add("Puzzle");
            genres.add("Horror");
            genres.add("Casual");
            genres.add("Fighting");
            genres.add("Strategy");
            genres.add("RPG");
            genres.add("Sports");
        }

        return genres;
    }

    public int getGamesCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_GAMES;
        Cursor cursor = db.rawQuery(query, null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public List<Game> getGamesByUser(int userId) {
        List<Game> gameList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_GAMES + " WHERE " + COLUMN_CREATED_BY + " = ? ORDER BY " + COLUMN_TITLE + " ASC";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                Game game = extractGameFromCursor(cursor);
                gameList.add(game);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return gameList;
    }

    // ============ HELPER METHOD ============
    private Game extractGameFromCursor(Cursor cursor) {
        Game game = new Game();
        game.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_GAME_ID)));
        game.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)));
        game.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)));
        game.setGenre(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GENRE)));
        game.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE)));
        game.setThumbnail(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_THUMBNAIL)));
        game.setCreatedBy(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CREATED_BY)));
        return game;
    }
}