package com.unilife.app.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Quản lý khởi tạo và nâng cấp cơ sở dữ liệu SQLite cục bộ {@code UniLife.db}
 * (Offline-First) theo đúng lược đồ 5 bảng tại mục 4.1 SRS UniLife v1.0.
 */
public class UniLifeDbHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "UniLife.db";
    public static final int DATABASE_VERSION = 1;

    // Tên 5 bảng theo ERD mục 4.1
    public static final String TABLE_SCHEDULES = "schedules";
    public static final String TABLE_DEADLINES = "deadlines";
    public static final String TABLE_GRADES = "grades";
    public static final String TABLE_NOTES = "notes";
    public static final String TABLE_NOTE_CHECKLISTS = "note_checklists";

    // Các cột dùng chung trên cả 5 bảng
    public static final String COL_ID = "id";
    public static final String COL_SYNC_ID = "sync_id";
    public static final String COL_UPDATED_AT = "updated_at";
    public static final String COL_IS_DELETED = "is_deleted";
    public static final String COL_SYNC_STATUS = "sync_status";

    // Cột riêng bảng schedules
    public static final String COL_SUBJECT_NAME = "subject_name";
    public static final String COL_DAY_OF_WEEK = "day_of_week";
    public static final String COL_START_TIME = "start_time";
    public static final String COL_END_TIME = "end_time";
    public static final String COL_ROOM = "room";
    public static final String COL_LECTURER = "lecturer";
    public static final String COL_COLOR_HEX = "color_hex";

    // Cột riêng bảng deadlines
    public static final String COL_TITLE = "title";
    public static final String COL_DUE_DATE = "due_date";
    public static final String COL_PRIORITY = "priority";
    public static final String COL_STATUS = "status";
    public static final String COL_DESCRIPTION = "description";

    // Cột riêng bảng grades
    public static final String COL_CREDITS = "credits";
    public static final String COL_SCORE_10 = "score_10";
    public static final String COL_SEMESTER = "semester";

    // Cột riêng bảng notes
    public static final String COL_CONTENT = "content";
    public static final String COL_SUBJECT_TAG = "subject_tag";
    public static final String COL_IS_PINNED = "is_pinned";
    public static final String COL_TEMPLATE_TYPE = "template_type";

    // Cột riêng bảng note_checklists
    public static final String COL_NOTE_SYNC_ID = "note_sync_id";
    public static final String COL_ITEM_TEXT = "item_text";
    public static final String COL_IS_CHECKED = "is_checked";
    public static final String COL_SORT_ORDER = "sort_order";

    private static volatile UniLifeDbHelper instance;

    /**
     * Lấy thể hiện Singleton của {@link UniLifeDbHelper} gắn với {@code ApplicationContext}.
     */
    public static UniLifeDbHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (UniLifeDbHelper.class) {
                if (instance == null) {
                    instance = new UniLifeDbHelper(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    public UniLifeDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_SCHEDULES + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SYNC_ID + " TEXT NOT NULL UNIQUE, "
                + COL_SUBJECT_NAME + " TEXT NOT NULL, "
                + COL_DAY_OF_WEEK + " INTEGER NOT NULL CHECK(" + COL_DAY_OF_WEEK + " BETWEEN 2 AND 8), "
                + COL_START_TIME + " TEXT NOT NULL, "
                + COL_END_TIME + " TEXT NOT NULL CHECK(" + COL_END_TIME + " > " + COL_START_TIME + "), "
                + COL_ROOM + " TEXT, "
                + COL_LECTURER + " TEXT, "
                + COL_COLOR_HEX + " TEXT DEFAULT '#5B4BDB', "
                + COL_UPDATED_AT + " INTEGER NOT NULL, "
                + COL_IS_DELETED + " INTEGER NOT NULL DEFAULT 0, "
                + COL_SYNC_STATUS + " TEXT NOT NULL DEFAULT 'PENDING'"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_DEADLINES + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SYNC_ID + " TEXT NOT NULL UNIQUE, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_SUBJECT_NAME + " TEXT, "
                + COL_DUE_DATE + " TEXT NOT NULL, "
                + COL_PRIORITY + " TEXT NOT NULL DEFAULT 'MEDIUM', "
                + COL_STATUS + " TEXT NOT NULL DEFAULT 'TODO', "
                + COL_DESCRIPTION + " TEXT, "
                + COL_UPDATED_AT + " INTEGER NOT NULL, "
                + COL_IS_DELETED + " INTEGER NOT NULL DEFAULT 0, "
                + COL_SYNC_STATUS + " TEXT NOT NULL DEFAULT 'PENDING'"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_GRADES + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SYNC_ID + " TEXT NOT NULL UNIQUE, "
                + COL_SUBJECT_NAME + " TEXT NOT NULL, "
                + COL_CREDITS + " INTEGER NOT NULL CHECK(" + COL_CREDITS + " >= 1), "
                + COL_SCORE_10 + " REAL NOT NULL CHECK(" + COL_SCORE_10 + " >= 0.0 AND " + COL_SCORE_10 + " <= 10.0), "
                + COL_SEMESTER + " TEXT NOT NULL DEFAULT 'HK1', "
                + COL_UPDATED_AT + " INTEGER NOT NULL, "
                + COL_IS_DELETED + " INTEGER NOT NULL DEFAULT 0, "
                + COL_SYNC_STATUS + " TEXT NOT NULL DEFAULT 'PENDING'"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_NOTES + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SYNC_ID + " TEXT NOT NULL UNIQUE, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_CONTENT + " TEXT, "
                + COL_SUBJECT_TAG + " TEXT, "
                + COL_COLOR_HEX + " TEXT DEFAULT '#FFFFFF', "
                + COL_IS_PINNED + " INTEGER NOT NULL DEFAULT 0, "
                + COL_TEMPLATE_TYPE + " TEXT DEFAULT 'BLANK', "
                + COL_UPDATED_AT + " INTEGER NOT NULL, "
                + COL_IS_DELETED + " INTEGER NOT NULL DEFAULT 0, "
                + COL_SYNC_STATUS + " TEXT NOT NULL DEFAULT 'PENDING'"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_NOTE_CHECKLISTS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SYNC_ID + " TEXT NOT NULL UNIQUE, "
                + COL_NOTE_SYNC_ID + " TEXT NOT NULL, "
                + COL_ITEM_TEXT + " TEXT NOT NULL, "
                + COL_IS_CHECKED + " INTEGER NOT NULL DEFAULT 0, "
                + COL_SORT_ORDER + " INTEGER NOT NULL DEFAULT 0, "
                + COL_UPDATED_AT + " INTEGER NOT NULL, "
                + COL_IS_DELETED + " INTEGER NOT NULL DEFAULT 0, "
                + COL_SYNC_STATUS + " TEXT NOT NULL DEFAULT 'PENDING'"
                + ")");

        // Chỉ mục tối ưu truy vấn hiển thị danh sách lớn (NFR-02)
        db.execSQL("CREATE INDEX idx_schedules_day_deleted ON "
                + TABLE_SCHEDULES + "(" + COL_IS_DELETED + ", " + COL_DAY_OF_WEEK + ", " + COL_START_TIME + ")");
        db.execSQL("CREATE INDEX idx_deadlines_due_deleted ON "
                + TABLE_DEADLINES + "(" + COL_IS_DELETED + ", " + COL_STATUS + ", " + COL_DUE_DATE + ")");
        db.execSQL("CREATE INDEX idx_grades_semester_deleted ON "
                + TABLE_GRADES + "(" + COL_IS_DELETED + ", " + COL_SEMESTER + ")");
        db.execSQL("CREATE INDEX idx_notes_pin_updated ON "
                + TABLE_NOTES + "(" + COL_IS_DELETED + ", " + COL_IS_PINNED + " DESC, " + COL_UPDATED_AT + " DESC)");
        db.execSQL("CREATE INDEX idx_checklists_note_sync ON "
                + TABLE_NOTE_CHECKLISTS + "(" + COL_IS_DELETED + ", " + COL_NOTE_SYNC_ID + ", " + COL_SORT_ORDER + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // DB-05: Xử lý nâng cấp schema ở các phiên bản sau khi tăng DATABASE_VERSION
    }
}
