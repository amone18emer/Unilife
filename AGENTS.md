# AGENTS.md — Quy tắc phát triển dự án UniLife (Android)

Tệp này quy định các ràng buộc kỹ thuật bắt buộc cho mọi thành viên và AI Agent khi đóng góp mã nguồn vào dự án **UniLife**.

## 1. Nguồn chân lý duy nhất (Single Source of Truth)
- **BẮT BUỘC** đọc tài liệu đặc tả [`docs/SRS_UniLife_v1.0.md`](docs/SRS_UniLife_v1.0.md) trước khi thiết kế, viết mã hoặc chỉnh sửa bất kỳ màn hình, bảng dữ liệu hay quy tắc nghiệp vụ nào.
- Không được xóa hoặc tự ý thay đổi nội dung `docs/SRS_UniLife_v1.0.md` khi chưa có yêu cầu rõ ràng.

## 2. Ràng buộc công nghệ bắt buộc
- **Ngôn ngữ:** Java thuần (`JavaVersion.VERSION_17`). **KHÔNG** dùng Kotlin (`.kt`) và **KHÔNG** chuyển sang Gradle Kotlin DSL (`.kts`).
- **Giao diện:** Android XML Views truyền thống (`ConstraintLayout`, `LinearLayout`, `ListView`, `AppCompat`, `Material Components`). **KHÔNG** dùng Jetpack Compose.
- **Cơ sở dữ liệu cục bộ:** SQLite qua `android.database.sqlite.SQLiteOpenHelper` (`UniLifeDbHelper`). **KHÔNG** dùng Room hoặc Realm.
- **Danh sách:** Sử dụng `ListView` kèm `CustomAdapter` áp dụng mẫu **`ViewHolder`** (NFR-12).
- **Cấu hình Gradle:** **KHÔNG** tự ý sửa `build.gradle`, `app/build.gradle`, `settings.gradle`, `gradle.properties` hay thêm thư viện ngoài khi chưa được yêu cầu rõ ràng.

## 3. Kiến trúc phân lớp & Package (`com.unilife.app`)
Mọi tệp Java phải đặt đúng package theo NFR-12:
- `com.unilife.app.activity` — Các Activity cho màn hình `MH-01` đến `MH-08` (`MainActivity`, `ScheduleActivity`, `DeadlineActivity`, `GpaActivity`, `NoteActivity`, `NoteDetailActivity`, `AuthActivity`, `SyncActivity`).
- `com.unilife.app.adapter` — Các `CustomAdapter` cho `ListView` (bắt buộc dùng `ViewHolder`).
- `com.unilife.app.database` — `UniLifeDbHelper` và các lớp DAO cho 5 bảng (`schedules`, `deadlines`, `grades`, `notes`, `note_checklists`).
- `com.unilife.app.model` — Các lớp thực thể dữ liệu (POJO) có đầy đủ trường đồng bộ (`sync_id`, `updated_at`, `is_deleted`, `sync_status`).
- `com.unilife.app.sync` — Tầng đồng bộ đám mây Firebase (FR-08), tách biệt hoàn toàn khỏi phân hệ lõi Offline.
- `com.unilife.app.utils` — Các tiện ích dùng chung (`GpaUtils`, `NavHelper`, định dạng ngày/giờ, kiểm tra dữ liệu).

## 4. Quy tắc dữ liệu, bảo mật & trải nghiệm (theo SRS)
- **Offline-First (NFR-11):** Toàn bộ chức năng `FR-01` đến `FR-07` phải hoạt động ổn định 100% khi tắt mạng / bật chế độ máy bay và không yêu cầu đăng nhập Firebase.
- **Xóa mềm & đồng bộ (BR-07, DB-04):** Mọi bản ghi tạo mới phải sinh `sync_id` (UUID), cập nhật `updated_at` (epoch ms UTC) và `sync_status = 'PENDING'`. Xóa dữ liệu dùng xóa mềm (`is_deleted = 1`). Mọi truy vấn hiển thị UI phải có `WHERE is_deleted = 0`.
- **Chống SQL Injection (NFR-07):** Mọi truy vấn SQLite có tham số người dùng bắt buộc dùng `selectionArgs = new String[]{...}`, tuyệt đối không nối chuỗi SQL.
- **Xác nhận trước khi xóa (NFR-06):** Mọi thao tác xóa phải hiển thị `AlertDialog` xác nhận.
- **Không hardcode chuỗi UI (mục 4.3):** Toàn bộ văn bản giao diện tiếng Việt (UTF-8) đặt trong `app/src/main/res/values/strings.xml`, màu sắc trong `colors.xml`.
- **Điều hướng Bottom Nav (mục 3.2.1):** Chuyển tab dùng `Intent.FLAG_ACTIVITY_REORDER_TO_FRONT` qua `NavHelper` để tránh tràn Back Stack.
- **Không ghi log nhạy cảm (SF-04):** Tuyệt đối không in email, mật khẩu hay token ra `Logcat`.

## 5. Quy ước làm việc nhóm
- Không chỉnh sửa chồng chéo các tệp thuộc phân hệ của thành viên khác ngoài phạm vi nhiệm vụ được giao.
- Trước khi commit/PR, đảm bảo không có lỗi cú pháp Java/XML và không có tham chiếu tài nguyên bị thiếu (`@string`, `@color`, `@style`, `@drawable`).
