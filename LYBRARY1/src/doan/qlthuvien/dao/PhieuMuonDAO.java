package doan.qlthuvien.dao;

// Import model và utilities
import java.util.Map;
import java.util.HashMap;
import doan.qlthuvien.model.ChiTietPhieuMuon;
import doan.qlthuvien.model.PhieuMuon;
import doan.qlthuvien.util.TrinhKetNoiCSDL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/*
 * Lớp PhieuMuonDAO - Data Access Object cho bảng PhieuMuon và ChiTietPhieuMuon
 * Xử lý các nghiệp vụ phức tạp: mượn sách, trả sách, thống kê quá hạn
 * Sử dụng Database Transactions để đảm bảo tính toàn vẹn dữ liệu (ACID)
 * 
 * QUAN TRỌNG: Mọi thao tác mượn/trả sách đều là TRANSACTION
 * - Nếu 1 bước thất bại → ROLLBACK toàn bộ
 * - Nếu tất cả thành công → COMMIT
 */
public class PhieuMuonDAO {

    /*
     * Phương thức lấy tất cả phiếu mượn đang hoạt động (chưa trả)
     * JOIN với DocGia để lấy tên độc giả
     * 
     * @return List<PhieuMuon> - Danh sách phiếu mượn có trạng thái "ĐANG MƯỢN"
     */
    public List<PhieuMuon> getAllDangMuon() {
        List<PhieuMuon> dsPhieuMuon = new ArrayList<>();
        // JOIN để lấy thông tin độc giả
        // WHERE để lọc chỉ lấy phiếu đang mượn
        String sql = "SELECT pm.*, dg.ho_ten "
                + "FROM PhieuMuon pm "
                + "JOIN DocGia dg ON pm.doc_gia_id = dg.doc_gia_id "
                + "WHERE pm.trang_thai = N'ĐANG MƯỢN'";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                PhieuMuon pm = new PhieuMuon();
                pm.setPhieuMuonId(rs.getInt("phieu_muon_id"));
                pm.setDocGiaId(rs.getInt("doc_gia_id"));
                pm.setTenDocGia(rs.getString("ho_ten")); // Helper field từ JOIN
                pm.setNgayMuon(rs.getDate("ngay_muon"));
                pm.setNgayHenTra(rs.getDate("ngay_hen_tra"));
                pm.setTrangThai(rs.getString("trang_thai"));
                pm.setTienPhat(rs.getInt("tien_phat"));
                dsPhieuMuon.add(pm);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dsPhieuMuon;
    }

    /*
     * Phương thức lấy tất cả các phiếu mượn (đang mượn, đã trả, quá hạn)
     * Sắp xếp ưu tiên: đang mượn trước, rồi đến ngày mượn mới nhất
     * 
     * @return List<PhieuMuon> - Danh sách toàn bộ phiếu mượn
     */
    public List<PhieuMuon> getAll() {
        List<PhieuMuon> dsPhieuMuon = new ArrayList<>();
        // ORDER BY trang_thai ASC (ĐANG MƯỢN lên trước ĐÃ TRẢ), sau đó giảm dần theo ngay_muon
        String sql = "SELECT pm.*, dg.ho_ten "
                + "FROM PhieuMuon pm "
                + "JOIN DocGia dg ON pm.doc_gia_id = dg.doc_gia_id "
                + "ORDER BY pm.trang_thai ASC, pm.ngay_muon DESC, pm.phieu_muon_id DESC";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                PhieuMuon pm = new PhieuMuon();
                pm.setPhieuMuonId(rs.getInt("phieu_muon_id"));
                pm.setDocGiaId(rs.getInt("doc_gia_id"));
                pm.setTenDocGia(rs.getString("ho_ten")); 
                pm.setNgayMuon(rs.getDate("ngay_muon"));
                pm.setNgayHenTra(rs.getDate("ngay_hen_tra"));
                pm.setNgayTraThucTe(rs.getDate("ngay_tra_thuc_te"));
                pm.setTrangThai(rs.getString("trang_thai"));
                pm.setTienPhat(rs.getInt("tien_phat"));
                dsPhieuMuon.add(pm);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dsPhieuMuon;
    }

