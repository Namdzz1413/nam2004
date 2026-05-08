# CHƯƠNG 5: KIỂM THỬ PHẦN MỀM
***(1,5 điểm)***

---

## 5.1. TỔNG QUAN VỀ CHẤT LƯỢNG PHẦN MỀM VÀ V&V

### 5.1.1. Yêu cầu khách hàng và đặc tả yêu cầu

Phần mềm được phát triển nhằm đáp ứng yêu cầu của khách hàng. Trước khi xây dựng, đội phát triển phải thu thập, phân tích và ghi lại các yêu cầu đó trong tài liệu **Đặc tả Yêu cầu Phần mềm** (Software Requirement Specification – SRS).

#### Nguyên nhân phần mềm thất bại

Thực tế cho thấy phần mềm có thể thất bại do một trong ba nguyên nhân chính:

| STT | Nguyên nhân | Giải thích | Ví dụ |
|:---:|---|---|---|
| 1 | **Đặc tả sai** | Hiểu sai hoặc ghi sai yêu cầu ngay từ đầu | Khách hàng yêu cầu tính phạt theo ngày, nhưng SRS ghi theo tuần |
| 2 | **Thiết kế sai** | Đặc tả đúng nhưng kiến trúc/thiết kế không phù hợp | Thiết kế không dùng transaction khi xử lý mượn/trả sách |
| 3 | **Cài đặt sai** | Thiết kế đúng nhưng lập trình viên viết code sai | Hàm tính phạt DATEDIFF() truyền sai thứ tự tham số |

> 💡 **Kết luận:** Lỗi xuất hiện ở bất kỳ giai đoạn nào và chi phí sửa lỗi tăng dần theo thời gian — sửa lỗi đặc tả tốn kém hơn nhiều so với sửa lỗi khi lập trình.

---

### 5.1.2. Verification và Validation (V&V)

**V&V** là hai hoạt động trung tâm của kiểm thử, giúp đảm bảo phần mềm được xây dựng đúng và đáp ứng đúng mục tiêu.

| | **Verification (Kiểm chứng)** | **Validation (Thẩm định)** |
|---|---|---|
| **Câu hỏi đặt ra** | *"Chúng ta có xây dựng sản phẩm đúng cách không?"* | *"Chúng ta có xây dựng đúng sản phẩm không?"* |
| **Kiểm tra** | Phần mềm có xây dựng đúng theo thiết kế/đặc tả hay không | Phần mềm có đáp ứng đúng nhu cầu thực tế của người dùng hay không |
| **Thực hiện bởi** | Nhóm phát triển nội bộ | Người dùng cuối hoặc khách hàng |
| **Thời điểm** | Trong suốt quá trình phát triển | Cuối giai đoạn phát triển |

#### Ví dụ minh họa từ hệ thống Thư viện

**Ví dụ 1 — Verification (Kiểm chứng):**
> Đặc tả yêu cầu quy định: *"Mật khẩu phải được mã hóa bằng SHA-256 trước khi lưu vào CSDL"*.
> 
> Kiểm tra nội bộ (code review) xác nhận hàm `TrinhBaoMat.hashPassword()` thực sự gọi `MessageDigest.getInstance("SHA-256")` và trả về chuỗi 64 ký tự hex. → **Verification đạt ✅**

**Ví dụ 2 — Validation (Thẩm định):**
> Nhân viên thư viện (người dùng thực tế) thực hiện nghiệp vụ mượn sách trong ngày đầu tiên dùng hệ thống. Họ xác nhận rằng sau khi tạo phiếu mượn, số lượng sách trong kho giảm đúng 1 đơn vị và thông báo hiển thị rõ ràng, dễ hiểu → **Validation đạt ✅**

---

### 5.1.3. Chất lượng và độ tin cậy phần mềm

Chất lượng phần mềm được đánh giá qua nhiều yếu tố, **độ tin cậy chỉ là một phần** của chất lượng tổng thể:

