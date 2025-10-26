package edu.cinec.quickchat.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.List;

import edu.cinec.quickchat.models.User;
import edu.cinec.quickchat.utils.PasswordUtils;

public class UserDAO {
    private static final String TAG = "UserDAO";
    private DatabaseHelper dbHelper;

    public UserDAO(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    // Register new user
    public long registerUser(User user) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long userId = -1;

        try {
            // Check if email already exists
            if (isEmailExists(user.getEmail())) {
                Log.e(TAG, "Email already exists: " + user.getEmail());
                return -2; // Email exists
            }

            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.KEY_USER_NAME, user.getName());
            values.put(DatabaseHelper.KEY_USER_EMAIL, user.getEmail());
            values.put(DatabaseHelper.KEY_USER_PASSWORD, PasswordUtils.hashPassword(user.getPassword()));
            values.put(DatabaseHelper.KEY_USER_PHONE, user.getPhone());
            values.put(DatabaseHelper.KEY_USER_USERNAME, user.getUsername());
            values.put(DatabaseHelper.KEY_USER_ABOUT, user.getAbout());
            values.put(DatabaseHelper.KEY_USER_IS_LOGGED_IN, 1);

            userId = db.insert(DatabaseHelper.TABLE_USERS, null, values);
            Log.d(TAG, "User registered successfully with ID: " + userId);

        } catch (Exception e) {
            Log.e(TAG, "Error registering user: " + e.getMessage());
        }

        return userId;
    }

    // Login user
    public User loginUser(String email, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        User user = null;

        String selection = DatabaseHelper.KEY_USER_EMAIL + " = ?";
        String[] selectionArgs = { email };

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_USERS,
                null,
                selection,
                selectionArgs,
                null, null, null
        );

        try {
            if (cursor != null && cursor.moveToFirst()) {
                String storedPassword = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_USER_PASSWORD));

                // Verify password
                if (PasswordUtils.verifyPassword(password, storedPassword)) {
                    user = cursorToUser(cursor);

                    // Update logged in status
                    updateLoginStatus(user.getId(), true);
                    user.setLoggedIn(true);

                    Log.d(TAG, "User logged in successfully: " + email);
                } else {
                    Log.e(TAG, "Invalid password for: " + email);
                }
            } else {
                Log.e(TAG, "User not found: " + email);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error during login: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return user;
    }

    // Get logged in user
    public User getLoggedInUser() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        User user = null;

        String selection = DatabaseHelper.KEY_USER_IS_LOGGED_IN + " = ?";
        String[] selectionArgs = { "1" };

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_USERS,
                null,
                selection,
                selectionArgs,
                null, null, null
        );

        try {
            if (cursor != null && cursor.moveToFirst()) {
                user = cursorToUser(cursor);
                Log.d(TAG, "Logged in user found: " + user.getEmail());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting logged in user: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return user;
    }

    // Update user profile
    public boolean updateUser(User user) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsAffected = 0;

        try {
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.KEY_USER_NAME, user.getName());
            values.put(DatabaseHelper.KEY_USER_EMAIL, user.getEmail());
            values.put(DatabaseHelper.KEY_USER_PHONE, user.getPhone());
            values.put(DatabaseHelper.KEY_USER_USERNAME, user.getUsername());
            values.put(DatabaseHelper.KEY_USER_ABOUT, user.getAbout());
            values.put(DatabaseHelper.KEY_USER_PROFILE_IMAGE, user.getProfileImage());
            values.put(DatabaseHelper.KEY_UPDATED_AT, dbHelper.getCurrentTimestamp());

            String whereClause = DatabaseHelper.KEY_ID + " = ?";
            String[] whereArgs = { String.valueOf(user.getId()) };

            rowsAffected = db.update(DatabaseHelper.TABLE_USERS, values, whereClause, whereArgs);
            Log.d(TAG, "User updated successfully: " + user.getId());

        } catch (Exception e) {
            Log.e(TAG, "Error updating user: " + e.getMessage());
        }

        return rowsAffected > 0;
    }

    // Update login status
    private void updateLoginStatus(long userId, boolean isLoggedIn) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {
            // First, set all users to logged out
            ContentValues logoutValues = new ContentValues();
            logoutValues.put(DatabaseHelper.KEY_USER_IS_LOGGED_IN, 0);
            db.update(DatabaseHelper.TABLE_USERS, logoutValues, null, null);

            // Then set this user to logged in
            if (isLoggedIn) {
                ContentValues loginValues = new ContentValues();
                loginValues.put(DatabaseHelper.KEY_USER_IS_LOGGED_IN, 1);

                String whereClause = DatabaseHelper.KEY_ID + " = ?";
                String[] whereArgs = { String.valueOf(userId) };

                db.update(DatabaseHelper.TABLE_USERS, loginValues, whereClause, whereArgs);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error updating login status: " + e.getMessage());
        }
    }

    // Logout user
    public boolean logoutUser() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsAffected = 0;

        try {
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.KEY_USER_IS_LOGGED_IN, 0);

            rowsAffected = db.update(DatabaseHelper.TABLE_USERS, values, null, null);
            Log.d(TAG, "User logged out successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error logging out: " + e.getMessage());
        }

        return rowsAffected > 0;
    }

    // Check if email exists
    public boolean isEmailExists(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        boolean exists = false;

        String selection = DatabaseHelper.KEY_USER_EMAIL + " = ?";
        String[] selectionArgs = { email };

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_USERS,
                new String[] { DatabaseHelper.KEY_ID },
                selection,
                selectionArgs,
                null, null, null
        );

        exists = cursor.getCount() > 0;
        cursor.close();

        return exists;
    }

    // Helper method to convert cursor to User object
    private User cursorToUser(Cursor cursor) {
        User user = new User();
        user.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID)));
        user.setName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_USER_NAME)));
        user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_USER_EMAIL)));
        user.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_USER_PHONE)));
        user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_USER_USERNAME)));
        user.setAbout(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_USER_ABOUT)));
        user.setProfileImage(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_USER_PROFILE_IMAGE)));
        user.setLoggedIn(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_USER_IS_LOGGED_IN)) == 1);
        user.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_CREATED_AT)));
        user.setUpdatedAt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_UPDATED_AT)));
        return user;
    }

    public List<User> getAllUsers() {
        return null;
    }
}