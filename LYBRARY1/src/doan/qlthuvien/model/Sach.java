package doan.qlthuvien.model;

import java.util.Date; // Import Date cho ngaỳ nhập sách

/*
 * Lớp Sach - Model đại diện cho bảng Sach trong CSDL
 * Lưu trữ thông tin về sách trong thư viện
 * Có quan hệ N-1 với TheLoai (nhiều sách thuộc 1 thể loại)
 * Có quan hệ 1-N với ChiTietPhieuMuon (1 sách có thể có trong nhiều phiếu mượn)
 */
public class Sach {
    // ===== THUỘC TÍNH =====
    private int sachId;       // ID sách (primary key)
    private String tieuDe;    // Tiêu đề sách
    private String tacGia;    // Tác giả
    private String nhaXuatBan; // Nhà xuất bản
    private int namXuatBan;   // Năm xuất bản
    private int soLuong;      // Số lượng còn trong kho
    private int theLoaiId;    // ID thể loại (foreign key)
    private String tenTheLoai; // Tên thể loại (helper field - không lưu trong DB, chỉ để hiển thị)
    private Date ngayNhap;    // Ngày nhập sách (lưu trong DB, tự động theo GETDATE())

    // ===== GETTERS AND SETTERS =====

    public int getSachId() {
        return sachId;
    }

    public void setSachId(int sachId) {
        this.sachId = sachId;
    }

    public String getTieuDe() {
        return tieuDe;
    }

    public void setTieuDe(String tieuDe) {
        this.tieuDe = tieuDe;
    }

    public String getTacGia() {
        return tacGia;
    }

    public void setTacGia(String tacGia) {
        this.tacGia = tacGia;
    }

    public String getNhaXuatBan() {
        return nhaXuatBan;
    }

    public void setNhaXuatBan(String nhaXuatBan) {
        this.nhaXuatBan = nhaXuatBan;
    }

    public int getNamXuatBan() {
        return namXuatBan;
    }

    public void setNamXuatBan(int namXuatBan) {
        this.namXuatBan = namXuatBan;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public int getTheLoaiId() {
        return theLoaiId;
    }

    public void setTheLoaiId(int theLoaiId) {
        this.theLoaiId = theLoaiId;
    }

    public String getTenTheLoai() {
        return tenTheLoai;
    }

    public void setTenTheLoai(String tenTheLoai) {
        this.tenTheLoai = tenTheLoai;
    }

    public Date getNgayNhap() {
        return ngayNhap;
    }

    public void setNgayNhap(Date ngayNhap) {
        this.ngayNhap = ngayNhap;
    }

    /*
     * Trạng thái sách được tính toán tự động từ số lượng
     * Không lưu trong CSDL (computed field)
     * @return "Còn sách" nếu soLuong > 0, ngược lại trả "Hết sách"
     */
    public String getTrangThai() {
        return soLuong > 0 ? "Còn sách" : "Hết sách";
    }

    /*
     * Ghi đè phương thức toString()
     * Trả về tiêu đề sách để hiển thị trong JComboBox, JList...
     * 
     * @return String - Tiêu đề sách
     */
    @Override
    public String toString() {
        return this.tieuDe;
    }
}