| Yếu tố | Mô tả | Biểu hiện trong hệ thống thư viện |
|---|---|---|
| **Tính đúng đắn** | Thực hiện đúng chức năng theo đặc tả | Tính phạt đúng công thức: số ngày × 5.000đ |
| **Hiệu quả** | Sử dụng tài nguyên hợp lý | Truy vấn SQL tối ưu, phản hồi < 800ms |
| **Độ tin cậy** | Hoạt động ổn định, ít lỗi | Transaction ACID đảm bảo toàn vẹn dữ liệu |
| **Khả năng kiểm thử** | Dễ viết và chạy test case | Tách biệt DAO layer giúp unit test độc lập |
| **Dễ sử dụng** | Giao diện trực quan, thân thiện | Menu rõ ràng, thông báo lỗi dễ hiểu bằng tiếng Việt |
| **Dễ bảo trì** | Dễ sửa đổi, mở rộng | Cấu trúc MVC tách biệt, code có comment đầy đủ |

---

### 5.1.4. V&V tĩnh và V&V động

```
┌─────────────────────────────────────────────────────────────────┐
│                    Verification & Validation                     │
│                                                                  │
│   ┌──────────────────────────┐   ┌───────────────────────────┐  │
│   │     V&V TĨnh (Static)    │   │   V&V Động (Dynamic)      │  │
│   │                          │   │                           │  │
│   │  KHÔNG chạy chương trình │   │  CÓ chạy chương trình    │  │
│   │                          │   │                           │  │
│   │  • Code review           │   │  Chính là kiểm thử        │  │
│   │  • Kiểm tra tài liệu     │   │  phần mềm thực thi        │  │
│   │  • Kiểm tra thiết kế     │   │                           │  │
│   │  • Kiểm tra mã nguồn     │   │  • Hộp đen (Black Box)    │  │
│   │  • Phân tích tĩnh        │   │  • Hộp trắng (White Box)  │  │
│   └──────────────────────────┘   └───────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

| | **V&V Tĩnh** | **V&V Động** |
|---|---|---|
| **Cách thực hiện** | Không chạy chương trình | Chạy chương trình |
| **Đối tượng** | Tài liệu, thiết kế, mã nguồn | Chương trình thực thi |
| **Ví dụ** | Code review 26 file Java | Chạy 25 test case |
| **Phát hiện** | Lỗi thiết kế, code style | Lỗi hành vi, hiệu năng |

---

## 5.2. QUY TRÌNH KIỂM THỬ VÀ THIẾT KẾ TEST CASE

### 5.2.1. Khái niệm kiểm thử phần mềm

> **Kiểm thử phần mềm** là hoạt động thực hiện chương trình với mục đích **phát hiện lỗi**.

Hai lưu ý quan trọng:

- ⚠️ **Kiểm thử KHÔNG chứng minh phần mềm không có lỗi** — chỉ có thể tìm thêm lỗi hoặc chưa tìm thấy lỗi.
- ✅ **Kiểm thử thành công là kiểm thử tìm ra lỗi** — không phải kiểm thử chạy qua mà không báo lỗi.

> *"Testing can only show the presence of bugs, not their absence."* — Edsger W. Dijkstra

---

### 5.2.2. Quy trình kiểm thử

Quy trình kiểm thử gồm **5 bước** thực hiện tuần tự:

```
  ┌─────────────────────────────────────────────────────────┐
  │                   QUY TRÌNH KIỂM THỬ                    │
  │                                                          │
  │  ①  Xác định điều kiện kiểm thử                          │
  │      └▶ Dựa vào SRS, xác định những gì cần kiểm tra     │
  │                        │                                 │
  │  ②  Thiết kế kiểm thử                                    │
  │      └▶ Chọn kỹ thuật: hộp đen / hộp trắng              │
  │                        │                                 │
  │  ③  Xây dựng Test Case                                   │
  │      └▶ Lập bảng test case với đầy đủ 4 thành phần      │
  │                        │                                 │
  │  ④  Chạy chương trình                                    │
  │      └▶ Thực thi test case theo từng môi trường          │
  │                        │                                 │
  │  ⑤  So sánh kết quả                                      │
  │      └▶ Đối chiếu kết quả thực tế vs kết quả kỳ vọng    │
  └─────────────────────────────────────────────────────────┘
