# CHƯƠNG 4: LẬP TRÌNH
***(3 điểm)***

---

## 4.1. MÔI TRƯỜNG PHÁT TRIỂN

### 4.1.1. Cấu hình phần cứng

| Thành phần | Cấu hình |
|---|---|
| CPU | Intel Core i5 (thế hệ 10 trở lên) |
| RAM | 8 GB |
| Ổ cứng | SSD 256 GB |
| Màn hình | Full HD 1920 × 1080 |
| Hệ điều hành | Windows 10/11 (64-bit) |

### 4.1.2. Cấu hình phần mềm

| Phần mềm | Phiên bản | Mục đích |
|---|---|---|
| Java Development Kit (JDK) | 17 LTS (OpenJDK) | Trình biên dịch và runtime |
| Apache NetBeans IDE | 21 | Môi trường phát triển |
| Microsoft SQL Server | 2019 Express | Hệ quản trị CSDL |
| SQL Server Management Studio (SSMS) | 19.x | Quản trị CSDL |
| Microsoft JDBC Driver for SQL Server | 12.x | Kết nối Java ↔ SQL Server |
| JFreeChart | 1.5.x | Thư viện biểu đồ |
| Git | 2.x | Quản lý phiên bản |

### 4.1.3. Cấu hình kết nối CSDL

```
Server Name : NAMPERO04\SQLEXPRESS
Database    : DuAn_QuanLyThuVien
Auth mode   : Windows Integrated Security (không cần user/pass)
Driver class: com.microsoft.sqlserver.jdbc.SQLServerDriver
JDBC URL    : jdbc:sqlserver://NAMPERO04\SQLEXPRESS;
              databaseName=DuAn_QuanLyThuVien;
              integratedSecurity=true;
              encrypt=true;
              trustServerCertificate=true;
```

---

## 4.2. CẤU TRÚC PROJECT

### 4.2.1. Sơ đồ package

```
doan.qlthuvien/                  ← Root package
│
├── App.java                     ← Entry point (main method)
│
├── model/                       ← Package entity (7 lớp)
│   ├── Sach.java
│   ├── DocGia.java
│   ├── PhieuMuon.java
│   ├── ChiTietPhieuMuon.java
│   ├── TheLoai.java
│   ├── NguoiDung.java
│   └── LichSuNhapSach.java
│
├── dao/                         ← Package DAO (5 lớp)
│   ├── SachDAO.java
│   ├── DocGiaDAO.java
│   ├── PhieuMuonDAO.java
│   ├── TheLoaiDAO.java
│   └── NguoiDungDAO.java
│
├── view/                        ← Package giao diện (9 lớp)
│   ├── GiaoDienDangNhap.java
│   ├── GiaoDienChinh.java
│   ├── PanelTrangChu.java
│   ├── PanelQuanLySach.java
│   ├── PanelQuanLyDocGia.java
│   ├── PanelQuanLyMuonTra.java
│   ├── PanelQuanLyTheLoai.java
│   ├── PanelQuanLyNguoiDung.java
│   └── PanelThongKe.java
│
└── util/                        ← Package tiện ích (5 lớp)
    ├── TrinhKetNoiCSDL.java
    ├── TrinhBaoMat.java
    ├── UIHelper.java
    ├── ChartHelper.java
    └── ImageHelper.java
```

### 4.2.2. Bảng thống kê file

| Package | Số file | Tổng dòng code (ước tính) |
|---|:---:|:---:|
| `model` | 7 | ~250 |
| `dao` | 5 | ~500 |
| `view` | 9 | ~1.600 |
| `util` | 5 | ~350 |
| Root (App.java) | 1 | ~30 |
| **Tổng** | **27** | **~2.730** |

---

## 4.3. CODE TIÊU BIỂU

### 4.3.1. Kết nối CSDL — `TrinhKetNoiCSDL.java`

Lớp này quản lý kết nối tập trung đến SQL Server. Toàn bộ DAO đều gọi `TrinhKetNoiCSDL.getConnection()` để lấy connection.

