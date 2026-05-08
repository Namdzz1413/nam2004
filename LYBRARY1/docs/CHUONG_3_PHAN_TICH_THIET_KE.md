# CHƯƠNG 3: PHÂN TÍCH VÀ THIẾT KẾ PHẦN MỀM
***(3 điểm — Tiếp cận Hướng Đối Tượng)***

---

## PHẦN A: PHÂN TÍCH HỆ THỐNG

---

## A.1. PHÂN TÍCH CẤU TRÚC

### A.1.1. Phương pháp tiếp cận

Dự án sử dụng phương pháp **Hướng Đối Tượng (Object-Oriented Analysis and Design — OOAD)** với bộ ký hiệu chuẩn **UML 2.x**. Quá trình phân tích xác định:
- **Các lớp đối tượng** (Classes) và quan hệ giữa chúng
- **Hành vi hệ thống** qua các biểu đồ tương tác (Sequence, Activity)
- **Trạng thái vòng đời** của các đối tượng cốt lõi (State Diagram)

### A.1.2. Phân tích đối tượng — Class Diagram

*Xem Class Diagram tại:* `docs/class_diagram_fixed_1768125359629.png`

Hệ thống tổ chức thành **4 package** theo kiến trúc phân tầng rõ ràng:

---

#### Package `model` — Lớp Thực thể (Entity)

Mỗi lớp model ánh xạ 1-1 với một bảng trong CSDL.

| Lớp | Thuộc tính | Kiểu dữ liệu | Ghi chú |
|---|---|---|---|
| **`Sach`** | sachId | int | Khóa chính, tự tăng |
| | tieuDe | String | Bắt buộc |
| | tacGia | String | |
| | nhaXuatBan | String | |
| | namXuatBan | int | |
| | soLuong | int | ≥ 0 |
| | theLoaiId | int | FK → TheLoai |
| **`DocGia`** | docGiaId | int | Khóa chính |
| | hoTen | String | Bắt buộc |
| | ngaySinh | Date | Ngày sinh |
| | dienThoai | String | Số điện thoại |
| | email | String | Email liên hệ |
| **`TheLoai`** | theLoaiId | int | Khóa chính |
| | tenTheLoai | String | NOT NULL |
| **`PhieuMuon`** | phieuMuonId | int | Khóa chính |
| | docGiaId | int | FK → DocGia |
| | ngayMuon | Date | NOT NULL |
| | ngayHenTra | Date | NOT NULL |
| | ngayTraThucTe | Date | NULL nếu chưa trả |
| | trangThai | String | "ĐANG MƯỢN" / "ĐÃ TRẢ" |
| **`ChiTietPhieuMuon`** | chiTietId | int | Khóa chính |
| | phieuMuonId | int | FK → PhieuMuon |
| | sachId | int | FK → Sach |
| **`NguoiDung`** | userId | int | Khóa chính |
| | tenNguoiDung | String | Duy nhất, NOT NULL |
| | matKhau | String | SHA-256 hash, NVARCHAR(256) |
| | vaiTro | String | "ADMIN" / "LIBRARIAN" |

---

#### Package `dao` — Lớp Truy xuất Dữ liệu (Data Access Object)

Mỗi DAO chịu trách nhiệm duy nhất cho 1 thực thể. Toàn bộ câu lệnh SQL dùng `PreparedStatement`.

| Lớp DAO | Phương thức | Mô tả | Ghi chú |
|---|---|---|---|
| **`SachDAO`** | `getAll()` | Lấy toàn bộ danh sách sách | JOIN với TheLoai |
| | `getById(id)` | Lấy 1 sách theo ID | |
| | `them(Sach)` | Thêm sách mới | |
| | `sua(Sach)` | Cập nhật thông tin sách | |
| | `xoa(id)` | Xóa sách (kiểm tra BR-05 trước) | |
| | `timKiem(keyword)` | Tìm theo tiêu đề/tác giả/thể loại | LIKE '%keyword%' |
| **`DocGiaDAO`** | `getAll()` | Lấy toàn bộ danh sách độc giả | |
| | `them(DocGia)` | Thêm độc giả mới | Kiểm tra SĐT duy nhất |
| | `sua(DocGia)` | Cập nhật thông tin | |
| | `xoa(id)` | Xóa độc giả | |
| | `timKiem(keyword)` | Tìm theo tên/SĐT | |
| **`PhieuMuonDAO`** | `getAllDangMuon()` | Lấy phiếu trạng thái ĐANG MƯỢN | |
| | `themPhieuMuon(pm)` | Tạo phiếu mượn | **JDBC Transaction** |
| | `traSach(id)` | Xử lý trả sách | **JDBC Transaction** |
| | `thongKeTongQuan()` | Đếm tổng sách/ĐG/phiếu/quá hạn | |
| | `thongKeTheoTheLoai()` | Thống kê theo thể loại | |
| | `getQuaHan()` | Danh sách phiếu quá hạn | |
| **`TheLoaiDAO`** | `getAll()` | Lấy danh sách thể loại | |
| | `them/sua/xoa` | CRUD thể loại | |
| **`NguoiDungDAO`** | `checkLogin(user,hash)` | Xác thực đăng nhập | So sánh hash SHA-256 |
| | `getAll()` | Lấy danh sách tài khoản | |
| | `them/sua/xoa` | CRUD tài khoản | Chỉ Admin gọi |

---

#### Package `view` — Lớp Giao diện Người dùng (UI)

