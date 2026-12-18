package com.unilife.app.model;

/**
 * Thực thể mục đầu việc (Checklist block) nằm trong một ghi chú,
 * ánh xạ với bảng {@code note_checklists} thông qua {@code noteSyncId}.
 */
public class NoteChecklist extends BaseSyncModel {

    private String noteSyncId;
    private String itemText;
    private int isChecked;
    private int sortOrder;

    public NoteChecklist() {
    }

    public NoteChecklist(String noteSyncId, String itemText, int isChecked, int sortOrder) {
        this.noteSyncId = noteSyncId;
        this.itemText = itemText;
        this.isChecked = isChecked == 1 ? 1 : 0;
        this.sortOrder = sortOrder;
    }

    public String getNoteSyncId() {
        return noteSyncId;
    }

    public void setNoteSyncId(String noteSyncId) {
        this.noteSyncId = noteSyncId;
    }

    public String getItemText() {
        return itemText;
    }

    public void setItemText(String itemText) {
        this.itemText = itemText;
    }

    public int getIsChecked() {
        return isChecked;
    }

    public void setIsChecked(int isChecked) {
        this.isChecked = isChecked == 1 ? 1 : 0;
    }

    public boolean isChecked() {
        return isChecked == 1;
    }

    public void setChecked(boolean checked) {
        this.isChecked = checked ? 1 : 0;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }
}
