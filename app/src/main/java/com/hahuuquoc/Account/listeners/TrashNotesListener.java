package com.hahuuquoc.Account.listeners;

import com.hahuuquoc.hahuuquoc.models.TrashNote;

public interface TrashNotesListener {
    void onNoteClicked(TrashNote trashNote, int position);

    void onNoteLongClicked(TrashNote trashNote, int position);
}
