package com.hahuuquoc.Account.listeners;

import com.hahuuquoc.hahuuquoc.models.Note;

public interface NotesListener {
    void onNoteClicked(Note note, int position);

    void onNoteLongClicked(Note note, int position);
}
