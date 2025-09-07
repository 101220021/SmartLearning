package com.example.smartlearning.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "qa")
public class QAPair {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String subject;
    public String question;
    public String answer;
    public long   createdAt;

    public QAPair(String subject, String question, String answer, long createdAt) {
        this.subject = subject;
        this.question = question;
        this.answer = answer;
        this.createdAt = createdAt;
    }
}
