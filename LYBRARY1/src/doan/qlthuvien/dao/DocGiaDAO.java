package doan.qlthuvien.dao;

// Import model và utilities
import doan.qlthuvien.model.DocGia;
import doan.qlthuvien.util.TrinhKetNoiCSDL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * Lớp DocGiaDAO - Data Access Object cho bảng DocGia
 * Thực hiện các thao tác CRUD + tìm kiếm độc giả
 * Xử lý cả java.util.Date và java.sql.Date
 */
public class DocGiaDAO {

    /*
     * Phương thức lấy tất cả độc giả từ database
     * 
     * @return List<DocGia> - Danh sách tất cả độc giả
     */
    public List<DocGia> getAll() {
        List<DocGia> dsDocGia = new ArrayList<>();
        String sql = "SELECT * FROM DocGia";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                DocGia dg = new DocGia();
                dg.setDocGiaId(rs.getInt("doc_gia_id"));
                dg.setHoTen(rs.getString("ho_ten"));
                dg.setNgaySinh(rs.getDate("ngay_sinh")); // rs.getDate() trả về java.sql.Date
                dg.setDienThoai(rs.getString("dien_thoai"));
                dg.setEmail(rs.getString("email"));
                dsDocGia.add(dg);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dsDocGia;
    }

    /*
     * Phương thức thêm độc giả mới vào database
     * 
     * @param docGia - Đối tượng DocGia cần thêm (không cần set ID)
     * 
     * @throws SQLException - Nếu có lỗi khi thực thi SQL
     */
    public void them(DocGia docGia) throws SQLException {
        String sql = "INSERT INTO DocGia (ho_ten, ngay_sinh, dien_thoai, email) VALUES (?, ?, ?, ?)";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, docGia.getHoTen());
            // Chuyển java.util.Date sang java.sql.Date
            ps.setDate(2, new java.sql.Date(docGia.getNgaySinh().getTime()));
            ps.setString(3, docGia.getDienThoai());
            ps.setString(4, docGia.getEmail());
            ps.executeUpdate();
        }
    }

    /*
     * Phương thức cập nhật thông tin độc giả
     * 
     * @param docGia - Đối tượng DocGia cần cập nhật (phải có đủ thông tin)
     * 
     * @throws SQLException - Nếu có lỗi khi thực thi SQL
     */
    public void sua(DocGia docGia) throws SQLException {
        String sql = "UPDATE DocGia SET ho_ten = ?, ngay_sinh = ?, dien_thoai = ?, email = ? WHERE doc_gia_id = ?";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, docGia.getHoTen());
            ps.setDate(2, new java.sql.Date(docGia.getNgaySinh().getTime()));
            ps.setString(3, docGia.getDienThoai());
            ps.setString(4, docGia.getEmail());
            ps.setInt(5, docGia.getDocGiaId());
            ps.executeUpdate();
        }
    }

    /*
     * Phương thức xóa độc giả khỏi database
     * LƯU Ý: Sẽ thất bại nếu độc giả có phiếu mượn chưa trả
     * (do foreign key constraint từ bảng PhieuMuon)
     * 
     * @param id - ID độc giả cần xóa
     * 
     * @throws SQLException - Nếu có lỗi (ví dụ: vi phạm foreign key)
     */
    public void xoa(int id) throws SQLException {
        String sql = "DELETE FROM DocGia WHERE doc_gia_id = ?";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /*
     * Phương thức tìm kiếm độc giả theo từ khóa
     * Tìm trong 3 cột: ho_ten, email, dien_thoai
     * Sử dụng LIKE với wildcard % để tìm chuỗi con
     * 
     * @param keyword - Từ khóa tìm kiếm
     * 
     * @return List<DocGia> - Danh sách độc giả khớp với từ khóa
     */
    public List<DocGia> timKiem(String keyword) {
        List<DocGia> dsDocGia = new ArrayList<>();
        // LIKE: tìm chuỗi chứa keyword (không phân biệt vị trí)
        String sql = "SELECT * FROM DocGia WHERE ho_ten LIKE ? OR email LIKE ? OR dien_thoai LIKE ?";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            // Thêm % vào đầu và cuối để tìm chuỗi con
            // Ví dụ: "Nguyễn" -> "%Nguyễn%"
            String searchKeyword = "%" + keyword + "%";
            ps.setString(1, searchKeyword); // WHERE ho_ten LIKE ?
            ps.setString(2, searchKeyword); // OR email LIKE ?
            ps.setString(3, searchKeyword); // OR dien_thoai LIKE ?

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DocGia dg = new DocGia();
                    dg.setDocGiaId(rs.getInt("doc_gia_id"));
                    dg.setHoTen(rs.getString("ho_ten"));
                    dg.setNgaySinh(rs.getDate("ngay_sinh"));
                    dg.setDienThoai(rs.getString("dien_thoai"));
                    dg.setEmail(rs.getString("email"));
                    dsDocGia.add(dg);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dsDocGia;
    }

    /*
     * Phương thức thống kê top độc giả mượn sách nhiều nhất
     * JOIN giữa DocGia và PhieuMuon để đếm số lượt mượn
     * 
     * @param gioiHan - Số lượng độc giả top muốn lấy (ví dụ: 10 → Top 10)
     * 
     * @return List<Map> - Danh sách Map, mỗi Map có:
     * - "ho_ten": Tên độc giả
     * - "email": Email độc giả
     * - "dien_thoai": Số điện thoại
     * - "so_luot_muon": Tổng số lượt mượn
     * - "so_dang_muon": Số sách đang mượn hiện tại
     */
    public List<Map<String, Object>> thongKeTopDocGia(int gioiHan) {
        List<Map<String, Object>> ketQua = new ArrayList<>();
        // COUNT(*) = đếm tổng số phiếu mượn của mỗi độc giả
        // COUNT(CASE...) = đếm số phiếu đang mượn
        // GROUP BY = nhóm theo độc giả
        // ORDER BY = sắp xếp giảm dần theo số lượt mượn
        String sql = "SELECT TOP (?) dg.ho_ten, dg.email, dg.dien_thoai, " +
                "       COUNT(*) AS so_luot_muon, " +
                "       SUM(CASE WHEN pm.trang_thai = N'ĐANG MƯỢN' THEN 1 ELSE 0 END) AS so_dang_muon " +
                "FROM DocGia dg " +
                "JOIN PhieuMuon pm ON dg.doc_gia_id = pm.doc_gia_id " +
                "GROUP BY dg.ho_ten, dg.email, dg.dien_thoai " +
                "ORDER BY so_luot_muon DESC";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, gioiHan); // TOP (?)

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("ho_ten", rs.getString("ho_ten"));
                    row.put("email", rs.getString("email"));
                    row.put("dien_thoai", rs.getString("dien_thoai"));
                    row.put("so_luot_muon", rs.getInt("so_luot_muon"));
                    row.put("so_dang_muon", rs.getInt("so_dang_muon"));
                    ketQua.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ketQua;
    }

    /*
     * Lấy TẤT CẢ độc giả có lịch sử mượn, sắp xếp theo số lượt giảm dần (không giới hạn)
     */
    public List<Map<String, Object>> thongKeTatCaDocGiaTheoLuotMuon() {
        List<Map<String, Object>> ketQua = new ArrayList<>();
        String sql = "SELECT dg.ho_ten, dg.email, dg.dien_thoai, "
                + "       COUNT(*) AS so_luot_muon, "
                + "       SUM(CASE WHEN pm.trang_thai = N'ĐANG MƯỢN' THEN 1 ELSE 0 END) AS so_dang_muon "
                + "FROM DocGia dg "
                + "JOIN PhieuMuon pm ON dg.doc_gia_id = pm.doc_gia_id "
                + "GROUP BY dg.doc_gia_id, dg.ho_ten, dg.email, dg.dien_thoai "
                + "ORDER BY so_luot_muon DESC";
        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                java.sql.Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("ho_ten", rs.getString("ho_ten"));
                row.put("email", rs.getString("email"));
                row.put("dien_thoai", rs.getString("dien_thoai"));
                row.put("so_luot_muon", rs.getInt("so_luot_muon"));
                row.put("so_dang_muon", rs.getInt("so_dang_muon"));
                ketQua.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ketQua;
    }
}
