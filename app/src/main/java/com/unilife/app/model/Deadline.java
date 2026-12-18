package com.unilife.app.model;

/**
 * Thực thể bài tập / hạn nộp (Deadline), ánh xạ với bảng {@code deadlines}.
 * Ngày hạn nộp {@code dueDate} lưu chuẩn ISO {@code yyyy-MM-dd} (DB-03).
 */
public class Deadline extends BaseSyncModel {

    public static final String PRIORITY_HIGH = "HIGH";
    public static final String PRIORITY_MEDIUM = "MEDIUM";
    public static final String PRIORITY_LOW = "LOW";

    public static final String STATUS_TODO = "TODO";
    public static final String STATUS_DOING = "DOING";
    public static final String STATUS_DONE = "DONE";

    private String title;
    private String subjectName;
    private String dueDate;
    private String priority = PRIORITY_MEDIUM;
    private String status = STATUS_TODO;
    private String description;

    public Deadline() {
    }

    public Deadline(String title, String subjectName, String dueDate,
                    String priority, String status, String description) {
        this.title = title;
        this.subjectName = subjectName;
        this.dueDate = dueDate;
        setPriority(priority);
        setStatus(status);
        this.description = description;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = (priority != null && !priority.trim().isEmpty())
                ? priority : PRIORITY_MEDIUM;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = (status != null && !status.trim().isEmpty())
                ? status : STATUS_TODO;
    }

    public boolean isDone() {
        return STATUS_DONE.equals(status);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
