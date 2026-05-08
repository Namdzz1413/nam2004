package doan.qlthuvien.util;

// Import các lớp JDBC và Swing
import java.sql.Connection; // Đối tượng kết nối database
import java.sql.DriverManager; // Quản lý driver JDBC
import java.sql.SQLException; // Exception khi thao tác database
import javax.swing.JOptionPane; // Hiển thị dialog thông báo lỗi

/*
 * Lớp TrinhKetNoiCSDL - Quản lý kết nối đến SQL Server
 * Sử dụng Windows Authentication (Integrated Security)
 * Không cần username/password, dùng tài khoản Windows hiện tại
 */
public class TrinhKetNoiCSDL {
    // ========== CẤU HÌNH KẾT NỐI DATABASE ==========

    // Tên server và instance SQL Server
    // Format: "TÊN_MÁY\\TÊN_INSTANCE"
    // Ví dụ: "LAPTOP123\\SQLEXPRESS" hoặc "localhost\\SQLEXPRESS"
    private static final String SERVER_NAME = "NAMPERO04\\SQLEXPRESS";

    // Tên database cần kết nối
    private static final String DATABASE_NAME = "DuAn_QuanLyThuVien";

    /*
     * Phương thức lấy kết nối đến database
     * Sử dụng Windows Authentication (không cần user/password)
     * 
     * @return Connection - Đối tượng kết nối database (hoặc null nếu thất bại)
     */
    public static Connection getConnection() {
        Connection conn = null;

        try {
            // ===== XÂY DỰNG CHUỖI KẾT NỐI =====
            // integratedSecurity=true: Sử dụng tài khoản Windows hiện tại
            // encrypt=true: Mã hóa kết nối
            // trustServerCertificate=true: Tin tưởng chứng chỉ server (cho môi trường dev)
            String connectionUrl = String.format(
                    "jdbc:sqlserver://%s;databaseName=%s;integratedSecurity=true;encrypt=true;trustServerCertificate=true;",
                    SERVER_NAME, DATABASE_NAME);

            // ===== BƯỚC 1: NẠP DRIVER JDBC =====
            // Load driver SQL Server vào bộ nhớ
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");

            // ===== BƯỚC 2: TẠO KẾT NỐI =====
            // Không cần truyền user/password vì dùng Windows Authentication
            conn = DriverManager.getConnection(connectionUrl);

        } catch (ClassNotFoundException e) {
            // ===== LỖI: KHÔNG TÌM THẤY DRIVER =====
            JOptionPane.showMessageDialog(null,
                    "Lỗi nghiêm trọng: Không tìm thấy SQL Server JDBC Driver.\n"
                            + "Vui lòng thêm thư viện mssql-jdbc.jar vào project.",
                    "Lỗi Driver",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();

        } catch (SQLException e) {
            // ===== LỖI: KẾT NỐI THẤT BẠI =====
            JOptionPane.showMessageDialog(null,
                    "Lỗi kết nối CSDL. Chi tiết: " + e.getMessage()
                            + "\n\nHãy đảm bảo rằng:"
                            + "\n1. Dịch vụ SQL Server và SQL Server Browser đang chạy"
                            + "\n2. Cấu hình Integrated Security (sqljdbc_auth.dll) đã chính xác"
                            + "\n3. Tài khoản Windows của bạn có quyền truy cập vào CSDL"
                            + "\n4. Tên server và database đúng",
                    "Lỗi Kết Nối",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }

        return conn;
    }
}