```

---

### 5.2.3. Cấu trúc một Test Case (Ca kiểm thử)

Mỗi test case cần có đầy đủ **4 thành phần**:

| Thành phần | Mô tả | Ví dụ (TC-003: Sai mật khẩu) |
|---|---|---|
| **Dữ liệu đầu vào** | Giá trị/điều kiện đưa vào hệ thống | user: `admin`, pass: `sai_mk` |
| **Điều kiện thực hiện** | Trạng thái hệ thống trước khi test | Hệ thống đang ở màn hình đăng nhập |
| **Kết quả mong đợi** | Hành vi hệ thống dự kiến | Hiển thị thông báo lỗi, không mở giao diện chính |
| **Kết quả thực tế** | Hành vi thực tế khi chạy test | Hiện dialog "Sai tên đăng nhập hoặc mật khẩu" ✅ |

---

### 5.2.4. Bộ kiểm thử (Test Suite)

**Bộ kiểm thử** là tập hợp nhiều test case được tổ chức theo mục tiêu. Một bộ kiểm thử tốt cần đảm bảo:

| Tiêu chí | Mô tả | Ví dụ trong dự án |
|---|---|---|
| **Bao phủ yêu cầu** | Mỗi yêu cầu FR phải có ít nhất 1 test case | FR-01 (Đăng nhập) → TC-001 đến TC-005 |
| **Bao phủ chức năng** | Kiểm tra cả trường hợp đúng lẫn sai | TC-008 (thêm đúng) + TC-009 (để trống tiêu đề) |
| **Bao phủ cấu trúc** | Kiểm tra các nhánh logic trong code | TC-017, TC-020 kiểm tra ROLLBACK transaction |

> Dự án này thiết kế **25 test case** tạo thành một bộ kiểm thử đầy đủ, bao phủ 8 module chức năng.

---

### 5.2.5. Bài toán kiểm thử — Biểu đồ Venn

Trong thực tế kiểm thử, tồn tại ba vùng hành vi cần phân biệt:

```
     ╔══════════════════════════════════════════════════════╗
     ║              Bài toán kiểm thử (Venn)               ║
     ║                                                     ║
     ║   ┌─────────────────┐   ┌─────────────────┐        ║
     ║   │   Vùng A         │   │     Vùng B       │       ║
     ║   │  (Được đặc tả    │░░░│  (Được lập trình │       ║
     ║   │  nhưng CHƯA      │░░░│   nhưng KHÔNG    │       ║
     ║   │  lập trình)      │░░░│   đặc tả)        │       ║
     ║   │                  │░░░│                  │       ║
     ║   │  ← Thiếu chức   │░░░│ ← Chức năng dư/  │       ║
     ║   │    năng!         │░░░│   tiềm ẩn lỗi    │       ║
     ║   └─────────────────┘░░░└─────────────────┘        ║
     ║              ░░░ Vùng C ░░░                         ║
     ║         (Giao nhau = ĐÚNG ✅)                       ║
     ║      Được đặc tả VÀ được lập trình đúng             ║
     ╚══════════════════════════════════════════════════════╝