```java
package doan.qlthuvien.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class TrinhKetNoiCSDL {
    private static final String SERVER_NAME   = "NAMPERO04\\SQLEXPRESS";
    private static final String DATABASE_NAME = "DuAn_QuanLyThuVien";

    public static Connection getConnection() {
        Connection conn = null;
        try {
            String url = String.format(
                "jdbc:sqlserver://%s;databaseName=%s;" +
                "integratedSecurity=true;encrypt=true;trustServerCertificate=true;",
                SERVER_NAME, DATABASE_NAME);

            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            conn = DriverManager.getConnection(url);

        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                "Không tìm thấy SQL Server JDBC Driver.\n" +
                "Thêm thư viện mssql-jdbc.jar vào project.",
                "Lỗi Driver", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Lỗi kết nối CSDL: " + e.getMessage(),
                "Lỗi Kết Nối", JOptionPane.ERROR_MESSAGE);
        }
        return conn;
    }
}
```

**Nhận xét:** Sử dụng Windows Authentication (`integratedSecurity=true`) — không cần username/password trong code, tăng bảo mật và tiện lợi triển khai.

---

### 4.3.2. Bảo mật mật khẩu — `TrinhBaoMat.java`

Băm mật khẩu một chiều bằng SHA-256. Mật khẩu plain text **không bao giờ** được lưu vào CSDL.

```java
package doan.qlthuvien.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class TrinhBaoMat {

    /**
     * Băm mật khẩu bằng SHA-256
     * @param password Mật khẩu gốc (plain text)
     * @return Chuỗi hex 64 ký tự (đã mã hóa)
     */
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(
                password.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hashBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Không tìm thấy thuật toán SHA-256.", e);
        }
    }

    private static String bytesToHex(byte[] hash) {
        StringBuilder hexString = new StringBuilder(2 * hash.length);
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
```

**Ví dụ:**

| Input | SHA-256 Output |
|---|---|
| `"admin123"` | `240be518fabd2724ddb6f04eeb1da5967448d7e...` (64 ký tự) |
| `"12345"` | `5994471abb01112afcc18159f6cc74b4f511b99...` (64 ký tự) |

---

### 4.3.3. Transaction — `PhieuMuonDAO.java` — Tạo phiếu mượn

Đây là thao tác phức tạp nhất, yêu cầu **Transaction ACID** để đảm bảo tính toàn vẹn: nếu bất kỳ bước nào thất bại, toàn bộ dữ liệu được phục hồi (ROLLBACK).

```java
/**
 * Tạo phiếu mượn sách — TRANSACTION gồm 3 bước:
 * 1. INSERT PhieuMuon         → lấy phieu_muon_id tự tăng
 * 2. INSERT ChiTietPhieuMuon  → 1 row cho mỗi sách mượn (batch)
 * 3. UPDATE Sach so_luong - 1 → giảm tồn kho từng sách (batch)
 * Nếu lỗi → ROLLBACK; nếu thành công → COMMIT
 */
public void themPhieuMuon(PhieuMuon phieuMuon) throws SQLException {
    Connection conn = null;
    try {
        conn = TrinhKetNoiCSDL.getConnection();
        conn.setAutoCommit(false);  // ← BẮT ĐẦU TRANSACTION

        // BƯỚC 1: INSERT PhieuMuon
        String sqlPM = "INSERT INTO PhieuMuon " +
                       "(doc_gia_id, ngay_muon, ngay_hen_tra, trang_thai) " +
                       "VALUES (?, ?, ?, ?)";
        int phieuMuonId;

        try (PreparedStatement ps = conn.prepareStatement(
                sqlPM, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, phieuMuon.getDocGiaId());
            ps.setDate(2, new java.sql.Date(phieuMuon.getNgayMuon().getTime()));
            ps.setDate(3, new java.sql.Date(phieuMuon.getNgayHenTra().getTime()));
            ps.setString(4, "ĐANG MƯỢN");
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) phieuMuonId = keys.getInt(1);
                else throw new SQLException("Không lấy được ID phiếu mượn.");
            }
        }

        // BƯỚC 2 & 3: Batch INSERT ChiTiet + Batch UPDATE so_luong
        String sqlCT  = "INSERT INTO ChiTietPhieuMuon (phieu_muon_id, sach_id) VALUES (?, ?)";
        String sqlUpd = "UPDATE Sach SET so_luong = so_luong - 1 WHERE sach_id = ?";

        try (PreparedStatement psCT  = conn.prepareStatement(sqlCT);
             PreparedStatement psUpd = conn.prepareStatement(sqlUpd)) {

            for (ChiTietPhieuMuon ct : phieuMuon.getDanhSachChiTiet()) {
                psCT.setInt(1, phieuMuonId);
                psCT.setInt(2, ct.getSachId());
                psCT.addBatch();                // Thêm vào batch

                psUpd.setInt(1, ct.getSachId());
                psUpd.addBatch();               // Thêm vào batch
            }
            psCT.executeBatch();  // Thực thi đồng loạt (hiệu quả hơn từng lệnh)
            psUpd.executeBatch();
        }

        conn.commit();  // ✅ COMMIT — Lưu tất cả thay đổi

    } catch (SQLException e) {
        if (conn != null) conn.rollback();  // ❌ ROLLBACK — Hoàn tác nếu lỗi
        throw e;
    } finally {
        if (conn != null) conn.close();
    }
}
```