| Lớp | Kế thừa | Chức năng chính |
|---|---|---|
| `GiaoDienDangNhap` | `JFrame` | Form đăng nhập, gọi `NguoiDungDAO.checkLogin()` |
| `GiaoDienChinh` | `JFrame` | Cửa sổ chính: Sidebar + `CardLayout` nội dung |
| `PanelTrangChu` | `JPanel` | Dashboard 4 stat card + biểu đồ tổng quan |
| `PanelQuanLySach` | `JPanel` | CRUD sách + tìm kiếm real-time `JTable` |
| `PanelQuanLyDocGia` | `JPanel` | CRUD độc giả + tìm kiếm |
| `PanelQuanLyMuonTra` | `JPanel` | Tạo phiếu mượn, xử lý trả, xem danh sách |
| `PanelQuanLyTheLoai` | `JPanel` | CRUD thể loại |
| `PanelQuanLyNguoiDung` | `JPanel` | CRUD tài khoản (chỉ Admin) |
| `PanelThongKe` | `JPanel` | Biểu đồ cột/tròn JFreeChart + bảng quá hạn |

---

#### Package `util` — Lớp Tiện ích

| Lớp | Chức năng | Kỹ thuật |
|---|---|---|
| `TrinhKetNoiCSDL` | Quản lý kết nối SQL Server tập trung | Windows Auth, JDBC URL |
| `TrinhBaoMat` | Băm mật khẩu SHA-256 | `MessageDigest`, `StandardCharsets.UTF_8` |
| `UIHelper` | Hằng số màu sắc, font chữ, helper tạo UI | `Color`, `Font`, custom button |
| `ChartHelper` | Tạo biểu đồ cột và tròn | `JFreeChart`, `ChartPanel` |
| `ImageHelper` | Xử lý và resize hình ảnh | `BufferedImage`, `Graphics2D` |

### A.1.3. Quan hệ giữa các lớp (Class Relationship)

```
           ┌────────────┐
           │  TheLoai   │  1
           │────────────│◄──────────────────────┐
           │ theLoaiId  │                       │ N
           │ tenTheLoai │           ┌────────────────────┐
           └────────────┘           │       Sach         │
                                    │────────────────────│
                                    │ sachId (PK)        │
           ┌────────────┐           │ tieuDe             │
           │  DocGia    │1          │ soLuong ≥ 0        │
           │────────────│           │ theLoaiId (FK)     │
           │ docGiaId   │           └─────────┬──────────┘
           │ hoTen      │                     │ 1
           └──────┬─────┘                     │
                  │ 1                          │ N
                  │              ┌─────────────────────────┐
                  │ N            │   ChiTietPhieuMuon      │
           ┌──────────────┐ N   │─────────────────────────│
           │  PhieuMuon   │────►│ chiTietId (PK)          │
           │──────────────│ 1   │ phieuMuonId (FK)        │
           │ phieuMuonId  │     │ sachId (FK)             │
           │ trangThai    │     └─────────────────────────┘
           │ tienPhat     │
           └──────────────┘

           ┌────────────────┐
           │  NguoiDung     │ (Độc lập — không FK với thực thể nghiệp vụ)
           │────────────────│
           │ userId (PK)    │
           │ tenNguoiDung   │
           │ matKhau (hash) │
           │ vaiTro         │
           └────────────────┘
```

**Mô tả các quan hệ:**

| Quan hệ | Loại | Bội số | Mô tả |
|---|---|---|---|
| TheLoai → Sach | Association | 1 : N | Một thể loại chứa nhiều sách |
| DocGia → PhieuMuon | Association | 1 : N | Một độc giả có nhiều phiếu mượn |
| PhieuMuon → ChiTietPhieuMuon | Composition | 1 : N | Phiếu xóa thì chi tiết xóa theo (CASCADE) |
| Sach → ChiTietPhieuMuon | Association | 1 : N | Một sách xuất hiện trong nhiều chi tiết phiếu |
| NguoiDung | (Độc lập) | — | Quản lý tài khoản, tách biệt khỏi nghiệp vụ |

---

## A.2. PHÂN TÍCH HÀNH VI

### A.2.1. Biểu đồ trình tự (Sequence Diagram)

#### Sequence 1: Đăng nhập hệ thống

*Xem ảnh:* `docs/sequence_diagram_login_1768133826390.png`

```
Người dùng    GiaoDienDN      TrinhBaoMat     NguoiDungDAO    SQL Server
    │               │               │               │               │
    │─[nhập user/pass]─────────────►│               │               │
    │               │─hashPassword()►│               │               │
    │               │               │─(hash, 64c)──►│               │
    │               │               │               │               │
    │               │─checkLogin(user, hash)────────►│               │
    │               │               │               │─SELECT ───────►│
    │               │               │               │◄──ResultSet────│
    │               │◄──NguoiDung object────────────│               │
    │               │               │               │               │
    │ [Thành công]  │               │               │               │
    │               │─apDungPhanQuyen(vaiTro)        │               │
    │◄──Mở GiaoDienChinh────────────│               │               │
    │               │               │               │               │
    │ [Thất bại]    │               │               │               │
    │◄──Dialog "Sai thông tin"──────│               │               │
```

#### Sequence 2: Tạo phiếu mượn (JDBC Transaction)

*Xem ảnh:* `docs/sequence_borrow_book_1768135965474.png`

```
Staff    PanelMuonTra    PhieuMuonDAO         SQL Server
  │           │               │                    │
  │─[Chọn ĐG, sách, ngày]────►│                    │
  │           │               │─setAutoCommit(false)│
  │           │               │                    │
  │           │               │─INSERT PhieuMuon──►│
  │           │               │◄─Generated Key(ID)─│
  │           │               │                    │
  │           │               │─INSERT ChiTiet (batch)─►│
  │           │               │─UPDATE Sach so_luong-1──►│
  │           │               │                    │
  │           │    [OK]       │─commit()───────────►│
  │◄─"Tạo phiếu thành công"──│                    │
  │           │               │                    │
  │           │    [LỖI]      │─rollback()─────────►│
  │◄─Dialog lỗi kỹ thuật──────│                    │
```