    /*
     * Phương thức lấy chi tiết (danh sách sách) của 1 phiếu mượn
     * JOIN với Sach để lấy tiêu đề sách
     * 
     * @param phieuMuonId - ID phiếu mượn
     * 
     * @return List<ChiTietPhieuMuon> - Danh sách sách trong phiếu
     */
    public List<ChiTietPhieuMuon> getChiTietByPhieuMuonId(int phieuMuonId) {
        List<ChiTietPhieuMuon> dsChiTiet = new ArrayList<>();
        String sql = "SELECT ct.*, s.tieu_de "
                + "FROM ChiTietPhieuMuon ct "
                + "JOIN Sach s ON ct.sach_id = s.sach_id "
                + "WHERE ct.phieu_muon_id = ?";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, phieuMuonId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChiTietPhieuMuon ct = new ChiTietPhieuMuon();
                    ct.setChiTietId(rs.getInt("chi_tiet_id"));
                    ct.setPhieuMuonId(rs.getInt("phieu_muon_id"));
                    ct.setSachId(rs.getInt("sach_id"));
                    ct.setSoLuongMuon(rs.getInt("so_luong_muon"));
                    ct.setTenSach(rs.getString("tieu_de")); // Helper field
                    dsChiTiet.add(ct);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dsChiTiet;
    }

