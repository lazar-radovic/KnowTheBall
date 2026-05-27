package com.example.knowtheball;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ZavrsenDanDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void markAsCompleted(ZavrsenDan zavrsenDan);


    @Query("SELECT EXISTS(SELECT 1 FROM completed_days WHERE date = :selectedDate AND userId = :currentUserId)")
    boolean isDateCompleted(String selectedDate, String currentUserId);

    @Query("SELECT date FROM completed_days WHERE userId = :currentUserId")
    List<String> getAllCompletedDates(String currentUserId);

    @Query("SELECT userId, SUM(score) as totalScore, clubResId FROM completed_days GROUP BY userId ORDER BY totalScore DESC")
    List<UserRank> getLeaderboard();

    @Query("SELECT SUM(score) FROM completed_days WHERE userId = :currentUserId")
    int getTotalScore(String currentUserId);

    @Query("SELECT SUM(score) FROM completed_days WHERE userId = :currentUserId AND category = :cat")
    int getScoreByCategory(String currentUserId, String cat);

    @Query("SELECT COUNT(*) FROM completed_days WHERE userId = :currentUserId")
    int getTotalQuizzesPlayed(String currentUserId);

    @Query("SELECT COUNT(*) FROM completed_days WHERE userId = :currentUserId AND category = :cat")
    int getCountByCategory(String currentUserId, String cat);

    @Query("DELETE FROM completed_days WHERE userId = :currentUserId")
    void resetStatistics(String currentUserId);
}

// clasa za prihvatanja rezultata upita
class UserRank {
    public String userId;
    public int totalScore;
    public int clubResId;
}