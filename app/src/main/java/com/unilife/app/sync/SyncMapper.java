package com.unilife.app.sync;

import com.unilife.app.model.BaseSyncModel;
import com.unilife.app.model.Deadline;
import com.unilife.app.model.Grade;
import com.unilife.app.model.Note;
import com.unilife.app.model.NoteChecklist;
import com.unilife.app.model.Schedule;
import com.unilife.app.utils.DateTimeUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Chuyển đổi hai chiều giữa 5 lớp Model SQLite và {@link Map} tài liệu Cloud Firestore,
 * đảm bảo khớp tuyệt đối với {@code firestore.rules} (NFR-08, BR-07, DB-03).
 */
public final class SyncMapper {

    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_SCHEDULES = "schedules";
    public static final String COLLECTION_DEADLINES = "deadlines";
    public static final String COLLECTION_GRADES = "grades";
    public static final String COLLECTION_NOTES = "notes";
    public static final String COLLECTION_NOTE_CHECKLISTS = "note_checklists";

    private static final Pattern SYNC_ID_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]{1,64}$");
    private static final Pattern TIME_HHMM_PATTERN = Pattern.compile("^([01]\\d|2[0-3]):[0-5]\\d$");
    private static final Pattern ISO_DATE_PATTERN =
            Pattern.compile("^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$");
    private static final Pattern COLOR_HEX_PATTERN =
            Pattern.compile("^#([0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})$");

    private SyncMapper() {
    }

    public static Map<String, Object> toFirestoreMap(Schedule s) {
        Map<String, Object> map = createBaseMap(s);
        map.put("subjectName", clampRequired(s.getSubjectName(), 200, "Môn học"));
        map.put("dayOfWeek", clampInt(s.getDayOfWeek(), 2, 8, 2));

        String start = isValidTime(s.getStartTime()) ? s.getStartTime().trim() : "07:00";
        String end = isValidTime(s.getEndTime()) ? s.getEndTime().trim() : "09:00";
        if (!DateTimeUtils.isEndTimeAfterStartTime(start, end)) {
            start = "07:00";
            end = "09:00";
        }
        map.put("startTime", start);
        map.put("endTime", end);
        map.put("room", clampOptional(s.getRoom(), 100));
        map.put("lecturer", clampOptional(s.getLecturer(), 100));
        map.put("colorHex", sanitizeColor(s.getColorHex(), Schedule.DEFAULT_COLOR_HEX));
        return map;
    }

    public static Schedule scheduleFromMap(String docId, Map<String, Object> map) {
        if (map == null) {
            return null;
        }
        String syncId = extractSyncId(docId, map);
        String subjectName = asString(map.get("subjectName"));
        if (syncId == null || isBlank(subjectName)) {
            return null;
        }
        Schedule s = new Schedule();
        applyBaseFields(s, syncId, map);
        s.setSubjectName(subjectName);
        s.setDayOfWeek(clampInt(asInt(map.get("dayOfWeek"), 2), 2, 8, 2));
        s.setStartTime(asStringOrDefault(map.get("startTime"), "07:00"));
        s.setEndTime(asStringOrDefault(map.get("endTime"), "09:00"));
        s.setRoom(asString(map.get("room")));
        s.setLecturer(asString(map.get("lecturer")));
        s.setColorHex(sanitizeColor(asString(map.get("colorHex")), Schedule.DEFAULT_COLOR_HEX));
        return s;
    }

    public static Map<String, Object> toFirestoreMap(Deadline d) {
        Map<String, Object> map = createBaseMap(d);
        map.put("title", clampRequired(d.getTitle(), 200, "Bài tập"));
        map.put("subjectName", clampOptional(d.getSubjectName(), 200));
        map.put("dueDate", sanitizeIsoDate(d.getDueDate()));
        map.put("priority", sanitizePriority(d.getPriority()));
        map.put("status", sanitizeStatus(d.getStatus()));
        map.put("description", clampOptional(d.getDescription(), 2000));
        return map;
    }

    public static Deadline deadlineFromMap(String docId, Map<String, Object> map) {
        if (map == null) {
            return null;
        }
        String syncId = extractSyncId(docId, map);
        String title = asString(map.get("title"));
        if (syncId == null || isBlank(title)) {
            return null;
        }
        Deadline d = new Deadline();
        applyBaseFields(d, syncId, map);
        d.setTitle(title);
        d.setSubjectName(asString(map.get("subjectName")));
        d.setDueDate(sanitizeIsoDate(asString(map.get("dueDate"))));
        d.setPriority(sanitizePriority(asString(map.get("priority"))));
        d.setStatus(sanitizeStatus(asString(map.get("status"))));
        d.setDescription(asString(map.get("description")));
        return d;
    }

    public static Map<String, Object> toFirestoreMap(Grade g) {
        Map<String, Object> map = createBaseMap(g);
        map.put("subjectName", clampRequired(g.getSubjectName(), 200, "Môn học"));
        map.put("credits", clampInt(g.getCredits(), 1, 100, 1));
        map.put("score10", Math.max(0.0, Math.min(10.0, g.getScore10())));
        map.put("semester", clampRequired(g.getSemester(), 100, Grade.DEFAULT_SEMESTER));
        return map;
    }

    public static Grade gradeFromMap(String docId, Map<String, Object> map) {
        if (map == null) {
            return null;
        }
        String syncId = extractSyncId(docId, map);
        String subjectName = asString(map.get("subjectName"));
        if (syncId == null || isBlank(subjectName)) {
            return null;
        }
        Grade g = new Grade();
        applyBaseFields(g, syncId, map);
        g.setSubjectName(subjectName);
        g.setCredits(clampInt(asInt(map.get("credits"), 1), 1, 100, 1));
        g.setScore10(Math.max(0.0, Math.min(10.0, asDouble(map.get("score10"), 0.0))));
        g.setSemester(asStringOrDefault(map.get("semester"), Grade.DEFAULT_SEMESTER));
        return g;
    }

    public static Map<String, Object> toFirestoreMap(Note n) {
        Map<String, Object> map = createBaseMap(n);
        map.put("title", clampRequired(n.getTitle(), 300, "Ghi chú"));
        map.put("content", clampOptional(n.getContent(), 20000));
        map.put("subjectTag", clampOptional(n.getSubjectTag(), 100));
        map.put("colorHex", sanitizeColor(n.getColorHex(), Note.DEFAULT_COLOR_HEX));
        map.put("isPinned", n.getIsPinned() == 1 ? 1 : 0);
        map.put("templateType", sanitizeTemplateType(n.getTemplateType()));
        return map;
    }

    public static Note noteFromMap(String docId, Map<String, Object> map) {
        if (map == null) {
            return null;
        }
        String syncId = extractSyncId(docId, map);
        String title = asString(map.get("title"));
        if (syncId == null || isBlank(title)) {
            return null;
        }
        Note n = new Note();
        applyBaseFields(n, syncId, map);
        n.setTitle(title);
        n.setContent(asString(map.get("content")));
        n.setSubjectTag(asString(map.get("subjectTag")));
        n.setColorHex(sanitizeColor(asString(map.get("colorHex")), Note.DEFAULT_COLOR_HEX));
        n.setIsPinned(asInt(map.get("isPinned"), 0) == 1 ? 1 : 0);
        n.setTemplateType(sanitizeTemplateType(asString(map.get("templateType"))));
        return n;
    }

    public static Map<String, Object> toFirestoreMap(NoteChecklist c) {
        Map<String, Object> map = createBaseMap(c);
        map.put("noteSyncId", c.getNoteSyncId() != null ? c.getNoteSyncId().trim() : "");
        map.put("itemText", clampRequired(c.getItemText(), 500, "Đầu việc"));
        map.put("isChecked", c.getIsChecked() == 1 ? 1 : 0);
        map.put("sortOrder", clampInt(c.getSortOrder(), 0, 10000, 0));
        return map;
    }

    public static NoteChecklist noteChecklistFromMap(String docId, Map<String, Object> map) {
        if (map == null) {
            return null;
        }
        String syncId = extractSyncId(docId, map);
        String noteSyncId = asString(map.get("noteSyncId"));
        String itemText = asString(map.get("itemText"));
        if (syncId == null || isBlank(noteSyncId) || isBlank(itemText)) {
            return null;
        }
        NoteChecklist item = new NoteChecklist();
        applyBaseFields(item, syncId, map);
        item.setNoteSyncId(noteSyncId.trim());
        item.setItemText(itemText);
        item.setIsChecked(asInt(map.get("isChecked"), 0) == 1 ? 1 : 0);
        item.setSortOrder(clampInt(asInt(map.get("sortOrder"), 0), 0, 10000, 0));
        return item;
    }

    private static Map<String, Object> createBaseMap(BaseSyncModel model) {
        Map<String, Object> map = new HashMap<>();
        map.put("syncId", model.getSyncId());
        long updatedAt = model.getUpdatedAt() > 0L ? model.getUpdatedAt() : System.currentTimeMillis();
        map.put("updatedAt", updatedAt);
        map.put("isDeleted", model.getIsDeleted() == 1 ? 1 : 0);
        map.put("syncStatus", BaseSyncModel.SYNC_STATUS_SYNCED);
        return map;
    }

    private static void applyBaseFields(BaseSyncModel model, String syncId, Map<String, Object> map) {
        model.setSyncId(syncId);
        long updatedAt = asLong(map.get("updatedAt"), System.currentTimeMillis());
        model.setUpdatedAt(updatedAt > 0L ? updatedAt : System.currentTimeMillis());
        model.setIsDeleted(asInt(map.get("isDeleted"), 0) == 1 ? 1 : 0);
        model.setSyncStatus(BaseSyncModel.SYNC_STATUS_SYNCED);
    }

    private static String extractSyncId(String docId, Map<String, Object> map) {
        String fromField = asString(map.get("syncId"));
        String candidate = !isBlank(fromField) ? fromField.trim() : (docId != null ? docId.trim() : null);
        if (candidate == null || !SYNC_ID_PATTERN.matcher(candidate).matches()) {
            return null;
        }
        return candidate;
    }

    private static String clampRequired(String value, int maxLen, String fallback) {
        if (isBlank(value)) {
            return fallback;
        }
        String trimmed = value.trim();
        return trimmed.length() <= maxLen ? trimmed : trimmed.substring(0, maxLen);
    }

    private static String clampOptional(String value, int maxLen) {
        if (value == null) {
            return null;
        }
        return value.length() <= maxLen ? value : value.substring(0, maxLen);
    }

    private static int clampInt(int value, int min, int max, int fallback) {
        if (value < min || value > max) {
            return fallback;
        }
        return value;
    }

    private static boolean isValidTime(String time) {
        return time != null && TIME_HHMM_PATTERN.matcher(time.trim()).matches();
    }

    private static String sanitizeIsoDate(String date) {
        if (date != null && ISO_DATE_PATTERN.matcher(date.trim()).matches()) {
            return date.trim();
        }
        return DateTimeUtils.getTodayIsoDate();
    }

    private static String sanitizeColor(String colorHex, String fallback) {
        if (colorHex != null && COLOR_HEX_PATTERN.matcher(colorHex.trim()).matches()) {
            return colorHex.trim();
        }
        return fallback;
    }

    private static String sanitizePriority(String priority) {
        if (Deadline.PRIORITY_HIGH.equals(priority)
                || Deadline.PRIORITY_MEDIUM.equals(priority)
                || Deadline.PRIORITY_LOW.equals(priority)) {
            return priority;
        }
        return Deadline.PRIORITY_MEDIUM;
    }

    private static String sanitizeStatus(String status) {
        if (Deadline.STATUS_TODO.equals(status)
                || Deadline.STATUS_DOING.equals(status)
                || Deadline.STATUS_DONE.equals(status)) {
            return status;
        }
        return Deadline.STATUS_TODO;
    }

    private static String sanitizeTemplateType(String templateType) {
        if (Note.TEMPLATE_BLANK.equals(templateType)
                || Note.TEMPLATE_LECTURE.equals(templateType)
                || Note.TEMPLATE_EXAM_REVIEW.equals(templateType)
                || Note.TEMPLATE_GROUP_MEETING.equals(templateType)) {
            return templateType;
        }
        return Note.TEMPLATE_BLANK;
    }

    private static String asString(Object value) {
        return value instanceof String ? (String) value : null;
    }

    private static String asStringOrDefault(Object value, String fallback) {
        String s = asString(value);
        return isBlank(s) ? fallback : s.trim();
    }

    private static int asInt(Object value, int fallback) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return fallback;
    }

    private static long asLong(Object value, long fallback) {
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return fallback;
    }

    private static double asDouble(Object value, double fallback) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return fallback;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
