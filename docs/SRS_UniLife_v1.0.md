# TRƯỜNG ĐẠI HỌC (ĐIỀN TÊN TRƯỜNG)
## KHOA CÔNG NGHỆ THÔNG TIN

# ĐẶC TẢ YÊU CẦU PHẦN MỀM (SRS)
## ỨNG DỤNG TRỢ LÝ HỌC TẬP SINH VIÊN — UNILIFE

**Mã tài liệu:** UNL-SRS-001 — **Phiên bản:** 1.0 — **Ngày:** 07/12/2026

Tài liệu này đặc tả đầy đủ yêu cầu cho phiên bản 1.0 của ứng dụng di động **UniLife** — ứng dụng Android (Java + XML) giúp sinh viên quản lý lịch học, theo dõi bài tập/deadline, tính điểm GPA và tổ chức ghi chú học tập theo phong cách không gian làm việc liên kết của Notion. Ứng dụng hoạt động theo kiến trúc **Offline-First** (SQLite cục bộ) và hỗ trợ tùy chọn đồng bộ đám mây đa thiết bị qua **Firebase**. Sau khi được phê duyệt, đây là căn cứ duy nhất để thiết kế, lập trình, kiểm thử và nghiệm thu đồ án cuối học phần môn Phát triển phần mềm di động.

### Thông tin tài liệu

| Mục | Nội dung |
| :--- | :--- |
| **Mã tài liệu** | UNL-SRS-001 |
| **Phiên bản** | 1.0 |
| **Trạng thái** | Dự thảo, chờ phê duyệt |
| **Đơn vị yêu cầu** | Khoa Công nghệ thông tin — Học phần Phát triển phần mềm di động |
| **Người soạn** | Nhóm phát triển UniLife |

### Lịch sử thay đổi

| Phiên bản | Ngày | Mô tả thay đổi |
| :--- | :--- | :--- |
| 1.0 | 07/12/2026 | Ban hành bản đặc tả đầy đủ đầu tiên (Core Offline + Notion-inspired + Optional Firebase Sync) |

### Phê duyệt

| Vai trò | Họ tên | Ngày | Ý kiến |
| :--- | :--- | :--- | :--- |
| Giảng viên hướng dẫn | | | |
| Trưởng nhóm dự án | | | |
| Đại diện kiểm thử (QA) | | | |

---

## MỤC LỤC

