package com.hahuuquoc.Account.listeners;

import com.hahuuquoc.hahuuquoc.models.Note;

public interface NotesActionListener {
    void onNoteAction(Note note, int position, boolean isSelected);
}