    /*
     * Phương thức tạo phiếu mượn mới (Nghiệp vụ MƯỢN SÁCH)
     * ĐÂY LÀ TRANSACTION PHỨC TẠP:
     * 1. INSERT vào PhieuMuon → lấy ID tự tăng
     * 2. INSERT nhiều rows vào ChiTietPhieuMuon (1 row cho mỗi sách)
     * 3. UPDATE Sach SET so_luong = so_luong - 1 (giảm số lượng từng sách)
     * 
     * Nếu BẤT KỲ bước nào thất bại → ROLLBACK toàn bộ
     * 
     * @param phieuMuon - Phiếu mượn (có collection danhSachChiTiet)
     * 
     * @throws SQLException - Nếu có lỗi (sẽ rollback tự động)
     */
    public void themPhieuMuon(PhieuMuon phieuMuon) throws SQLException {
        Connection conn = null;
        try {
            conn = TrinhKetNoiCSDL.getConnection();
            conn.setAutoCommit(false); // BẮT ĐẦU TRANSACTION (tắt auto-commit)

            // ===== BƯỚC 1: Thêm PhieuMuon và Lấy ID tự tăng =====
            String sqlPhieuMuon = "INSERT INTO PhieuMuon (doc_gia_id, ngay_muon, ngay_hen_tra, trang_thai) VALUES (?, ?, ?, ?)";
            int phieuMuonId; // ID sẽ được lấy từ database

            try (PreparedStatement psPhieuMuon = conn.prepareStatement(sqlPhieuMuon, Statement.RETURN_GENERATED_KEYS)) {
                psPhieuMuon.setInt(1, phieuMuon.getDocGiaId());
                psPhieuMuon.setDate(2, new java.sql.Date(phieuMuon.getNgayMuon().getTime()));
                psPhieuMuon.setDate(3, new java.sql.Date(phieuMuon.getNgayHenTra().getTime()));
                psPhieuMuon.setString(4, "ĐANG MƯỢN"); // Trạng thái mặc định
                psPhieuMuon.executeUpdate();

                // Lấy ID vừa được auto-generated
                try (ResultSet generatedKeys = psPhieuMuon.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        phieuMuonId = generatedKeys.getInt(1);
                    } else {
                        throw new SQLException("Tạo phiếu mượn thất bại, không lấy được ID.");
                    }
                }
            }

            // ===== BƯỚC 2 & 3: Thêm ChiTietPhieuMuon và Giảm SoLuong =====
            String sqlChiTiet = "INSERT INTO ChiTietPhieuMuon (phieu_muon_id, sach_id, so_luong_muon) VALUES (?, ?, ?)";
            String sqlUpdateSoLuong = "UPDATE Sach SET so_luong = so_luong - ? WHERE sach_id = ?";

            try (PreparedStatement psChiTiet = conn.prepareStatement(sqlChiTiet);
                    PreparedStatement psUpdateSoLuong = conn.prepareStatement(sqlUpdateSoLuong)) {

                // Duyệt qua danh sách sách cần mượn
                for (ChiTietPhieuMuon chiTiet : phieuMuon.getDanhSachChiTiet()) {
                    // Thêm vào batch INSERT cho ChiTietPhieuMuon
                    psChiTiet.setInt(1, phieuMuonId);
                    psChiTiet.setInt(2, chiTiet.getSachId());
                    psChiTiet.setInt(3, chiTiet.getSoLuongMuon());
                    psChiTiet.addBatch();

                    // Thêm vào batch UPDATE để giảm số lượng sách
                    psUpdateSoLuong.setInt(1, chiTiet.getSoLuongMuon());
                    psUpdateSoLuong.setInt(2, chiTiet.getSachId());
                    psUpdateSoLuong.addBatch();
                }

                // Thực thi đồng loạt (batch execution - hiệu quả hơn)
                psChiTiet.executeBatch(); // INSERT nhiều rows cùng lúc
                psUpdateSoLuong.executeBatch(); // UPDATE nhiều rows cùng lúc
            }

            conn.commit(); // ✅ COMMIT TRANSACTION - Lưu tất cả thay đổi vào DB

        } catch (SQLException e) {
            if (conn != null)
                conn.rollback(); // ❌ ROLLBACK - Hoàn tác tất cả nếu có lỗi
            throw e; // Ném lỗi ra ngoài để UI xử lý
        } finally {
            if (conn != null)
                conn.close(); // Đóng kết nối (quan trọng!)
        }
    }

    /*
     * Phương thức trả sách (Nghiệp vụ TRẢ SÁCH)
     * ĐÂY LÀ TRANSACTION PHỨC TẠP:
     * 1. UPDATE PhieuMuon SET trang_thai = 'ĐÃ TRẢ', ngay_tra_thuc_te = hôm nay
     * 2. SELECT danh sách sách_id từ ChiTietPhieuMuon
     * 3. UPDATE Sach SET so_luong = so_luong + 1 (tăng lại số lượng từng sách)
     * 
     * Nếu BẤT KỲ bước nào thất bại → ROLLBACK toàn bộ
     * 
     * @param phieuMuonId - ID phiếu mượn cần trả
     * @param tienPhat - Số tiền phạt nếu trả trễ (0 nếu đúng hạn)
     * 
     * @throws SQLException - Nếu có lỗi (sẽ rollback tự động)
     */
    public void traSach(int phieuMuonId, int tienPhat) throws SQLException {
        Connection conn = null;
        try {
            conn = TrinhKetNoiCSDL.getConnection();
            conn.setAutoCommit(false); // BẮT ĐẦU TRANSACTION

            // ===== BƯỚC 1: Cập nhật trạng thái phiếu mượn và tiền phạt =====
            // GETDATE() = hàm SQL Server lấy ngày giờ hiện tại
            String sqlUpdatePhieuMuon = "UPDATE PhieuMuon SET trang_thai = N'ĐÃ TRẢ', ngay_tra_thuc_te = GETDATE(), tien_phat = ? WHERE phieu_muon_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdatePhieuMuon)) {
                ps.setInt(1, tienPhat);
                ps.setInt(2, phieuMuonId);
                int rowsAffected = ps.executeUpdate();
                if (rowsAffected == 0) {
                    // Không tìm thấy phiếu mượn → Ném exception
                    throw new SQLException("Trả sách thất bại, không tìm thấy phiếu mượn ID: " + phieuMuonId);
                }
            }

            // ===== BƯỚC 2: Lấy danh sách sách và số lượng đã mượn =====
            List<ChiTietPhieuMuon> dsChiTiet = new ArrayList<>();
            String sqlGetChiTiet = "SELECT sach_id, so_luong_muon FROM ChiTietPhieuMuon WHERE phieu_muon_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlGetChiTiet)) {
                ps.setInt(1, phieuMuonId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ChiTietPhieuMuon ct = new ChiTietPhieuMuon();
                        ct.setSachId(rs.getInt("sach_id"));
                        ct.setSoLuongMuon(rs.getInt("so_luong_muon"));
                        dsChiTiet.add(ct);
                    }
                }
            }

            if (dsChiTiet.isEmpty()) {
                // Không có chi tiết → Dữ liệu không hợp lệ
                throw new SQLException("Không tìm thấy chi tiết sách cho phiếu mượn ID: " + phieuMuonId);
            }

            // ===== BƯỚC 3: Tăng lại số lượng sách =====
            String sqlUpdateSoLuong = "UPDATE Sach SET so_luong = so_luong + ? WHERE sach_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdateSoLuong)) {
                for (ChiTietPhieuMuon ct : dsChiTiet) {
                    ps.setInt(1, ct.getSoLuongMuon());
                    ps.setInt(2, ct.getSachId());
                    ps.addBatch(); // Thêm vào batch
                }
                ps.executeBatch(); // Thực thi đồng loạt
            }

            conn.commit(); // ✅ COMMIT TRANSACTION

        } catch (SQLException e) {
            if (conn != null)
                conn.rollback(); // ❌ ROLLBACK nếu có lỗi
            throw e;
        } finally {
            if (conn != null)
                conn.close();
        }
    }

    /*
     * Phương thức thống kê sách đang bị mượn quá hạn
     * JOIN 4 bảng: PhieuMuon, ChiTietPhieuMuon, Sach, DocGia
     * Sử dụng DATEDIFF để tính số ngày trễ
     * 
     * @return List<Map> - Danh sách Map chứa thông tin sách quá hạn
     */
    public List<Map<String, Object>> thongKeSachQuaHan() {
        List<Map<String, Object>> ketQua = new ArrayList<>();
        // DATEDIFF(day, ngay_hen_tra, GETDATE()) = số ngày từ ngày hẹn trả đến hôm nay
        // WHERE ... AND ngay_hen_tra < GETDATE() = chỉ lấy phiếu quá hạn
        String sql = "SELECT s.tieu_de, dg.ho_ten, pm.ngay_muon, pm.ngay_hen_tra, DATEDIFF(day, pm.ngay_hen_tra, GETDATE()) AS so_ngay_tre "
                + "FROM PhieuMuon pm "
                + "JOIN ChiTietPhieuMuon ct ON pm.phieu_muon_id = ct.phieu_muon_id "
                + "JOIN Sach s ON ct.sach_id = s.sach_id "
                + "JOIN DocGia dg ON pm.doc_gia_id = dg.doc_gia_id "
                + "WHERE pm.trang_thai = N'ĐANG MƯỢN' AND pm.ngay_hen_tra < GETDATE()";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                // Mỗi row = 1 Map (vì đây là thống kê, không phải entity)
                Map<String, Object> row = new HashMap<>();
                row.put("tieu_de", rs.getString("tieu_de"));
                row.put("ho_ten_doc_gia", rs.getString("ho_ten"));
                row.put("ngay_muon", rs.getDate("ngay_muon"));
                row.put("ngay_hen_tra", rs.getDate("ngay_hen_tra"));
                row.put("so_ngay_tre", rs.getInt("so_ngay_tre"));
                ketQua.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ketQua;
    }

    /*
     * Phương thức thống kê tổng quan cho dashboard
     * Trả về các chỉ số thống kê quan trọng
     * 
     * @return Map - Map chứa các chỉ số:
     * - "tong_phieu_muon": Tổng số phiếu mượn (tất cả)
     * - "so_dang_muon": Số phiếu đang mượn
     * - "so_qua_han": Số phiếu quá hạn
     * - "luot_muon_thang_nay": Số lượt mượn trong tháng hiện tại
     * - "so_da_tra": Số phiếu đã trả
     */
    public Map<String, Object> thongKeTongQuan() {
        Map<String, Object> ketQua = new HashMap<>();

        try (Connection conn = TrinhKetNoiCSDL.getConnection()) {
            // Query 1: Tổng số phiếu mượn, số đang mượn, số đã trả, tổng tiền phạt
            String sql1 = "SELECT " +
                    "COUNT(*) AS tong_phieu_muon, " +
                    "SUM(CASE WHEN trang_thai = N'ĐANG MƯỢN' THEN 1 ELSE 0 END) AS so_dang_muon, " +
                    "SUM(CASE WHEN trang_thai = N'ĐÃ TRẢ' THEN 1 ELSE 0 END) AS so_da_tra, " +
                    "SUM(ISNULL(tien_phat, 0)) AS tong_tien_phat " +
                    "FROM PhieuMuon";

            try (Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(sql1)) {
                if (rs.next()) {
                    ketQua.put("tong_phieu_muon", rs.getInt("tong_phieu_muon"));
                    ketQua.put("so_dang_muon", rs.getInt("so_dang_muon"));
                    ketQua.put("so_da_tra", rs.getInt("so_da_tra"));
                    ketQua.put("tong_tien_phat", rs.getInt("tong_tien_phat"));
                }
            }

            // Query 2: Số phiếu quá hạn
            String sql2 = "SELECT COUNT(*) AS so_qua_han " +
                    "FROM PhieuMuon " +
                    "WHERE trang_thai = N'ĐANG MƯỢN' AND ngay_hen_tra < GETDATE()";

            try (Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(sql2)) {
                if (rs.next()) {
                    ketQua.put("so_qua_han", rs.getInt("so_qua_han"));
                }
            }

            // Query 3: Số lượt mượn trong tháng hiện tại
            // YEAR(ngay_muon) = YEAR(GETDATE()) AND MONTH(ngay_muon) = MONTH(GETDATE())
            String sql3 = "SELECT COUNT(*) AS luot_muon_thang_nay " +
                    "FROM PhieuMuon " +
                    "WHERE YEAR(ngay_muon) = YEAR(GETDATE()) AND MONTH(ngay_muon) = MONTH(GETDATE())";

            try (Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(sql3)) {
                if (rs.next()) {
                    ketQua.put("luot_muon_thang_nay", rs.getInt("luot_muon_thang_nay"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return ketQua;
    }
}
