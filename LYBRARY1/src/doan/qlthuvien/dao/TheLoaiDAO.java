package doan.qlthuvien.dao;

// Import model và utilities
import doan.qlthuvien.model.TheLoai;
import doan.qlthuvien.util.TrinhKetNoiCSDL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/*
 * Lớp TheLoaiDAO - Data Access Object cho bảng TheLoai
 * Thực hiện các thao tác CRUD (Create, Read, Update, Delete)
 * Sử dụng JDBC để kết nối và truy vấn SQL Server
 */
public class TheLoaiDAO {

    /*
     * Phương thức lấy tất cả thể loại từ database
     * Sắp xếp theo tên thể loại (A-Z)
     * 
     * @return List<TheLoai> - Danh sách tất cả thể loại
     */
    public List<TheLoai> getAll() {
        List<TheLoai> dsTheLoai = new ArrayList<>();
        String sql = "SELECT * FROM TheLoai ORDER BY ten_the_loai";

        // Try-with-resources: tự động đóng Connection, Statement, ResultSet
        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            // Duyệt qua từng dòng kết quả
            while (rs.next()) {
                TheLoai tl = new TheLoai();
                tl.setTheLoaiId(rs.getInt("the_loai_id"));
                tl.setTenTheLoai(rs.getString("ten_the_loai"));
                dsTheLoai.add(tl);
            }
        } catch (SQLException e) {
            e.printStackTrace(); // In lỗi ra console
        }
        return dsTheLoai;
    }

    /*
     * Phương thức thêm thể loại mới vào database
     * Sử dụng PreparedStatement để tránh SQL Injection
     * 
     * @param theLoai - Đối tượng TheLoai cần thêm (chỉ cần set tenTheLoai)
     * 
     * @throws SQLException - Nếu có lỗi khi thực thi SQL
     */
    public void them(TheLoai theLoai) throws SQLException {
        String sql = "INSERT INTO TheLoai (ten_the_loai) VALUES (?)";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            // Bind parameter: thay ? bằng giá trị thực
            ps.setString(1, theLoai.getTenTheLoai());
            ps.executeUpdate(); // Thực thi INSERT
        }
    }

    /*
     * Phương thức cập nhật thông tin thể loại
     * 
     * @param theLoai - Đối tượng TheLoai cần cập nhật (phải có theLoaiId và
     * tenTheLoai)
     * 
     * @throws SQLException - Nếu có lỗi khi thực thi SQL
     */
    public void sua(TheLoai theLoai) throws SQLException {
        String sql = "UPDATE TheLoai SET ten_the_loai = ? WHERE the_loai_id = ?";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, theLoai.getTenTheLoai()); // SET ten_the_loai = ?
            ps.setInt(2, theLoai.getTheLoaiId()); // WHERE the_loai_id = ?
            ps.executeUpdate(); // Thực thi UPDATE
        }
    }

    /*
     * Phương thức xóa thể loại khỏi database
     * LƯU Ý: Sẽ thất bại nếu thể loại đang được sử dụng bởi sách
     * (do foreign key constraint từ bảng Sach)
     * 
     * @param id - ID thể loại cần xóa
     * 
     * @throws SQLException - Nếu có lỗi (ví dụ: vi phạm foreign key)
     */
    public void xoa(int id) throws SQLException {
        String sql = "DELETE FROM TheLoai WHERE the_loai_id = ?";

        try (Connection conn = TrinhKetNoiCSDL.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate(); // Thực thi DELETE
        }
    }
}