#### Sequence 3: Trả sách

*Xem ảnh:* `docs/sequence_return_book_1768136310286.png`

```
Staff    PanelMuonTra    PhieuMuonDAO              SQL Server
  │           │               │                         │
  │─[Chọn phiếu cần trả]─────►│                         │
  │           │               │─SELECT ChiTiet by ID───►│
  │           │               │◄─danh sách sach_id───────│
  │           │               │                         │
  │           │               │ Tính: tienPhat = MAX(0,  │
  │           │               │  DATEDIFF × 5000)        │
  │           │◄─Hiển thị phạt│                         │
  │─[Xác nhận trả]────────────►│                         │
  │           │               │─setAutoCommit(false)     │
  │           │               │─UPDATE PhieuMuon ───────►│
  │           │               │   trang_thai='ĐÃ TRẢ'   │
  │           │               │   ngay_tra=GETDATE()     │
  │           │               │   tien_phat=?            │
  │           │               │─UPDATE Sach so_luong+1──►│
  │           │               │─commit()────────────────►│
  │◄─"Trả sách thành công"────│                         │
```

### A.2.2. Biểu đồ hoạt động (Activity Diagram)

#### Activity 1: Đăng nhập hệ thống

*Xem ảnh:* `docs/activity_swimlane_login_1768131570587.png`

**Phân làn (Swimlane):**

| Làn | Hành động |
|---|---|
| **Người dùng** | Nhập thông tin → Nhấn Đăng nhập |
| **Hệ thống (UI)** | Kiểm tra trường trống → Gọi TrinhBaoMat → Gọi DAO |
| **CSDL** | Truy vấn NguoiDung → Trả về kết quả |

```
[Bắt đầu]
    │
    ▼
Nhập user/password
    │
    ▼
◇ Trường trỗng? ──── Có ────► Thông báo "nhập đầy đủ" ──┐
    │ Không                                               │
    ▼                                                    │
Băm mật khẩu (SHA-256)                                   │
    │                                                    │
    ▼                                                    │
Truy vấn NguoiDung (user + hash)                        │
    │                                                    │
◇ Tìm thấy? ─────── Không ──► Thông báo "sai thông tin" ─┘
    │ Có                              ▲
    ▼                                │
Nạp GiaoDienChinh theo vaiTro        │
    │                                │
    ▼                                │
Áp dụng phân quyền menu              │
    │                                │
[Kết thúc — Vào hệ thống]           │
```

#### Activity 2: Mượn sách

*Xem ảnh:* `docs/activity_borrow_book_1768132315706.png`

```
[Bắt đầu]
    │
    ▼
Chọn độc giả từ danh sách
    │
    ▼
Chọn sách cần mượn
    │
    ▼
◇ Sách còn trong kho? ── Không ──► Thông báo "Hết sách" ──► [Dừng]
    │ Có
    ▼
Nhập ngày hẹn trả (mặc định = hôm nay + 14 ngày)
    │
    ▼
Xác nhận tạo phiếu
    │
    ▼
[JDBC Transaction bắt đầu]
    │
    ├─ INSERT PhieuMuon
    ├─ INSERT ChiTietPhieuMuon (batch)
    └─ UPDATE Sach so_luong - 1 (batch)
    │
◇ Thành công? ── Không ──► ROLLBACK ──► Thông báo lỗi ──► [Dừng]
    │ Có
    ▼
COMMIT
    │
    ▼
Thông báo "Tạo phiếu thành công"
    │
[Kết thúc]
```

#### Activity 3: Trả sách

*Xem ảnh:* `docs/activity_return_book_1768132845741.png`

```
[Bắt đầu]
    │
    ▼
Chọn phiếu mượn cần trả (từ danh sách ĐANG MƯỢN)
    │
    ▼
Hệ thống tính: tienPhat = MAX(0, DATEDIFF × 5.000đ)
    │
    ▼
Hiển thị: Thông tin phiếu + Số ngày trễ + Tiền phạt
    │
    ▼
◇ Nhân viên xác nhận? ── Không ──► Hủy ──► [Dừng]
    │ Có
    ▼
[JDBC Transaction bắt đầu]
    │
    ├─ UPDATE PhieuMuon SET trang_thai='ĐÃ TRẢ', tien_phat=?
    └─ UPDATE Sach SET so_luong + 1 (với từng sách trong chi tiết)
    │
◇ Thành công? ── Không ──► ROLLBACK ──► Thông báo lỗi
    │ Có
    ▼
COMMIT
    │
    ▼
Thông báo "Trả sách thành công"
    │
[Kết thúc]
```

### A.2.3. Biểu đồ trạng thái (State Diagram)

#### State 1: Vòng đời Phiếu Mượn

```
             [Tạo phiếu mượn]
  ●─────────────────────────────────►┌───────────────┐
                                     │  ĐANG MƯỢN    │
                                     │               │
                                     └───────┬───────┘
                                             │
              ┌──────────────────────────────┼───────────────────────┐
              │                             │                        │
    [Ngày hiện tại > ngay_hen_tra]   [Trả đúng hạn]       [Trả quá hạn]
    [Hệ thống tự phát hiện]           [tienPhat = 0]       [tienPhat > 0]
              │                             │                        │
              ▼                             ▼                        ▼
     ┌────────────────┐           ┌──────────────┐        ┌──────────────────┐
     │   QUÁ HẠN      │           │   ĐÃ TRẢ    │        │ ĐÃ TRẢ (có phạt)│
     │ (detected)     │           │ (đúng hạn)  │        │                  │
     └───────┬────────┘           └──────────────┘        └──────────────────┘
             │                         ●─ (Trạng thái kết thúc)
     [Nhân viên xử lý trả]
             │
             ▼
    ┌──────────────────┐
    │ ĐÃ TRẢ (có phạt)│
    └──────────────────┘
              ● (Kết thúc)
```