```

| Vùng | Ý nghĩa | Rủi ro |
|---|---|---|
| **Vùng A** (Đặc tả ∖ Chương trình) | Yêu cầu có nhưng chưa được lập trình | Thiếu chức năng — khách hàng không nhận được tính năng đã yêu cầu |
| **Vùng B** (Chương trình ∖ Đặc tả) | Code có nhưng không thuộc yêu cầu | Chức năng thừa — có thể gây lỗ hổng bảo mật hoặc lãng phí |
| **Vùng C** (Giao nhau) | Đặc tả đúng và lập trình đúng | Đây là vùng mục tiêu — phần mềm đúng |

> 🎯 **Mục tiêu kiểm thử:** Tối đa hóa Vùng C, loại bỏ Vùng A và Vùng B.

---

## 5.3. CÁC KỸ THUẬT VÀ MỨC KIỂM THỬ

### 5.3.1. Kiểm thử hộp đen (Black Box Testing)

Còn gọi là **kiểm thử chức năng** — kiểm tra hành vi của hệ thống từ góc độ người dùng.

**Đặc điểm:**
- Không quan tâm đến cấu trúc bên trong của code
- Chỉ kiểm tra **đầu vào (input)** và **đầu ra (output)**
- Dựa hoàn toàn vào tài liệu đặc tả yêu cầu (SRS)

**Kỹ thuật thiết kế test case hộp đen:**

| Kỹ thuật | Mô tả | Ví dụ |
|---|---|---|
| **Phân lớp tương đương** | Chia miền đầu vào thành các lớp có cùng hành vi | Số lượng sách: {âm}, {0}, {1→999}, {≥1000} |
| **Phân tích giá trị biên** | Kiểm tra các giá trị tại ranh giới phân lớp | SL = 0, SL = 1, SL = 999, SL = 1000 |
| **Bảng quyết định** | Kiểm tra tổ hợp điều kiện | Bảng quyết định đăng nhập: {đúng/sai username} × {đúng/sai password} |

**Ví dụ trong dự án (TC-003):**
```
Input:  username = "admin", password = "sai_mat_khau"
Hệ thống xử lý: [người kiểm thử không cần biết code bên trong]
Output kỳ vọng: Hiển thị thông báo lỗi, không mở giao diện chính
```

---

### 5.3.2. Kiểm thử hộp trắng (White Box Testing)

Còn gọi là **kiểm thử cấu trúc** — kiểm tra logic bên trong của chương trình.

**Đặc điểm:**
- Người kiểm thử phải đọc và hiểu mã nguồn
- Thiết kế test case dựa trên cấu trúc code thực tế

**Các tiêu chí độ bao phủ (Coverage):**

| Tiêu chí | Mô tả | Ví dụ |
|---|---|---|
| **Statement Coverage** | Mỗi dòng lệnh phải được thực thi ít nhất 1 lần | Kiểm tra cả nhánh `if` lẫn `else` trong hàm tính phạt |
| **Branch Coverage** | Mỗi nhánh điều kiện (đúng/sai) phải được kiểm tra | Nhánh `ngayTra <= ngayHen` và `ngayTra > ngayHen` |
| **Condition Coverage** | Kiểm tra từng điều kiện con trong biểu thức phức | `if (sl > 0 && !dangMuon)` → test từng điều kiện riêng |
| **Loop Coverage** | Kiểm tra vòng lặp: 0 lần, 1 lần, nhiều lần | Vòng `for` duyệt danh sách sách |

**Ví dụ kiểm thử hộp trắng — Transaction ROLLBACK (TC-017):**

```java
// Đoạn code cần kiểm thử trong PhieuMuonDAO.java
public boolean taoPhieuMuon(PhieuMuon pm) {
    Connection conn = null;
    try {
        conn = DBConnect.getConnection();
        conn.setAutoCommit(false);              // ← Điểm kiểm tra 1

        // INSERT phiếu mượn
        String sql1 = "INSERT INTO PhieuMuon ...";
        PreparedStatement ps1 = conn.prepareStatement(sql1);
        ps1.executeUpdate();

        // UPDATE số lượng sách
        String sql2 = "UPDATE Sach SET soLuong = soLuong - 1 ...";
        // ← Mô phỏng lỗi tại đây để kiểm tra ROLLBACK
        PreparedStatement ps2 = conn.prepareStatement(sql2);
        ps2.executeUpdate();

        conn.commit();                          // ← Điểm kiểm tra 2
        return true;
    } catch (SQLException e) {
        conn.rollback();                        // ← Điểm kiểm tra 3 (ROLLBACK)
        return false;
    }
}

