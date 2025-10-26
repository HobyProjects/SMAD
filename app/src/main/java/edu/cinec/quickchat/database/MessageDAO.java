package edu.cinec.quickchat.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import edu.cinec.quickchat.models.Message;

public class MessageDAO {

    private static final String TAG = "MessageDAO";
    private DatabaseHelper dbHelper;

    public MessageDAO(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    /**
     * Insert a new message into the database
     */
    public long insertMessage(Message message) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long messageId = -1;

        try {
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.KEY_MESSAGE_CHAT_ID, message.getChatId());
            values.put(DatabaseHelper.KEY_MESSAGE_CONTENT, message.getContent());
            values.put(DatabaseHelper.KEY_MESSAGE_TYPE, message.getMessageType());
            values.put(DatabaseHelper.KEY_MESSAGE_IS_SENT, message.getSenderId() > 0 ? 1 : 0);
            values.put(DatabaseHelper.KEY_MESSAGE_STATUS, message.isRead() ? "read" : "delivered");
            values.put(DatabaseHelper.KEY_MESSAGE_TIMESTAMP, dbHelper.getCurrentTimestamp());

            messageId = db.insert(DatabaseHelper.TABLE_MESSAGES, null, values);

            if (messageId != -1) {
                Log.d(TAG, "Message inserted successfully with ID: " + messageId);
                
                // Update chat's last message
                updateChatLastMessage(db, message.getChatId(), message.getContent());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error inserting message: " + e.getMessage());
        }

        return messageId;
    }

    /**
     * Get all messages for a specific chat
     */
    public List<Message> getMessagesByChatId(int chatId) {
        List<Message> messages = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT * FROM " + DatabaseHelper.TABLE_MESSAGES +
                " WHERE " + DatabaseHelper.KEY_MESSAGE_CHAT_ID + " = ?" +
                " ORDER BY " + DatabaseHelper.KEY_MESSAGE_TIMESTAMP + " ASC";

        Cursor cursor = null;
        try {
            cursor = db.rawQuery(query, new String[]{String.valueOf(chatId)});

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Message message = cursorToMessage(cursor);
                    messages.add(message);
                } while (cursor.moveToNext());
            }

