package doan.qlthuvien.dao;

// Import model và utilities
import doan.qlthuvien.model.Sach;
import doan.qlthuvien.model.LichSuNhapSach;
import doan.qlthuvien.util.TrinhKetNoiCSDL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/*
 * Lớp SachDAO - Data Access Object cho bảng Sach
 * Thực hiện CRUD + tìm kiếm + thống kê sách được mượn nhiều
 * Sử dụng LEFT JOIN để lấy thông tin thể loại
 */
public class SachDAO {

    /*
     * Phương thức lấy tất cả sách kèm thông tin thể loại
     * Sử dụng LEFT JOIN để lấy cả sách chưa có thể loại
     * 
     * @return List<Sach> - Danh sách tất cả sách (có helper field tenTheLoai)
     */
    public List<Sach> getAll() {
        List<Sach> dsSach = new ArrayList<>();
        // LEFT JOIN: giữ lại sách ngay cả khi the_loai_id = NULL
        String sql = "SELECT s.*, tl.ten_the_loai FROM Sach s LEFT JOIN TheLoai tl ON s.the_loai_id = tl.the_loai_id";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                // Sử dụng helper method để tránh code trùng lặp
                Sach sach = mapResultSetToSach(rs);
                dsSach.add(sach);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dsSach;
    }

