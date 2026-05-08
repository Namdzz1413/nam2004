package doan.qlthuvien.model;

import java.util.Date;

/*
 * Lớp LichSuNhapSach - Model đại diện cho lịch sử nhập sách
 * Mỗi bản ghi ghi lại 1 lần số lượng sách được tăng lên
 */
public class LichSuNhapSach {

    // ===== CÁC TRƯỜNG DỮ LIỆU =====
    private int lichSuId;       // Khoá chính, tự tăng
    private int sachId;         // ID sách được nhập thêm
    private Date thoiGianNhap;  // Thời điểm nhập sách
    private int soLuongNhap;    // Số lượng nhập thêm (delta)

    // ===== HELPER FIELDS (lấy qua JOIN, không có trong bảng LichSuNhapSach) =====
    private String tenSach;
    private String tacGia;
    private String nhaXuatBan;
    private int namXuatBan;
    private String tenTheLoai;

    // ===== GETTERS & SETTERS =====

    public int getLichSuId() { return lichSuId; }
    public void setLichSuId(int lichSuId) { this.lichSuId = lichSuId; }

    public int getSachId() { return sachId; }
    public void setSachId(int sachId) { this.sachId = sachId; }

    public Date getThoiGianNhap() { return thoiGianNhap; }
    public void setThoiGianNhap(Date thoiGianNhap) { this.thoiGianNhap = thoiGianNhap; }

    public int getSoLuongNhap() { return soLuongNhap; }
    public void setSoLuongNhap(int soLuongNhap) { this.soLuongNhap = soLuongNhap; }

    public String getTenSach() { return tenSach; }
    public void setTenSach(String tenSach) { this.tenSach = tenSach; }

    public String getTacGia() { return tacGia; }
    public void setTacGia(String tacGia) { this.tacGia = tacGia; }

    public String getNhaXuatBan() { return nhaXuatBan; }
    public void setNhaXuatBan(String nhaXuatBan) { this.nhaXuatBan = nhaXuatBan; }

    public int getNamXuatBan() { return namXuatBan; }
    public void setNamXuatBan(int namXuatBan) { this.namXuatBan = namXuatBan; }

    public String getTenTheLoai() { return tenTheLoai; }
    public void setTenTheLoai(String tenTheLoai) { this.tenTheLoai = tenTheLoai; }
}
