package com.unilife.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import com.unilife.app.R;
import com.unilife.app.model.Schedule;
import com.unilife.app.utils.ThemeManager;
import com.unilife.app.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter hiển thị danh sách môn học theo ngày trên {@link com.unilife.app.activity.ScheduleActivity},
 * áp dụng bắt buộc mẫu {@code ViewHolder} theo NFR-12.
 */
public class ScheduleAdapter extends BaseAdapter {

    public interface OnScheduleActionListener {
        void onEdit(Schedule schedule);

        void onDelete(Schedule schedule);
    }

    private final Context context;
    private final LayoutInflater inflater;
    private final List<Schedule> items = new ArrayList<>();
    private final OnScheduleActionListener listener;

    public ScheduleAdapter(Context context, OnScheduleActionListener listener) {
        this.context = context;
        this.inflater = LayoutInflater.from(context);
        this.listener = listener;
    }

    public void setItems(List<Schedule> newItems) {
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
    public Schedule getItem(int position) {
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
            convertView = inflater.inflate(R.layout.item_schedule, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Schedule item = getItem(position);
        int accentColor = UiUtils.parseColorSafe(item.getColorHex(),
                ThemeManager.resolveColor(context, R.attr.unilifePrimary));
        holder.viewColor.setBackgroundColor(accentColor);
        holder.tvTime.setText(context.getString(R.string.schedule_time_range,
                item.getStartTime(), item.getEndTime()));
        holder.tvSubject.setText(item.getSubjectName());

        StringBuilder meta = new StringBuilder();
        if (item.getRoom() != null && !item.getRoom().trim().isEmpty()) {
            meta.append(context.getString(R.string.schedule_room_prefix, item.getRoom().trim()));
        } else {
            meta.append(context.getString(R.string.schedule_no_room));
        }
        if (item.getLecturer() != null && !item.getLecturer().trim().isEmpty()) {
            meta.append(" · ").append(context.getString(R.string.schedule_lecturer_prefix,
                    item.getLecturer().trim()));
        }
        holder.tvMeta.setText(meta.toString());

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

    static class ViewHolder {
        final View viewColor;
        final TextView tvTime;
        final TextView tvSubject;
        final TextView tvMeta;
        final ImageButton btnEdit;
        final ImageButton btnDelete;

        ViewHolder(View root) {
            viewColor = root.findViewById(R.id.viewScheduleColor);
            tvTime = root.findViewById(R.id.tvScheduleTime);
            tvSubject = root.findViewById(R.id.tvScheduleSubject);
            tvMeta = root.findViewById(R.id.tvScheduleMeta);
            btnEdit = root.findViewById(R.id.btnScheduleEdit);
            btnDelete = root.findViewById(R.id.btnScheduleDelete);
        }
    }
}
