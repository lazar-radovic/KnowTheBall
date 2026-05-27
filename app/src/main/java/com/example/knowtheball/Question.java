package com.example.knowtheball;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "questions_table")
public class Question {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "question_en")
    public String questionTextEn;

    @ColumnInfo(name = "question_sr")
    public String questionTextSr;

    public String option1;
    public String option2;
    public String option3;
    public String option4;

    @ColumnInfo(name = "answer")
    public int correctAnswerIndex;

    public String category;
    public int difficulty;
    public String dailyDate;

    public Question(String questionTextEn, String questionTextSr,
                    String option1, String option2, String option3, String option4,
                    int correctAnswerIndex, String category, int difficulty, String dailyDate) {
        this.questionTextEn = questionTextEn;
        this.questionTextSr = questionTextSr;
        this.option1 = option1;
        this.option2 = option2;
        this.option3 = option3;
        this.option4 = option4;
        this.correctAnswerIndex = correctAnswerIndex;
        this.category = category;
        this.difficulty = difficulty;
        this.dailyDate = dailyDate;
    }
}