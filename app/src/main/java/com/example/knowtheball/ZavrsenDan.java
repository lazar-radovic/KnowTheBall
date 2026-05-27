package com.example.knowtheball;

import androidx.annotation.NonNull;
import androidx.room.Entity;

@Entity(tableName = "completed_days", primaryKeys = {"date", "userId", "category"})
public class ZavrsenDan {

    @NonNull
    public String date;

    @NonNull
    public String userId;

    @NonNull
    public String category;
    
    public int score;
    public int clubResId;

    public ZavrsenDan(@NonNull String date, @NonNull String userId, @NonNull String category, int score, int clubResId) {
        this.date = date;
        this.userId = userId;
        this.category = category;
        this.score = score;
        this.clubResId = clubResId;
    }
}