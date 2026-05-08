package doan.qlthuvien.model;

/*
 * Lớp NguoiDung - Model đại diện cho bảng NguoiDung trong CSDL
 * Lưu trữ thông tin về tài khoản đăng nhập (admin/staff)
 * Mật khẩu được lưu dạng hash SHA-256 để bảo mật
 */
public class NguoiDung {
    // ===== THUỘC TÍNH =====
    private int userId; // ID người dùng (primary key)
    private String tenNguoiDung; // Tên đăng nhập (username)
    private String matKhau; // Mật khẩu đã hash (SHA-256)
    private String vaiTro; // Vai trò: "ADMIN" hoặc "STAFF"

    // ===== GETTERS AND SETTERS =====

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getTenNguoiDung() {
        return tenNguoiDung;
    }

    public void setTenNguoiDung(String tenNguoiDung) {
        this.tenNguoiDung = tenNguoiDung;
    }

    public String getMatKhau() {
        return matKhau;
    }

    public void setMatKhau(String matKhau) {
        this.matKhau = matKhau;
    }

    public String getVaiTro() {
        return vaiTro;
    }

    public void setVaiTro(String vaiTro) {
        this.vaiTro = vaiTro;
    }
}
