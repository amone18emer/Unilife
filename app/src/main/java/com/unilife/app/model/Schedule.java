package com.unilife.app.model;

/**
 * Thực thể môn học trong thời khóa biểu hằng tuần, ánh xạ với bảng {@code schedules}.
 * Quy ước {@code dayOfWeek}: 2 = Thứ Hai ... 7 = Thứ Bảy, 8 = Chủ Nhật (BR-05).
 */
public class Schedule extends BaseSyncModel {

    public static final String DEFAULT_COLOR_HEX = "#5B4BDB";

    private String subjectName;
    private int dayOfWeek;
    private String startTime;
    private String endTime;
    private String room;
    private String lecturer;
    private String colorHex = DEFAULT_COLOR_HEX;

    public Schedule() {
    }

    public Schedule(String subjectName, int dayOfWeek, String startTime, String endTime,
                    String room, String lecturer, String colorHex) {
        this.subjectName = subjectName;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.room = room;
        this.lecturer = lecturer;
        if (colorHex != null && !colorHex.trim().isEmpty()) {
            this.colorHex = colorHex;
        }
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public int getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(int dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getLecturer() {
        return lecturer;
    }

    public void setLecturer(String lecturer) {
        this.lecturer = lecturer;
    }

    public String getColorHex() {
        return colorHex;
    }

    public void setColorHex(String colorHex) {
        this.colorHex = (colorHex != null && !colorHex.trim().isEmpty())
                ? colorHex : DEFAULT_COLOR_HEX;
    }
}
