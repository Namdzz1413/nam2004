package doan.qlthuvien.model;

/*
 * Lớp ChiTietPhieuMuon - Model đại diện cho bảng ChiTietPhieuMuon trong CSDL
 * Bảng trung gian (junction table) trong quan hệ nhiều-nhiều giữa PhieuMuon và Sach
 * 1 phiếu mượn có nhiều sách, 1 sách có thể có trong nhiều phiếu mượn
 */
public class ChiTietPhieuMuon {
    // ===== THUỘC TÍNH =====
    private int chiTietId; // ID chi tiết (primary key)
    private int phieuMuonId; // ID phiếu mượn (foreign key)
    private int sachId; // ID sách (foreign key)
    private int soLuongMuon; // Số lượng sách được mượn

    // ===== THUỘC TÍNH HELPER =====
    // Tên sách (để hiển thị trên giao diện, không cần join với bảng Sach)
    private String tenSach;

    /*
     * Constructor mặc định (không tham số)
     */
    public ChiTietPhieuMuon() {
    }

    /*
     * Constructor đầy đủ tham số (không bao gồm helper field)
     * 
     * @param chiTietId - ID chi tiết
     * 
     * @param phieuMuonId - ID phiếu mượn
     * 
     * @param sachId - ID sách
     *
     * @param soLuongMuon - Số lượng
     */
    public ChiTietPhieuMuon(int chiTietId, int phieuMuonId, int sachId, int soLuongMuon) {
        this.chiTietId = chiTietId;
        this.phieuMuonId = phieuMuonId;
        this.sachId = sachId;
        this.soLuongMuon = soLuongMuon;
    }

    // ===== GETTERS AND SETTERS =====

    public int getChiTietId() {
        return chiTietId;
    }

    public void setChiTietId(int chiTietId) {
        this.chiTietId = chiTietId;
    }

    public int getPhieuMuonId() {
        return phieuMuonId;
    }

    public void setPhieuMuonId(int phieuMuonId) {
        this.phieuMuonId = phieuMuonId;
    }

    public int getSachId() {
        return sachId;
    }

    public void setSachId(int sachId) {
        this.sachId = sachId;
    }

    public int getSoLuongMuon() {
        return soLuongMuon;
    }

    public void setSoLuongMuon(int soLuongMuon) {
        this.soLuongMuon = soLuongMuon;
    }

    public String getTenSach() {
        return tenSach;
    }

    public void setTenSach(String tenSach) {
        this.tenSach = tenSach;
    }
}