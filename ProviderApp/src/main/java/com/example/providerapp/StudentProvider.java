package com.example.providerapp;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteQueryBuilder;
import android.net.Uri;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class StudentProvider extends ContentProvider {

    // Authority matching AndroidManifest.xml
    public static final String AUTHORITY = "com.example.providerapp.studentprovider";
    public static final String PATH_STUDENTS = "students";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/" + PATH_STUDENTS);

    // UriMatcher codes
    private static final int CODE_STUDENTS = 1;
    private static final int CODE_STUDENT_ID = 2;

    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        uriMatcher.addURI(AUTHORITY, PATH_STUDENTS, CODE_STUDENTS);
        uriMatcher.addURI(AUTHORITY, PATH_STUDENTS + "/#", CODE_STUDENT_ID);
    }

    private DatabaseHelper dbHelper;

    @Override
    public boolean onCreate() {
        dbHelper = new DatabaseHelper(getContext());
        return true;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        SQLiteQueryBuilder queryBuilder = new SQLiteQueryBuilder();
        queryBuilder.setTables(DatabaseHelper.TABLE_STUDENTS);

        switch (uriMatcher.match(uri)) {
            case CODE_STUDENTS:
                break;
            case CODE_STUDENT_ID:
                queryBuilder.appendWhere(DatabaseHelper.COL_ID + "=" + uri.getLastPathSegment());
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        Cursor cursor = queryBuilder.query(db, projection, selection, selectionArgs, null, null, sortOrder);
        if (getContext() != null) {
            cursor.setNotificationUri(getContext().getContentResolver(), uri);
        }
        return cursor;
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        if (uriMatcher.match(uri) != CODE_STUDENTS) {
            throw new IllegalArgumentException("Unknown URI for insert: " + uri);
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long rowId = db.insert(DatabaseHelper.TABLE_STUDENTS, null, values);

        if (rowId > 0) {
            Uri returnUri = ContentUris.withAppendedId(CONTENT_URI, rowId);
            if (getContext() != null) {
                getContext().getContentResolver().notifyChange(returnUri, null);
            }
            return returnUri;
        }

        throw new SQLException("Failed to insert record into " + uri);
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsUpdated;

        switch (uriMatcher.match(uri)) {
            case CODE_STUDENTS:
                rowsUpdated = db.update(DatabaseHelper.TABLE_STUDENTS, values, selection, selectionArgs);
                break;
            case CODE_STUDENT_ID:
                String id = uri.getLastPathSegment();
                String whereClause = DatabaseHelper.COL_ID + "=" + id;
                if (!TextUtils.isEmpty(selection)) {
                    whereClause += " AND (" + selection + ")";
                }
                rowsUpdated = db.update(DatabaseHelper.TABLE_STUDENTS, values, whereClause, selectionArgs);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI for update: " + uri);
        }

        if (rowsUpdated > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return rowsUpdated;
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsDeleted;

        switch (uriMatcher.match(uri)) {
            case CODE_STUDENTS:
                rowsDeleted = db.delete(DatabaseHelper.TABLE_STUDENTS, selection, selectionArgs);
                break;
            case CODE_STUDENT_ID:
                String id = uri.getLastPathSegment();
                String whereClause = DatabaseHelper.COL_ID + "=" + id;
                if (!TextUtils.isEmpty(selection)) {
                    whereClause += " AND (" + selection + ")";
                }
                rowsDeleted = db.delete(DatabaseHelper.TABLE_STUDENTS, whereClause, selectionArgs);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI for delete: " + uri);
        }

        if (rowsDeleted > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return rowsDeleted;
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        switch (uriMatcher.match(uri)) {
            case CODE_STUDENTS:
                return "vnd.android.cursor.dir/vnd." + AUTHORITY + "." + PATH_STUDENTS;
            case CODE_STUDENT_ID:
                return "vnd.android.cursor.item/vnd." + AUTHORITY + "." + PATH_STUDENTS;
            default:
                throw new IllegalArgumentException("Unsupported URI: " + uri);
        }
    }
}
