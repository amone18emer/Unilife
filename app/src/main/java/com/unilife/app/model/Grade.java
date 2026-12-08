package com.unilife.app.model;

/**
 * Thực thể điểm môn học, ánh xạ với bảng {@code grades}.
 * Điểm chữ và điểm hệ 4 không lưu trong SQLite mà tính động qua {@code GpaUtils} (DB-01).
 */
public class Grade extends BaseSyncModel {

    public static final String DEFAULT_SEMESTER = "HK1";

    private String subjectName;
    private int credits;
    private double score10;
    private String semester = DEFAULT_SEMESTER;

    public Grade() {
    }

    public Grade(String subjectName, int credits, double score10, String semester) {
        this.subjectName = subjectName;
        this.credits = credits;
        this.score10 = score10;
        setSemester(semester);
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public double getScore10() {
        return score10;
    }

    public void setScore10(double score10) {
        this.score10 = score10;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = (semester != null && !semester.trim().isEmpty())
                ? semester : DEFAULT_SEMESTER;
    }
}
