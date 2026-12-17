package com.unilife.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import com.unilife.app.R;
import com.unilife.app.model.Grade;
import com.unilife.app.utils.GpaUtils;
import com.unilife.app.utils.ThemeManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter hiển thị danh sách điểm môn học trên {@link com.unilife.app.activity.GpaActivity},
 * quy đổi động điểm chữ và điểm hệ 4 qua {@link GpaUtils} (DB-01) và dùng mẫu {@code ViewHolder} (NFR-12).
 */
public class GradeAdapter extends BaseAdapter {

    public interface OnGradeActionListener {
        void onEdit(Grade grade);

        void onDelete(Grade grade);
    }

    private final Context context;
    private final LayoutInflater inflater;
    private final List<Grade> items = new ArrayList<>();
    private final OnGradeActionListener listener;

    public GradeAdapter(Context context, OnGradeActionListener listener) {
        this.context = context;
        this.inflater = LayoutInflater.from(context);
        this.listener = listener;
    }

    public void setItems(List<Grade> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Grade getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return items.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_grade, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Grade item = getItem(position);
        String letter = GpaUtils.toLetterGrade(item.getScore10());
        double score4 = GpaUtils.toScore4(item.getScore10());

        holder.tvLetter.setText(letter);
        styleLetterBadge(holder.tvLetter, score4);

        holder.tvSubject.setText(item.getSubjectName());
        holder.tvMeta.setText(item.getSemester() + " · "
                + context.getString(R.string.gpa_credits_format, item.getCredits()));
        holder.tvScores.setText(context.getString(R.string.gpa_score_10_format,
                GpaUtils.formatScore(item.getScore10()))
                + "   |   "
                + context.getString(R.string.gpa_score_4_format,
                GpaUtils.formatScore(score4)));

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(item);
            }
        });
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(item);
            }
        });

        return convertView;
    }

    private void styleLetterBadge(TextView tvLetter, double score4) {
        if (score4 >= 3.5) {
            tvLetter.setTextColor(ThemeManager.resolveColor(context, R.attr.unilifeStatusSuccess));
            tvLetter.setBackgroundColor(ThemeManager.resolveColor(context, R.attr.unilifeStatusSuccessBg));
        } else if (score4 >= 2.0) {
            tvLetter.setTextColor(ThemeManager.resolveColor(context, R.attr.unilifePrimary));
            tvLetter.setBackgroundColor(ThemeManager.resolveColor(context, R.attr.unilifePrimaryLight));
        } else if (score4 >= 1.0) {
            tvLetter.setTextColor(ThemeManager.resolveColor(context, R.attr.unilifeStatusWarning));
            tvLetter.setBackgroundColor(ThemeManager.resolveColor(context, R.attr.unilifeStatusWarningBg));
        } else {
            tvLetter.setTextColor(ThemeManager.resolveColor(context, R.attr.unilifeStatusDanger));
            tvLetter.setBackgroundColor(ThemeManager.resolveColor(context, R.attr.unilifeStatusDangerBg));
        }
    }

    static class ViewHolder {
        final TextView tvLetter;
        final TextView tvSubject;
        final TextView tvMeta;
        final TextView tvScores;
        final ImageButton btnEdit;
        final ImageButton btnDelete;

        ViewHolder(View root) {
            tvLetter = root.findViewById(R.id.tvGradeLetter);
            tvSubject = root.findViewById(R.id.tvGradeSubject);
            tvMeta = root.findViewById(R.id.tvGradeMeta);
            tvScores = root.findViewById(R.id.tvGradeScores);
            btnEdit = root.findViewById(R.id.btnGradeEdit);
            btnDelete = root.findViewById(R.id.btnGradeDelete);
        }
    }
}
