/**
 * Chứa tầng đồng bộ đám mây tùy chọn qua Firebase Authentication và Cloud Firestore (FR-08).
 * <p>
 * Tách biệt hoàn toàn khỏi phân hệ lõi Offline (FR-01 đến FR-07) để đảm bảo ứng dụng
 * không crash khi chưa đăng nhập hoặc mất kết nối mạng (NFR-11, BR-08).
 */
package com.unilife.app.sync;
