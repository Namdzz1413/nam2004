package doan.qlthuvien.model;

/*
 * Lớp TheLoai - Model đại diện cho bảng TheLoai trong CSDL
 * Lưu trữ thông tin về các thể loại sách (Văn học, Khoa học, Lịch sử...)
 * Có quan hệ 1-N với Sach (1 thể loại có nhiều sách)
 */
public class TheLoai {
    // ===== THUỘC TÍNH =====
    private int theLoaiId; // ID thể loại (primary key)
    private String tenTheLoai; // Tên thể loại (ví dụ: "Văn học", "Khoa học")

    /*
     * Constructor mặc định (không tham số)
     * Dùng khi tạo đối tượng rỗng
     */
    public TheLoai() {
    }

    /*
     * Constructor đầy đủ tham số
     * 
     * @param theLoaiId - Mã thể loại
     * 
     * @param tenTheLoai - Tên thể loại
     */
    public TheLoai(int theLoaiId, String tenTheLoai) {
        this.theLoaiId = theLoaiId;
        this.tenTheLoai = tenTheLoai;
    }

    // ===== GETTERS AND SETTERS =====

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

    /*
     * Ghi đè phương thức toString()
     * Trả về tên thể loại để hiển thị trong JComboBox, JList...
     * 
     * @return String - Tên thể loại
     */
    @Override
    public String toString() {
        return this.tenTheLoai;
    }
}
