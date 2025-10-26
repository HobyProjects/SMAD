package edu.cinec.quickchat.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import edu.cinec.quickchat.models.Chat;

public class ChatDAO {
    private static final String TAG = "ChatDAO";
    private final DatabaseHelper dbHelper;

    public ChatDAO(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    // Create or get existing chat
    public long createChat(long contactId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long chatId = -1;

        try {
            // Check if chat already exists
            chatId = getChatByContactId(contactId);

            if (chatId > 0) {
                return chatId; // Chat already exists
            }

            // Create new chat
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.KEY_CHAT_CONTACT_ID, contactId);
            values.put(DatabaseHelper.KEY_CHAT_UNREAD_COUNT, 0);

            chatId = db.insert(DatabaseHelper.TABLE_CHATS, null, values);
            Log.d(TAG, "Chat created with ID: " + chatId);

        } catch (Exception e) {
            Log.e(TAG, "Error creating chat: " + e.getMessage());
        }

        return chatId;
    }

    // Get chat by contact ID
    public long getChatByContactId(long contactId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        long chatId = -1;

        String selection = DatabaseHelper.KEY_CHAT_CONTACT_ID + " = ?";
        String[] selectionArgs = { String.valueOf(contactId) };

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_CHATS,
                new String[] { DatabaseHelper.KEY_ID },
                selection,
                selectionArgs,
                null, null, null
        );

        if (cursor.moveToFirst()) {
            chatId = cursor.getLong(0);
            cursor.close();
        }

