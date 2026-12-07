/**
 * Chứa các lớp thực thể dữ liệu (Model/POJO) ánh xạ trực tiếp với 5 bảng SQLite:
 * {@code Schedule}, {@code Deadline}, {@code Grade}, {@code Note}, {@code NoteChecklist}.
 * <p>
 * Mỗi thực thể mang các trường đồng bộ chung ({@code sync_id}, {@code updated_at},
 * {@code is_deleted}, {@code sync_status}) theo BR-07 trong SRS UniLife v1.0.
 */
package com.unilife.app.model;