**Mô tả các trạng thái:**

| Trạng thái | Điều kiện | Lưu trong DB |
|---|---|---|
| `ĐANG MƯỢN` | Phiếu vừa được tạo | `trang_thai = N'ĐANG MƯỢN'` |
| Quá hạn *(logic)* | `GETDATE() > ngay_hen_tra` AND `trang_thai = ĐANG MƯỢN` | Không lưu riêng, tính lúc query |
| `ĐÃ TRẢ` (đúng hạn) | Trả trước/đúng ngày hẹn | `trang_thai = N'ĐÃ TRẢ'`, `tien_phat = 0` |
| `ĐÃ TRẢ` (có phạt) | Trả sau ngày hẹn | `trang_thai = N'ĐÃ TRẢ'`, `tien_phat > 0` |

#### State 2: Vòng đời Sách

```
        [Thêm sách / Nhập kho]
  ●────────────────────────────►┌─────────────────┐
                                │  TRONG KHO      │◄───────────────┐
                                │  (so_luong > 0) │                │
                                └────────┬────────┘    [UPDATE +1  │
                                         │              Trả sách]  │
                              [UPDATE -1: Tạo phiếu mượn]          │
                                         │                          │
                                ┌────────▼────────┐                │
                                │  ĐÃ CHO MƯỢN   │────────────────┘
                                │ (so_luong == 0) │
                                └─────────────────┘
```

---

## PHẦN B: THIẾT KẾ HỆ THỐNG

---

## B.1. THIẾT KẾ KIẾN TRÚC TỔNG THỂ

### B.1.1. Kiến trúc Logic — 3 tầng (3-Tier)

```
┌──────────────────────────────────────────────────────────────┐
│                TẦNG TRÌNH BÀY (Presentation Layer)           │
│  GiaoDienDangNhap │ GiaoDienChinh │ Panel* (9 panels)        │
│  → Nhận input người dùng → Gọi DAO → Hiển thị kết quả       │
└────────────────────────────┬─────────────────────────────────┘
                             │ Gọi phương thức DAO
┌────────────────────────────▼─────────────────────────────────┐
│           TẦNG NGHIỆP VỤ & DỮ LIỆU (Business + Data Layer)  │
│  SachDAO │ DocGiaDAO │ PhieuMuonDAO │ TheLoaiDAO │ NguoiDungDAO│
│  → SQL + PreparedStatement + JDBC Transaction (ACID)         │
└────────────────────────────┬─────────────────────────────────┘
                             │ JDBC (mssql-jdbc.jar)
┌────────────────────────────▼─────────────────────────────────┐
│                   TẦNG DỮ LIỆU (Data Layer)                  │
│   SQL Server 2019 Express — DuAn_QuanLyThuVien               │
│   6 bảng: TheLoai, Sach, DocGia, PhieuMuon, ChiTiet, NguoiDung│
└──────────────────────────────────────────────────────────────┘
```

**Lý do chọn kiến trúc 3 tầng:**
- Tách biệt hoàn toàn UI và logic CSDL → dễ bảo trì, thay thế
- DAO Pattern: thay CSDL (SQL Server → MySQL) chỉ cần sửa DAO
- Mỗi lớp có trách nhiệm rõ ràng (Single Responsibility)

### B.1.2. Component View (Biểu đồ thành phần)

```
┌──────────────────────────────────────────────────────┐
│              <<application>> QLTHUVIEN.jar            │
│                                                      │
│  ┌────────────┐   ┌────────────┐   ┌──────────────┐  │
│  │ <<pkg>>    │   │ <<pkg>>    │   │ <<pkg>>      │  │
│  │   view     │──►│    dao     │──►│    util      │  │
│  │ (9 panels) │   │ (5 DAOs)   │   │ (5 helpers)  │  │
│  └────────────┘   └────────────┘   └──────────────┘  │
│        │               │                             │
│        └───────┬────────┘                            │
│              ┌─▼──────────┐                          │
│              │ <<pkg>>    │                          │
│              │   model    │                          │
│              │ (6 entities│                          │
│              └────────────┘                          │
└───────────────────┬──────────────────────────────────┘
                    │ depends on
        ┌───────────┴────────────┐
        │                        │
┌───────▼──────────┐  ┌──────────▼───────────┐
│ mssql-jdbc-12.jar│  │  jfreechart-1.5.jar  │
│ (JDBC Driver)    │  │  (Chart Library)     │
└──────────────────┘  └──────────────────────┘
```

### B.1.3. Deployment View (Biểu đồ triển khai)

