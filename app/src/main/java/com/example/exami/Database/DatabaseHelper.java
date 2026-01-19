package com.example.exami.Database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.exami.Model.Category;
import com.example.exami.Model.Question;
import com.example.exami.Model.QuestionStatus;
import com.example.exami.Model.QuizHistory;
import com.example.exami.Model.UserProfile;
import com.example.exami.Model.user;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "QuizApp.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TAG = "DatabaseHelper";

    // Table: Categories
    private static final String TABLE_CATEGORIES = "categories";
    private static final String COLUMN_CATEGORY_ID = "id";
    private static final String COLUMN_CATEGORY_NAME = "name";
    private static final String COLUMN_CATEGORY_IMAGE_URI = "image_uri";

    // Table: Questions
    private static final String TABLE_QUESTIONS = "questions";
    private static final String COLUMN_QUESTION_ID = "id";
    private static final String COLUMN_QUESTION_TEXT = "question_text";
    private static final String COLUMN_OPTION1 = "option1";
    private static final String COLUMN_OPTION2 = "option2";
    private static final String COLUMN_OPTION3 = "option3";
    private static final String COLUMN_OPTION4 = "option4";
    private static final String COLUMN_CORRECT_ANSWER = "correct_answer";
    private static final String COLUMN_IMAGE_PATH = "image_path";
    private static final String COLUMN_QUESTION_CATEGORY_ID = "category_id";

    // Table: Users
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "id";
    private static final String COLUMN_USER_NAME = "name";
    private static final String COLUMN_USER_EMAIL = "email";
    private static final String COLUMN_USER_PASSWORD = "password";

    // Table: Quiz History
    private static final String TABLE_HISTORY = "quiz_history";
    private static final String COLUMN_HISTORY_ID = "id";
    private static final String COLUMN_HISTORY_USER_EMAIL = "user_email";
    private static final String COLUMN_HISTORY_CATEGORY = "category_name";
    private static final String COLUMN_HISTORY_SCORE = "score";
    private static final String COLUMN_HISTORY_TOTAL = "total";
    private static final String COLUMN_HISTORY_TIMESTAMP = "timestamp";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_CATEGORIES + " (" +
                COLUMN_CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_CATEGORY_NAME + " TEXT NOT NULL, " +
                COLUMN_CATEGORY_IMAGE_URI + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_QUESTIONS + " (" +
                COLUMN_QUESTION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_QUESTION_TEXT + " TEXT NOT NULL, " +
                COLUMN_OPTION1 + " TEXT NOT NULL, " +
                COLUMN_OPTION2 + " TEXT NOT NULL, " +
                COLUMN_OPTION3 + " TEXT NOT NULL, " +
                COLUMN_OPTION4 + " TEXT NOT NULL, " +
                COLUMN_CORRECT_ANSWER + " TEXT NOT NULL, " +
                COLUMN_IMAGE_PATH + " TEXT, " +
                COLUMN_QUESTION_CATEGORY_ID + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COLUMN_QUESTION_CATEGORY_ID + ") REFERENCES " + TABLE_CATEGORIES + "(" + COLUMN_CATEGORY_ID + "))");

        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USER_NAME + " TEXT NOT NULL, " +
                COLUMN_USER_EMAIL + " TEXT UNIQUE NOT NULL, " +
                COLUMN_USER_PASSWORD + " TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_HISTORY + " (" +
                COLUMN_HISTORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_HISTORY_USER_EMAIL + " TEXT NOT NULL, " +
                COLUMN_HISTORY_CATEGORY + " TEXT NOT NULL, " +
                COLUMN_HISTORY_SCORE + " INTEGER, " +
                COLUMN_HISTORY_TOTAL + " INTEGER, " +
                COLUMN_HISTORY_TIMESTAMP + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_QUESTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HISTORY);
        onCreate(db);
    }

    // ---------- User Operations ----------
    public String registerUser(user user) {
        SQLiteDatabase db = this.getWritableDatabase();

        try (Cursor cursor = db.query(TABLE_USERS, null,
                COLUMN_USER_EMAIL + " = ?", new String[]{user.getEmail()},
                null, null, null)) {

            if (cursor.moveToFirst()) {
                return "Email already registered. Please use a different email.";
            }

            ContentValues values = new ContentValues();
            values.put(COLUMN_USER_NAME, user.getName());
            values.put(COLUMN_USER_EMAIL, user.getEmail());
            values.put(COLUMN_USER_PASSWORD, user.getPassword());

            long result = db.insertOrThrow(TABLE_USERS, null, values);
            return result == -1 ? "Registration failed due to database error." : "Registration successful";

        } catch (Exception e) {
            Log.e(TAG, "Exception during registration", e);
            return "Registration failed: " + e.getMessage();
        } finally {
            db.close();
        }
    }

    public user loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        try (Cursor cursor = db.query(TABLE_USERS, null,
                COLUMN_USER_EMAIL + "=? AND " + COLUMN_USER_PASSWORD + "=?",
                new String[]{email, password}, null, null, null)) {

            if (cursor.moveToFirst()) {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME));
                return new user(name, email, password);
            }
        }

        return null;
    }

    public UserProfile getUserProfile(String email) {
        SQLiteDatabase db = this.getReadableDatabase();

        try (Cursor cursor = db.query(TABLE_USERS, null,
                COLUMN_USER_EMAIL + "=?", new String[]{email},
                null, null, null)) {

            if (cursor.moveToFirst()) {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME));
                return new UserProfile(name, email);
            }
        }

        return null;
    }

    public boolean updateUserProfile(String oldEmail, String newName, String newEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, newName);
        values.put(COLUMN_USER_EMAIL, newEmail);

        int rows = db.update(TABLE_USERS, values, COLUMN_USER_EMAIL + " = ?", new String[]{oldEmail});
        return rows > 0;
    }

    // ---------- Category Operations ----------
    public boolean insertCategory(String name, String imageUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CATEGORY_NAME, name);
        values.put(COLUMN_CATEGORY_IMAGE_URI, imageUri);
        return db.insert(TABLE_CATEGORIES, null, values) != -1;
    }

    public ArrayList<Category> getAllCategories() {
        ArrayList<Category> categories = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        try (Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CATEGORIES, null)) {
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY_ID));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY_NAME));
                    String imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY_IMAGE_URI));
                    categories.add(new Category(id, name, imageUri));
                } while (cursor.moveToNext());
            }
        }

        return categories;
    }

    public int getCategoryIdByName(String name) {
        SQLiteDatabase db = this.getReadableDatabase();

        try (Cursor cursor = db.rawQuery("SELECT " + COLUMN_CATEGORY_ID + " FROM " + TABLE_CATEGORIES +
                " WHERE " + COLUMN_CATEGORY_NAME + " = ?", new String[]{name})) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }

        return -1;
    }

    public ArrayList<String> getAllCategoryNames() {
        ArrayList<String> categoryNames = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        try (Cursor cursor = db.rawQuery("SELECT " + COLUMN_CATEGORY_NAME + " FROM " + TABLE_CATEGORIES, null)) {
            if (cursor.moveToFirst()) {
                do {
                    categoryNames.add(cursor.getString(0));
                } while (cursor.moveToNext());
            }
        }

        return categoryNames;
    }

    // ---------- Question Operations ----------
    public boolean insertQuestion(String questionText, String option1, String option2,
                                  String option3, String option4, String correctAnswer,
                                  String imagePath, int categoryId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_QUESTION_TEXT, questionText);
        values.put(COLUMN_OPTION1, option1);
        values.put(COLUMN_OPTION2, option2);
        values.put(COLUMN_OPTION3, option3);
        values.put(COLUMN_OPTION4, option4);
        values.put(COLUMN_CORRECT_ANSWER, correctAnswer);
        values.put(COLUMN_IMAGE_PATH, imagePath);
        values.put(COLUMN_QUESTION_CATEGORY_ID, categoryId);

        return db.insert(TABLE_QUESTIONS, null, values) != -1;
    }

    public ArrayList<Question> getQuestionsByCategory(int categoryId) {
        ArrayList<Question> questions = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        try (Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_QUESTIONS +
                " WHERE " + COLUMN_QUESTION_CATEGORY_ID + " = ?", new String[]{String.valueOf(categoryId)})) {

            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUESTION_ID));
                    String questionText = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUESTION_TEXT));
                    String option1 = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OPTION1));
                    String option2 = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OPTION2));
                    String option3 = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OPTION3));
                    String option4 = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OPTION4));
                    String correctAnswer = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CORRECT_ANSWER));
                    String imagePath = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_PATH));

                    questions.add(new Question(id, questionText, option1, option2, option3, option4, correctAnswer, categoryId, imagePath));
                } while (cursor.moveToNext());
            }
        }

        return questions;
    }

    public int getQuestionCountByCategory(int categoryId) {
        SQLiteDatabase db = this.getReadableDatabase();

        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_QUESTIONS +
                " WHERE " + COLUMN_QUESTION_CATEGORY_ID + " = ?", new String[]{String.valueOf(categoryId)})) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }

        return 0;
    }

    // ---------- Quiz History Operations ----------
    public void insertQuizHistory(String userEmail, String category, int score, int total, String timestamp) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_HISTORY_USER_EMAIL, userEmail);
        values.put(COLUMN_HISTORY_CATEGORY, category);
        values.put(COLUMN_HISTORY_SCORE, score);
        values.put(COLUMN_HISTORY_TOTAL, total);
        values.put(COLUMN_HISTORY_TIMESTAMP, timestamp);
        db.insert(TABLE_HISTORY, null, values);
    }

    public List<QuestionStatus> getQuestionStatuses(int historyId) {
        List<QuestionStatus> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT question_number, status FROM question_status WHERE history_id = ?", new String[]{String.valueOf(historyId)});

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int questionNumber = cursor.getInt(cursor.getColumnIndexOrThrow("question_number"));
                String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));
                list.add(new QuestionStatus(questionNumber, status));
            } while (cursor.moveToNext());
            cursor.close();
        }

        return list;
    }

    public List<QuizHistory> getQuizHistory(String email) {
        List<QuizHistory> historyList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM quiz_history WHERE email = ?", new String[]{email});

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                int score = cursor.getInt(cursor.getColumnIndexOrThrow("score"));
                int total = cursor.getInt(cursor.getColumnIndexOrThrow("total"));
                String timestamp = cursor.getString(cursor.getColumnIndexOrThrow("timestamp"));

                QuizHistory history = new QuizHistory();
                history.setId(id);
                history.setEmail(email);
                history.setCategory(category);
                history.setScore(score);
                history.setTotal(total);
                history.setTimestamp(timestamp);

                historyList.add(history);
            } while (cursor.moveToNext());

            cursor.close();
        }

        return historyList;
    }




}