            Log.d(TAG, "Retrieved " + messages.size() + " messages for chat ID: " + chatId);
        } catch (Exception e) {
            Log.e(TAG, "Error getting messages: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return messages;
    }

    /**
     * Get latest N messages for a chat
     */
    public List<Message> getLatestMessages(int chatId, int limit) {
        List<Message> messages = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT * FROM " + DatabaseHelper.TABLE_MESSAGES +
                " WHERE " + DatabaseHelper.KEY_MESSAGE_CHAT_ID + " = ?" +
                " ORDER BY " + DatabaseHelper.KEY_MESSAGE_TIMESTAMP + " DESC" +
                " LIMIT ?";

        Cursor cursor = null;
        try {
            cursor = db.rawQuery(query, new String[]{String.valueOf(chatId), String.valueOf(limit)});

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Message message = cursorToMessage(cursor);
                    messages.add(0, message); // Add at beginning to maintain chronological order
                } while (cursor.moveToNext());
            }

            Log.d(TAG, "Retrieved " + messages.size() + " latest messages");
        } catch (Exception e) {
            Log.e(TAG, "Error getting latest messages: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return messages;
    }

    /**
     * Get unread message count for a chat
     */
    public int getUnreadMessageCount(int chatId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        int count = 0;

        String query = "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_MESSAGES +
                " WHERE " + DatabaseHelper.KEY_MESSAGE_CHAT_ID + " = ?" +
                " AND " + DatabaseHelper.KEY_MESSAGE_IS_SENT + " = 0" +
                " AND " + DatabaseHelper.KEY_MESSAGE_STATUS + " != 'read'";

        Cursor cursor = null;
        try {
            cursor = db.rawQuery(query, new String[]{String.valueOf(chatId)});
            if (cursor != null && cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting unread count: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return count;
    }

    /**
     * Mark all messages as read for a chat
     */
    public boolean markMessagesAsRead(int chatId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        boolean success = false;

        try {
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.KEY_MESSAGE_STATUS, "read");

            String whereClause = DatabaseHelper.KEY_MESSAGE_CHAT_ID + " = ? AND " +
                    DatabaseHelper.KEY_MESSAGE_IS_SENT + " = 0";
            String[] whereArgs = {String.valueOf(chatId)};

            int rowsAffected = db.update(DatabaseHelper.TABLE_MESSAGES, values, whereClause, whereArgs);
            success = rowsAffected > 0;

            if (success) {
                Log.d(TAG, "Marked " + rowsAffected + " messages as read");
                
                // Update chat's unread count
                updateChatUnreadCount(db, chatId, 0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error marking messages as read: " + e.getMessage());
        }

        return success;
    }

    /**
     * Update message status (sent, delivered, read)
     */
    public boolean updateMessageStatus(int messageId, String status) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        boolean success = false;

        try {
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.KEY_MESSAGE_STATUS, status);

            String whereClause = DatabaseHelper.KEY_ID + " = ?";
            String[] whereArgs = {String.valueOf(messageId)};

            int rowsAffected = db.update(DatabaseHelper.TABLE_MESSAGES, values, whereClause, whereArgs);
            success = rowsAffected > 0;

            if (success) {
                Log.d(TAG, "Updated message " + messageId + " status to: " + status);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating message status: " + e.getMessage());
        }

        return success;
    }

    /**
     * Delete a message
     */
    public boolean deleteMessage(int messageId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        boolean success = false;

        try {
            String whereClause = DatabaseHelper.KEY_ID + " = ?";
            String[] whereArgs = {String.valueOf(messageId)};

            int rowsAffected = db.delete(DatabaseHelper.TABLE_MESSAGES, whereClause, whereArgs);
            success = rowsAffected > 0;

            if (success) {
                Log.d(TAG, "Message deleted successfully");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error deleting message: " + e.getMessage());
        }

        return success;
    }

    /**
     * Delete all messages for a chat
     */
    public boolean deleteAllMessages(int chatId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        boolean success = false;

        try {
            String whereClause = DatabaseHelper.KEY_MESSAGE_CHAT_ID + " = ?";
            String[] whereArgs = {String.valueOf(chatId)};

            int rowsAffected = db.delete(DatabaseHelper.TABLE_MESSAGES, whereClause, whereArgs);
            success = true;

            Log.d(TAG, "Deleted " + rowsAffected + " messages for chat ID: " + chatId);
        } catch (Exception e) {
            Log.e(TAG, "Error deleting messages: " + e.getMessage());
        }

        return success;
    }

    /**
     * Search messages by content
     */
    public List<Message> searchMessages(int chatId, String searchQuery) {
        List<Message> messages = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT * FROM " + DatabaseHelper.TABLE_MESSAGES +
                " WHERE " + DatabaseHelper.KEY_MESSAGE_CHAT_ID + " = ?" +
                " AND " + DatabaseHelper.KEY_MESSAGE_CONTENT + " LIKE ?" +
                " ORDER BY " + DatabaseHelper.KEY_MESSAGE_TIMESTAMP + " DESC";

        Cursor cursor = null;
        try {
            cursor = db.rawQuery(query, new String[]{String.valueOf(chatId), "%" + searchQuery + "%"});

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Message message = cursorToMessage(cursor);
                    messages.add(message);
                } while (cursor.moveToNext());
            }

            Log.d(TAG, "Found " + messages.size() + " messages matching: " + searchQuery);
        } catch (Exception e) {
            Log.e(TAG, "Error searching messages: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return messages;
    }

    /**
     * Helper: Convert cursor to Message object
     */
    private Message cursorToMessage(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID));
        int chatId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_MESSAGE_CHAT_ID));
        String content = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_MESSAGE_CONTENT));
        String type = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_MESSAGE_TYPE));
        int isSent = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_MESSAGE_IS_SENT));
        String status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_MESSAGE_STATUS));
        String timestamp = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_MESSAGE_TIMESTAMP));

        Message message = new Message();
        message.setId(id);
        message.setChatId(chatId);
        message.setContent(content);
        message.setMessageType(type);
        message.setSenderId(isSent == 1 ? 1 : 0); // Simplified: 1 for sent, 0 for received
        message.setRead(status.equals("read"));
        
        // Convert timestamp string to long
        try {
            // Assuming timestamp is in format: yyyy-MM-dd HH:mm:ss
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault());
            java.util.Date date = sdf.parse(timestamp);
            if (date != null) {
                message.setTimestamp(date.getTime());
            }
        } catch (Exception e) {
            message.setTimestamp(System.currentTimeMillis());
        }

        return message;
    }

    /**
     * Helper: Update chat's last message
     */
    private void updateChatLastMessage(SQLiteDatabase db, int chatId, String lastMessage) {
        try {
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.KEY_CHAT_LAST_MESSAGE, lastMessage);
            values.put(DatabaseHelper.KEY_CHAT_LAST_MESSAGE_TIME, dbHelper.getCurrentTimestamp());

            String whereClause = DatabaseHelper.KEY_ID + " = ?";
            String[] whereArgs = {String.valueOf(chatId)};

            db.update(DatabaseHelper.TABLE_CHATS, values, whereClause, whereArgs);
        } catch (Exception e) {
            Log.e(TAG, "Error updating chat last message: " + e.getMessage());
        }
    }

    /**
     * Helper: Update chat's unread count
     */
    private void updateChatUnreadCount(SQLiteDatabase db, int chatId, int unreadCount) {
        try {
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.KEY_CHAT_UNREAD_COUNT, unreadCount);

            String whereClause = DatabaseHelper.KEY_ID + " = ?";
            String[] whereArgs = {String.valueOf(chatId)};

            db.update(DatabaseHelper.TABLE_CHATS, values, whereClause, whereArgs);
        } catch (Exception e) {
            Log.e(TAG, "Error updating chat unread count: " + e.getMessage());
        }
    }
}
