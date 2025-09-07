package com.example.smartlearning.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface QADao {
    @Insert
    long insert(QAPair item);

    @Query("SELECT * FROM qa WHERE subject = :subject ORDER BY createdAt DESC")
    List<QAPair> getAllForSubject(String subject);
}
