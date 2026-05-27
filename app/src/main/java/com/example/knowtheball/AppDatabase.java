package com.example.knowtheball;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

// sluzi kako bi aplikacija mogla da pristupi pitanjima iz baze
@Database(entities = {Question.class}, version = 6)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    // Dao omogucava aplikaciji da pristupi metodama za rad sa tabelama
    public abstract QuestionDao questionDao();

    // metoda koja proveraava da li ima baze i za kreiranje baze
    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "testq.db")
                            .createFromAsset("testq.db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
