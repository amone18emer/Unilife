# Hướng Dẫn Làm Việc Git & Pull Request Nhóm UniLife

Tài liệu này hướng dẫn từng thành viên quy trình lấy code mới nhất, làm việc trên **nhánh riêng** và tạo **Pull Request (PR)** lên repository chung [`amone18emer/Unilife`](https://github.com/amone18emer/Unilife) để chủ repo (`member-2`) kiểm tra và merge vào nhánh `main` an toàn, không xung đột code.

---

## 1. Quy ước đặt tên nhánh riêng

Mỗi đầu việc/Issue tạo một nhánh riêng theo mẫu: `member-<số>/<tên-chức-năng-ngắn>`

| Nhãn | Thành viên (MSSV) | Phân hệ phụ trách | Mẫu tên nhánh | Ví dụ cụ thể |
| :--- | :--- | :--- | :--- | :--- |
| `member-1` | **Phạm Hoài Nam** (`745102068`) | Core, SQLite, Sync & Release | `member-1/<chức-năng>` | `member-1/reminder-core` |
| `member-2` | **Phạm Anh Quân** (`745102085`) | Nhóm trưởng / UI Trang chủ (`MH-01`) | `member-2/<chức-năng>` | `member-2/daily-digest-tts` |
| `member-3` | **Lương Thị Ngọc Ánh** (`715102026`) | Lịch học (`MH-02`) & Liên kết môn | `member-3/<chức-năng>` | `member-3/schedule-reminder-qa` |
| `member-4` | **Nguyễn Thành Nam** (`745102067`) | Quản lý Deadline (`MH-03`) & QA Offline | `member-4/<chức-năng>` | `member-4/deadline-snooze-qa` |
| `member-5` | **Hoàng Thị Thanh Kiều** (`715102049`) | Tính điểm GPA (`MH-04`) & Kiểm thử | `member-5/<chức-năng>` | `member-5/gpa-unit-tests` |
| `member-6` | **Nguyễn Thị Lan Phương** (`715102158`) | Ghi chú Notion (`MH-05`/`MH-06`) & Auth/Sync UI | `member-6/<chức-năng>` | `member-6/notes-sync-ui` |

> **Lưu ý:** Nếu chưa rõ tên remote trỏ tới `amone18emer/Unilife` trên máy mình là `origin` hay `team`, chạy `git remote -v` để kiểm tra. Trong các lệnh bên dưới, thay `origin` bằng `team` nếu máy bạn đặt tên là `team`.

---

## 2. Quy trình 5 bước cho mỗi thành viên

### Bước 1: Lấy code mới nhất từ nhánh `main` trước khi làm
Mở Terminal trong Android Studio (hoặc Git Bash) tại thư mục dự án:

```bash
git checkout main
git pull origin main
```

### Bước 2: Tạo và chuyển sang nhánh riêng của bạn
Ví dụ với `member-3`:

```bash
git checkout -b member-3/schedule-reminder-qa
```

### Bước 3: Code & Kiểm tra biên dịch trước khi đẩy lên GitHub
- Chỉ chỉnh sửa các tệp thuộc phần việc được giao, tránh sửa chồng chéo vào tệp của thành viên khác.
- Đảm bảo mọi chuỗi tiếng Việt đặt trong `app/src/main/res/values/strings.xml`, không hardcode.
- Chạy lệnh kiểm tra build & unit test xanh trước khi commit:

```bash
.\gradlew.bat assembleDebug testDebugUnitTest
```

### Bước 4: Commit & Push lên nhánh riêng trên GitHub chung
Dùng tiền tố commit chuẩn: `feat:`, `fix:`, `test:`, `docs:`, `chore:`.

```bash
git status
git add .
git commit -m "feat(schedule): kiểm thử nhắc lịch học 3 ca trên thiết bị"
git push -u origin member-3/schedule-reminder-qa
```

### Bước 5: Tạo Pull Request (PR) để chủ repo xác nhận & merge
1. Mở trình duyệt vào repository [`amone18emer/Unilife`](https://github.com/amone18emer/Unilife), bấm nút **Compare & pull request** vừa hiện lên.
2. Kiểm tra kỹ hướng merge: **base:** `main` ← **compare:** `member-3/schedule-reminder-qa`.
3. Đặt tiêu đề ngắn gọn, rõ ràng (ví dụ: `[MH-02] Hoàn thiện kiểm thử nhắc lịch học 3 ca`).
4. Trong phần mô tả PR, ghi rõ:
   - Tóm tắt những gì đã làm & kết quả chạy thử / ảnh chụp màn hình (nếu có).
   - Gắn mã Issue để tự động liên kết/đóng Issue khi merge: `Closes #<số-issue>` (hoặc `Refs #<số-issue>` nếu mới xong một phần).
5. Tại mục **Reviewers**, chọn chủ repo (`member-2` — Phạm Anh Quân) rồi bấm **Create pull request**.

---

## 3. Quy trình duyệt & merge dành cho Chủ repo (`member-2`)

1. Vào tab **Pull requests** trên `amone18emer/Unilife`.
2. Mở PR cần duyệt, kiểm tra tab **Files changed** để chắc chắn không sửa nhầm file phân hệ khác và không có lỗi cú pháp.
3. Nếu đạt yêu cầu, bấm **Squash and merge** (hoặc **Merge pull request**) → **Confirm merge**.
4. Sau khi merge xong, bấm **Delete branch** trên GitHub để giữ danh sách nhánh gọn gàng.

---

## 4. Xử lý khi đang code dở mà `main` có cập nhật mới

Nếu chủ repo vừa merge PR của thành viên khác vào `main`, bạn đồng bộ nhánh của mình như sau để tránh conflict:

```bash
git fetch origin
git rebase origin/main
```

Nếu xuất hiện báo conflict:
1. Mở các file được Git đánh dấu (`<<<<<<<`, `=======`, `>>>>>>>`), giữ lại phần code đúng và xóa các dòng đánh dấu.
2. Chạy tiếp các lệnh sau:

```bash
git add .
git rebase --continue
git push --force-with-lease origin <tên-nhánh-của-bạn>
```