---

### 4.3.4. Transaction — Trả sách

```java
/**
 * Trả sách — TRANSACTION gồm 3 bước:
 * 1. UPDATE PhieuMuon SET trang_thai='ĐÃ TRẢ', ngay_tra_thuc_te=GETDATE()
 * 2. SELECT các sach_id trong ChiTietPhieuMuon
 * 3. UPDATE Sach SET so_luong + 1 cho từng sách (batch)
 */
public void traSach(int phieuMuonId) throws SQLException {
    Connection conn = null;
    try {
        conn = TrinhKetNoiCSDL.getConnection();
        conn.setAutoCommit(false);  // ← BẮT ĐẦU TRANSACTION

        // BƯỚC 1: Cập nhật PhieuMuon
        String sqlUpdate = "UPDATE PhieuMuon " +
                           "SET trang_thai = N'ĐÃ TRẢ', " +
                           "    ngay_tra_thuc_te = GETDATE() " +
                           "WHERE phieu_muon_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
            ps.setInt(1, phieuMuonId);
            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0)
                throw new SQLException("Không tìm thấy phiếu mượn ID: " + phieuMuonId);
        }

        // BƯỚC 2: Lấy danh sách sách đã mượn
        List<Integer> dsSachId = new ArrayList<>();
        String sqlGet = "SELECT sach_id FROM ChiTietPhieuMuon WHERE phieu_muon_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlGet)) {
            ps.setInt(1, phieuMuonId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) dsSachId.add(rs.getInt("sach_id"));
            }
        }

        // BƯỚC 3: Tăng lại số lượng sách
        String sqlRestore = "UPDATE Sach SET so_luong = so_luong + 1 WHERE sach_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlRestore)) {
            for (Integer sachId : dsSachId) {
                ps.setInt(1, sachId);
                ps.addBatch();
            }
            ps.executeBatch();
        }

        conn.commit();  // ✅ COMMIT

    } catch (SQLException e) {
        if (conn != null) conn.rollback();  // ❌ ROLLBACK
        throw e;
    } finally {
        if (conn != null) conn.close();
    }
}
```

---

### 4.3.5. Phân quyền — `GiaoDienChinh.java`

Sau khi đăng nhập thành công, hệ thống hiển thị/ẩn menu tài khoản dựa trên vai trò:

```java
// Áp dụng phân quyền sau đăng nhập
private void apDungPhanQuyen(NguoiDung user) {
    boolean isAdmin = "ADMIN".equals(user.getVaiTro());
    // Nút "Quản lý Tài khoản" chỉ hiển thị với Admin
    btnQuanLyNguoiDung.setVisible(isAdmin);
}
```

