package com.example.database2;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface NoteDao {
    @Insert
    void insertAll(Note... notes);
    @Delete
    void delete(Note note);
    @Query("SELECT * FROM notes")
    LiveData<List<Note>> getAll();
    @Query("DELETE FROM notes")
    void deleteAll();
    @Update
    void update(Note note);
}
