package com.unilife.app.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.unilife.app.R;
import com.unilife.app.adapter.GradeAdapter;
import com.unilife.app.database.GradeDao;
import com.unilife.app.database.ScheduleDao;
import com.unilife.app.model.Grade;
import com.unilife.app.utils.GpaUtils;
import com.unilife.app.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * MH-04: Màn hình Tính điểm và theo dõi GPA theo học kỳ (FR-04, BR-01, BR-02, DB-01).
 */
public class GpaActivity extends AppCompatActivity implements GradeAdapter.OnGradeActionListener {

    private GradeDao gradeDao;
    private ScheduleDao scheduleDao;
    private GradeAdapter adapter;

    private TextView tvGpa4Value;
    private TextView tvGpa10Value;
    private TextView tvGpaCreditsValue;
    private Spinner spnSemester;

    private final List<String> semesterOptions = new ArrayList<>();
    private ArrayAdapter<String> semesterSpinnerAdapter;
    private String selectedSemester = null;
    private boolean suppressSpinnerCallback = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gpa);

        gradeDao = new GradeDao(this);
        scheduleDao = new ScheduleDao(this);

        setupViews();
        refreshSemesterOptionsAndGrades();
    }

    private void setupViews() {
        findViewById(R.id.btnGpaBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnAddGrade).setOnClickListener(v -> showGradeFormDialog(null));

        tvGpa4Value = findViewById(R.id.tvGpa4Value);
        tvGpa10Value = findViewById(R.id.tvGpa10Value);
        tvGpaCreditsValue = findViewById(R.id.tvGpaCreditsValue);
        spnSemester = findViewById(R.id.spnGpaSemester);

        semesterSpinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, semesterOptions);
        semesterSpinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnSemester.setAdapter(semesterSpinnerAdapter);

        spnSemester.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (suppressSpinnerCallback) {
                    return;
                }
                selectedSemester = position == 0 ? null : semesterOptions.get(position);
                loadGradesAndSummary();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        ListView lvGrades = findViewById(R.id.lvGrades);
        lvGrades.setEmptyView(findViewById(R.id.emptyViewGpa));
        adapter = new GradeAdapter(this, this);
        lvGrades.setAdapter(adapter);
        lvGrades.setOnItemClickListener((parent, view, position, id) ->
                showGradeFormDialog(adapter.getItem(position)));
    }

    private void refreshSemesterOptionsAndGrades() {
        String previousSelection = selectedSemester;
        semesterOptions.clear();
        semesterOptions.add(getString(R.string.gpa_all_semesters));
        semesterOptions.addAll(gradeDao.getDistinctSemesters());

        suppressSpinnerCallback = true;
        semesterSpinnerAdapter.notifyDataSetChanged();

        int targetIndex = 0;
        if (previousSelection != null) {
            int idx = semesterOptions.indexOf(previousSelection);
            if (idx > 0) {
                targetIndex = idx;
            } else {
                selectedSemester = null;
            }
        }
        spnSemester.setSelection(targetIndex);
        suppressSpinnerCallback = false;

        loadGradesAndSummary();
    }

    private void loadGradesAndSummary() {
        List<Grade> grades = gradeDao.getBySemester(selectedSemester);
        adapter.setItems(grades);

        double gpa4 = GpaUtils.calculateGpa4(grades);
        double avg10 = GpaUtils.calculateAverage10(grades);
        int totalCredits = GpaUtils.calculateTotalCredits(grades);

        tvGpa4Value.setText(GpaUtils.formatScore(gpa4));
        tvGpa10Value.setText(GpaUtils.formatScore(avg10));
        tvGpaCreditsValue.setText(String.valueOf(totalCredits));
    }

    private void showGradeFormDialog(Grade existing) {
        boolean isEdit = existing != null;
        View formView = getLayoutInflater().inflate(R.layout.dialog_grade_form, null);

        AutoCompleteTextView actvSubject = formView.findViewById(R.id.actvGradeSubject);
        EditText edtCredits = formView.findViewById(R.id.edtGradeCredits);
        EditText edtScore10 = formView.findViewById(R.id.edtGradeScore10);
        AutoCompleteTextView actvSemester = formView.findViewById(R.id.actvGradeSemester);

        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line,
                scheduleDao.getDistinctSubjectNames());
        actvSubject.setAdapter(subjectAdapter);
        actvSubject.setOnClickListener(v -> actvSubject.showDropDown());

        ArrayAdapter<String> semesterHintAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line,
                gradeDao.getDistinctSemesters());
        actvSemester.setAdapter(semesterHintAdapter);

        if (isEdit) {
            actvSubject.setText(existing.getSubjectName());
            edtCredits.setText(String.valueOf(existing.getCredits()));
            edtScore10.setText(String.valueOf(existing.getScore10()));
            actvSemester.setText(existing.getSemester());
        } else {
            actvSemester.setText(selectedSemester != null ? selectedSemester : Grade.DEFAULT_SEMESTER);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit ? R.string.gpa_dialog_edit : R.string.gpa_dialog_add)
                .setView(formView)
                .setPositiveButton(R.string.action_save, null)
                .setNegativeButton(R.string.action_cancel, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            actvSubject.setError(null);
            edtCredits.setError(null);
            edtScore10.setError(null);

            String subject = actvSubject.getText().toString().trim();
            if (subject.isEmpty()) {
                actvSubject.setError(getString(R.string.gpa_error_subject_empty));
                actvSubject.requestFocus();
                return;
            }

            int credits;
            try {
                credits = Integer.parseInt(edtCredits.getText().toString().trim());
            } catch (NumberFormatException e) {
                credits = 0;
            }
            if (!GpaUtils.isValidCredits(credits)) {
                edtCredits.setError(getString(R.string.gpa_error_credits_invalid));
                edtCredits.requestFocus();
                return;
            }

            double score10;
            try {
                String rawScore = edtScore10.getText().toString().trim().replace(',', '.');
                score10 = Double.parseDouble(rawScore);
            } catch (NumberFormatException e) {
                score10 = -1.0;
            }
            if (!GpaUtils.isValidScore10(score10)) {
                edtScore10.setError(getString(R.string.gpa_error_score_invalid));
                edtScore10.requestFocus();
                return;
            }

            String semester = actvSemester.getText().toString().trim();
            if (semester.isEmpty()) {
                semester = Grade.DEFAULT_SEMESTER;
            }

            Grade target = isEdit ? existing : new Grade();
            target.setSubjectName(subject);
            target.setCredits(credits);
            target.setScore10(score10);
            target.setSemester(semester);

            if (isEdit) {
                gradeDao.update(target);
            } else {
                gradeDao.insert(target);
            }

            dialog.dismiss();
            refreshSemesterOptionsAndGrades();
            Toast.makeText(this, R.string.gpa_saved_success, Toast.LENGTH_SHORT).show();
        }));

        dialog.show();
    }

    @Override
    public void onEdit(Grade grade) {
        showGradeFormDialog(grade);
    }

    @Override
    public void onDelete(Grade grade) {
        UiUtils.showDeleteConfirmDialog(
                this,
                getString(R.string.gpa_delete_title),
                getString(R.string.gpa_delete_message, grade.getSubjectName()),
                () -> {
                    gradeDao.softDelete(grade.getId());
                    refreshSemesterOptionsAndGrades();
                    Toast.makeText(this, R.string.gpa_deleted_success, Toast.LENGTH_SHORT).show();
                });
    }
}