```
┌─────────────────────────────────────────────────────────┐
│                <<device>> Máy tính thư viện             │
│                OS: Windows 10/11 (64-bit)               │
│                                                         │
│   ┌─────────────────────────────────────────────────┐  │
│   │           <<execution environment>>              │  │
│   │              JVM — OpenJDK 17 LTS               │  │
│   │                                                  │  │
│   │   ┌─────────────────────────────────────────┐   │  │
│   │   │     <<artifact>> QLTHUVIEN.jar           │   │  │
│   │   │  ├── doan.qlthuvien.view (Swing UI)      │   │  │
│   │   │  ├── doan.qlthuvien.dao  (JDBC)          │   │  │
│   │   │  ├── doan.qlthuvien.model (Entities)     │   │  │
│   │   │  └── doan.qlthuvien.util (Helpers)       │   │  │
│   │   └─────────────────────────────────────────┘   │  │
│   └──────────────────────┬──────────────────────────┘  │
│                          │ JDBC / Named Pipe / TCP 1433  │
│   ┌──────────────────────▼──────────────────────────┐  │
│   │        <<execution environment>>                 │  │
│   │         SQL Server 2019 Express                  │  │
│   │   Instance : NAMPERO04\SQLEXPRESS                │  │
│   │   Database : DuAn_QuanLyThuVien                  │  │
│   │   Auth     : Windows Integrated Security         │  │
│   └─────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
```

> **Kiến trúc 2-tier:** Client và DB chạy trên cùng một máy — phù hợp thư viện nhỏ. Tương lai có thể tách DB ra máy chủ riêng (3-tier vật lý) mà không cần thay đổi code DAO.

### B.1.4. Ánh xạ Use Case → Thiết kế

| Use Case | Lớp View xử lý | Phương thức DAO | Giao dịch |
|---|---|---|---|
| UC-01: Đăng nhập | `GiaoDienDangNhap` | `NguoiDungDAO.checkLogin()` | Không |
| UC-02: Mượn sách | `PanelQuanLyMuonTra` | `PhieuMuonDAO.themPhieuMuon()` | ✅ ACID |
| UC-03: Trả sách | `PanelQuanLyMuonTra` | `PhieuMuonDAO.traSach()` | ✅ ACID |
| UC-04: CRUD Sách | `PanelQuanLySach` | `SachDAO.them/sua/xoa/timKiem()` | Không |
| UC-05: CRUD Độc giả | `PanelQuanLyDocGia` | `DocGiaDAO.them/sua/xoa()` | Không |
| UC-06: Thống kê | `PanelThongKe` | `PhieuMuonDAO.thongKe*()` | Không |
| UC-07: CRUD Thể loại | `PanelQuanLyTheLoai` | `TheLoaiDAO.*()` | Không |
| UC-08: CRUD Tài khoản | `PanelQuanLyNguoiDung` | `NguoiDungDAO.them/sua/xoa()` | Không |

---

## B.2. THIẾT KẾ CSDL CHI TIẾT

### B.2.1. ERD (Entity Relationship Diagram)

*Xem ERD Diagram tại:* `docs/erd_diagram_library_1768122372979.png`

### B.2.2. Đặc tả bảng dữ liệu vật lý

**Bảng 1: NguoiDung** — Lưu thông tin tài khoản người dùng hệ thống

| STT | Tên cột | Kiểu dữ liệu | Độ rộng | Ràng buộc | Mô tả |
|:---:|---|---|:---:|---|---|
| 1 | user_id | INT | — | PK, IDENTITY(1,1), NOT NULL | Mã người dùng, tự tăng |
| 2 | ten_nguoi_dung | NVARCHAR | 50 | NOT NULL, UNIQUE | Tên đăng nhập (duy nhất) |
| 3 | mat_khau | NVARCHAR | 256 | NOT NULL | Mật khẩu băm SHA-256 |
| 4 | vai_tro | NVARCHAR | 20 | NOT NULL, CHECK IN ('ADMIN','LIBRARIAN') | Vai trò người dùng |

---

**Bảng 2: TheLoai** — Lưu danh mục thể loại sách

| STT | Tên cột | Kiểu dữ liệu | Độ rộng | Ràng buộc | Mô tả |
|:---:|---|---|:---:|---|---|
| 1 | the_loai_id | INT | — | PK, IDENTITY(1,1), NOT NULL | Mã thể loại, tự tăng |
| 2 | ten_the_loai | NVARCHAR | 100 | NOT NULL | Tên thể loại sách |

---

**Bảng 3: Sach** — Lưu thông tin sách trong kho thư viện

| STT | Tên cột | Kiểu dữ liệu | Độ rộng | Ràng buộc | Mô tả |
|:---:|---|---|:---:|---|---|
| 1 | sach_id | INT | — | PK, IDENTITY(1,1), NOT NULL | Mã sách, tự tăng |
| 2 | tieu_de | NVARCHAR | 200 | NOT NULL | Tiêu đề sách |
| 3 | tac_gia | NVARCHAR | 150 | NULL | Tên tác giả |
| 4 | nha_xuat_ban | NVARCHAR | 150 | NULL | Nhà xuất bản |
| 5 | nam_xuat_ban | INT | — | NULL | Năm xuất bản |
| 6 | so_luong | INT | — | NOT NULL | Số lượng tồn kho hiện tại |
| 7 | the_loai_id | INT | — | NULL, FK → TheLoai(the_loai_id) | Mã thể loại (khóa ngoại) |
| 8 | ngay_nhap | DATETIME | — | DEFAULT GETDATE() | Ngày giờ nhập sách vào hệ thống (tự động) |

---

**Bảng 4: DocGia** — Lưu hồ sơ bạn đọc

| STT | Tên cột | Kiểu dữ liệu | Độ rộng | Ràng buộc | Mô tả |
|:---:|---|---|:---:|---|---|
| 1 | doc_gia_id | INT | — | PK, IDENTITY(1,1), NOT NULL | Mã bạn đọc, tự tăng |
| 2 | ho_ten | NVARCHAR | 150 | NOT NULL | Họ và tên bạn đọc |
| 3 | ngay_sinh | DATE | — | NULL | Ngày tháng năm sinh |
| 4 | dien_thoai | VARCHAR | 20 | NULL | Số điện thoại liên hệ |
| 5 | email | VARCHAR | 100 | NULL | Địa chỉ email |