1. [Giới thiệu](#1-giới-thiệu)
   - [1.1 Mục đích](#11-mục-đích)
   - [1.2 Đối tượng đọc tài liệu](#12-đối-tượng-đọc-tài-liệu)
   - [1.3 Mục đích sử dụng tài liệu](#13-mục-đích-sử-dụng-tài-liệu)
   - [1.4 Phạm vi sản phẩm](#14-phạm-vi-sản-phẩm)
   - [1.5 Định nghĩa và từ viết tắt](#15-định-nghĩa-và-từ-viết-tắt)
2. [Mô tả tổng quan](#2-mô-tả-tổng-quan)
   - [2.1 Nhu cầu người dùng](#21-nhu-cầu-người-dùng)
   - [2.2 Giả định và phụ thuộc](#22-giả-định-và-phụ-thuộc)
3. [Tính năng hệ thống và yêu cầu](#3-tính-năng-hệ-thống-và-yêu-cầu)
   - [3.1 Yêu cầu chức năng](#31-yêu-cầu-chức-năng)
   - [3.2 Yêu cầu giao diện bên ngoài](#32-yêu-cầu-giao-diện-bên-ngoài)
   - [3.3 Yêu cầu phi chức năng](#33-yêu-cầu-phi-chức-năng)
   - [3.4 Đặc tính hệ thống](#34-đặc-tính-hệ-thống)
4. [Yêu cầu khác](#4-yêu-cầu-khác)
   - [4.1 Yêu cầu cơ sở dữ liệu](#41-yêu-cầu-cơ-sở-dữ-liệu)
   - [4.2 Yêu cầu pháp lý và quy định](#42-yêu-cầu-pháp-lý-và-quy-định)
   - [4.3 Quốc tế hóa và bản địa hóa](#43-quốc-tế-hóa-và-bản-địa-hóa)
   - [4.4 Quản lý rủi ro (Ma trận FMEA)](#44-quản-lý-rủi-ro-ma-trận-fmea)
5. [Phụ lục](#5-phụ-lục)
   - [5.1 Bảng thuật ngữ nghiệp vụ](#51-bảng-thuật-ngữ-nghiệp-vụ)
   - [5.2 Use case và sơ đồ](#52-use-case-và-sơ-đồ)
   - [5.3 Danh sách nội dung chưa xác định (TBD)](#53-danh-sách-nội-dung-chưa-xác-định-tbd)

---

## 1. Giới thiệu

### 1.1 Mục đích
Sinh viên đại học, cao đẳng thường phải quản lý lịch học, hạn nộp bài tập (deadline), điểm số học kỳ và ghi chú bài giảng trên nhiều công cụ rời rạc (ảnh chụp màn hình, giấy nhớ, bảng tính, nhiều ứng dụng khác nhau). Cách quản lý phân mảnh này dẫn đến tình trạng quên lịch học, trễ hạn nộp bài, khó theo dõi tiến độ GPA và mất thời gian tìm lại tài liệu ôn thi. Ứng dụng **UniLife** được xây dựng nhằm hợp nhất toàn bộ nhu cầu quản lý học tập hằng ngày trên một ứng dụng Android duy nhất, hoạt động mượt mà ngay cả khi không có Internet và cho phép đồng bộ đa thiết bị khi cần thiết.

### 1.2 Đối tượng đọc tài liệu

| Đối tượng | Cách sử dụng tài liệu |
| :--- | :--- |
| **Giảng viên hướng dẫn / chấm đồ án** | Đánh giá tính đầy đủ, khả thi của phạm vi sản phẩm, kiến trúc kỹ thuật và tiêu chí nghiệm thu. |
| **Trưởng nhóm dự án** | Lập kế hoạch phân rã công việc (GitHub Issues/Milestones), ước lượng tiến độ và kiểm soát thay đổi phạm vi. |
| **Nhóm phát triển (Android Dev)** | Thiết kế giao diện XML, lớp Java, cơ sở dữ liệu SQLite và tầng đồng bộ Firebase theo đúng mã yêu cầu. |
| **Nhóm kiểm thử (QA)** | Xây dựng bộ ca kiểm thử (Test Cases) trực tiếp từ các kịch bản Gherkin, quy tắc nghiệp vụ và ngưỡng NFR. |
| **AI Agent (Antigravity)** | Đọc làm nguồn chân lý duy nhất (Single Source of Truth) để sinh mã nguồn, kiểm tra lỗi và đối chiếu kiến trúc. |

### 1.3 Mục đích sử dụng tài liệu
Tài liệu là căn cứ duy nhất về yêu cầu của phiên bản 1.0. Mọi yêu cầu đều được đánh mã định danh (`FR`, `NFR`, `BR`, `MH`, `SF`, `DB`, `LG`, `TBD`) để truy vết xuyên suốt từ đặc tả đến thiết kế, mã nguồn và kiểm thử. Sau khi được phê duyệt, mọi thay đổi phạm vi hoặc quy tắc nghiệp vụ phải được nhóm thống nhất, cập nhật số phiên bản và ghi nhận vào bảng *Lịch sử thay đổi*.

### 1.4 Phạm vi sản phẩm
Phiên bản 1.0 chạy trên thiết bị Android (Java + XML), hướng tới người dùng cá nhân là sinh viên.

* **Trong phạm vi (In-Scope):**
  * **Phân hệ lõi Offline (Core):** Trang chủ tổng hợp (Dashboard), Quản lý lịch học theo tuần, Quản lý Deadline/Bài tập, Tính điểm GPA (hệ 10 và hệ 4), Quản lý ghi chú học tập. Toàn bộ dữ liệu lưu cục bộ trong SQLite, không yêu cầu đăng nhập hay kết nối mạng.
  * **Phân hệ nâng cao phong cách Notion (Offline):** Liên kết Deadline và Ghi chú theo môn học; Ghi chú hỗ trợ danh sách kiểm tra (Checklist block), mẫu ghi chú nhanh (Quick Templates), ghim ghi chú (Pin), gán màu nền thẻ pastel và gắn thẻ môn học (Tag); Lọc Deadline theo trạng thái, mức độ ưu tiên và môn học.
  * **Phân hệ phụ trợ đồng bộ đám mây (Optional Firebase Sync):** Đăng nhập/đăng xuất tài khoản bằng Firebase Authentication; sao lưu (push) và tải về/hợp nhất (pull/sync) dữ liệu giữa SQLite cục bộ và Cloud Firestore khi chuyển đổi thiết bị.
* **Ngoài phạm vi (Out-of-Scope):**
  * Quản lý tài chính/chi tiêu cá nhân.
  * Thông báo đẩy (Push Notification / AlarmManager chạy nền khi ứng dụng đóng hoàn toàn) ở bản 1.0.
  * Đồng soạn thảo thời gian thực (real-time collaborative editing) giữa nhiều người dùng, nhúng tệp PDF/video lớn hoặc chia sẻ công khai trang ghi chú.
  * Phiên bản iOS hoặc ứng dụng Web.

* **Mục tiêu nghiệp vụ đo đếm được:**
  * Sinh viên xem được lịch học tiếp theo và 3 bài tập sắp đến hạn trong vòng dưới 2 giây ngay khi mở ứng dụng.
  * Thời gian thêm mới một môn học, deadline hoặc ghi chú có mẫu sẵn dưới 30 giây.
  * 100% điểm GPA hệ 4 và điểm trung bình hệ 10 được tính tự động, chính xác theo trọng số tín chỉ.
  * 100% thao tác CRUD hoạt động ổn định khi thiết bị bật chế độ máy bay (Offline), và đồng bộ thành công toàn bộ 5 bảng dữ liệu sang thiết bị Android thứ hai trong dưới 10 giây khi có mạng.

### 1.5 Định nghĩa và từ viết tắt

| Từ viết tắt | Ý nghĩa |
| :--- | :--- |
| **SRS** | Software Requirements Specification — Đặc tả yêu cầu phần mềm |
| **FR** | Functional Requirement — Yêu cầu chức năng |
| **NFR** | Non-Functional Requirement — Yêu cầu phi chức năng |
| **BR** | Business Rule — Quy tắc nghiệp vụ |
| **SF** | System Feature — Đặc tính hệ thống dùng chung |
| **MH** | Màn hình giao diện người dùng |
| **EARS** | Easy Approach to Requirements Syntax — Mẫu viết yêu cầu *"Khi [sự kiện], hệ thống phải [phản hồi]"* |
| **Gherkin** | Ngôn ngữ mô tả kịch bản `Given – When – Then` làm tiêu chí chấp nhận |
| **MoSCoW** | Phương pháp xếp ưu tiên: `Must` (bắt buộc), `Should` (nên có), `Could` (có thể), `Won't` (chưa làm) |
| **CSDL** | Cơ sở dữ liệu |
| **PK, FK** | Primary Key (Khóa chính), Foreign Key (Khóa ngoại) |
| **UUID** | Universally Unique Identifier — Chuỗi định danh duy nhất toàn cục phục vụ đồng bộ đa thiết bị |
| **CRUD** | Create, Read, Update, Delete — Thêm, Xem, Sửa, Xóa dữ liệu |
| **GPA** | Grade Point Average — Điểm trung bình tích lũy có trọng số tín chỉ |
| **FMEA** | Failure Mode and Effects Analysis — Phân tích chế độ lỗi và ảnh hưởng |
| **RPN** | Risk Priority Number — Chỉ số ưu tiên rủi ro ($RPN = S \times O \times D$) |
| **TBD** | To Be Determined — Nội dung cần xác định và chốt trước khi phát hành |

---

## 2. Mô tả tổng quan

### 2.1 Nhu cầu người dùng

| Nhóm | Loại | Vai trò | Vấn đề cần giải quyết |
| :--- | :--- | :--- | :--- |
| **Sinh viên (Chế độ Offline)** | Người dùng chính | Quản lý lịch học, bài tập, điểm số và ghi chú hằng ngày trên điện thoại cá nhân | Quên phòng học/giờ học, trễ deadline, phải tính GPA thủ công, ghi chú bài giảng bị phân tán và khó tìm khi ôn thi. |
| **Sinh viên (Chế độ Đồng bộ)** | Người dùng mở rộng | Sử dụng UniLife trên nhiều thiết bị Android hoặc đổi điện thoại mới | Lo ngại mất toàn bộ dữ liệu học tập khi đổi máy, gỡ cài đặt ứng dụng hoặc hỏng điện thoại. |
| **Giảng viên hướng dẫn / chấm thi** | Bên đánh giá | Kiểm tra kiến trúc Android Native, thao tác SQLite, giao diện XML và khả năng vận hành thực tế | Cần đánh giá rõ ứng dụng tuân thủ đúng công nghệ môn học, dữ liệu bền vững và xử lý tốt các trường hợp biên. |

### 2.2 Giả định và phụ thuộc

#### Giả định
1. Ngày và giờ hệ thống được tính theo múi giờ Việt Nam (`UTC+7`).
2. Ứng dụng mặc định khởi chạy ở chế độ Khách (Offline) không yêu cầu đăng nhập. Người dùng chỉ cần kết nối Internet khi chủ động đăng nhập hoặc thực hiện đồng bộ Firebase.
3. Mỗi tài khoản Firebase tương ứng với dữ liệu học tập của một sinh viên duy nhất (không có tính năng chia sẻ dữ liệu giữa hai tài khoản khác nhau).
4. Bảng quy đổi điểm hệ 10 sang hệ 4 sử dụng thang tín chỉ đại học phổ biến tại Việt Nam (có thể tùy chỉnh tại `TBD-01`).

#### Phụ thuộc

| Thành phần | Phiên bản / Ghi chú |
| :--- | :--- |
| **Ngôn ngữ & Giao diện** | Java (JDK 11/17 tương thích Android Gradle Plugin), Android XML Views |
| **Android SDK** | `minSdk 24` (Android 7.0) trở lên, `targetSdk 34` hoặc mới nhất |
| **Công cụ phát triển** | Android Studio (phiên bản ổn định hiện hành), Gradle |
| **Cơ sở dữ liệu cục bộ** | SQLite thông qua `android.database.sqlite.SQLiteOpenHelper` |
| **Thành phần UI lõi** | `Activity`, `Intent`, `Menu`, `ListView`, `CustomAdapter` (`ViewHolder`), `DatePickerDialog`, `TimePickerDialog`, `AlertDialog`, `SearchView` |
| **Dịch vụ đám mây (Phụ trợ)** | Firebase Authentication & Cloud Firestore SDK (chỉ kích hoạt khi người dùng sử dụng FR-08) |

---

## 3. Tính năng hệ thống và yêu cầu

### 3.1 Yêu cầu chức năng
Hệ thống gồm **8 yêu cầu chức năng** chính. Mỗi yêu cầu được viết theo cú pháp **EARS** và đính kèm kịch bản **Gherkin** làm tiêu chí chấp nhận.

| Mã | Yêu cầu | Ưu tiên | Quy tắc nghiệp vụ | Màn hình |
| :--- | :--- | :---: | :--- | :--- |
| **FR-01** | Trang chủ tổng hợp (Dashboard) | Must | BR-03, BR-04 | MH-01 |
| **FR-02** | Quản lý lịch học theo tuần | Must | BR-05, BR-07 | MH-02 |
| **FR-03** | Quản lý Deadline và nhiệm vụ học tập | Must | BR-04, BR-07 | MH-03 |
| **FR-04** | Tính điểm và theo dõi GPA | Must | BR-01, BR-02, BR-07 | MH-04 |
| **FR-05** | Quản lý ghi chú phong cách Notion | Must | BR-06, BR-07 | MH-05, MH-06 |
| **FR-06** | Quản lý khối Checklist trong ghi chú | Should | BR-06, BR-07 | MH-06 |
| **FR-07** | Liên kết không gian học tập theo Môn học | Should | BR-05, BR-06 | MH-02, MH-03, MH-05 |
| **FR-08** | Tài khoản và Đồng bộ đám mây Firebase | Should | BR-07, BR-08 | MH-07, MH-08 |

---

#### FR-01 – Trang chủ tổng hợp (Dashboard)
*Ưu tiên: Must.* Cung cấp cái nhìn tổng quan về buổi học gần nhất, các bài tập sắp đến hạn, ghi chú đã ghim và lối tắt tới 4 tiện ích học tập.

* **FR-01.1:** Khi người dùng mở ứng dụng hoặc quay lại Trang chủ, hệ thống phải truy vấn SQLite và hiển thị thẻ *"Lịch học tiếp theo"* theo đúng BR-03.
* **FR-01.2:** Khi người dùng ở Trang chủ, hệ thống phải hiển thị tối đa 3 bài tập chưa hoàn thành có hạn nộp gần nhất theo BR-04 và danh sách ghi chú đang được ghim (`is_pinned = 1`).
* **FR-01.3:** Khi người dùng chưa có dữ liệu lịch học hoặc bài tập, hệ thống phải hiển thị trạng thái trống kèm thông điệp hướng dẫn thay vì để trống màn hình hoặc gây lỗi.
* **FR-01.4:** Khi người dùng chạm vào một trong 4 thẻ tiện ích (`Lịch học`, `Deadline`, `Tính điểm`, `Ghi chú`) hoặc biểu tượng đồng bộ, hệ thống phải mở đúng màn hình tương ứng qua `Intent`.

```gherkin
Feature: Trang chủ tổng hợp (Dashboard)
  Scenario: Hiển thị lịch học tiếp theo trong ngày
    Given hôm nay là Thứ sáu và hiện tại là 08:30
    And trong CSDL có môn "Lập trình Android" vào Thứ sáu từ 09:00 đến 11:00 tại "Phòng 606"
    When người dùng mở màn hình Trang chủ
    Then thẻ "Lịch học tiếp theo" hiển thị "Lập trình Android", "09:00 – 11:00" và "Phòng 606"

  Scenario: Hiển thị tối đa 3 bài tập sắp đến hạn
    Given trong CSDL có 4 bài tập trạng thái "TODO" với hạn nộp lần lượt là 08/12/2026, 10/12/2026, 12/12/2026 và 15/12/2026
    And có 1 bài tập trạng thái "DONE" hạn nộp 07/12/2026
    When người dùng mở màn hình Trang chủ
    Then khu vực "Bài tập sắp đến hạn" hiển thị đúng 3 bài tập theo thứ tự hạn nộp 08/12/2026, 10/12/2026 và 12/12/2026
    And không hiển thị bài tập đã hoàn thành

  Scenario: Trang chủ khi chưa có dữ liệu
    Given CSDL chưa có lịch học và chưa có bài tập nào
    When người dùng mở màn hình Trang chủ
    Then thẻ lịch học hiển thị "Chưa có lịch học nào" và khu vực bài tập hiển thị "Không có bài tập sắp đến hạn"
```

---

#### FR-02 – Quản lý lịch học theo tuần
*Ưu tiên: Must.* Cho phép sinh viên xem thời khóa biểu theo từng ngày trong tuần (T2–CN) và thêm, sửa, xóa môn học.

* **FR-02.1:** Khi người dùng chọn một thứ trong tuần (`T2` đến `CN`), hệ thống phải hiển thị danh sách môn học của thứ đó trên `ListView`, sắp xếp theo giờ bắt đầu tăng dần.
* **FR-02.2:** Khi người dùng gửi biểu mẫu thêm hoặc sửa môn học hợp lệ (có tên môn, thứ hợp lệ, `end_time > start_time` theo BR-05), hệ thống phải lưu vào bảng `schedules` với `sync_status = 'PENDING'` và cập nhật ngay danh sách.
* **FR-02.3:** Khi người dùng bỏ trống tên môn học hoặc chọn giờ kết thúc nhỏ hơn hoặc bằng giờ bắt đầu, hệ thống phải từ chối lưu và hiển thị thông báo lỗi cạnh ô tương ứng.
* **FR-02.4:** Khi người dùng chọn xóa một môn học, hệ thống phải hiển thị `AlertDialog` xác nhận; nếu người dùng xác nhận, hệ thống phải thực hiện xóa mềm (`is_deleted = 1`) theo BR-07.

```gherkin
Feature: Quản lý lịch học
  Scenario: Thêm môn học hợp lệ
    Given người dùng đang ở màn hình Lịch học và chọn "Thứ sáu"
    When người dùng thêm môn "Xác suất thống kê", Thứ sáu, giờ "13:00" đến "15:00", phòng "P.302", giảng viên "Trần Thị B"
    Then danh sách lịch học Thứ sáu hiển thị môn "Xác suất thống kê" với khung giờ "13:00 – 15:00"

  Scenario: Giờ kết thúc không hợp lệ
    When người dùng thêm môn "Lập trình Android" với giờ bắt đầu "11:00" và giờ kết thúc "09:00"
    Then hệ thống từ chối lưu và báo "Giờ kết thúc phải sau giờ bắt đầu"

  Scenario: Xóa môn học có xác nhận
    Given Thứ sáu đang có môn "Xác suất thống kê"
    When người dùng chọn xóa môn này và bấm "Xác nhận" trên AlertDialog
    Then môn "Xác suất thống kê" không còn xuất hiện trong danh sách Thứ sáu
```

---

#### FR-03 – Quản lý Deadline và nhiệm vụ học tập
*Ưu tiên: Must.* Cho phép sinh viên thêm, sửa, xóa bài tập, đánh dấu hoàn thành trực tiếp và lọc theo nhiều góc nhìn (trạng thái, mức độ ưu tiên, môn học).

* **FR-03.1:** Khi người dùng tạo hoặc sửa bài tập hợp lệ (có tiêu đề và hạn nộp chọn qua `DatePicker`), hệ thống phải lưu vào bảng `deadlines` với định dạng ngày `yyyy-MM-dd` và trạng thái mặc định `TODO`.
* **FR-03.2:** Khi người dùng chọn bộ lọc trạng thái (`Tất cả`, `Chưa xong`, `Đang làm`, `Đã xong`) hoặc lọc theo độ ưu tiên (`Cao`, `Trung bình`, `Thấp`), hệ thống phải cập nhật `ListView` chỉ hiển thị các bản ghi thỏa điều kiện, sắp xếp theo hạn nộp tăng dần.
* **FR-03.3:** Khi người dùng tích vào ô hoàn thành trên một dòng bài tập, hệ thống phải chuyển trạng thái sang `DONE`, cập nhật `updated_at` và `sync_status = 'PENDING'` theo BR-07.
* **FR-03.4:** Khi người dùng yêu cầu xóa bài tập, hệ thống phải hiển thị `AlertDialog` xác nhận trước khi cập nhật `is_deleted = 1`.

```gherkin
Feature: Quản lý Deadline
  Scenario: Thêm bài tập mới hợp lệ
    When người dùng thêm bài tập "Báo cáo Android", môn "Lập trình Android", hạn nộp "15/12/2026", ưu tiên "Cao"
    Then bài tập xuất hiện trong danh sách với trạng thái "Chưa xong" và nhãn ưu tiên "Cao"

  Scenario: Lọc bài tập theo trạng thái
    Given CSDL có 2 bài tập trạng thái "TODO" và 1 bài tập trạng thái "DONE"
    When người dùng chọn tab lọc "Chưa xong"
    Then danh sách chỉ hiển thị đúng 2 bài tập có trạng thái "TODO"

  Scenario: Đánh dấu hoàn thành nhanh
    Given bài tập "Bài tập xác suất" đang ở trạng thái "TODO"
    When người dùng tích chọn checkbox hoàn thành của bài tập đó
    Then trạng thái bài tập đổi thành "Đã xong" và được lưu bền vững trong SQLite
```

---

#### FR-04 – Tính điểm và theo dõi GPA
*Ưu tiên: Must.* Cho phép sinh viên nhập điểm tổng kết hệ 10 và số tín chỉ theo từng học kỳ, tự động quy đổi sang hệ 4, điểm chữ và tính GPA có trọng số.

* **FR-04.1:** Khi người dùng thêm hoặc sửa điểm môn học hợp lệ (tên môn không trống, số tín chỉ nguyên dương $\ge 1$, điểm hệ 10 trong khoảng $[0.0, 10.0]$), hệ thống phải lưu vào bảng `grades` và tính lại GPA học kỳ theo BR-01 và BR-02.
* **FR-04.2:** Khi người dùng nhập điểm hệ 10 nhỏ hơn `0` hoặc lớn hơn `10`, hoặc số tín chỉ nhỏ hơn `1`, hệ thống phải từ chối lưu và hiển thị lỗi cạnh ô nhập liệu.
* **FR-04.3:** Khi người dùng chọn lọc theo học kỳ (hoặc `Tất cả học kỳ`), hệ thống phải tính và hiển thị đúng **GPA hệ 4**, **Điểm trung bình hệ 10** và **Tổng số tín chỉ** của phạm vi đã chọn.
* **FR-04.4:** Khi người dùng xóa một bản ghi điểm và xác nhận qua `AlertDialog`, hệ thống phải xóa mềm bản ghi và cập nhật lại thẻ tổng kết GPA ngay lập tức.

```gherkin
Feature: Tính điểm và theo dõi GPA
  Scenario Outline: Quy đổi điểm hệ 10 sang điểm chữ và hệ 4
    When người dùng thêm môn "Môn thử nghiệm" với 3 tín chỉ và điểm hệ 10 là <diem_10>
    Then dòng môn học hiển thị điểm chữ "<diem_chu>" và điểm hệ 4 là <diem_4>
    Examples:
      | diem_10 | diem_chu | diem_4 |
      | 9.0     | A        | 4.0    |
      | 8.2     | B+       | 3.5    |
      | 7.5     | B        | 3.0    |
      | 6.5     | C+       | 2.5    |
      | 5.5     | C        | 2.0    |
      | 5.0     | D+       | 1.5    |
      | 4.0     | D        | 1.0    |
      | 3.5     | F        | 0.0    |

  Scenario: Tính GPA có trọng số tín chỉ
    Given chưa có điểm môn nào trong "HK1 2026-2027"
    When người dùng thêm môn "Lập trình Android" (3 tín chỉ, điểm 9.0 -> hệ 4 là 4.0)
    And thêm môn "Xác suất thống kê" (2 tín chỉ, điểm 7.5 -> hệ 4 là 3.0)
    Then tổng số tín chỉ hiển thị là 5
    And GPA hệ 4 hiển thị là "3.60"
    And điểm trung bình hệ 10 hiển thị là "8.40"

  Scenario: Điểm nhập ngoài khoảng hợp lệ
    When người dùng nhập điểm hệ 10 là "10.5" và bấm Lưu
    Then hệ thống báo "Điểm hệ 10 phải từ 0.0 đến 10.0" và không lưu dữ liệu
```

---

#### FR-05 – Quản lý ghi chú phong cách Notion
*Ưu tiên: Must.* Cung cấp không gian lưu trữ ghi chú có tiêu đề, nội dung, màu thẻ pastel, gắn thẻ môn học, ghim lên đầu, chọn mẫu nhanh (Quick Templates) và tìm kiếm tức thời.

* **FR-05.1:** Khi người dùng bấm `+ Tạo ghi chú`, hệ thống phải cho phép chọn mẫu khởi tạo nhanh (*Ghi chú trống*, *Ghi chép bài giảng*, *Tổng ôn thi*, *Họp nhóm*) và tự động điền khung nội dung tương ứng vào màn hình soạn thảo.
* **FR-05.2:** Khi người dùng lưu ghi chú có tiêu đề không rỗng, hệ thống phải lưu vào bảng `notes` kèm thẻ môn học, màu nền thẻ và trạng thái ghim, đồng thời sắp xếp các ghi chú đã ghim (`is_pinned = 1`) lên đầu danh sách theo BR-06.
* **FR-05.3:** Khi người dùng nhập từ khóa vào `SearchView`, hệ thống phải lọc danh sách ghi chú có tiêu đề, nội dung hoặc thẻ môn học chứa từ khóa (không phân biệt hoa thường).
* **FR-05.4:** Khi người dùng xóa ghi chú và xác nhận trên `AlertDialog`, hệ thống phải xóa mềm ghi chú đó cùng toàn bộ các mục checklist trực thuộc.

```gherkin
Feature: Quản lý ghi chú phong cách Notion
  Scenario: Tạo ghi chú từ mẫu nhanh "Ghi chép bài giảng"
    When người dùng chọn "+ Tạo ghi chú" và chọn mẫu "Ghi chép bài giảng"
    Then màn hình soạn thảo tự động điền sẵn khung "1. Mục tiêu bài học / 2. Ý chính / 3. Câu hỏi cần hỏi"

  Scenario: Ghim ghi chú lên đầu danh sách
    Given danh sách có ghi chú A (tạo lúc 09:00, chưa ghim) và ghi chú B (tạo lúc 08:00, chưa ghim)
    When người dùng bật trạng thái "Ghim" cho ghi chú B
    Then ghi chú B hiển thị ở vị trí đầu tiên trên danh sách Ghi chú và xuất hiện ở Trang chủ

  Scenario: Tìm kiếm ghi chú không phân biệt hoa thường
    Given có ghi chú tiêu đề "Ôn tập SQLite Android"
    When người dùng nhập "sqlite" vào ô tìm kiếm
    Then danh sách kết quả hiển thị ghi chú "Ôn tập SQLite Android"
```

---

#### FR-06 – Quản lý khối Checklist trong ghi chú
*Ưu tiên: Should.* Cho phép sinh viên thêm danh sách đầu việc nhỏ (to-do block) ngay bên trong một ghi chú chi tiết giống Notion.

* **FR-06.1:** Khi người dùng thêm một mục đầu việc trong màn hình chi tiết ghi chú (`MH-06`), hệ thống phải lưu bản ghi vào bảng `note_checklists` liên kết qua `note_sync_id` và hiển thị ngay trong danh sách checklist.
* **FR-06.2:** Khi người dùng tích chọn hoặc bỏ chọn một mục checklist, hệ thống phải cập nhật `is_checked`, `updated_at` và `sync_status = 'PENDING'` ngay lập tức.
* **FR-06.3:** Khi hiển thị thẻ ghi chú ở màn hình danh sách (`MH-05`), hệ thống phải hiển thị tóm tắt tiến độ checklist (ví dụ: `2/4 việc xong`) nếu ghi chú có ít nhất 1 mục checklist.

```gherkin
Feature: Khối Checklist trong ghi chú
  Scenario: Thêm và đánh dấu hoàn thành checklist
    Given người dùng đang mở ghi chú "Bài tập nhóm" chưa có checklist nào
    When người dùng thêm 2 mục "Làm slide" và "Viết báo cáo"
    And tích chọn hoàn thành mục "Làm slide"
    Then khi quay lại màn hình danh sách Ghi chú, thẻ "Bài tập nhóm" hiển thị tiến độ "1/2 việc xong"
```

---

#### FR-07 – Liên kết không gian học tập theo Môn học
*Ưu tiên: Should.* Mang lại trải nghiệm kết nối dữ liệu theo môn học (Subject Hub) kiểu Notion ngay trên môi trường offline.

* **FR-07.1:** Khi người dùng mở màn hình thêm/sửa Deadline hoặc Ghi chú, hệ thống phải gợi ý danh sách tên môn học đã tồn tại trong bảng `schedules` để người dùng chọn nhanh (hoặc cho phép nhập tên môn mới).
* **FR-07.2:** Khi người dùng chạm vào một môn học trên màn hình Lịch học (`MH-02`), hệ thống phải hiển thị hộp thoại/màn hình tổng quan môn học liệt kê các Deadline chưa xong và các Ghi chú đang gắn với tên môn học đó.

```gherkin
Feature: Liên kết dữ liệu theo Môn học
  Scenario: Xem nhanh Deadline và Ghi chú từ Lịch học
    Given có môn học "Lập trình Android" trong Lịch học
    And có 1 bài tập "Báo cáo Android" và 1 ghi chú "Ôn ListView" đều gắn môn "Lập trình Android"
    When người dùng chạm vào thẻ môn "Lập trình Android" ở màn hình Lịch học
    Then hệ thống hiển thị cả "Báo cáo Android" và "Ôn ListView" trong khung tổng quan môn học
```

---

#### FR-08 – Tài khoản và Đồng bộ đám mây Firebase
*Ưu tiên: Should (Tính năng phụ trợ).* Cho phép người dùng tùy chọn đăng nhập tài khoản để sao lưu dữ liệu SQLite lên Cloud Firestore và tải về đồng bộ trên thiết bị Android khác.

* **FR-08.1:** Khi người dùng chưa đăng nhập, hệ thống phải giữ nguyên toàn bộ chức năng offline (FR-01 đến FR-07) hoạt động bình thường mà không chặn màn hình.
* **FR-08.2:** Khi người dùng nhập email và mật khẩu hợp lệ (hoặc chọn đăng nhập Google) trên màn hình `MH-07` khi có Internet, hệ thống phải xác thực qua Firebase Authentication và lưu phiên đăng nhập.
* **FR-08.3:** Khi người dùng đã đăng nhập bấm nút `"Đồng bộ ngay"` trên `MH-08`, hệ thống phải đẩy toàn bộ bản ghi `sync_status = 'PENDING'` ở 5 bảng lên Cloud Firestore dưới nhánh `users/{uid}/...`, đồng thời tải về các bản ghi mới hơn từ Firestore để hợp nhất vào SQLite theo quy tắc BR-08.
* **FR-08.4:** Khi thiết bị không có kết nối Internet mà người dùng bấm `"Đồng bộ ngay"`, hệ thống không được crash, phải hiển thị thông báo `"Không có kết nối mạng, dữ liệu vẫn được lưu an toàn trên máy"` và giữ nguyên trạng thái `PENDING`.
* **FR-08.5:** Khi người dùng bấm `"Đăng xuất"` trong khi vẫn còn bản ghi `PENDING`, hệ thống phải hiển thị `AlertDialog` cảnh báo dữ liệu chưa đồng bộ trước khi đăng xuất.

```gherkin
Feature: Tài khoản và Đồng bộ Firebase
  Scenario: Đồng bộ dữ liệu sang thiết bị mới
    Given người dùng đã đồng bộ 2 môn học và 1 ghi chú từ Thiết bị A lên tài khoản "sv01@example.com"
    When người dùng cài đặt UniLife trên Thiết bị B, đăng nhập "sv01@example.com" và bấm "Đồng bộ ngay"
    Then SQLite trên Thiết bị B có đầy đủ 2 môn học và 1 ghi chú đó

  Scenario: Bấm đồng bộ khi đang bật chế độ máy bay
    Given người dùng đã đăng nhập tài khoản "sv01@example.com"
    And thiết bị đang mất kết nối Internet
    When người dùng bấm "Đồng bộ ngay"
    Then ứng dụng không bị thoát đột ngột và hiển thị thông báo "Không có kết nối mạng, dữ liệu vẫn được lưu an toàn trên máy"
```

---

### 3.2 Yêu cầu giao diện bên ngoài

#### 3.2.1 Giao diện người dùng
Giao diện tiếng Việt theo phong cách hiện đại, bo góc mềm, tông màu chủ đạo tím-xanh (`#5B4BDB`) kết hợp nền sáng (`#F8F9FA`). Bốn màn hình chính dùng chung thanh điều hướng dưới cùng (`layout_bottom_nav.xml`) gồm 4 tab: `Trang chủ · Lịch học · Bài tập · Ghi chú`. Chuyển tab sử dụng `Intent.FLAG_ACTIVITY_REORDER_TO_FRONT` để tránh chồng chất Activity trong Back Stack.

| Mã | Màn hình | Yêu cầu liên quan | Thành phần chính |
| :--- | :--- | :--- | :--- |
| **MH-01** | Trang chủ (`MainActivity`) | FR-01 | Thẻ Lịch học tiếp theo, lưới 4 tiện ích, danh sách 3 Deadline gần nhất, Ghi chú đã ghim, nút Đồng bộ, Bottom Nav |
| **MH-02** | Lịch học (`ScheduleActivity`) | FR-02, FR-07 | Thanh chọn thứ (T2–CN), `ListView` môn học, nút `+ Thêm môn học`, Dialog thêm/sửa và xem tổng quan môn |
| **MH-03** | Deadline (`DeadlineActivity`) | FR-03, FR-07 | Chip/Tab lọc trạng thái, `Menu` lọc ưu tiên/môn học, `ListView` có checkbox nhanh, nút `+ Thêm bài tập` |
| **MH-04** | Tính điểm (`GpaActivity`) | FR-04 | Thẻ tổng kết GPA hệ 4 / hệ 10 / tổng tín chỉ, Spinner chọn học kỳ, `ListView` điểm môn, nút `+ Thêm điểm môn học` |
| **MH-05** | Danh sách Ghi chú (`NoteActivity`) | FR-05, FR-07 | `SearchView` tìm kiếm, `ListView` thẻ ghi chú màu pastel (có icon ghim & tiến độ checklist), nút `+ Tạo ghi chú` |
| **MH-06** | Chi tiết Ghi chú (`NoteDetailActivity`) | FR-05, FR-06 | Ô tiêu đề, chọn môn học, chọn màu thẻ, nút Ghim, ô nội dung, khu vực thêm/tích Checklist, nút Lưu & Xóa |
| **MH-07** | Đăng nhập / Đăng ký (`AuthActivity`) | FR-08 | Ô Email, ô Mật khẩu, nút Đăng nhập, nút Đăng ký, nút Tiếp tục chế độ Offline |
| **MH-08** | Cài đặt & Đồng bộ (`SyncActivity`) | FR-08 | Thông tin tài khoản đang đăng nhập, mốc thời gian đồng bộ gần nhất, công tắc Tự động đồng bộ, nút `Đồng bộ ngay`, nút Đăng xuất |

#### 3.2.2 Giao diện phần cứng
* Thiết bị điện thoại hoặc máy ảo Android có màn hình từ `4.7 inch` trở lên (độ phân giải tối thiểu `720 x 1280 px`).
* RAM tối thiểu `2 GB`, dung lượng bộ nhớ trống tối thiểu `50 MB`.
* Hỗ trợ nhập liệu bằng bàn phím ảo cảm ứng (tự cuộn màn hình không che nút Lưu khi bàn phím bật với `adjustResize`).

#### 3.2.3 Giao diện phần mềm
* Hệ điều hành Android `7.0 (API 24)` đến `Android 15 (API 35)`.
* Truy cập cơ sở dữ liệu cục bộ thông qua lớp `UniLifeDbHelper` kế thừa `SQLiteOpenHelper`.
* Tích hợp thư viện `firebase-auth` và `firebase-firestore` qua Gradle (chỉ khởi tạo luồng mạng khi người dùng kích hoạt FR-08).

#### 3.2.4 Giao diện truyền thông
* Toàn bộ chức năng từ FR-01 đến FR-07 không phát sinh bất kỳ lưu lượng mạng nào.
* Khi thực hiện FR-08, ứng dụng giao tiếp với máy chủ Google Firebase thông qua giao thức mã hóa **HTTPS / TLS 1.2+**.

---

### 3.3 Yêu cầu phi chức năng

#### 3.3.1 Hiệu năng

| Mã | Yêu cầu | Cách kiểm chứng |
| :--- | :--- | :--- |
| **NFR-01** | Thời gian khởi động lạnh (cold start) và hiển thị Trang chủ dưới 2 giây | Đo bằng Android Studio Profiler trên máy ảo cấu hình tiêu chuẩn (3 lần lấy trung bình) |
| **NFR-02** | Tải danh sách `ListView` và tìm kiếm ghi chú phản hồi dưới 500 ms với 1.000 bản ghi | Sinh 1.000 bản ghi mẫu trong SQLite, đo thời gian truy vấn và render bằng `System.currentTimeMillis()` |
| **NFR-03** | Đồng bộ (Push + Pull) 200 bản ghi giữa SQLite và Firestore hoàn tất dưới 10 giây trên mạng Wi-Fi ổn định | Chạy kịch bản đồng bộ với 200 bản ghi mẫu và đo tổng thời gian đến khi hiện thông báo hoàn tất |

#### 3.3.2 An toàn dữ liệu

| Mã | Yêu cầu | Cách kiểm chứng |
| :--- | :--- | :--- |
| **NFR-04** | Dữ liệu trong SQLite còn nguyên vẹn 100% sau khi tắt cưỡng bức ứng dụng (Force Stop) hoặc khởi động lại thiết bị | Thêm dữ liệu ở cả 4 phân hệ, Force Stop ứng dụng, mở lại và đối chiếu |
| **NFR-05** | Thao tác đồng bộ hợp nhất dữ liệu (Pull) vào SQLite phải thực hiện trong một giao dịch (`beginTransaction` / `setTransactionSuccessful`); nếu lỗi giữa chừng thì rollback | Kiểm thử tích hợp giả lập ngoại lệ trong quá trình ghi hàng loạt |
| **NFR-06** | Mọi thao tác xóa dữ liệu (lịch học, deadline, điểm, ghi chú) đều phải có hộp thoại `AlertDialog` xác nhận | Kiểm thử thủ công trên toàn bộ 4 màn hình chức năng |

#### 3.3.3 Bảo mật

| Mã | Yêu cầu | Cách kiểm chứng |
| :--- | :--- | :--- |
| **NFR-07** | Mọi truy vấn SQLite có tham số người dùng (như tìm kiếm ghi chú) phải dùng tham số hóa (`selectionArgs = new String[]{...}`), không nối chuỗi SQL trực tiếp | Kiểm tra mã nguồn DAO và nhập thử `' OR 1=1 --` vào ô tìm kiếm ghi chú |
| **NFR-08** | Cloud Firestore phải cấu hình Security Rules đảm bảo tài khoản chỉ đọc/ghi được dữ liệu thuộc đúng `uid` của mình (`request.auth != null && request.auth.uid == userId`) | Kiểm thử trong Firebase Rules Playground bằng 2 `uid` khác nhau |
| **NFR-09** | Không lưu mật khẩu người dùng dưới dạng văn bản rõ trong SQLite hoặc `SharedPreferences` | Kiểm tra file dữ liệu ứng dụng qua Device File Explorer trong Android Studio |

#### 3.3.4 Thuộc tính chất lượng phần mềm

| Mã | Thuộc tính | Yêu cầu | Cách kiểm chứng |
| :--- | :--- | :--- | :--- |
| **NFR-10** | Dễ sử dụng | Sinh viên lần đầu dùng ứng dụng có thể tự thêm 1 môn học, 1 deadline và tính GPA trong dưới 3 phút không cần hướng dẫn | Thử nghiệm thực tế với 2 sinh viên ngoài nhóm phát triển |
| **NFR-11** | Tin cậy (Offline) | Ứng dụng không xảy ra lỗi dừng đột ngột (Crash / ANR) khi bật chế độ máy bay và thao tác toàn bộ chức năng FR-01 đến FR-07 | Bật chế độ máy bay, chạy trọn bộ kịch bản kiểm thử chức năng |
| **NFR-12** | Dễ bảo trì | Tách biệt rõ kiến trúc theo các package: `activity`, `adapter`, `database`, `model`, `sync`, `utils`; mọi `Adapter` phải áp dụng mẫu `ViewHolder` | Rà soát cấu trúc mã nguồn (Code Review) trước khi merge vào nhánh `main` |
| **NFR-13** | Tương thích | Giao diện không bị tràn chữ, chồng nút trên cả màn hình nhỏ (`5.0 inch`) và màn hình lớn (`6.7 inch`) | Chạy thử trên 2 máy ảo có kích thước màn hình khác nhau |

#### 3.3.5 Quy tắc nghiệp vụ

| Mã | Quy tắc | Trường hợp biên cần kiểm thử |
| :--- | :--- | :--- |
| **BR-01** | Quy đổi điểm hệ 10 sang điểm chữ và hệ 4: $8.5\text{–}10.0 \rightarrow \text{A (4.0)}$; $8.0\text{–}8.4 \rightarrow \text{B+ (3.5)}$; $7.0\text{–}7.9 \rightarrow \text{B (3.0)}$; $6.5\text{–}6.9 \rightarrow \text{C+ (2.5)}$; $5.5\text{–}6.4 \rightarrow \text{C (2.0)}$; $5.0\text{–}5.4 \rightarrow \text{D+ (1.5)}$; $4.0\text{–}4.9 \rightarrow \text{D (1.0)}$; $< 4.0 \rightarrow \text{F (0.0)}$ | Các điểm sát biên: `3.9`, `4.0`, `4.9`, `5.0`, `6.9`, `7.0`, `8.4`, `8.5`, `10.0` |
| **BR-02** | Công thức tính GPA có trọng số: $\text{GPA}_4 = \frac{\sum (\text{Điểm}_4 \times \text{Tín chỉ})}{\sum \text{Tín chỉ}}$, làm tròn 2 chữ số thập phân. Nếu tổng tín chỉ $= 0$ thì trả về `0.00` | Chưa có môn nào (0 tín chỉ); có 1 môn; có nhiều môn khác số tín chỉ |
| **BR-03** | Lịch học tiếp theo: tìm môn trong ngày hôm nay có `start_time > giờ hiện tại` gần nhất; nếu hôm nay hết tiết thì duyệt vòng tròn sang các thứ tiếp theo trong tuần để lấy tiết sớm nhất | Hôm nay còn tiết; hôm nay đã qua giờ học cuối; Chủ nhật vòng sang Thứ hai |
| **BR-04** | Bài tập sắp đến hạn trên Trang chủ: lọc `status != 'DONE'` và `is_deleted = 0`, sắp xếp `due_date ASC`, lấy tối đa 3 bản ghi | Có 0 bài; có 2 bài; có 5 bài chưa xong; có bài đã quá hạn |
| **BR-05** | Môn học hợp lệ phải có `day_of_week` từ `2` đến `8` (`8` = Chủ nhật) và `end_time > start_time` | `end_time == start_time`; `end_time < start_time`; giờ qua 12:00 |
| **BR-06** | Danh sách Ghi chú luôn sắp xếp theo `is_pinned DESC, updated_at DESC` | Nhiều ghi chú cùng ghim; bỏ ghim ghi chú cũ |
| **BR-07** | Mọi bản ghi tạo mới phải sinh `sync_id` dạng UUID; mọi thao tác sửa cập nhật `updated_at` hiện tại và `sync_status = 'PENDING'`; thao tác xóa thực hiện xóa mềm (`is_deleted = 1`) | Xóa một bản ghi rồi kiểm tra trong Database Inspector vẫn còn dòng với `is_deleted = 1` |
| **BR-08** | Giải quyết xung đột đồng bộ theo nguyên tắc **Last-Write-Wins**: với cùng một `sync_id`, bản ghi có `updated_at` lớn hơn sẽ ghi đè bản ghi cũ hơn | Sửa cùng 1 ghi chú trên 2 máy khi offline rồi đồng bộ lần lượt |

---

### 3.4 Đặc tính hệ thống

| Mã | Đặc tính | Yêu cầu |
| :--- | :--- | :--- |
| **SF-01** | Xử lý lỗi nhập liệu | Hiển thị lỗi trực tiếp tại `EditText` bằng `setError("...")` bằng tiếng Việt rõ ràng; giữ nguyên dữ liệu hợp lệ ở các ô khác |
| **SF-02** | Trạng thái trống (Empty State) | Mọi `ListView` đều gắn `setEmptyView(...)` hiển thị biểu tượng và dòng chữ hướng dẫn khi danh sách trống hoặc tìm kiếm không có kết quả |
| **SF-03** | Phản hồi thao tác | Hiển thị `Toast` hoặc `Snackbar` ngắn gọn xác nhận sau mỗi thao tác thêm, sửa, xóa hoặc đồng bộ thành công/thất bại |
| **SF-04** | Chống ghi log nhạy cảm | Nhật ký `Logcat` chỉ phục vụ gỡ lỗi kỹ thuật, tuyệt đối không in email, mật khẩu hoặc token xác thực của người dùng |
| **SF-05** | Quản lý trạng thái đồng bộ | Hiển thị rõ nhãn trạng thái (`Chế độ Offline` / `Đã đồng bộ lúc HH:mm` / `Có X thay đổi chưa đồng bộ`) trên màn hình Cài đặt & Đồng bộ |

---

## 4. Yêu cầu khác

### 4.1 Yêu cầu cơ sở dữ liệu

#### Sơ đồ Thực thể Liên kết (ERD) — SQLite (`UniLife.db`)

```mermaid
erDiagram
    SCHEDULES {
        INTEGER id PK
        TEXT sync_id UK
        TEXT subject_name
        INTEGER day_of_week
        TEXT start_time
        TEXT end_time
        TEXT room
        TEXT lecturer
        TEXT color_hex
        INTEGER updated_at
        INTEGER is_deleted
        TEXT sync_status
    }

    DEADLINES {
        INTEGER id PK
        TEXT sync_id UK
        TEXT title
        TEXT subject_name
        TEXT due_date
        TEXT priority
        TEXT status
        TEXT description
        INTEGER updated_at
        INTEGER is_deleted
        TEXT sync_status
    }

    GRADES {
        INTEGER id PK
        TEXT sync_id UK
        TEXT subject_name
        INTEGER credits
        REAL score_10
        TEXT semester
        INTEGER updated_at
        INTEGER is_deleted
        TEXT sync_status
    }

    NOTES {
        INTEGER id PK
        TEXT sync_id UK
        TEXT title
        TEXT content
        TEXT subject_tag
        TEXT color_hex
        INTEGER is_pinned
        TEXT template_type
        INTEGER updated_at
        INTEGER is_deleted
        TEXT sync_status
    }

    NOTE_CHECKLISTS {
        INTEGER id PK
        TEXT sync_id UK
        TEXT note_sync_id FK
        TEXT item_text
        INTEGER is_checked
        INTEGER sort_order
        INTEGER updated_at
        INTEGER is_deleted
        TEXT sync_status
    }

    NOTES ||--o{ NOTE_CHECKLISTS : "has blocks"
```

#### Đặc tả chi tiết các bảng SQLite

| Bảng | Cột | Kiểu SQLite | Ràng buộc |
| :--- | :--- | :--- | :--- |
| **Chung (cả 5 bảng)** | `id` | `INTEGER` | `PRIMARY KEY AUTOINCREMENT` |
| **Chung (cả 5 bảng)** | `sync_id` | `TEXT` | `NOT NULL UNIQUE` (UUID định danh đồng bộ) |
| **Chung (cả 5 bảng)** | `updated_at` | `INTEGER` | `NOT NULL` (Epoch milliseconds UTC) |
| **Chung (cả 5 bảng)** | `is_deleted` | `INTEGER` | `NOT NULL DEFAULT 0` (`0`: hiện, `1`: đã xóa mềm) |
| **Chung (cả 5 bảng)** | `sync_status` | `TEXT` | `NOT NULL DEFAULT 'PENDING'` (`PENDING` / `SYNCED`) |
| **`schedules`** | `subject_name` | `TEXT` | `NOT NULL` |
| **`schedules`** | `day_of_week` | `INTEGER` | `NOT NULL CHECK(day_of_week BETWEEN 2 AND 8)` |
| **`schedules`** | `start_time`, `end_time` | `TEXT` | `NOT NULL` (định dạng `HH:mm`, `end_time > start_time`) |
| **`schedules`** | `room`, `lecturer` | `TEXT` | Tùy chọn |
| **`schedules`** | `color_hex` | `TEXT` | `DEFAULT '#5B4BDB'` |
| **`deadlines`** | `title` | `TEXT` | `NOT NULL` |
| **`deadlines`** | `subject_name` | `TEXT` | Tùy chọn (liên kết mềm theo tên môn) |
| **`deadlines`** | `due_date` | `TEXT` | `NOT NULL` (chuẩn ISO `yyyy-MM-dd`) |
| **`deadlines`** | `priority` | `TEXT` | `NOT NULL DEFAULT 'MEDIUM'` (`HIGH` / `MEDIUM` / `LOW`) |
| **`deadlines`** | `status` | `TEXT` | `NOT NULL DEFAULT 'TODO'` (`TODO` / `DOING` / `DONE`) |
| **`deadlines`** | `description` | `TEXT` | Tùy chọn |
| **`grades`** | `subject_name` | `TEXT` | `NOT NULL` |
| **`grades`** | `credits` | `INTEGER` | `NOT NULL CHECK(credits >= 1)` |
| **`grades`** | `score_10` | `REAL` | `NOT NULL CHECK(score_10 >= 0.0 AND score_10 <= 10.0)` |
| **`grades`** | `semester` | `TEXT` | `NOT NULL DEFAULT 'HK1'` |
| **`notes`** | `title` | `TEXT` | `NOT NULL` |
| **`notes`** | `content`, `subject_tag` | `TEXT` | Tùy chọn |
| **`notes`** | `color_hex` | `TEXT` | `DEFAULT '#FFFFFF'` |
| **`notes`** | `is_pinned` | `INTEGER` | `NOT NULL DEFAULT 0` |
| **`notes`** | `template_type` | `TEXT` | `DEFAULT 'BLANK'` |
| **`note_checklists`** | `note_sync_id` | `TEXT` | `NOT NULL` (tham chiếu `notes.sync_id`) |
| **`note_checklists`** | `item_text` | `TEXT` | `NOT NULL` |
| **`note_checklists`** | `is_checked`, `sort_order` | `INTEGER` | `NOT NULL DEFAULT 0` |

#### Cấu trúc ánh xạ trên Cloud Firestore (Khi bật Đồng bộ)
```text
users/
 └── {firebase_uid}/
      ├── schedules/{sync_id}
      ├── deadlines/{sync_id}
      ├── grades/{sync_id}
      ├── notes/{sync_id}
      └── note_checklists/{sync_id}
```

#### Yêu cầu chung về dữ liệu
* **DB-01:** Điểm chữ và điểm hệ 4 không lưu cố định thành cột trong bảng `grades` mà tính động qua `GpaUtils` để luôn nhất quán nếu thay đổi quy chế quy đổi điểm.
* **DB-02:** Các ràng buộc `NOT NULL`, `UNIQUE` và `CHECK` phải được khai báo trực tiếp trong câu lệnh `CREATE TABLE` của `UniLifeDbHelper`.
* **DB-03:** Toàn bộ dữ liệu văn bản lưu bằng bảng mã UTF-8; ngày lưu theo chuẩn ISO `yyyy-MM-dd` và giờ lưu chuẩn `HH:mm`.
* **DB-04:** Mọi truy vấn hiển thị trên giao diện bắt buộc có điều kiện `WHERE is_deleted = 0`.
* **DB-05:** Mọi thay đổi cấu trúc bảng ở các phiên bản sau phải tăng `DATABASE_VERSION` và xử lý nâng cấp trong phương thức `onUpgrade()` của `UniLifeDbHelper`.

---

### 4.2 Yêu cầu pháp lý và quy định
Khi người dùng tùy chọn bật tính năng đồng bộ đám mây (FR-08), hệ thống thu thập địa chỉ email tài khoản và dữ liệu học tập cá nhân lên máy chủ Firebase, do đó cần tuân thủ **Luật Bảo vệ dữ liệu cá nhân số 91/2025/QH15** (hiệu lực từ 01/01/2026):

| Mã | Yêu cầu |
| :--- | :--- |
| **LG-01** | **Thu thập tối thiểu:** Ở chế độ Offline không thu thập bất kỳ dữ liệu định danh cá nhân nào. Ở chế độ Đồng bộ chỉ thu thập Email (để xác thực) và dữ liệu học tập do chính sinh viên nhập. |
| **LG-02** | **Thông báo và đồng ý:** Trước khi đăng ký/đồng bộ lần đầu, màn hình `MH-07` phải hiển thị thông báo ngắn về việc lưu trữ dữ liệu trên Cloud Firestore và yêu cầu người dùng tích chọn đồng ý. |
| **LG-03** | **Quyền xem, sửa, xóa dữ liệu:** Người dùng có toàn quyền chỉnh sửa, xóa từng bản ghi hoặc yêu cầu xóa toàn bộ dữ liệu đám mây của tài khoản (cơ chế xóa tài khoản chốt tại `TBD-04`). |
| **LG-04** | **Bảo vệ dữ liệu cá nhân:** Dữ liệu trên Firestore được cô lập theo từng `uid` bằng Security Rules (NFR-08), không chia sẻ cho bên thứ ba. |
| **LG-05** | **Quyền rút lại sự đồng ý:** Người dùng có thể đăng xuất và quay về chế độ Offline bất kỳ lúc nào mà vẫn tiếp tục sử dụng ứng dụng bình thường. |

---

### 4.3 Quốc tế hóa và bản địa hóa
* Toàn bộ giao diện, nhãn nút, thông báo lỗi và hộp thoại sử dụng **tiếng Việt có dấu** (UTF-8).
* Ngày hiển thị cho người dùng theo định dạng `dd/MM/yyyy` (múi giờ `UTC+7`), trong khi lưu trữ nội bộ dạng `yyyy-MM-dd`.
* Điểm số hiển thị tối đa 2 chữ số thập phân (ví dụ: `3.50`, `8.25`).
* Toàn bộ chuỗi văn bản giao diện phải đặt tập trung trong tệp `res/values/strings.xml`, không viết cứng (hardcode) trong tệp Java hay XML layout để sẵn sàng mở rộng đa ngôn ngữ (tiếng Anh) ở phiên bản sau.

---

### 4.4 Quản lý rủi ro (Ma trận FMEA)
Mỗi chế độ lỗi được đánh giá theo **Độ nghiêm trọng ($S$)**, **Khả năng xảy ra ($O$)** và **Khả năng phát hiện ($D$, càng cao càng khó phát hiện)** trên thang điểm $1\text{–}10$, với $RPN = S \times O \times D$. Mọi rủi ro có $RPN \ge 100$ bắt buộc phải có biện pháp khắc phục hoàn tất trước khi nghiệm thu.

| Chế độ lỗi | Nguyên nhân | Ảnh hưởng | S | O | D | RPN | Biện pháp |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :--- |
| **Xung đột hoặc mất dữ liệu khi đồng bộ 2 máy** | Dùng khóa tự tăng `id` thay vì `sync_id`, hoặc xóa cứng làm mất dấu xóa | Ghi đè nhầm dữ liệu học tập của sinh viên | 8 | 5 | 4 | **160** | Áp dụng BR-07 (`UUID`, xóa mềm), BR-08 (Last-Write-Wins) và NFR-05 (transaction SQLite) |
| **Lộ dữ liệu người dùng trên Cloud Firestore** | Cấu hình Firestore Security Rules ở chế độ Test Mode (cho phép đọc/ghi công khai) | Vi phạm LG-04, lộ ghi chú và email sinh viên | 9 | 3 | 5 | **135** | Áp dụng NFR-08 (ràng buộc `request.auth.uid == userId`) và kiểm thử Rules trước khi nộp |
| **Ứng dụng crash khi mất mạng hoặc chưa đăng nhập** | Gọi đối tượng Firebase bị `null` hoặc không bắt ngoại lệ mạng ở màn hình lõi | Không dùng được ứng dụng ở chế độ Offline | 8 | 4 | 4 | **128** | Tách riêng package `sync/`, kiểm tra trạng thái mạng, đảm bảo NFR-11 |
| **Tính sai GPA học kỳ** | Sai ngưỡng quy đổi hệ 10→4, quên trọng số tín chỉ hoặc chia cho 0 khi danh sách trống | Hiển thị sai kết quả học tập, gây hiểu nhầm | 7 | 4 | 4 | **112** | Tập trung logic tại `GpaUtils.java`, viết Unit Test đủ các biên của BR-01 và BR-02 |
| **Chồng chất Activity (Back Stack tràn)** | Chuyển qua lại 4 tab Bottom Nav bằng `startActivity()` thông thường không có cờ | Bấm nút Back nhiều lần vẫn không thoát được app, tốn RAM | 5 | 5 | 3 | **75** | Dùng `Intent.FLAG_ACTIVITY_REORDER_TO_FRONT` tại `NavHelper.java` (mục 3.2.1) |
| **Xóa nhầm lịch học hoặc ghi chú quan trọng** | Chạm nhầm nút xóa trên `ListView` | Mất nội dung ôn tập | 6 | 4 | 2 | **48** | Áp dụng NFR-06: luôn hiển thị `AlertDialog` xác nhận trước khi xóa |

---

## 5. Phụ lục

### 5.1 Bảng thuật ngữ nghiệp vụ

| Thuật ngữ | Ý nghĩa |
| :--- | :--- |
| **Lịch học tiếp theo** | Tiết học gần nhất tính từ thời điểm hiện tại trở đi theo chu kỳ tuần (T2–CN) |
| **Deadline quá hạn** | Bài tập có trạng thái khác `DONE` và có `due_date` nhỏ hơn ngày hôm nay |
| **GPA hệ 4** | Điểm trung bình tích lũy thang 4.0 có nhân trọng số số tín chỉ của từng môn |
| **Ghi chú ghim (Pinned Note)** | Ghi chú được đánh dấu ưu tiên hiển thị ở đầu danh sách Ghi chú và trên Trang chủ |
| **Checklist Block** | Danh sách các đầu việc con có thể tích chọn hoàn thành nằm bên trong một ghi chú |
| **Quick Template** | Mẫu bố cục nội dung soạn sẵn giúp tạo nhanh ghi chú bài giảng, ôn thi hoặc họp nhóm |
| **Xóa mềm (Soft Delete)** | Đánh dấu cờ `is_deleted = 1` thay vì xóa vật lý khỏi SQLite để đồng bộ thao tác xóa lên đám mây |
| **Đồng bộ hai chiều (Push & Pull)** | Đẩy các thay đổi cục bộ lên Cloud Firestore và tải các thay đổi mới hơn từ Firestore về máy |

---

### 5.2 Use case và sơ đồ

```mermaid
flowchart LR
    SV_OFF["👤 Sinh viên (Offline)"]
    SV_SYNC["👤 Sinh viên (Đã đăng nhập Firebase)"]

    subgraph UNILIFE["Hệ thống Ứng dụng UniLife (v1.0)"]
        UC1(("FR-01 · Xem Trang chủ"))
        UC2(("FR-02 · Quản lý Lịch học"))
        UC3(("FR-03 · Quản lý Deadline"))
        UC4(("FR-04 · Tính điểm & GPA"))
        UC5(("FR-05 · Quản lý Ghi chú Notion"))
        UC6(("FR-06 · Quản lý Checklist"))
        UC7(("FR-07 · Xem Liên kết Môn học"))
        UC8(("FR-08 · Tài khoản & Đồng bộ Cloud"))
    end

    SV_OFF --> UC1
    SV_OFF --> UC2
    SV_OFF --> UC3
    SV_OFF --> UC4
    SV_OFF --> UC5
    SV_OFF --> UC6
    SV_OFF --> UC7

    SV_SYNC -.->|Kế thừa toàn bộ Offline| SV_OFF
    SV_SYNC --> UC8
```

---

### 5.3 Danh sách nội dung chưa xác định (TBD)

| Mã | Nội dung cần chốt | Người chịu trách nhiệm | Ảnh hưởng tới |
| :--- | :--- | :--- | :--- |
| **TBD-01** | Xác nhận bảng quy đổi điểm hệ 10 sang hệ 4 theo đúng quy chế đào tạo của Trường | Trưởng nhóm / Giảng viên | BR-01, FR-04 |
| **TBD-02** | Ngưỡng số giờ/ngày để tô màu cảnh báo đỏ cho bài tập sắp đến hạn trên `MH-03` (mặc định đề xuất: dưới 24 giờ) | Trưởng nhóm | FR-03, MH-03 |
| **TBD-03** | Chọn phương thức đăng nhập Firebase: chỉ Email/Mật khẩu hay bổ sung Google Sign-In | Nhóm phát triển | FR-08, MH-07 |
| **TBD-04** | Bổ sung nút *"Xóa tài khoản & dữ liệu đám mây"* ngay trong `MH-08` hay xử lý ở phiên bản 1.1 | Trưởng nhóm | LG-03, FR-08 |
| **TBD-05** | Số lượng bản ghi tối đa trên gói Firebase Spark (miễn phí) cho kịch bản kiểm thử nghiệm thu | Nhóm kiểm thử (QA) | NFR-03, FR-08 |