package doan.qlthuvien.model;

import java.util.Date;

/*
 * Lớp DocGia - Model đại diện cho bảng DocGia trong CSDL
 * Lưu trữ thông tin về độc giả/thành viên thư viện
 * Có quan hệ 1-N với PhieuMuon (1 độc giả có thể mượn nhiều lần)
 */
public class DocGia {
    // ===== THUỘC TÍNH =====
    private int docGiaId; // ID độc giả (primary key)
    private String hoTen; // Họ tên đầy đủ
    private Date ngaySinh; // Ngày sinh
    private String dienThoai; // Số điện thoại
    private String email; // Địa chỉ email

    /*
     * Constructor mặc định (không tham số)
     */
    public DocGia() {
    }

    /*
     * Constructor đầy đủ tham số
     * 
     * @param docGiaId - ID độc giả
     * 
     * @param hoTen - Họ tên
     * 
     * @param ngaySinh - Ngày sinh
     * 
     * @param dienThoai - Số điện thoại
     * 
     * @param email - Email
     */
    public DocGia(int docGiaId, String hoTen, Date ngaySinh, String dienThoai, String email) {
        this.docGiaId = docGiaId;
        this.hoTen = hoTen;
        this.ngaySinh = ngaySinh;
        this.dienThoai = dienThoai;
        this.email = email;
    }

    // ===== GETTERS AND SETTERS =====

    public int getDocGiaId() {
        return docGiaId;
    }

    public void setDocGiaId(int docGiaId) {
        this.docGiaId = docGiaId;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public Date getNgaySinh() {
        return ngaySinh;
    }

    public void setNgaySinh(Date ngaySinh) {
        this.ngaySinh = ngaySinh;
    }

    public String getDienThoai() {
        return dienThoai;
    }

    public void setDienThoai(String dienThoai) {
        this.dienThoai = dienThoai;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /*
     * Ghi đè phương thức toString()
     * Trả về họ tên để hiển thị trong JComboBox, JList...
     * 
     * @return String - Họ tên độc giả
     */
    @Override
    public String toString() {
        return this.hoTen;
    }
}