---

**Bảng 5: PhieuMuon** — Lưu thông tin phiếu mượn sách

| STT | Tên cột | Kiểu dữ liệu | Độ rộng | Ràng buộc | Mô tả |
|:---:|---|---|:---:|---|---|
| 1 | phieu_muon_id | INT | — | PK, IDENTITY(1,1), NOT NULL | Mã phiếu mượn, tự tăng |
| 2 | doc_gia_id | INT | — | NOT NULL, FK → DocGia(doc_gia_id) | Mã bạn đọc (khóa ngoại) |
| 3 | ngay_muon | DATE | — | NOT NULL | Ngày lập phiếu mượn |
| 4 | ngay_hen_tra | DATE | — | NOT NULL | Ngày hẹn trả sách |
| 5 | ngay_tra_thuc_te | DATE | — | NULL | Ngày trả thực tế (NULL nếu chưa trả) |
| 6 | trang_thai | NVARCHAR | 20 | NOT NULL, DEFAULT 'ĐANG MƯỢN', CHECK IN ('ĐANG MƯỢN','ĐÃ TRẢ') | Trạng thái phiếu mượn |
| 7 | tien_phat | INT | — | DEFAULT 0 | Tiền phạt (VNĐ); lưu sau khi trả sách, = 0 nếu đúng hạn |

> **Ghi chú công thức phạt:** `tienPhat = số_ngày_trễ × tổng_số_quyển × 2.000đ`. Giá trị được tính tại tầng ứng dụng và lưu vào cột `tien_phat` khi gọi `phieuMuonDAO.traSach()`.

---

**Bảng 6: ChiTietPhieuMuon** — Lưu chi tiết sách trong từng phiếu mượn

| STT | Tên cột | Kiểu dữ liệu | Độ rộng | Ràng buộc | Mô tả |
|:---:|---|---|:---:|---|---|
| 1 | chi_tiet_id | INT | — | PK, IDENTITY(1,1), NOT NULL | Mã chi tiết, tự tăng |
| 2 | phieu_muon_id | INT | — | NOT NULL, FK → PhieuMuon(phieu_muon_id) | Mã phiếu mượn (khóa ngoại) |
| 3 | sach_id | INT | — | NOT NULL, FK → Sach(sach_id) | Mã sách được mượn (khóa ngoại) |
| 4 | so_luong_muon | INT | — | NOT NULL, DEFAULT 1 | Số quyển mượn của đầu sách này trong phiếu |

---

**Bảng 7: LichSuNhapSach** — Ghi lại lịch sử mỗi lần nhập thêm sách vào kho

| STT | Tên cột | Kiểu dữ liệu | Độ rộng | Ràng buộc | Mô tả |
|:---:|---|---|:---:|---|---|
| 1 | lich_su_id | INT | — | PK, IDENTITY(1,1), NOT NULL | Mã lịch sử, tự tăng |
| 2 | sach_id | INT | — | NOT NULL, FK → Sach(sach_id) | Mã sách được nhập thêm |
| 3 | thoi_gian_nhap | DATETIME | — | DEFAULT GETDATE() | Thời điểm nhập sách (tự động) |
| 4 | so_luong_nhap | INT | — | NOT NULL | Số lượng sách nhập thêm (delta) |

> **Ghi chú:** Bảng này được tự động ghi khi: **(a)** Thêm sách mới (`SachDAO.them()`), hoặc **(b)** Sửa sách mà số lượng mới > số lượng cũ (`SachDAO.sua()`).

### B.2.3. Script DDL SQL Server

Dưới đây là toàn bộ script `TaoCSDL_ThuVien.sql` thực tế của dự án:

