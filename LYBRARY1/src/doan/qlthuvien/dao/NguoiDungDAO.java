package doan.qlthuvien.dao;

// Import model và utilities
import java.sql.SQLException;
import doan.qlthuvien.model.NguoiDung;
import doan.qlthuvien.util.TrinhKetNoiCSDL;
import doan.qlthuvien.util.TrinhBaoMat;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.ArrayList;
import java.sql.Statement;

/*
 * Lớp NguoiDungDAO - Data Access Object cho bảng NguoiDung
 * Xử lý authentication (đăng nhập) và CRUD cho users
 * Mật khẩu được hash bằng SHA-256 trước khi lưu vào database
 */
public class NguoiDungDAO {
    /*
     * Phương thức kiểm tra đăng nhập
     * So sánh username và hashed password với database
     * 
     * @param username - Tên đăng nhập
     * 
     * @param hashedPassword - Mật khẩu đã được hash SHA-256
     * 
     * @return NguoiDung - Đối tượng người dùng nếu đăng nhập thành công, null nếu
     * thất bại
     */
    public NguoiDung checkLogin(String username, String hashedPassword) {
        String sql = "SELECT * FROM NguoiDung WHERE ten_nguoi_dung = ? AND mat_khau = ?";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, hashedPassword); // Password đã hash

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Đăng nhập thành công
                    NguoiDung user = new NguoiDung();
                    user.setUserId(rs.getInt("user_id"));
                    user.setTenNguoiDung(rs.getString("ten_nguoi_dung"));
                    user.setVaiTro(rs.getString("vai_tro")); // "ADMIN" hoặc "STAFF"
                    return user; // Trả về user info
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null; // Đăng nhập thất bại
    }

    /*
     * Phương thức lấy tất cả người dùng
     * LƯU Ý: KHÔNG lấy mật khẩu để đảm bảo an toàn
     * 
     * @return List<NguoiDung> - Danh sách người dùng (không có field matKhau)
     */
    public List<NguoiDung> getAll() {
        List<NguoiDung> dsNguoiDung = new ArrayList<>();
        // KHÔNG SELECT mat_khau để tránh lộ thông tin nhạy cảm
        String sql = "SELECT user_id, ten_nguoi_dung, vai_tro FROM NguoiDung";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                NguoiDung user = new NguoiDung();
                user.setUserId(rs.getInt("user_id"));
                user.setTenNguoiDung(rs.getString("ten_nguoi_dung"));
                user.setVaiTro(rs.getString("vai_tro"));
                dsNguoiDung.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dsNguoiDung;
    }

    /*
     * Phương thức thêm người dùng mới
     * Mật khẩu sẽ được hash SHA-256 trước khi lưu vào database
     * 
     * @param user - Đối tượng NguoiDung (matKhau phải là plain text)
     * 
     * @throws SQLException - Nếu có lỗi khi thực thi SQL
     */
    public void them(NguoiDung user) throws SQLException {
        String sql = "INSERT INTO NguoiDung (ten_nguoi_dung, mat_khau, vai_tro) VALUES (?, ?, ?)";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getTenNguoiDung());
            // Băm mật khẩu bằng SHA-256 trước khi lưu vào CSDL
            // Không bao giờ lưu plain text password vào DB!
            ps.setString(2, TrinhBaoMat.hashPassword(user.getMatKhau()));
            ps.setString(3, user.getVaiTro());
            ps.executeUpdate();
        }
    }

    /*
     * Phương thức cập nhật thông tin người dùng
     * LƯU Ý: KHÔNG cho phép thay đổi mật khẩu qua method này (cần method riêng)
     * 
     * @param user - Đối tượng NguoiDung (chỉ update tên và vai trò)
     * 
     * @throws SQLException - Nếu có lỗi khi thực thi SQL
     */
    public void sua(NguoiDung user) throws SQLException {
        // KHÔNG update mật khẩu trong SQL này (để tránh vô tình update = null)
        String sql = "UPDATE NguoiDung SET ten_nguoi_dung = ?, vai_tro = ? WHERE user_id = ?";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getTenNguoiDung());
            ps.setString(2, user.getVaiTro());
            ps.setInt(3, user.getUserId());
            ps.executeUpdate();
        }
    }

    /*
     * Phương thức xóa người dùng
     * 
     * @param userId - ID người dùng cần xóa
     * 
     * @throws SQLException - Nếu có lỗi khi thực thi SQL
     */
    public void xoa(int userId) throws SQLException {
        String sql = "DELETE FROM NguoiDung WHERE user_id = ?";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    /*
     * Phương thức đổi mật khẩu người dùng
     * Mật khẩu mới sẽ được hash SHA-256 trước khi lưu vào database
     *
     * @param userId        - ID người dùng cần đổi mật khẩu
     * @param matKhauMoi    - Mật khẩu mới (plain text, sẽ được hash)
     * @throws SQLException - Nếu có lỗi khi thực thi SQL
     */
    public void doiMatKhau(int userId, String matKhauMoi) throws SQLException {
        String sql = "UPDATE NguoiDung SET mat_khau = ? WHERE user_id = ?";
        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, TrinhBaoMat.hashPassword(matKhauMoi)); // Hash trước khi lưu
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }
}