---

### 4.3.6. Biểu đồ thống kê — `ChartHelper.java`

Tạo biểu đồ cột và biểu đồ tròn với JFreeChart, áp dụng bảng màu hiện đại:

```java
// Bảng màu 10 màu cho biểu đồ
private static final Color[] CHART_COLORS = {
    new Color(66, 133, 244),   // Blue
    new Color(52, 168, 83),    // Green
    new Color(251, 188, 5),    // Yellow
    new Color(234, 67, 53),    // Red
    new Color(156, 39, 176),   // Purple
    ...
};

// Tạo biểu đồ cột
public static ChartPanel createBarChart(CategoryDataset dataset,
        String title, String xLabel, String yLabel) {
    JFreeChart chart = ChartFactory.createBarChart(
        title, xLabel, yLabel, dataset, PlotOrientation.VERTICAL,
        false, true, false);
    applyModernStyleToBarChart(chart);
    ChartPanel panel = new ChartPanel(chart);
    panel.setPreferredSize(new Dimension(800, 400));
    return panel;
}

// Tạo biểu đồ tròn
public static ChartPanel createPieChart(PieDataset dataset, String title) {
    JFreeChart chart = ChartFactory.createPieChart(
        title, dataset, true, true, false);
    applyModernStyleToPieChart(chart);
    return new ChartPanel(chart);
}
```

---

### 4.3.7. Thống kê tổng quan — `PhieuMuonDAO.java`

Query thống kê dashboard dùng CASE WHEN và DATEDIFF của SQL Server:

```java
// Query tổng hợp thống kê dashboard
String sql = "SELECT " +
    "COUNT(*) AS tong_phieu_muon, " +
    "SUM(CASE WHEN trang_thai = N'ĐANG MƯỢN' THEN 1 ELSE 0 END) AS so_dang_muon, " +
    "SUM(CASE WHEN trang_thai = N'ĐÃ TRẢ'   THEN 1 ELSE 0 END) AS so_da_tra  " +
    "FROM PhieuMuon";

// Query sách quá hạn — dùng DATEDIFF của SQL Server
String sqlQuaHan =
    "SELECT s.tieu_de, dg.ho_ten, pm.ngay_hen_tra, " +
    "       DATEDIFF(day, pm.ngay_hen_tra, GETDATE()) AS so_ngay_tre " +
    "FROM PhieuMuon pm " +
    "JOIN ChiTietPhieuMuon ct ON pm.phieu_muon_id = ct.phieu_muon_id " +
    "JOIN Sach s              ON ct.sach_id = s.sach_id " +
    "JOIN DocGia dg           ON pm.doc_gia_id = dg.doc_gia_id " +
    "WHERE pm.trang_thai = N'ĐANG MƯỢN' AND pm.ngay_hen_tra < GETDATE()";
```

---

## 4.4. MÔ TẢ CÁC MÀN HÌNH GIAO DIỆN

Trong phần này, báo cáo sẽ mô tả chi tiết chức năng và thành phần giao diện của các phân hệ chính cấu thành nên hệ thống. Phần giao diện người dùng (UI) được xây dựng trên bộ công cụ Java Swing, kết hợp cấu trúc thiết kế hiện đại (CardLayout) giúp thao tác chuyển trang mượt mà không gây hiện tượng giật lag.

### 4.4.1. Giao diện Đăng nhập (Login Form)

*   **Chức năng chính:** Điểm tiếp xúc đầu tiên giúp xác thực quyền truy cập vào phần mềm, ngăn chặn các truy cập trái phép.
*   **Mô tả thiết kế:** 
    *   Form được thiết kế đặt chính giữa màn hình với dải màu gradient tĩnh và logo ứng dụng, chia phân vùng đăng nhập rõ ràng.
    *   Bao gồm 2 trường nhập liệu chuẩn: `Tên đăng nhập` và `Mật khẩu` (Mật khẩu được ẩn an toàn bằng ký tự `*` thông qua `JPasswordField`).
    *   Sự kiện thao tác: Khi nhấn phím `Enter` hoặc click vào nút **Đăng Nhập**, nội dung sẽ tự động lấy và băm qua chuẩn SHA-256 để đối chiếu với mật khẩu lưu trong cơ sở dữ liệu.
    *   Giao diện kết hợp pop-up thông báo hiển thị lỗi trực quan nếu để trống thông tin, thẻ định danh vô hiệu hoặc nhập sai tài khoản.

