package edu.cinec.quickchat.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";

    // Database Info
    private static final String DATABASE_NAME = "QuickChat.db";
    private static final int DATABASE_VERSION = 1;

    // Table Names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_CONTACTS = "contacts";
    public static final String TABLE_CHATS = "chats";
    public static final String TABLE_MESSAGES = "messages";
    public static final String TABLE_SETTINGS = "settings";

    // Common Column Names
    public static final String KEY_ID = "id";
    public static final String KEY_CREATED_AT = "created_at";
    public static final String KEY_UPDATED_AT = "updated_at";

    // USERS Table - Column Names
    public static final String KEY_USER_NAME = "name";
    public static final String KEY_USER_EMAIL = "email";
    public static final String KEY_USER_PASSWORD = "password";
    public static final String KEY_USER_PHONE = "phone";
    public static final String KEY_USER_USERNAME = "username";
    public static final String KEY_USER_ABOUT = "about";
    public static final String KEY_USER_PROFILE_IMAGE = "profile_image";
    public static final String KEY_USER_IS_LOGGED_IN = "is_logged_in";

    // CONTACTS Table - Column Names
    public static final String KEY_CONTACT_USER_ID = "user_id";
    public static final String KEY_CONTACT_NAME = "name";
    public static final String KEY_CONTACT_PHONE = "phone";
    public static final String KEY_CONTACT_EMAIL = "email";
    public static final String KEY_CONTACT_ABOUT = "about";
    public static final String KEY_CONTACT_PROFILE_IMAGE = "profile_image";
    public static final String KEY_CONTACT_IS_FAVORITE = "is_favorite";

    // CHATS Table - Column Names
    public static final String KEY_CHAT_CONTACT_ID = "contact_id";
    public static final String KEY_CHAT_LAST_MESSAGE = "last_message";
    public static final String KEY_CHAT_LAST_MESSAGE_TIME = "last_message_time";
    public static final String KEY_CHAT_UNREAD_COUNT = "unread_count";
    public static final String KEY_CHAT_IS_ARCHIVED = "is_archived";
    public static final String KEY_CHAT_IS_MUTED = "is_muted";

    // MESSAGES Table - Column Names
    public static final String KEY_MESSAGE_CHAT_ID = "chat_id";
    public static final String KEY_MESSAGE_CONTENT = "content";
    public static final String KEY_MESSAGE_TYPE = "type"; // text, image, document, voice, location
    public static final String KEY_MESSAGE_IS_SENT = "is_sent"; // 1 for sent, 0 for received
    public static final String KEY_MESSAGE_STATUS = "status"; // sent, delivered, read
    public static final String KEY_MESSAGE_TIMESTAMP = "timestamp";
    public static final String KEY_MESSAGE_FILE_PATH = "file_path";
    public static final String KEY_MESSAGE_FILE_SIZE = "file_size";
    public static final String KEY_MESSAGE_DURATION = "duration"; // for voice messages

    // SETTINGS Table - Column Names
    public static final String KEY_SETTING_KEY = "setting_key";
    public static final String KEY_SETTING_VALUE = "setting_value";

    // Create Tables SQL
    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE " + TABLE_USERS + "("
                    + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + KEY_USER_NAME + " TEXT NOT NULL,"
                    + KEY_USER_EMAIL + " TEXT UNIQUE NOT NULL,"
                    + KEY_USER_PASSWORD + " TEXT NOT NULL,"
                    + KEY_USER_PHONE + " TEXT,"
                    + KEY_USER_USERNAME + " TEXT UNIQUE,"
                    + KEY_USER_ABOUT + " TEXT DEFAULT 'Hey there! I am using QuickChat',"
                    + KEY_USER_PROFILE_IMAGE + " TEXT,"
                    + KEY_USER_IS_LOGGED_IN + " INTEGER DEFAULT 0,"
                    + KEY_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
                    + KEY_UPDATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP"
                    + ")";

    private static final String CREATE_TABLE_CONTACTS =
            "CREATE TABLE " + TABLE_CONTACTS + "("
                    + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + KEY_CONTACT_USER_ID + " INTEGER,"
                    + KEY_CONTACT_NAME + " TEXT NOT NULL,"
                    + KEY_CONTACT_PHONE + " TEXT,"
                    + KEY_CONTACT_EMAIL + " TEXT,"
                    + KEY_CONTACT_ABOUT + " TEXT,"
                    + KEY_CONTACT_PROFILE_IMAGE + " TEXT,"
                    + KEY_CONTACT_IS_FAVORITE + " INTEGER DEFAULT 0,"
                    + KEY_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
                    + "FOREIGN KEY(" + KEY_CONTACT_USER_ID + ") REFERENCES "
                    + TABLE_USERS + "(" + KEY_ID + ")"
                    + ")";

    private static final String CREATE_TABLE_CHATS =
            "CREATE TABLE " + TABLE_CHATS + "("
                    + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + KEY_CHAT_CONTACT_ID + " INTEGER NOT NULL,"
                    + KEY_CHAT_LAST_MESSAGE + " TEXT,"
                    + KEY_CHAT_LAST_MESSAGE_TIME + " DATETIME,"
                    + KEY_CHAT_UNREAD_COUNT + " INTEGER DEFAULT 0,"
                    + KEY_CHAT_IS_ARCHIVED + " INTEGER DEFAULT 0,"
                    + KEY_CHAT_IS_MUTED + " INTEGER DEFAULT 0,"
                    + KEY_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
                    + KEY_UPDATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
                    + "FOREIGN KEY(" + KEY_CHAT_CONTACT_ID + ") REFERENCES "
                    + TABLE_CONTACTS + "(" + KEY_ID + ")"
                    + ")";

    private static final String CREATE_TABLE_MESSAGES =
            "CREATE TABLE " + TABLE_MESSAGES + "("
                    + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + KEY_MESSAGE_CHAT_ID + " INTEGER NOT NULL,"
                    + KEY_MESSAGE_CONTENT + " TEXT,"
                    + KEY_MESSAGE_TYPE + " TEXT DEFAULT 'text',"
                    + KEY_MESSAGE_IS_SENT + " INTEGER DEFAULT 1,"
                    + KEY_MESSAGE_STATUS + " TEXT DEFAULT 'sent',"
                    + KEY_MESSAGE_TIMESTAMP + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
                    + KEY_MESSAGE_FILE_PATH + " TEXT,"
                    + KEY_MESSAGE_FILE_SIZE + " TEXT,"
                    + KEY_MESSAGE_DURATION + " TEXT,"
                    + "FOREIGN KEY(" + KEY_MESSAGE_CHAT_ID + ") REFERENCES "
                    + TABLE_CHATS + "(" + KEY_ID + ")"
                    + ")";

    private static final String CREATE_TABLE_SETTINGS =
            "CREATE TABLE " + TABLE_SETTINGS + "("
                    + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + KEY_SETTING_KEY + " TEXT UNIQUE NOT NULL,"
                    + KEY_SETTING_VALUE + " TEXT,"
                    + KEY_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP"
                    + ")";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_CONTACTS);
        db.execSQL(CREATE_TABLE_CHATS);
        db.execSQL(CREATE_TABLE_MESSAGES);
        db.execSQL(CREATE_TABLE_SETTINGS);

        Log.d(TAG, "Database tables created successfully");

        // Insert default settings
        insertDefaultSettings(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d(TAG, "Upgrading database from version " + oldVersion + " to " + newVersion);

        // Drop older tables if existed
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MESSAGES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CHATS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTACTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SETTINGS);

        // Create tables again
        onCreate(db);
    }

    private void insertDefaultSettings(SQLiteDatabase db) {
        ContentValues values = new ContentValues();

        // Theme setting
        values.put(KEY_SETTING_KEY, "theme");
        values.put(KEY_SETTING_VALUE, "system"); // light, dark, system
        db.insert(TABLE_SETTINGS, null, values);

        // Notifications
        values.clear();
        values.put(KEY_SETTING_KEY, "notifications_enabled");
        values.put(KEY_SETTING_VALUE, "true");
        db.insert(TABLE_SETTINGS, null, values);

        // Enter to send
        values.clear();
        values.put(KEY_SETTING_KEY, "enter_to_send");
        values.put(KEY_SETTING_VALUE, "false");
        db.insert(TABLE_SETTINGS, null, values);

        // Language
        values.clear();
        values.put(KEY_SETTING_KEY, "language");
        values.put(KEY_SETTING_VALUE, "en");
        db.insert(TABLE_SETTINGS, null, values);

        Log.d(TAG, "Default settings inserted");
    }

    // Utility method to get current timestamp
    public String getCurrentTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    // Close database
    public void closeDatabase() {
        SQLiteDatabase db = this.getReadableDatabase();
        if (db != null && db.isOpen()) {
            db.close();
        }
    }
}