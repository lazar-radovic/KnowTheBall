package com.example.knowtheball;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface QuestionDao {

    // ubacivanje jednog
    @Insert
    void insert(Question question);

    // biranje nasumicno pitanja zavisno od kategorije
    @Query("SELECT * FROM questions_table WHERE category = :cat ORDER BY RANDOM() LIMIT :limit")
    List<Question> getQuestionsForQuiz(String cat, int limit);

    // pitanja za daily
    @Query("SELECT * FROM questions_table WHERE category = :cat AND dailyDate = :date")
    List<Question> getDailyQuestions(String cat, String date);

    // prebrojavanje pitanja
    @Query("SELECT COUNT(*) FROM questions_table") int getAllQuestionsCount();


    // osvezavanje baze
    @Query("DELETE FROM questions_table")
    void deleteAll();
}
