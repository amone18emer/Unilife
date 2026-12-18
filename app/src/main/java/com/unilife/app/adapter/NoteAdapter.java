package com.unilife.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.google.android.material.card.MaterialCardView;
import com.unilife.app.R;
import com.unilife.app.model.Note;
import com.unilife.app.utils.DateTimeUtils;
import com.unilife.app.utils.ThemeManager;
import com.unilife.app.utils.UiUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapter hiển thị danh sách thẻ ghi chú phong cách Notion trên {@link com.unilife.app.activity.NoteActivity},
 * hỗ trợ màu pastel, icon ghim và tóm tắt tiến độ checklist (FR-05, FR-06.3, NFR-12).
 */
public class NoteAdapter extends BaseAdapter {

    public interface OnNoteActionListener {
        void onDelete(Note note);
    }

    private final Context context;
    private final LayoutInflater inflater;
    private final List<Note> items = new ArrayList<>();
    private final Map<String, int[]> checklistProgressMap = new HashMap<>();
    private final OnNoteActionListener listener;

    public NoteAdapter(Context context, OnNoteActionListener listener) {
        this.context = context;
        this.inflater = LayoutInflater.from(context);
        this.listener = listener;
    }

    public void setData(List<Note> notes, Map<String, int[]> progressMap) {
        items.clear();
        if (notes != null) {
            items.addAll(notes);
        }
        checklistProgressMap.clear();
        if (progressMap != null) {
            checklistProgressMap.putAll(progressMap);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Note getItem(int position) {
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
            convertView = inflater.inflate(R.layout.item_note, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Note item = getItem(position);
        int surfaceColor = ThemeManager.resolveColor(context, R.attr.unilifeSurface);
        boolean isCustomColor = ThemeManager.isCustomNoteColor(item.getColorHex());
        holder.cardNote.setCardBackgroundColor(isCustomColor
                ? UiUtils.parseColorSafe(item.getColorHex(), surfaceColor)
                : surfaceColor);

        int titleColor = isCustomColor
                ? ContextCompat.getColor(context, R.color.note_pastel_text)
                : ThemeManager.resolveColor(context, R.attr.unilifeTextPrimary);
        int subColor = isCustomColor
                ? ContextCompat.getColor(context, R.color.note_pastel_text)
                : ThemeManager.resolveColor(context, R.attr.unilifeTextSecondary);
        holder.tvTitle.setTextColor(titleColor);
        holder.tvPreview.setTextColor(subColor);
        holder.tvUpdatedAt.setTextColor(subColor);

        holder.imgPin.setVisibility(item.isPinned() ? View.VISIBLE : View.GONE);
        holder.tvTitle.setText(item.getTitle());

        if (item.getContent() != null && !item.getContent().trim().isEmpty()) {
            holder.tvPreview.setVisibility(View.VISIBLE);
            holder.tvPreview.setText(item.getContent().trim());
        } else {
            holder.tvPreview.setVisibility(View.GONE);
        }

        if (item.getSubjectTag() != null && !item.getSubjectTag().trim().isEmpty()) {
            holder.tvSubjectTag.setVisibility(View.VISIBLE);
            holder.tvSubjectTag.setText(item.getSubjectTag().trim());
        } else {
            holder.tvSubjectTag.setVisibility(View.GONE);
        }

        int[] progress = checklistProgressMap.get(item.getSyncId());
        if (progress != null && progress.length >= 2 && progress[1] > 0) {
            holder.tvChecklistProgress.setVisibility(View.VISIBLE);
            holder.tvChecklistProgress.setText(context.getString(
                    R.string.note_checklist_progress, progress[0], progress[1]));
        } else {
            holder.tvChecklistProgress.setVisibility(View.GONE);
        }

        holder.tvUpdatedAt.setText(DateTimeUtils.formatSyncDateTime(item.getUpdatedAt()));

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(item);
            }
        });

        return convertView;
    }

    static class ViewHolder {
        final MaterialCardView cardNote;
        final ImageView imgPin;
        final TextView tvTitle;
        final TextView tvPreview;
        final TextView tvSubjectTag;
        final TextView tvChecklistProgress;
        final TextView tvUpdatedAt;
        final ImageButton btnDelete;

        ViewHolder(View root) {
            cardNote = root.findViewById(R.id.cardNoteItem);
            imgPin = root.findViewById(R.id.imgNotePin);
            tvTitle = root.findViewById(R.id.tvNoteTitle);
            tvPreview = root.findViewById(R.id.tvNotePreview);
            tvSubjectTag = root.findViewById(R.id.tvNoteSubjectTag);
            tvChecklistProgress = root.findViewById(R.id.tvNoteChecklistProgress);
            tvUpdatedAt = root.findViewById(R.id.tvNoteUpdatedAt);
            btnDelete = root.findViewById(R.id.btnNoteItemDelete);
        }
    }
}