*(Chèn Hình ảnh: Giao diện Đăng nhập tại đây)*

### 4.4.2. Giao diện Chính (Main Dashboard / Navigation)

*   **Chức năng chính:** Bộ khung điều hướng xuyên suốt hệ thống và bảo lưu phiên đăng nhập của người dùng.
*   **Mô tả thiết kế:** 
    *   **Header (Thanh tác vụ trên):** Hiển thị danh tính, vai trò (Quản trị viên/Nhân viên) của người dùng đang đăng nhập và tích hợp nút **Đăng xuất** nổi bật ở góc phải.
    *   **Sidebar (Thanh điều hướng dọc):** Chứa các liên kết tới chức năng cốt lõi (Sách, Độc giả, Mượn trả, Thống kế, Tài khoản). Áp dụng thuật toán phân quyền động: Nếu `user.getVaiTro()` là tài khoản Nhân viên thì tự động ẩn đi tab "Quản lý Tài khoản".
    *   **Content Area (Vùng nội dung):** Áp dụng kiến trúc `CardLayout` thay đổi linh hoạt các thao tác theo thẻ mà không cần khởi tạo lại cửa sổ mới.

*(Chèn Hình ảnh: Giao diện Chính của Hệ thống tại đây)*

### 4.4.3. Giao diện Quản lý Sách

*   **Chức năng chính:** Không gian cung cấp đầy đủ tác vụ CRUD đối với đối tượng là Sách và dữ liệu Danh mục tác phẩm.
*   **Mô tả thiết kế:** 
    *   Màn hình phân bổ làm 2 khối chính: Khung tính năng đa nhiệm phía trên và Bảng dữ liệu phía dưới.
    *   **Bảng điều khiển (JTable):** Liệt kê chi tiết mã sách, tiêu đề, tác giả, nhà xuất bản, năm xuất bản, tổng số lượng và tên thể loại. Hỗ trợ tính năng cuộn chuột nhạy.
    *   Tích hợp thanh **Tìm kiếm nhanh** (Real-time Filtering), cho phép gõ tiêu chí (tiêu đề, tác giả) để thu hẹp kết quả ngay lập tức trên lưới dữ liệu.
    *   Hộp thoại **Thêm/Sửa**: Tích hợp luồng Validation đồng bộ bắt lỗi ngặt ngèo (báo đỏ nếu nhập chữ vào trường "Số lượng"). Tính năng số lượng có liên kết mật thiết tới lịch sử nhập dữ liệu kho tự động.

*(Chèn Hình ảnh: Giao diện Quản lý Sách tại đây)*

### 4.4.4. Giao diện Quản lý Độc giả

*   **Chức năng chính:** Quản trị hồ sơ và danh tính khách hàng (người đến thư viện mượn sách). 
*   **Mô tả thiết kế:**
    *   Sử dụng UI/UX tương đồng với thao tác quản lý Sách nhằm đem lại trải nghiệm nhất quán cho thủ thư.
    *   Bảng dữ liệu: Hiển thị ID, họ tên đầy đủ, điện thoại, email và ngày đăng ký. 
    *   Áp đặt ràng buộc biểu mẫu chuẩn mực: Việc nhập mới hoặc chỉnh sửa luôn đi kèm tính kiểm tra duy nhất hóa (Unique check) cho các trường mã định danh hẹp như Số điện thoại hay Email.

*(Chèn Hình ảnh: Giao diện Quản lý Độc giả tại đây)*

### 4.4.5. Giao diện Quản lý Mượn / Trả sách