```sql
-- Tạo cơ sở dữ liệu mới
CREATE DATABASE DuAn_QuanLyThuVien;
GO
USE DuAn_QuanLyThuVien;
GO

-- 1. Bảng NguoiDung (Người dùng hệ thống)
CREATE TABLE NguoiDung (
    user_id        INT IDENTITY(1,1) PRIMARY KEY,
    ten_nguoi_dung NVARCHAR(50)  NOT NULL UNIQUE,
    mat_khau       NVARCHAR(256) NOT NULL,  -- SHA-256 hex string
    vai_tro        NVARCHAR(20)  NOT NULL
        CHECK (vai_tro IN (N'ADMIN', N'LIBRARIAN'))
);
GO

-- 2. Bảng TheLoai (Thể loại sách)
CREATE TABLE TheLoai (
    the_loai_id  INT IDENTITY(1,1) PRIMARY KEY,
    ten_the_loai NVARCHAR(100) NOT NULL
);
GO

-- 3. Bảng Sach (Sách)
CREATE TABLE Sach (
    sach_id      INT IDENTITY(1,1) PRIMARY KEY,
    tieu_de      NVARCHAR(200) NOT NULL,
    tac_gia      NVARCHAR(150),
    nha_xuat_ban NVARCHAR(150),
    nam_xuat_ban INT,
    so_luong     INT NOT NULL,
    the_loai_id  INT,
    ngay_nhap    DATETIME DEFAULT GETDATE(),  -- Ngày giờ nhập sách (tự động)
    FOREIGN KEY (the_loai_id) REFERENCES TheLoai(the_loai_id)
);
GO

-- 4. Bảng DocGia (Độc giả / Bạn đọc)
CREATE TABLE DocGia (
    doc_gia_id INT IDENTITY(1,1) PRIMARY KEY,
    ho_ten     NVARCHAR(150) NOT NULL,
    ngay_sinh  DATE,
    dien_thoai VARCHAR(20),
    email      VARCHAR(100)
);
GO

-- 5. Bảng PhieuMuon (Phiếu mượn)
CREATE TABLE PhieuMuon (
    phieu_muon_id    INT IDENTITY(1,1) PRIMARY KEY,
    doc_gia_id       INT  NOT NULL,
    ngay_muon        DATE NOT NULL,
    ngay_hen_tra     DATE NOT NULL,
    ngay_tra_thuc_te DATE,
    trang_thai       NVARCHAR(20) NOT NULL
        CHECK (trang_thai IN (N'ĐANG MƯỢN', N'ĐÃ TRẢ'))
        DEFAULT N'ĐANG MƯỢN',
    tien_phat        INT DEFAULT 0,           -- Tiền phạt (VNĐ), lưu khi trả sách
    FOREIGN KEY (doc_gia_id) REFERENCES DocGia(doc_gia_id)
);
GO

-- 6. Bảng ChiTietPhieuMuon (Chi tiết sách trong phiếu mượn)
CREATE TABLE ChiTietPhieuMuon (
    chi_tiet_id   INT IDENTITY(1,1) PRIMARY KEY,
    phieu_muon_id INT NOT NULL,
    sach_id       INT NOT NULL,
    so_luong_muon INT NOT NULL DEFAULT 1,     -- Số quyển mượn của đầu sách này
    FOREIGN KEY (phieu_muon_id) REFERENCES PhieuMuon(phieu_muon_id),
    FOREIGN KEY (sach_id)       REFERENCES Sach(sach_id)
);
GO

-- 7. Bảng LichSuNhapSach (Lịch sử nhập sách vào kho)
CREATE TABLE LichSuNhapSach (
    lich_su_id     INT IDENTITY(1,1) PRIMARY KEY,
    sach_id        INT NOT NULL,
    thoi_gian_nhap DATETIME DEFAULT GETDATE(),
    so_luong_nhap  INT NOT NULL,
    FOREIGN KEY (sach_id) REFERENCES Sach(sach_id)
);
GO

-- Dữ liệu mẫu: mật khẩu '123' → SHA-256
-- a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3
INSERT INTO NguoiDung (ten_nguoi_dung, mat_khau, vai_tro) VALUES
(N'admin',    N'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', N'ADMIN'),
(N'thuthu01', N'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', N'LIBRARIAN');
GO
```

---

## B.3. THIẾT KẾ GIAO DIỆN NGƯỜI DÙNG

### B.3.1. Bảng màu sắc & Font chữ

| Thành phần | Giá trị | Mục đích |
|---|---|---|
| Sidebar - Gradient trên | `RGB(99, 102, 241)` — Indigo | Tạo nền sidebar hiện đại |
| Sidebar - Gradient dưới | `RGB(168, 85, 247)` — Purple | Hiệu ứng gradient ombre |
| Nút chính (Primary) | `RGB(66, 133, 244)` — Google Blue | Xác nhận, Lưu, Tìm kiếm |
| Nút thành công (Success) | `RGB(52, 168, 83)` — Green | Xác nhận trả sách |
| Nút nguy hiểm (Danger) | `RGB(234, 67, 53)` — Red | Xóa, cảnh báo |
| Nền panel | `RGB(248, 250, 252)` — Grayish White | Nền nội dung chính |
| Chữ chính | `RGB(30, 41, 59)` — Dark Slate | Văn bản trong bảng |
| Font toàn hệ thống | Segoe UI | Tiêu chuẩn trên Windows |
| Size thường | 13 – 14pt | Nội dung JTable |
| Size tiêu đề | 16 – 18pt Bold | Header panel |

### B.3.2. Layout giao diện chính

```
┌───────────────────────────────────────────────────────────────────┐
│  HeaderBar: [📚 Hệ thống QLTV]──────────────[👤 admin][Đăng xuất]│
├──────────────────┬────────────────────────────────────────────────┤
│  SIDEBAR         │              VÙNG NỘI DUNG CHÍNH               │
│  (Gradient       │          (CardLayout — đổi theo menu)           │
│   Indigo-Purple) │                                                 │
│ ┌──────────────┐ │  ┌──────────────────────────────────────────┐  │
│ │ 🏠 Trang chủ │ │  │  [Tiêu đề Panel]              [+ Thêm]  │  │
│ │ 📚 Sách      │ │  ├──────────────────────────────────────────┤  │
│ │ 👥 Độc giả   │ │  │  Tìm kiếm: [________________] [🔍]      │  │
│ │ 📋 Mượn/Trả  │ │  ├────┬──────────────┬─────────┬──────────┤  │
│ │ 🏷️ Thể loại  │ │  │ ID │   Tiêu đề   │  Tác giả│  SL  │TL │  │
│ │ 📊 Thống kê  │ │  ├────┼──────────────┼─────────┼──────────┤  │
│ │ ──────────── │ │  │  1 │ Java OOP ... │ Author  │   5  │IT │  │
│ │ 👤 TK hệ thống│ │  │  2 │ SQL Server  │ MS      │   3  │DB │  │
│ │ (Chỉ Admin)  │ │  └────┴──────────────┴─────────┴──────────┘  │
│ └──────────────┘ │  [✏️ Sửa]     [🗑️ Xóa]     [🔄 Làm mới]     │
└──────────────────┴────────────────────────────────────────────────┘
```

### B.3.3. Thiết kế màn hình chi tiết

#### Màn hình Trang chủ (Dashboard)

