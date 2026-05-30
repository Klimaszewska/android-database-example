package com.example.database2;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.LiveData;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ListView list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        list = findViewById(R.id.list);
        EditText editText = findViewById(R.id.editTextNote);
        Button buttonAdd = findViewById(R.id.buttonAdd);

        RoomContactDatabase db = RoomContactDatabase.getDatabase(this);
        NoteDao noteDao = db.roomDao();

        RoomContactDatabase.databaseWriteExecutor.execute(() -> {
            noteDao.deleteAll();
        });

        LiveData<List<Note>> contacts = noteDao.getAll();
        contacts.observe(this, words -> {
            NoteAdapter adapter = new NoteAdapter(this, words, new NoteAdapter.NoteActionListener() {
                @Override
                public void onSave(Note note, String newContent) {
                    note.setContent(newContent);
                    RoomContactDatabase.databaseWriteExecutor.execute(() -> {
                        noteDao.update(note);
                    });
                }

                @Override
                public void onDelete(Note note) {
                    RoomContactDatabase.databaseWriteExecutor.execute(() -> {
                        noteDao.delete(note);
                    });
                }
            });
            list.setAdapter(adapter);
        });

        buttonAdd.setOnClickListener(v -> {
            String content = editText.getText().toString().trim();
            if (!content.isEmpty()) {
                RoomContactDatabase.databaseWriteExecutor.execute(() -> {
                    noteDao.insertAll(new Note(content));
                });
                editText.setText("");
            }
        });
    }
}