    /*
     * Phương thức thêm sách mới vào database
     * 
     * @param sach - Đối tượng Sach cần thêm (không cần set sachId)
     * 
     * @throws SQLException - Nếu có lỗi khi thực thi SQL
     */
    /*
     * Phương thức kiểm tra sách đã tồn tại chưa (theo tiêu đề + tác giả)
     * Dùng LOWER() để so sánh không phân biệt chữ hoa/thường
     *
     * @param tieuDe - Tiêu đề sách cần kiểm tra
     * @param tacGia - Tác giả sách cần kiểm tra
     * @return true nếu sách đã tồn tại, false nếu chưa
     * @throws SQLException - Nếu có lỗi truy vấn
     */
    public boolean kiemTraTonTai(String tieuDe, String tacGia) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Sach WHERE LOWER(tieu_de) = LOWER(?) AND LOWER(tac_gia) = LOWER(?)";
        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tieuDe.trim());
            ps.setString(2, tacGia.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    /*
     * Phương thức tìm sách trùng lặp theo TẤT CẢ thông tin
     * (tiêu đề, tác giả, nhà XB, năm XB, thể loại)
     * Dùng để phát hiện khi "thêm mới" thực chất là nhập thêm sách cũ
     *
     * @return Sach - đối tượng sách đã tồn tại, hoặc null nếu không tìm thấy
     */
    public Sach timSachTrungLap(String tieuDe, String tacGia, String nhaXuatBan,
                                int namXuatBan, int theLoaiId) throws SQLException {
        String sql = "SELECT s.*, tl.ten_the_loai FROM Sach s "
                + "LEFT JOIN TheLoai tl ON s.the_loai_id = tl.the_loai_id "
                + "WHERE LOWER(s.tieu_de) = LOWER(?) "
                + "  AND LOWER(ISNULL(s.tac_gia,'')) = LOWER(?) "
                + "  AND LOWER(ISNULL(s.nha_xuat_ban,'')) = LOWER(?) "
                + "  AND ISNULL(s.nam_xuat_ban, 0) = ? "
                + "  AND ISNULL(s.the_loai_id, 0) = ?";
        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tieuDe.trim());
            ps.setString(2, tacGia == null ? "" : tacGia.trim());
            ps.setString(3, nhaXuatBan == null ? "" : nhaXuatBan.trim());
            ps.setInt(4, namXuatBan);
            ps.setInt(5, theLoaiId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSach(rs);
                }
            }
        }
        return null;
    }

    /*
     * Phương thức thêm sách mới vào database
     *
     * @param sach - Đối tượng Sach cần thêm (không cần set sachId)
     *
     * @throws SQLException - Nếu có lỗi khi thực thi SQL
     */
    public void them(Sach sach) throws SQLException {
        String sql = "INSERT INTO Sach (tieu_de, tac_gia, nha_xuat_ban, nam_xuat_ban, so_luong, the_loai_id) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sach.getTieuDe());
            ps.setString(2, sach.getTacGia());
            ps.setString(3, sach.getNhaXuatBan());
            ps.setInt(4, sach.getNamXuatBan());
            ps.setInt(5, sach.getSoLuong());
            ps.setInt(6, sach.getTheLoaiId());
            ps.executeUpdate();
        }
    }

    /*
     * Phương thức cập nhật thông tin sách
     * 
     * @param sach - Đối tượng Sach cần cập nhật (phải có đủ thông tin)
     * 
     * @throws SQLException - Nếu có lỗi khi thực thi SQL
     */
    public void sua(Sach sach) throws SQLException {
        // Lấy số lượng cũ trước khi update để tính delta
        int soLuongCu = 0;
        String sqlSelect = "SELECT so_luong FROM Sach WHERE sach_id = ?";
        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement psSelect = conn.prepareStatement(sqlSelect)) {
            psSelect.setInt(1, sach.getSachId());
            try (ResultSet rs = psSelect.executeQuery()) {
                if (rs.next()) {
                    soLuongCu = rs.getInt("so_luong");
                }
            }
        }

        // Thực hiện UPDATE thông tin sách
        String sql = "UPDATE Sach SET tieu_de = ?, tac_gia = ?, nha_xuat_ban = ?, nam_xuat_ban = ?, so_luong = ?, the_loai_id = ? WHERE sach_id = ?";
        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sach.getTieuDe());
            ps.setString(2, sach.getTacGia());
            ps.setString(3, sach.getNhaXuatBan());
            ps.setInt(4, sach.getNamXuatBan());
            ps.setInt(5, sach.getSoLuong());
            ps.setInt(6, sach.getTheLoaiId());
            ps.setInt(7, sach.getSachId());
            ps.executeUpdate();
        }

        // Nếu số lượng mới lớn hơn số lượng cũ -> ghi lịch sử nhập sách
        int delta = sach.getSoLuong() - soLuongCu;
        if (delta > 0) {
            themLichSuNhap(sach.getSachId(), delta);
        }
    }

    /*
     * Phương thức xóa sách khỏi database
     * LƯU Ý: Sẽ thất bại nếu sách đang có trong phiếu mượn
     * (do foreign key constraint từ bảng ChiTietPhieuMuon)
     * 
     * @param id - ID sách cần xóa
     * 
     * @throws SQLException - Nếu có lỗi (ví dụ: vi phạm foreign key)
     */
    public void xoa(int id) throws SQLException {
        String sql = "DELETE FROM Sach WHERE sach_id = ?";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /*
     * Phương thức tìm kiếm sách theo từ khóa
     * Tìm trong 3 cột: tieu_de, tac_gia, ten_the_loai
     * 
     * @param keyword - Từ khóa tìm kiếm
     * 
     * @return List<Sach> - Danh sách sách khớp với từ khóa
     */
    public List<Sach> timKiem(String keyword) {
        List<Sach> dsSach = new ArrayList<>();
        // Tìm kiếm ở Tiêu đề, Tác giả và Tên thể loại
        String sql = "SELECT s.*, tl.ten_the_loai FROM Sach s LEFT JOIN TheLoai tl ON s.the_loai_id = tl.the_loai_id WHERE s.tieu_de LIKE ? OR s.tac_gia LIKE ? OR tl.ten_the_loai LIKE ?";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            // Thêm % vào đầu và cuối để tìm chuỗi con
            String searchKeyword = "%" + keyword + "%";
            ps.setString(1, searchKeyword); // WHERE tieu_de LIKE ?
            ps.setString(2, searchKeyword); // OR tac_gia LIKE ?
            ps.setString(3, searchKeyword); // OR ten_the_loai LIKE ?

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Mapping thủ công thay vì dùng helper (để tránh SQLException trong nested try)
                    Sach sach = new Sach();
                    sach.setSachId(rs.getInt("sach_id"));
                    sach.setTieuDe(rs.getString("tieu_de"));
                    sach.setTacGia(rs.getString("tac_gia"));
                    sach.setNhaXuatBan(rs.getString("nha_xuat_ban"));
                    sach.setNamXuatBan(rs.getInt("nam_xuat_ban"));
                    sach.setSoLuong(rs.getInt("so_luong"));
                    sach.setTheLoaiId(rs.getInt("the_loai_id"));
                    sach.setTenTheLoai(rs.getString("ten_the_loai"));
                    // Đọc ngày nhập
                    java.sql.Timestamp ts = rs.getTimestamp("ngay_nhap");
                    if (ts != null) {
                        sach.setNgayNhap(new java.util.Date(ts.getTime()));
                    }
                    dsSach.add(sach);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dsSach;
    }

    /*
     * Phương thức helper để chuyển ResultSet thành đối tượng Sach
     * Tránh code trùng lặp giữa getAll() và các methods khác
     * 
     * @param rs - ResultSet từ query (phải đang trỏ đến 1 row hợp lệ)
     * 
     * @return Sach - Đối tượng Sach đã được fill dữ liệu
     * 
     * @throws SQLException - Nếu có lỗi khi đọc ResultSet
     */
    private Sach mapResultSetToSach(ResultSet rs) throws SQLException {
        Sach sach = new Sach();
        sach.setSachId(rs.getInt("sach_id"));
        sach.setTieuDe(rs.getString("tieu_de"));
        sach.setTacGia(rs.getString("tac_gia"));
        sach.setNhaXuatBan(rs.getString("nha_xuat_ban"));
        sach.setNamXuatBan(rs.getInt("nam_xuat_ban"));
        sach.setSoLuong(rs.getInt("so_luong"));
        sach.setTheLoaiId(rs.getInt("the_loai_id"));
        sach.setTenTheLoai(rs.getString("ten_the_loai")); // Helper field từ JOIN
        // Đọc ngày nhập sách (có thể null với dữ liệu cũ chưa có cột này)
        java.sql.Timestamp ts = rs.getTimestamp("ngay_nhap");
        if (ts != null) {
            sach.setNgayNhap(new java.util.Date(ts.getTime()));
        }
        return sach;
    }

    /*
     * Phương thức thống kê top sách được mượn nhiều nhất
     * Sử dụng COUNT + GROUP BY để đếm số lượt mượn
     * Trả về Map thay vì model vì đây là dữ liệu thống kê (không phải entity)
     * 
     * @param gioiHan - Số lượng sách top đầu muốn lấy (ví dụ: 5 → Top 5)
     * 
     * @return List<Map> - Danh sách Map, mỗi Map có 2 key: "tieu_de" và
     * "so_luot_muon"
     */
    public List<Map<String, Object>> thongKeTopSachMuonNhieuNhat(int gioiHan) {
        List<Map<String, Object>> ketQua = new ArrayList<>();
        // TOP (?) = LIMIT trong SQL Server
        // COUNT(ct.sach_id) = đếm số lần sách xuất hiện trong ChiTietPhieuMuon
        // GROUP BY s.tieu_de = nhóm theo tiêu đề sách
        // ORDER BY so_luot_muon DESC = sắp xếp giảm dần theo số lượt mượn
        String sql = "SELECT TOP (?) s.tieu_de, COUNT(ct.sach_id) AS so_luot_muon "
                + "FROM ChiTietPhieuMuon ct "
                + "JOIN Sach s ON ct.sach_id = s.sach_id "
                + "GROUP BY s.tieu_de "
                + "ORDER BY so_luot_muon DESC";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, gioiHan); // TOP (?)

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Mỗi row = 1 Map
                    Map<String, Object> row = new HashMap<>();
                    row.put("tieu_de", rs.getString("tieu_de"));
                    row.put("so_luot_muon", rs.getInt("so_luot_muon"));
                    ketQua.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ketQua;
    }

    /*
     * Lấy TẤT CẢ sách sắp xếp theo số lượt mượn giảm dần (không giới hạn)
     * Dùng LEFT JOIN để bao gồm cả sách chưa từng được mượn (so_luot_muon = 0)
     */
    public List<Map<String, Object>> thongKeTatCaSachTheoLuotMuon() {
        List<Map<String, Object>> ketQua = new ArrayList<>();
        String sql = "SELECT s.tieu_de, s.tac_gia, ISNULL(COUNT(ct.sach_id), 0) AS so_luot_muon "
                + "FROM Sach s "
                + "LEFT JOIN ChiTietPhieuMuon ct ON s.sach_id = ct.sach_id "
                + "GROUP BY s.sach_id, s.tieu_de, s.tac_gia "
                + "ORDER BY so_luot_muon DESC";
        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                java.sql.Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("tieu_de", rs.getString("tieu_de"));
                row.put("tac_gia", rs.getString("tac_gia"));
                row.put("so_luot_muon", rs.getInt("so_luot_muon"));
                ketQua.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ketQua;
    }

    /*
     * Phương thức thống kê theo thể loại sách
     * Trả về số lượng sách và tổng lượt mượn theo từng thể loại
     * JOIN 3 bảng: TheLoai, Sach, ChiTietPhieuMuon
     * 
     * @return List<Map> - Danh sách Map, mỗi Map có:
     * - "ten_the_loai": Tên thể loại
     * - "so_dau_sach": Số đầu sách trong thể loại
     * - "tong_luot_muon": Tổng số lượt mượn của thể loại
     */
    public List<Map<String, Object>> thongKeTheoTheLoai() {
        List<Map<String, Object>> ketQua = new ArrayList<>();
        // COUNT(DISTINCT s.sach_id) = đếm số đầu sách (không trùng)
        // COUNT(ct.chi_tiet_id) = đếm tổng lượt mượn
        // LEFT JOIN để giữ cả thể loại chưa có sách nào được mượn
        String sql = "SELECT tl.ten_the_loai, " +
                "       COUNT(DISTINCT s.sach_id) AS so_dau_sach, " +
                "       COUNT(ct.chi_tiet_id) AS tong_luot_muon " +
                "FROM TheLoai tl " +
                "LEFT JOIN Sach s ON tl.the_loai_id = s.the_loai_id " +
                "LEFT JOIN ChiTietPhieuMuon ct ON s.sach_id = ct.sach_id " +
                "GROUP BY tl.ten_the_loai " +
                "ORDER BY tong_luot_muon DESC";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("ten_the_loai", rs.getString("ten_the_loai"));
                row.put("so_dau_sach", rs.getInt("so_dau_sach"));
                row.put("tong_luot_muon", rs.getInt("tong_luot_muon"));
                ketQua.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ketQua;
    }

    /*
     * Phương thức thống kê tình trạng kho sách
     * Trả về các chỉ số tổng quan về kho sách
     * 
     * @return Map - Map chứa các chỉ số:
     * - "tong_dau_sach": Tổng số đầu sách
     * - "tong_so_luong": Tổng số lượng sách (bao gồm cả đang mượn)
     * - "so_dang_muon": Số sách đang được mượn
     * - "so_con_lai": Số sách còn lại trong kho
     * - "ty_le_su_dung": Tỷ lệ sách đang được sử dụng (%)
     */
    public Map<String, Object> thongKeTinhTrangKho() {
        Map<String, Object> ketQua = new HashMap<>();

        // Query 1: Tổng số đầu sách và tổng số lượng
        String sql1 = "SELECT COUNT(*) AS tong_dau_sach, SUM(so_luong) AS tong_so_luong FROM Sach";

        // Query 2: Số sách đang được mượn (từ PhieuMuon với trạng thái ĐANG MƯỢN)
        String sql2 = "SELECT COUNT(ct.chi_tiet_id) AS so_dang_muon " +
                "FROM ChiTietPhieuMuon ct " +
                "JOIN PhieuMuon pm ON ct.phieu_muon_id = pm.phieu_muon_id " +
                "WHERE pm.trang_thai = N'ĐANG MƯỢN'";

        try (Connection conn = TrinhKetNoiCSDL.getConnection()) {
            // Lấy tổng số sách
            try (Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(sql1)) {
                if (rs.next()) {
                    ketQua.put("tong_dau_sach", rs.getInt("tong_dau_sach"));

                    // Tổng số lượng có thể null nếu không có sách nào
                    int tongSoLuong = rs.getInt("tong_so_luong");
                    if (rs.wasNull()) {
                        tongSoLuong = 0;
                    }
                    ketQua.put("tong_so_luong", tongSoLuong);
                }
            }

            // Lấy số sách đang mượn
            try (Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(sql2)) {
                if (rs.next()) {
                    int soDangMuon = rs.getInt("so_dang_muon");
                    ketQua.put("so_dang_muon", soDangMuon);

                    // Tính số còn lại và tỷ lệ
                    int tongSoLuong = (Integer) ketQua.get("tong_so_luong");
                    int soConLai = tongSoLuong - soDangMuon;
                    ketQua.put("so_con_lai", soConLai);

                    // Tỷ lệ sử dụng (%)
                    double tyLe = (tongSoLuong > 0) ? (soDangMuon * 100.0 / tongSoLuong) : 0;
                    ketQua.put("ty_le_su_dung", Math.round(tyLe * 10) / 10.0); // Làm tròn 1 chữ số thập phân
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return ketQua;
    }

    /*
     * Phương thức ghi lịch sử nhập sách vào bảng LichSuNhapSach
     *
     * @param sachId      - ID của sách được nhập thêm
     * @param soLuongNhap - Số lượng nhập thêm (delta)
     * @throws SQLException - Nếu có lỗi DB
     */
    public void themLichSuNhap(int sachId, int soLuongNhap) throws SQLException {
        String sql = "INSERT INTO LichSuNhapSach (sach_id, so_luong_nhap) VALUES (?, ?)";
        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sachId);
            ps.setInt(2, soLuongNhap);
            ps.executeUpdate();
        }
    }

    /*
     * Phương thức lấy toàn bộ lịch sử nhập sách (JOIN với Sach và TheLoai)
     * Sắp xếp giảm dần theo thời gian nhập mới nhất
     *
     * @return List<LichSuNhapSach> - Danh sách lịch sử
     */
    public List<LichSuNhapSach> getAllLichSuNhap() {
        List<LichSuNhapSach> dsLichSu = new ArrayList<>();
        String sql = "SELECT ls.lich_su_id, ls.sach_id, ls.thoi_gian_nhap, ls.so_luong_nhap, "
                + "s.tieu_de, s.tac_gia, s.nha_xuat_ban, s.nam_xuat_ban, tl.ten_the_loai "
                + "FROM LichSuNhapSach ls "
                + "JOIN Sach s ON ls.sach_id = s.sach_id "
                + "LEFT JOIN TheLoai tl ON s.the_loai_id = tl.the_loai_id "
                + "ORDER BY ls.thoi_gian_nhap DESC";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                LichSuNhapSach ls = new LichSuNhapSach();
                ls.setLichSuId(rs.getInt("lich_su_id"));
                ls.setSachId(rs.getInt("sach_id"));
                java.sql.Timestamp ts = rs.getTimestamp("thoi_gian_nhap");
                if (ts != null) ls.setThoiGianNhap(new java.util.Date(ts.getTime()));
                ls.setSoLuongNhap(rs.getInt("so_luong_nhap"));
                ls.setTenSach(rs.getString("tieu_de"));
                ls.setTacGia(rs.getString("tac_gia"));
                ls.setNhaXuatBan(rs.getString("nha_xuat_ban"));
                ls.setNamXuatBan(rs.getInt("nam_xuat_ban"));
                ls.setTenTheLoai(rs.getString("ten_the_loai"));
                dsLichSu.add(ls);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dsLichSu;
    }
}
