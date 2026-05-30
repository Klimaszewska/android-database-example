package com.example.database2;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import java.util.List;

public class NoteAdapter extends ArrayAdapter<Note> {

    public interface NoteActionListener {
        void onSave(Note note, String newContent);
        void onDelete(Note note);
    }

    private final NoteActionListener listener;
    private Long editingId = null; // which note is currently being edited

    public NoteAdapter(Context context, List<Note> notes, NoteActionListener listener) {
        super(context, 0, notes);
        this.listener = listener;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.list_item_note, parent, false);
        }

        Note note = getItem(position);
        boolean isEditing = note.getNr() != null && note.getNr().equals(editingId);

        TextView textContent = convertView.findViewById(R.id.textNoteContent);
        EditText editContent = convertView.findViewById(R.id.editNoteContent);
        ImageButton btnEdit  = convertView.findViewById(R.id.buttonEdit);
        ImageButton btnDelete= convertView.findViewById(R.id.buttonDelete);

        if (isEditing) {
            // Switch to edit mode
            textContent.setVisibility(View.GONE);
            editContent.setVisibility(View.VISIBLE);
            editContent.setText(note.getContent());
            editContent.requestFocus();

            btnEdit.setImageResource(android.R.drawable.ic_menu_save);
            btnDelete.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);

            btnEdit.setOnClickListener(v -> {
                String newContent = editContent.getText().toString().trim();
                if (!newContent.isEmpty()) {
                    editingId = null;
                    listener.onSave(note, newContent);
                }
            });

            btnDelete.setOnClickListener(v -> {
                // Cancel edit
                editingId = null;
                notifyDataSetChanged();
            });

        } else {
            // Switch to view mode
            textContent.setVisibility(View.VISIBLE);
            editContent.setVisibility(View.GONE);

            String content = note.getContent();
            if (content != null && content.length() > 50) {
                content = content.substring(0, 50) + "...";
            }
            textContent.setText(content);

            btnEdit.setImageResource(android.R.drawable.ic_menu_edit);
            btnDelete.setImageResource(android.R.drawable.ic_menu_delete);

            btnEdit.setOnClickListener(v -> {
                editingId = note.getNr();
                notifyDataSetChanged();
            });

            btnDelete.setOnClickListener(v -> listener.onDelete(note));
        }

        return convertView;
    }
}