```
┌──────────────────────────────────────────────────────────────┐
│              BẢNG ĐIỀU KHIỂN TỔNG QUAN                       │
│                                                              │
│  ┌──────────────┐ ┌──────────────┐ ┌──────────┐ ┌─────────┐ │
│  │  📚 Sách     │ │  👥 Độc giả  │ │ 📋Mượn  │ │ ⚠️Quá  │ │
│  │   1.250      │ │    320       │ │   45     │ │  hạn: 7 │ │
│  │   đầu        │ │   người      │ │  phiếu  │ │  phiếu  │ │
│  └──────────────┘ └──────────────┘ └──────────┘ └─────────┘ │
│                                                              │
│  ┌──────────────────────────────┐  ┌──────────────────────┐  │
│  │  Biểu đồ Cột: Sách/Thể loại │  │  Biểu đồ Tròn: Tỉ lệ│  │
│  │  [████ CNTT: 350]            │  │  [Đang mượn / Trong  │  │
│  │  [██ Văn học: 200]           │  │   kho]               │  │
│  │  [█ Kinh tế: 100]            │  │                      │  │
│  └──────────────────────────────┘  └──────────────────────┘  │
└──────────────────────────────────────────────────────────────┘
```

#### Màn hình Tạo phiếu mượn

```
┌──────────────────────────────────────────────────────────────┐
│                    TẠO PHIẾU MƯỢN MỚI                        │
│                                                              │
│  Độc giả: [Tìm theo tên/SĐT _____________________________ ▼] │
│  ─────────────────────────────────────────────────────────── │
│  Chọn sách:                                                  │
│  ┌─────────────────────────────────────────────────────────┐ │
│  │ ☑  Java OOP - Author A          (Còn: 3)               │ │
│  │ ☐  SQL Server - Author B        (Còn: 1)               │ │
│  │ ☑  Giải tích - Author C         (Còn: 5)               │ │
│  └─────────────────────────────────────────────────────────┘ │
│  Ngày hẹn trả: [04/18/2026]  (mặc định: hôm nay + 14 ngày)  │
│                                                              │
│              [✅ Xác nhận tạo phiếu]  [❌ Hủy]              │
└──────────────────────────────────────────────────────────────┘
```

---

## B.4. THIẾT KẾ BẢO MẬT

### B.4.1. Luồng bảo mật mật khẩu (SHA-256)

```
                    ┌──────────────────────────────────┐
Nhập "admin123" ───►│  TrinhBaoMat.hashPassword()      │
                    │  MessageDigest("SHA-256")         │
                    │  digest(pass.getBytes("UTF-8"))   │
                    │  bytesToHex(hashBytes)            │
                    └──────────────┬───────────────────┘
                                   │
                                   ▼
              "240be518fabd2724ddb6f04eeb1da5967448d7e..." (64 ký tự)
                                   │
                                   ▼
                    So sánh với cột `mat_khau` trong DB
                    (Không giải mã ngược được — One-Way)
```

### B.4.2. Cơ chế phòng SQL Injection

```java
// ❌ KHÔNG AN TOÀN — Dễ bị tấn công
String sql = "SELECT * FROM NguoiDung WHERE ten_nguoi_dung='" + user + "'";
// Tấn công: user = "' OR '1'='1" → truy cập không cần pass

// ✅ AN TOÀN — PreparedStatement
String sql = "SELECT * FROM NguoiDung WHERE ten_nguoi_dung=? AND mat_khau=?";
PreparedStatement ps = conn.prepareStatement(sql);
ps.setString(1, username);      // Tham số được escape tự động
ps.setString(2, hashedPass);
```

### B.4.3. Phân quyền RBAC

```
                    ┌─────────────────┐
                    │  GiaoDienChinh  │
                    │  .apDungPhanQuyenMenu(user)
                    └────────┬────────┘
                             │
          ┌──────────────────┼──────────────────┐
          │                                     │
    [vaiTro == "ADMIN"]               [vaiTro == "STAFF"]
          │                                     │
          ▼                                     ▼
  btnTaiKhoan.setVisible(TRUE)     btnTaiKhoan.setVisible(FALSE)
  (Thấy toàn bộ menu)               (Ẩn menu Tài khoản)
```

| Chức năng | ADMIN | STAFF |
|---|:---:|:---:|
| Đăng nhập | ✅ | ✅ |
| Quản lý Sách (CRUD) | ✅ | ✅ |
| Quản lý Độc giả (CRUD) | ✅ | ✅ |
| Mượn/Trả sách | ✅ | ✅ |
| Xem thống kê | ✅ | ✅ |
| Quản lý Thể loại | ✅ | ✅ |
| **Quản lý Tài khoản** | ✅ | ❌ |

---

## B.5. KẾT LUẬN CHƯƠNG 3

Chương 3 đã hoàn thiện đầy đủ quá trình phân tích và thiết kế theo phương pháp hướng đối tượng:

**Kết quả Phân tích:**
| Artefact | Số lượng | Nội dung |
|---|:---:|---|
| Class Diagram | 1 | 6 Entity + 5 DAO + 9 View + 5 Util = 25 lớp |
| Sequence Diagram | 3 | Đăng nhập, Mượn sách, Trả sách |
| Activity Diagram | 3 | Đăng nhập, Mượn sách, Trả sách (có swimlane) |
| State Diagram | 2 | Phiếu Mượn (4 trạng thái), Sách (2 trạng thái) |

**Kết quả Thiết kế:**
| Hạng mục | Kết quả |
|---|---|
| Kiến trúc | 3-Tier + DAO Pattern |
| CSDL | 6 bảng, đủ PK/FK/CHECK/INDEX |
| Bảo mật | SHA-256 + PreparedStatement + RBAC |
| Giao diện | Segoe UI + Indigo-Purple Gradient + CardLayout |
| Biểu đồ kiến trúc | Component View + Deployment View |

Toàn bộ thiết kế là nền tảng cho giai đoạn **Lập trình** ở Chương 4.


