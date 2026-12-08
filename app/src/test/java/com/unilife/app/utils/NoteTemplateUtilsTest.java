package com.unilife.app.utils;

import com.unilife.app.model.Note;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Unit test kiểm chứng các mẫu ghi chú nhanh phong cách Notion (FR-05.1).
 */
public class NoteTemplateUtilsTest {

    @Test
    public void getTemplateContent_returnsExpectedLayouts() {
        assertEquals("", NoteTemplateUtils.getTemplateContent(Note.TEMPLATE_BLANK));

        String lecture = NoteTemplateUtils.getTemplateContent(Note.TEMPLATE_LECTURE);
        assertTrue(lecture.contains("1. Mục tiêu bài học"));
        assertTrue(lecture.contains("2. Ý chính"));
        assertTrue(lecture.contains("3. Câu hỏi cần hỏi"));

        String exam = NoteTemplateUtils.getTemplateContent(Note.TEMPLATE_EXAM_REVIEW);
        assertTrue(exam.contains("1. Trọng tâm ôn thi"));

        String meeting = NoteTemplateUtils.getTemplateContent(Note.TEMPLATE_GROUP_MEETING);
        assertTrue(meeting.contains("1. Thành viên tham gia"));
    }
}