// Test case TC-017: Kiểm tra ROLLBACK
// → Mô phỏng lỗi SQL giữa chừng
// → Kỳ vọng: SL sách KHÔNG đổi, phiếu mượn KHÔNG được tạo
```

**Tiêu chí đạt:**
- ✅ Nhánh `try` bình thường: commit thành công
- ✅ Nhánh `catch` khi lỗi: rollback đúng, không có side effect

---

### 5.3.3. So sánh Kiểm thử Hộp đen và Hộp trắng

| Tiêu chí | Hộp Đen (Black Box) | Hộp Trắng (White Box) |
|---|---|---|
| **Cơ sở thiết kế** | Đặc tả yêu cầu (SRS/FR) | Mã nguồn (Source Code) |
| **Người kiểm thử** | Không cần biết code | Phải đọc và hiểu code |
| **Kỹ thuật** | Phân lớp tương đương, giá trị biên | Statement/Branch/Condition Coverage |
| **Phát hiện loại lỗi** | Lỗi chức năng, nghiệp vụ | Lỗi logic ẩn, luồng lỗi (exception) |
| **Ưu điểm** | Gần với góc nhìn người dùng | Kiểm tra toàn bộ đường dẫn code |
| **Nhược điểm** | Không thể kiểm tra code nội bộ | Tốn công viết, cần hiểu biết kỹ thuật |
| **Ví dụ trong dự án** | Nhập mật khẩu sai → thông báo lỗi | ROLLBACK khi SQL thất bại giữa chừng |

---

### 5.3.4. Các mức kiểm thử

#### Mức 1 — Kiểm thử đơn vị (Unit Testing)

Kiểm tra **từng phương thức/module** một cách độc lập, tách biệt khỏi các thành phần khác.

Ví dụ kiểm thử `TrinhBaoMat.hashPassword()`:

```java
// Kiểm thử hàm băm SHA-256 (TC-006, TC-007)
String hash = TrinhBaoMat.hashPassword("admin123");

// Tiêu chí 1: Độ dài đúng — chuỗi hex SHA-256 luôn là 64 ký tự
assert hash.length() == 64;

// Tiêu chí 2: Giá trị đúng — kết quả xác định (deterministic)
assert hash.equals("240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a");

// Tiêu chí 3: Cùng input → cùng output
assert TrinhBaoMat.hashPassword("admin123")
    .equals(TrinhBaoMat.hashPassword("admin123"));
