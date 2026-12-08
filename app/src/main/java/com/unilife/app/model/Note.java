package com.unilife.app.model;

/**
 * Thực thể ghi chú học tập phong cách Notion, ánh xạ với bảng {@code notes}.
 */
public class Note extends BaseSyncModel {

    public static final String DEFAULT_COLOR_HEX = "#FFFFFF";
    public static final String TEMPLATE_BLANK = "BLANK";
    public static final String TEMPLATE_LECTURE = "LECTURE";
    public static final String TEMPLATE_EXAM_REVIEW = "EXAM_REVIEW";
    public static final String TEMPLATE_GROUP_MEETING = "GROUP_MEETING";

    private String title;
    private String content;
    private String subjectTag;
    private String colorHex = DEFAULT_COLOR_HEX;
    private int isPinned;
    private String templateType = TEMPLATE_BLANK;

    public Note() {
    }

    public Note(String title, String content, String subjectTag, String colorHex,
                int isPinned, String templateType) {
        this.title = title;
        this.content = content;
        this.subjectTag = subjectTag;
        setColorHex(colorHex);
        this.isPinned = isPinned;
        setTemplateType(templateType);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSubjectTag() {
        return subjectTag;
    }

    public void setSubjectTag(String subjectTag) {
        this.subjectTag = subjectTag;
    }

    public String getColorHex() {
        return colorHex;
    }

    public void setColorHex(String colorHex) {
        this.colorHex = (colorHex != null && !colorHex.trim().isEmpty())
                ? colorHex : DEFAULT_COLOR_HEX;
    }

    public int getIsPinned() {
        return isPinned;
    }

    public void setIsPinned(int isPinned) {
        this.isPinned = isPinned == 1 ? 1 : 0;
    }

    public boolean isPinned() {
        return isPinned == 1;
    }

    public void setPinned(boolean pinned) {
        this.isPinned = pinned ? 1 : 0;
    }

    public String getTemplateType() {
        return templateType;
    }

    public void setTemplateType(String templateType) {
        this.templateType = (templateType != null && !templateType.trim().isEmpty())
                ? templateType : TEMPLATE_BLANK;
    }
}