        return chatId;
    }

    // Get all chats
    public List<Chat> getAllChats(long userId) {
        List<Chat> chatList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Query to get chats with contact info
        String query = "SELECT c.*, " +
                "ct.name as contact_name, " +
                "ct.profile_image as contact_profile " +
                "FROM " + DatabaseHelper.TABLE_CHATS + " c " +
                "INNER JOIN " + DatabaseHelper.TABLE_CONTACTS + " ct " +
                "ON c.contact_id = ct.id " +
                "WHERE c.is_archived = 0 " +
                "ORDER BY c.updated_at DESC";

        Cursor cursor = db.rawQuery(query, null);

        try {
            if (cursor.moveToFirst()) {
                do {
                    Chat chat = cursorToChat(cursor);
                    chatList.add(chat);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting chats: " + e.getMessage());
        } finally {
            cursor.close();
        }

        return chatList;
    }

    // Update chat's last message
    public boolean updateLastMessage(long chatId, String message, String timestamp) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsAffected = 0;

        try {
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.KEY_CHAT_LAST_MESSAGE, message);
            values.put(DatabaseHelper.KEY_CHAT_LAST_MESSAGE_TIME, timestamp);
            values.put(DatabaseHelper.KEY_UPDATED_AT, dbHelper.getCurrentTimestamp());

            String whereClause = DatabaseHelper.KEY_ID + " = ?";
            String[] whereArgs = { String.valueOf(chatId) };

            rowsAffected = db.update(DatabaseHelper.TABLE_CHATS, values, whereClause, whereArgs);

        } catch (Exception e) {
            Log.e(TAG, "Error updating last message: " + e.getMessage());
        }

        return rowsAffected > 0;
    }

    // Update unread count
    public boolean updateUnreadCount(long chatId, int count) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsAffected = 0;

        try {
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.KEY_CHAT_UNREAD_COUNT, count);

            String whereClause = DatabaseHelper.KEY_ID + " = ?";
            String[] whereArgs = { String.valueOf(chatId) };

            rowsAffected = db.update(DatabaseHelper.TABLE_CHATS, values, whereClause, whereArgs);

        } catch (Exception e) {
            Log.e(TAG, "Error updating unread count: " + e.getMessage());
        }

        return rowsAffected > 0;
    }

    // Archive/Unarchive chat
    public boolean archiveChat(long chatId, boolean archive) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsAffected = 0;

        try {
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.KEY_CHAT_IS_ARCHIVED, archive ? 1 : 0);

            String whereClause = DatabaseHelper.KEY_ID + " = ?";
            String[] whereArgs = { String.valueOf(chatId) };

            rowsAffected = db.update(DatabaseHelper.TABLE_CHATS, values, whereClause, whereArgs);

        } catch (Exception e) {
            Log.e(TAG, "Error archiving chat: " + e.getMessage());
        }

        return rowsAffected > 0;
    }

    // Mute/Unmute chat
    public boolean muteChat(long chatId, boolean mute) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsAffected = 0;

        try {
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.KEY_CHAT_IS_MUTED, mute ? 1 : 0);

            String whereClause = DatabaseHelper.KEY_ID + " = ?";
            String[] whereArgs = { String.valueOf(chatId) };

            rowsAffected = db.update(DatabaseHelper.TABLE_CHATS, values, whereClause, whereArgs);

        } catch (Exception e) {
            Log.e(TAG, "Error muting chat: " + e.getMessage());
        }

        return rowsAffected > 0;
    }

    // Delete chat
    public boolean deleteChat(long chatId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsDeleted = 0;

        try {
            // Delete all messages in this chat first
            String whereClause = DatabaseHelper.KEY_MESSAGE_CHAT_ID + " = ?";
            String[] whereArgs = { String.valueOf(chatId) };
            db.delete(DatabaseHelper.TABLE_MESSAGES, whereClause, whereArgs);

            // Delete the chat
            whereClause = DatabaseHelper.KEY_ID + " = ?";
            rowsDeleted = db.delete(DatabaseHelper.TABLE_CHATS, whereClause, whereArgs);

            Log.d(TAG, "Chat deleted: " + chatId);

        } catch (Exception e) {
            Log.e(TAG, "Error deleting chat: " + e.getMessage());
        }

        return rowsDeleted > 0;
    }

    // Helper method to convert cursor to Chat object
    private Chat cursorToChat(Cursor cursor) {
        Chat chat = new Chat();

        int idIndex = cursor.getColumnIndex(DatabaseHelper.KEY_ID);
        int contactIdIndex = cursor.getColumnIndex(DatabaseHelper.KEY_CHAT_CONTACT_ID);
        int lastMessageIndex = cursor.getColumnIndex(DatabaseHelper.KEY_CHAT_LAST_MESSAGE);
        int lastMessageTimeIndex = cursor.getColumnIndex(DatabaseHelper.KEY_CHAT_LAST_MESSAGE_TIME);
        int unreadCountIndex = cursor.getColumnIndex(DatabaseHelper.KEY_CHAT_UNREAD_COUNT);
        int isArchivedIndex = cursor.getColumnIndex(DatabaseHelper.KEY_CHAT_IS_ARCHIVED);
        int isMutedIndex = cursor.getColumnIndex(DatabaseHelper.KEY_CHAT_IS_MUTED);

        // Contact info from join
        int contactNameIndex = cursor.getColumnIndex("contact_name");
        int contactProfileIndex = cursor.getColumnIndex("contact_profile");

        if (idIndex != -1) chat.setId(cursor.getLong(idIndex));
        if (contactIdIndex != -1) chat.setContactId(cursor.getLong(contactIdIndex));
        if (lastMessageIndex != -1) chat.setLastMessage(cursor.getString(lastMessageIndex));
        if (lastMessageTimeIndex != -1) chat.setLastMessageTime(cursor.getString(lastMessageTimeIndex));
        if (unreadCountIndex != -1) chat.setUnreadCount(cursor.getInt(unreadCountIndex));
        if (isArchivedIndex != -1) chat.setArchived(cursor.getInt(isArchivedIndex) == 1);
        if (isMutedIndex != -1) chat.setMuted(cursor.getInt(isMutedIndex) == 1);
        if (contactNameIndex != -1) chat.setContactName(cursor.getString(contactNameIndex));
        if (contactProfileIndex != -1) chat.setContactProfileImage(cursor.getString(contactProfileIndex));

        return chat;
    }
}