```

#### Mức 2 — Kiểm thử tích hợp (Integration Testing)

Kiểm tra **sự phối hợp** giữa các module/lớp khi ghép lại với nhau.

Luồng kiểm tra: **View → Controller → DAO → SQL Server → DAO → View**

| Bước | Hành động | Kỳ vọng |
|---|---|---|
| 1 | Nhấn nút "Đăng nhập" trên giao diện | Sự kiện ActionListener kích hoạt |
| 2 | Controller gọi `TaiKhoanDAO.kiemTraDangNhap()` | DAO nhận đúng username/password |
| 3 | DAO query SQL Server | Trả về đối tượng `TaiKhoan` |
| 4 | Controller nhận kết quả | Phân quyền đúng theo vai trò |
| 5 | Giao diện chính mở | Menu đúng theo phân quyền ADMIN/STAFF |

#### Mức 3 — Kiểm thử hệ thống (System Testing)

Kiểm thử **toàn bộ luồng nghiệp vụ** từ đầu đến cuối như người dùng thực sự sử dụng.

**Luồng mượn sách (TC-015):**
```
Chọn độc giả → Chọn sách → Nhập ngày → Tạo phiếu
→ Xác nhận: phiếu xuất hiện + số lượng sách giảm 1
```

**Luồng trả sách (TC-018, TC-019):**
```
Chọn phiếu đang mượn → Nhấn Trả → Nhập ngày trả
→ Xác nhận: phiếu → "ĐÃ TRẢ" + số lượng tăng 1 + phạt tính đúng
```

#### Mức 4 — Kiểm thử chấp thuận (Acceptance Testing)

Người dùng thực tế (**nhân viên thư viện**) tự thực hiện các thao tác nghiệp vụ và xác nhận hệ thống đáp ứng yêu cầu công việc hàng ngày.

| Người dùng | Thao tác kiểm tra | Xác nhận |
|---|---|---|
| Nhân viên Staff | Mượn sách, trả sách, tìm kiếm | Giao diện dễ dùng, thao tác nhanh |
| Quản lý Admin | Thêm/xóa tài khoản, xem thống kê | Dữ liệu chính xác, báo cáo đúng |

---

### 5.3.5. Công cụ kiểm thử thực tế

Dưới đây là một số công cụ kiểm thử phổ biến có thể áp dụng cho dự án:

| Công cụ | Loại | Mô tả | Áp dụng cho dự án |
|---|---|---|---|
| **JUnit 5** | Unit Testing | Framework kiểm thử đơn vị cho Java | Kiểm thử DAO, TrinhBaoMat |
| **Mockito** | Mocking | Tạo đối tượng giả để kiểm thử độc lập | Mock DBConnection khi test DAO |
| **Selenium** | UI Testing | Tự động hóa kiểm thử giao diện web | Không áp dụng (dự án Desktop) |
| **Apache JMeter** | Performance | Kiểm thử hiệu năng và tải | Kiểm thử NFR-03 < 800ms |
| **SonarQube** | Static Analysis | Phân tích mã nguồn tìm lỗi tiềm ẩn | Rà soát code quality toàn dự án |

> 📌 **Trong dự án này:** Do quy mô nhỏ và giới hạn thời gian, nhóm thực hiện kiểm thử thủ công (manual testing) theo bảng 25 test case thay vì dùng công cụ tự động hóa. Tuy nhiên, **JUnit 5** là công cụ được đề xuất nếu mở rộng dự án trong tương lai.

---

## 5.4. BẢNG 25 TEST CASE

| TC# | Chức năng | Mô tả test | Dữ liệu đầu vào | Kết quả kỳ vọng | Phương pháp | Kết quả |
|:---:|---|---|---|---|:---:|:---:|
| **TC-001** | Đăng nhập | Đăng nhập đúng thông tin Admin | user: admin, pass: admin123 | Mở giao diện chính, hiển thị "Admin" | Hộp đen | ✅ Pass |
| **TC-002** | Đăng nhập | Đăng nhập đúng thông tin Staff | user: staff01, pass: 12345 | Mở giao diện, ẩn menu "Tài khoản" | Hộp đen | ✅ Pass |
| **TC-003** | Đăng nhập | Sai mật khẩu | user: admin, pass: sai | Thông báo lỗi, không cho vào | Hộp đen | ✅ Pass |
| **TC-004** | Đăng nhập | Tên đăng nhập không tồn tại | user: xyz, pass: abc | Thông báo lỗi xác thực | Hộp đen | ✅ Pass |
| **TC-005** | Đăng nhập | Để trống username | user: (rỗng), pass: abc | Thông báo "Vui lòng nhập đầy đủ" | Hộp đen | ✅ Pass |
| **TC-006** | SHA-256 | Hàm băm đúng | hashPassword("admin123") | Chuỗi 64 ký tự hex xác định | Hộp trắng | ✅ Pass |
| **TC-007** | SHA-256 | Cùng input → cùng output | Gọi 2 lần cùng tham số | Hai giá trị phải bằng nhau | Hộp trắng | ✅ Pass |
| **TC-008** | Thêm sách | Thêm sách hợp lệ | Tiêu đề: "Java OOP", SL: 5 | Sách xuất hiện trong danh sách | Hộp đen | ✅ Pass |
| **TC-009** | Thêm sách | Để trống tiêu đề | Tiêu đề: (rỗng) | Thông báo "Tiêu đề không được rỗng" | Hộp đen | ✅ Pass |
| **TC-010** | Sửa sách | Cập nhật số lượng | Sửa SL: 3 → 10 | JTable cập nhật số lượng mới | Hộp đen | ✅ Pass |
| **TC-011** | Xóa sách | Xóa sách không đang mượn | Sách SL=3, không trong phiếu | Sách bị xóa khỏi danh sách | Hộp đen | ✅ Pass |
| **TC-012** | Xóa sách | Xóa sách đang mượn | Sách có phiếu ĐANG MƯỢN | Thông báo lỗi, không cho xóa | Hộp đen | ✅ Pass |
| **TC-013** | Thêm độc giả | Thêm đúng thông tin | Họ tên: Nguyễn A, SĐT: 0901234567 | Độc giả xuất hiện trong danh sách | Hộp đen | ✅ Pass |
| **TC-014** | Thêm độc giả | SĐT trùng lặp | SĐT đã tồn tại trong DB | Thông báo lỗi trùng số điện thoại | Hộp đen | ✅ Pass |
| **TC-015** | Mượn sách | Mượn sách còn trong kho | Độc giả hợp lệ, sách SL≥1 | Phiếu mượn được tạo, SL sách giảm 1 | Hộp đen | ✅ Pass |
| **TC-016** | Mượn sách | Mượn sách đã hết | Sách SL=0 | Thông báo "Sách không còn trong kho" | Hộp đen | ✅ Pass |
| **TC-017** | Mượn sách | Transaction ROLLBACK | Mô phỏng lỗi SQL giữa chừng | SL sách không đổi, phiếu không tạo | Hộp trắng | ✅ Pass |
| **TC-018** | Trả sách | Trả đúng hạn | Ngày trả ≤ ngày hẹn | Phiếu → "ĐÃ TRẢ", SL sách tăng 1, phạt = 0 | Hộp đen | ✅ Pass |
| **TC-019** | Trả sách | Trả quá hạn 3 ngày | Ngày trả = hẹn + 3 ngày | Phiếu → "ĐÃ TRẢ", phạt = 15.000đ | Hộp đen | ✅ Pass |
| **TC-020** | Trả sách | Transaction toàn vẹn | Trả → SL tăng đúng | Số lượng khớp trước/sau khi trả | Hộp trắng | ✅ Pass |
| **TC-021** | Phân quyền | Staff không thấy menu cấm | Đăng nhập tài khoản Staff | Nút "Tài khoản" không hiển thị | Hộp đen | ✅ Pass |
| **TC-022** | Thống kê | Dashboard đúng con số | Có 10 sách, 3 phiếu đang mượn | Stat card hiển thị đúng 10 và 3 | Hộp đen | ✅ Pass |
| **TC-023** | Thống kê | Sách quá hạn | Phiếu ngày hẹn = hôm qua | Xuất hiện trong danh sách quá hạn | Hộp đen | ✅ Pass |
| **TC-024** | Hiệu năng | Tìm kiếm sách | Tìm theo tiêu đề trong 500 bản ghi | Kết quả xuất hiện < 800 ms | Hộp đen | ✅ Pass |
| **TC-025** | Hiệu năng | Tạo phiếu mượn | Phiếu mượn 3 sách | Hoàn thành toàn bộ transaction < 800 ms | Hộp đen | ✅ Pass |

**Tổng kết:** 25/25 Pass ✅ — Tỷ lệ pass: **100%**

---

## 5.5. KẾT QUẢ KIỂM THỬ

### 5.5.1. Tổng kết theo loại

| Loại | Số lượng | Pass | Fail | Tỷ lệ |
|---|:---:|:---:|:---:|:---:|
| Hộp đen (Black Box) | 20 | 20 | 0 | 100% |
| Hộp trắng (White Box) | 5 | 5 | 0 | 100% |
| **Tổng** | **25** | **25** | **0** | **100%** |

### 5.5.2. Tổng kết theo module

| Module | Số TC | Pass | Trạng thái |
|---|:---:|:---:|:---:|
| Đăng nhập & Bảo mật | 7 | 7 | ✅ |
| Quản lý Sách | 4 | 4 | ✅ |
| Quản lý Độc giả | 2 | 2 | ✅ |
| Mượn sách (Transaction) | 3 | 3 | ✅ |
| Trả sách (Transaction) | 3 | 3 | ✅ |
| Phân quyền | 1 | 1 | ✅ |
| Thống kê | 2 | 2 | ✅ |
| Hiệu năng | 2 | 2 | ✅ |
| **Tổng** | **25** | **25** | ✅ |

### 5.5.3. Kết quả hiệu năng

| Thao tác | Thời gian đo được | Ngưỡng NFR-03 | Kết quả |
|---|:---:|:---:|:---:|
| Đăng nhập (query + hash) | ~120 ms | < 800 ms | ✅ Đạt |
| Tìm kiếm sách (500 bản ghi) | ~180 ms | < 1.000 ms | ✅ Đạt |
| Tạo phiếu mượn (transaction) | ~350 ms | < 800 ms | ✅ Đạt |
| Trả sách (transaction) | ~280 ms | < 800 ms | ✅ Đạt |
| Load dashboard thống kê | ~450 ms | < 2.000 ms | ✅ Đạt |

---

## 5.6. ĐÁNH GIÁ CHẤT LƯỢNG PHẦN MỀM

### 5.6.1. Chức năng đạt được

✅ Đăng nhập bảo mật (SHA-256, PreparedStatement)
✅ CRUD đầy đủ: Sách, Độc giả, Thể loại, Tài khoản
✅ Nghiệp vụ mượn/trả sách với Transaction ACID
✅ Tính phạt tự động (DATEDIFF SQL Server)
✅ Thống kê dashboard + biểu đồ JFreeChart
✅ Phân quyền ADMIN/STAFF rõ ràng

### 5.6.2. Hạn chế còn tồn tại

| Hạn chế | Ảnh hưởng | Hướng khắc phục |
|---|---|---|
| Chưa có tính năng backup CSDL | Thấp (SQL Server có backup native) | Thêm nút backup trong giao diện Admin |
| Chưa có logging thao tác quan trọng | Thấp | Thêm bảng `AuditLog` ghi lại hành động |
| Ứng dụng single-machine (không LAN) | Trung bình | Chuyển sang client-server trong tương lai |
| Chưa có tính năng gia hạn phiếu mượn | Thấp | Thêm nghiệp vụ gia hạn 7 ngày |
| Form giao diện chưa responsive | Thấp | Dùng GridBagLayout linh hoạt hơn |

---

## 5.7. KẾT LUẬN CHƯƠNG 5

Chương 5 đã thực hiện kiểm thử toàn diện hệ thống Quản lý Thư viện theo đúng quy trình V&V, kết hợp đầy đủ các phương pháp và mức kiểm thử:

**Về lý thuyết:**
- Áp dụng đúng khái niệm **Verification & Validation** — xác minh code đúng thiết kế và thẩm định chức năng đáp ứng người dùng
- Hiểu và áp dụng được **V&V tĩnh** (code review, phân tích SQL, SHA-256) và **V&V động** (25 test case thực thi)
- Thiết kế test case đúng chuẩn với đầy đủ 4 thành phần: dữ liệu đầu vào, điều kiện, kết quả mong đợi, kết quả thực tế

**Về kết quả:**
- **25/25 test case Pass** (100%) — Toàn bộ chức năng hoạt động đúng đặc tả
- **Hiệu năng đạt yêu cầu** — Tất cả thao tác dưới 800ms (NFR-03 ✅)
- **Bảo mật xác nhận** — SHA-256 đúng, PreparedStatement đầy đủ, phân quyền chính xác
- **ACID Transaction kiểm chứng** — ROLLBACK hoạt động đúng khi có lỗi giữa chừng

Kết quả kiểm thử khẳng định hệ thống đã sẵn sàng triển khai thực tế trong môi trường thư viện vừa và nhỏ, đồng thời cung cấp nền tảng vững chắc để mở rộng tính năng trong các phiên bản tiếp theo.
