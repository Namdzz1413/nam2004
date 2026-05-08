package doan.qlthuvien.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/*
 * Lớp PhieuMuon - Model đại diện cho bảng PhieuMuon trong CSDL
 * Lưu trữ thông tin về các phiếu mượn sách
 * Có quan hệ N-1 với DocGia (nhiều phiếu thuộc 1 độc giả)
 * Có quan hệ 1-N với ChiTietPhieuMuon (1 phiếu có nhiều chi tiết sách)
 */
public class PhieuMuon {
    // ===== THUỘC TÍNH =====
    private int phieuMuonId; // ID phiếu mượn (primary key)
    private int docGiaId; // ID độc giả (foreign key)
    private Date ngayMuon; // Ngày mượn sách
    private Date ngayHenTra; // Ngày hẹn trả sách
    private Date ngayTraThucTe; // Ngày trả thực tế (null nếu chưa trả)
    private String trangThai; // Trạng thái: "ĐANG MƯỢN" hoặc "ĐÃ TRẢ"
    private int tienPhat; // Số tiền phạt (nếu có quá hạn khi trả)

    // ===== THUỘC TÍNH HELPER (không lưu trong DB) =====
    // Danh sách các sách được mượn trong phiếu này
    // Giúp xử lý nghiệp vụ dễ dàng hơn (thay vì phải query riêng)
    private List<ChiTietPhieuMuon> danhSachChiTiet;

    // Tên độc giả (để hiển thị trên giao diện, không cần join)
    private String tenDocGia;

    /*
     * Constructor mặc định
     * Luôn khởi tạo ArrayList để tránh NullPointerException
     */
    public PhieuMuon() {
        // Khởi tạo danh sách rỗng thay vì null
        this.danhSachChiTiet = new ArrayList<>();
    }

    // ===== GETTERS AND SETTERS =====

    public int getPhieuMuonId() {
        return phieuMuonId;
    }

    public void setPhieuMuonId(int phieuMuonId) {
        this.phieuMuonId = phieuMuonId;
    }

    public int getDocGiaId() {
        return docGiaId;
    }

    public void setDocGiaId(int docGiaId) {
        this.docGiaId = docGiaId;
    }

    public Date getNgayMuon() {
        return ngayMuon;
    }

    public void setNgayMuon(Date ngayMuon) {
        this.ngayMuon = ngayMuon;
    }

    public Date getNgayHenTra() {
        return ngayHenTra;
    }

    public void setNgayHenTra(Date ngayHenTra) {
        this.ngayHenTra = ngayHenTra;
    }

    public Date getNgayTraThucTe() {
        return ngayTraThucTe;
    }

    public void setNgayTraThucTe(Date ngayTraThucTe) {
        this.ngayTraThucTe = ngayTraThucTe;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public int getTienPhat() {
        return tienPhat;
    }

    public void setTienPhat(int tienPhat) {
        this.tienPhat = tienPhat;
    }

    /*
     * Lấy trạng thái hiển thị trên giao diện (Đang mượn, Đã trả, Quá hạn)
     * Có tính toán quá hạn dựa trên ngày hiện tại
     */
    public String getTrangThaiHienThi() {
        if ("ĐÃ TRẢ".equals(this.trangThai)) {
            return "Đã trả";
        }
        
        // Chuẩn hóa ngày hiện tại (xóa phần giờ/phút/giây) để so sánh chỉ với ngày
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        Date today = cal.getTime();
        
        if (this.ngayHenTra != null && this.ngayHenTra.before(today)) {
            return "Quá hạn";
        }
        
        return "Đang mượn";
    }

    public List<ChiTietPhieuMuon> getDanhSachChiTiet() {
        return danhSachChiTiet;
    }

    public void setDanhSachChiTiet(List<ChiTietPhieuMuon> danhSachChiTiet) {
        this.danhSachChiTiet = danhSachChiTiet;
    }

    public String getTenDocGia() {
        return tenDocGia;
    }

    public void setTenDocGia(String tenDocGia) {
        this.tenDocGia = tenDocGia;
    }
}
