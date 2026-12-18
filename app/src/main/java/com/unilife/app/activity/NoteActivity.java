package com.unilife.app.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;

import com.unilife.app.R;
import com.unilife.app.adapter.NoteAdapter;
import com.unilife.app.database.NoteChecklistDao;
import com.unilife.app.database.NoteDao;
import com.unilife.app.model.Note;
import com.unilife.app.utils.NavHelper;
import com.unilife.app.utils.ThemeManager;
import com.unilife.app.utils.UiUtils;

import java.util.List;
import java.util.Map;

/**
 * MH-05: Màn hình Danh sách Ghi chú phong cách Notion (FR-05, FR-06.3, BR-06, NFR-07).
 */
public class NoteActivity extends AppCompatActivity implements NoteAdapter.OnNoteActionListener {

    private NoteDao noteDao;
    private NoteChecklistDao checklistDao;
    private NoteAdapter adapter;
    private String currentQuery = "";
    private String appliedThemeKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        appliedThemeKey = ThemeManager.applyTheme(this, true);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note);

        noteDao = new NoteDao(this);
        checklistDao = new NoteChecklistDao(this);

        setupViews();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ThemeManager.syncThemeIfChanged(this, appliedThemeKey)) {
            return;
        }
        NavHelper.setupBottomNav(this, NavHelper.TAB_NOTE);
        loadNotes();
    }

    private void setupViews() {
        NavHelper.setupBottomNav(this, NavHelper.TAB_NOTE);

        findViewById(R.id.btnAddNote).setOnClickListener(v -> showTemplatePickerDialog());

        SearchView searchView = findViewById(R.id.searchViewNotes);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                currentQuery = query != null ? query : "";
                loadNotes();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                currentQuery = newText != null ? newText : "";
                loadNotes();
                return true;
            }
        });

        ListView lvNotes = findViewById(R.id.lvNotes);
        lvNotes.setEmptyView(findViewById(R.id.emptyViewNote));
        adapter = new NoteAdapter(this, this);
        lvNotes.setAdapter(adapter);
        lvNotes.setOnItemClickListener((parent, view, position, id) -> {
            Note clicked = adapter.getItem(position);
            Intent intent = new Intent(this, NoteDetailActivity.class);
            intent.putExtra(NoteDetailActivity.EXTRA_NOTE_ID, clicked.getId());
            startActivity(intent);
        });
    }

    private void loadNotes() {
        List<Note> notes = noteDao.search(currentQuery);
        Map<String, int[]> progressMap = checklistDao.getProgressMap();
        adapter.setData(notes, progressMap);
    }

    private void showTemplatePickerDialog() {
        final String[] templateLabels = {
                getString(R.string.note_template_blank),
                getString(R.string.note_template_lecture),
                getString(R.string.note_template_exam),
                getString(R.string.note_template_meeting)
        };
        final String[] templateTypes = {
                Note.TEMPLATE_BLANK,
                Note.TEMPLATE_LECTURE,
                Note.TEMPLATE_EXAM_REVIEW,
                Note.TEMPLATE_GROUP_MEETING
        };

        new AlertDialog.Builder(this)
                .setTitle(R.string.note_template_dialog_title)
                .setItems(templateLabels, (dialog, which) -> {
                    Intent intent = new Intent(this, NoteDetailActivity.class);
                    intent.putExtra(NoteDetailActivity.EXTRA_TEMPLATE_TYPE, templateTypes[which]);
                    startActivity(intent);
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    @Override
    public void onDelete(Note note) {
        UiUtils.showDeleteConfirmDialog(
                this,
                getString(R.string.note_delete_title),
                getString(R.string.note_delete_message, note.getTitle()),
                () -> {
                    noteDao.softDeleteWithChecklists(note.getId(), note.getSyncId());
                    loadNotes();
                    Toast.makeText(this, R.string.note_deleted_success, Toast.LENGTH_SHORT).show();
                });
    }
}