*   **Chức năng chính:** Nút thắt quy trình của thư viện điều phối việc lưu thông ấn phẩm. Cần cơ chế Database Transaction khắt khe (Rollback tự động nếu thất bại giữa chừng).
*   **Mô tả thiết kế:**
    *   **Giao diện lập phiếu mượn:** Xây dựng dạng "Giỏ hàng" thân thiện. Hệ thống cho phép độc giả mượn gộp nhóm nhiều sách cùng lúc. Cảnh báo lỗi cấm mượn nếu thuộc tính `Số lượng hiện tồn` tại kho = 0.
    *   **Cơ chế theo dõi:** Chia lưới phân biệt rạch ròi "Phiếu đang mượn" và "Lịch sử đã trả". Có hỗ trợ biểu thị màu với phiếu Quá hạn.
    *   **Giao diện thu hồi và tính phí trả:** Khi nhấp "Thực hiện Trả Sách", hệ thống rà soát độ trễ nải (dựa trên DATEDIFF), thuật toán đưa ra số tiền cảnh báo trích lập tự động bằng: `Số ngày quá hạn × Số đầu sách × 2000 VND`.

*(Chèn Hình ảnh: Giao diện Lập phiếu và Trả Sách tại đây)*

### 4.4.6. Giao diện Thống kê & Báo cáo

*   **Chức năng chính:** Khu vực theo dõi tình hình và hiệu suất nhà kho từ vĩ mô đến vi mô thông qua các chỉ báo.
*   **Mô tả thiết kế:**
    *   Dash board thống kê tổng quan trực quan: 4 thẻ lớn thống kê nhạy biến động về Tồn sách, Lượt độc giả, Số ấn phẩm mượn và tỷ lệ trễ hạn.
    *   Hỗ trợ 5 luồng báo cáo chuyên sâu: Xếp hạng top lượt đọc sách, Top mượn độc giả, Thể loại thông dụng, Danh sách sách trễ kỳ hạn.
    *   Trải nghiệm tùy biến linh hoạt thông qua Toggle Mode: Hỗ trợ hiển thị kết xuất **Bảng số liệu thô (JTable)** lẫn **Hình vẽ (Bar chart, Pie chart)** bằng sức mạnh JFreeChart tích hợp sẵn.

*(Chèn Hình ảnh: Giao diện Thống kê Báo cáo tại đây)*

### 4.4.7. Giao diện Quản lý Tài khoản (Dành cho Admin)

*   **Chức năng chính:** Phân luồng tài khoản nội bộ và thao túng quyền hạn sử dụng thư viện.
*   **Mô tả thiết kế:**
    *   Khu vực khóa trái chức năng: Ngay từ đầu quy trình nếu vai trò chỉ là LIBRARIAN, thẻ này sẽ không bao giờ xuất hiện.
    *   Nhập liệu User (mật khẩu) được che giấu toàn phần, chỉ lưu bản băm (Hashes) trên Server.
    *   Cung cấp Drop-down tinh gọn định đoạt vai trò nhân sự. Đặc biệt đính kèm chốt logic an toàn: Admin đang đăng nhập không thể nhấn chọn `Xóa` chính bản thân mình trên lưới, tránh sự cố vô ý đánh sập hệ thống.

*(Chèn Hình ảnh: Giao diện Quản lý Tài khoản tại đây)*

---

## 4.5. KẾT LUẬN CHƯƠNG 4

Chương 4 trình bày chi tiết quá trình lập trình hệ thống:

- ✅ **26 file Java** trong 4 package: model, dao, view, util
- ✅ **Kết nối SQL Server** qua Windows Authentication, không lộ thông tin nhạy cảm
- ✅ **Bảo mật SHA-256**: mật khẩu không bao giờ lưu dạng plain text
- ✅ **JDBC Transaction**: mượn/trả sách đảm bảo ACID (Atomicity)
- ✅ **PreparedStatement**: toàn bộ SQL chống SQL Injection
- ✅ **JFreeChart**: biểu đồ thống kê đẹp, hiện đại
- ✅ **Phân quyền RBAC**: Staff không truy cập chức năng Admin
