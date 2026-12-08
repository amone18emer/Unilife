package com.unilife.app.model;

import java.util.UUID;

/**
 * Lớp cơ sở chứa 5 trường định danh và đồng bộ dùng chung cho cả 5 bảng SQLite
 * ({@code id}, {@code sync_id}, {@code updated_at}, {@code is_deleted}, {@code sync_status})
 * theo quy tắc BR-07 và mục 4.1 SRS UniLife v1.0.
 */
public abstract class BaseSyncModel {

    public static final String SYNC_STATUS_PENDING = "PENDING";
    public static final String SYNC_STATUS_SYNCED = "SYNCED";

    private long id;
    private String syncId;
    private long updatedAt;
    private int isDeleted;
    private String syncStatus = SYNC_STATUS_PENDING;

    /**
     * Khởi tạo giá trị mặc định cho bản ghi tạo mới (BR-07):
     * sinh UUID nếu chưa có {@code sync_id}, cập nhật {@code updated_at} hiện tại,
     * đặt {@code is_deleted = 0} và {@code sync_status = 'PENDING'}.
     */
    public void prepareForInsert() {
        if (this.syncId == null || this.syncId.trim().isEmpty()) {
            this.syncId = UUID.randomUUID().toString();
        }
        this.updatedAt = System.currentTimeMillis();
        this.isDeleted = 0;
        this.syncStatus = SYNC_STATUS_PENDING;
    }

    /**
     * Cập nhật dấu thời gian và đánh dấu cần đồng bộ khi chỉnh sửa (BR-07).
     */
    public void prepareForUpdate() {
        this.updatedAt = System.currentTimeMillis();
        this.syncStatus = SYNC_STATUS_PENDING;
    }

    /**
     * Đánh dấu xóa mềm bản ghi để đồng bộ thao tác xóa lên đám mây (BR-07).
     */
    public void prepareForSoftDelete() {
        this.isDeleted = 1;
        this.updatedAt = System.currentTimeMillis();
        this.syncStatus = SYNC_STATUS_PENDING;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getSyncId() {
        return syncId;
    }

    public void setSyncId(String syncId) {
        this.syncId = syncId;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(int isDeleted) {
        this.isDeleted = isDeleted;
    }

    public boolean isDeleted() {
        return isDeleted == 1;
    }

    public String getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(String syncStatus) {
        this.syncStatus = syncStatus != null ? syncStatus : SYNC_STATUS_PENDING;
    }
}
