package doan.qlthuvien.view;

// Import các lớp DAO để truy xuất dữ liệu
import doan.qlthuvien.dao.TheLoaiDAO; // DAO để thao tác với bảng thể loại

// Import model
import doan.qlthuvien.model.TheLoai; // Model thể loại chứa id và tên

// Import lớp tiện ích
import doan.qlthuvien.util.UIHelper; // Hỗ trợ tạo giao diện
import doan.qlthuvien.util.ImageHelper; // Hỗ trợ load icon

// Import các lớp AWT và Swing
import java.awt.*; // Thư viện AWT cho layout, màu sắc

// Import các lớp xử lý SQL
import java.sql.SQLException; // Exception khi thao tác database

// Import các lớp xử lý dữ liệu
import java.util.List; // Danh sách các đối tượng

// Import các component Swing
import javax.swing.*; // Thư viện Swing
import javax.swing.border.EmptyBorder; // Border trống
import javax.swing.table.DefaultTableModel; // Model cho JTable

/*
 * Lớp PanelQuanLyTheLoai - Panel quản lý thể loại sách
 * Cho phép thêm, sửa, xóa thể loại sách trong hệ thống
 * Ví dụ thể loại: Văn học, Khoa học, Lịch sử, Triết học...
 */
public class PanelQuanLyTheLoai extends JPanel {
    // ========== KHAI BÁO CÁC BIẾN THÀNH VIÊN ==========

    // Model cho bảng hiển thị danh sách thể loại
    private DefaultTableModel tableModel;

    // DAO để thao tác với database
    private TheLoaiDAO theLoaiDAO;

    // ===== CÁC COMPONENTS GIAO DIỆN =====
    // Các ô nhập liệu
    private JTextField txtTheLoaiId; // Ô hiển thị ID thể loại (chỉ đọc, auto-increment)
    private JTextField txtTenTheLoai; // Ô nhập tên thể loại

    // Bảng hiển thị danh sách thể loại
    private JTable tblTheLoai; // Bảng hiển thị tất cả thể loại

    // Các nút chức năng
    private JButton btnThem; // Nút thêm thể loại mới
    private JButton btnSua; // Nút sửa thể loại đã chọn
    private JButton btnXoa; // Nút xóa thể loại đã chọn
    private JButton btnLamMoi; // Nút làm mới form và reload dữ liệu

    /*
     * CONSTRUCTOR - Khởi tạo panel quản lý thể loại
     */
    public PanelQuanLyTheLoai() {
        // Khởi tạo DAO
        theLoaiDAO = new TheLoaiDAO();

        // Khởi tạo giao diện
        initComponents();

        // Khởi tạo cấu trúc bảng
        initTable();

        // Tải dữ liệu từ database
        loadDataToTable();
    }

    /*
     * Phương thức khởi tạo tất cả các components giao diện
     */
    private void initComponents() {
        // Sử dụng BorderLayout
        setLayout(new BorderLayout(10, 10));

        // Đặt màu nền sáng
        setBackground(UIHelper.LIGHT_COLOR);

        // Tạo padding 20px xung quanh
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // ===== PHẦN HEADER (ĐÃ BỊ COMMENT) =====
        // Code header đã bị comment lại - có thể bỏ comment nếu muốn hiển thị tiêu đề
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel lblTitle = new JLabel("QUẢN LÝ THỂ LOẠI SÁCH");
        lblTitle.setIcon(ImageHelper.getCategoryIcon(30, 30));
        lblTitle.setFont(UIHelper.HEADER_FONT);
        lblTitle.setForeground(UIHelper.DARK_COLOR);
        headerPanel.add(lblTitle, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // ===== PHẦN TOP: FORM NHẬP LIỆU + CÁC NÚT CHỨC NĂNG =====
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setOpaque(false);

        // ===== PANEL FORM NHẬP LIỆU =====
        JPanel formPanel = UIHelper.createTitledPanel("Thông Tin Thể Loại");
        formPanel.setLayout(new GridBagLayout()); // Layout linh hoạt
        formPanel.setPreferredSize(new Dimension(200, 180));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5); // Khoảng cách 5px
        gbc.fill = GridBagConstraints.HORIZONTAL; // Mở rộng theo chiều ngang

        // ===== Ô nhập ID Thể Loại =====
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        formPanel.add(UIHelper.createFieldLabel("ID Thể Loại:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.3;
        txtTheLoaiId = UIHelper.createTextField();
        txtTheLoaiId.setEditable(false); // Không cho sửa (auto-increment)
        txtTheLoaiId.setBackground(new Color(230, 230, 230)); // Nền xám để phân biệt
        txtTheLoaiId.setPreferredSize(new Dimension(100, 35));
        formPanel.add(txtTheLoaiId, gbc);

        // ===== Ô nhập Tên Thể Loại =====
        gbc.gridx = 2;
        gbc.weightx = 0;
        formPanel.add(UIHelper.createFieldLabel("Tên Thể Loại:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 1;
        txtTenTheLoai = UIHelper.createTextField();
        txtTenTheLoai.setPreferredSize(new Dimension(300, 35));
        formPanel.add(txtTenTheLoai, gbc);

        topPanel.add(formPanel, BorderLayout.CENTER);

        // ===== PANEL CÁC NÚT CHỨC NĂNG =====
        JPanel actionPanel = UIHelper.createTitledPanel("Chức Năng");
        actionPanel.setLayout(new GridLayout(4, 1, 5, 10)); // 4 dòng, 1 cột
        actionPanel.setPreferredSize(new Dimension(150, 0));

        // Tạo các nút với màu khác nhau
        btnThem = UIHelper.createStyledButton("Thêm", UIHelper.SUCCESS_COLOR, ImageHelper.getAddIcon()); // Màu xanh lá
        btnSua = UIHelper.createStyledButton("Sửa", UIHelper.PRIMARY_COLOR, ImageHelper.getEditIcon()); // Màu xanh
                                                                                                        // dương
        btnXoa = UIHelper.createStyledButton("Xóa", UIHelper.DANGER_COLOR, ImageHelper.getDeleteIcon()); // Màu đỏ
        btnLamMoi = UIHelper.createStyledButton("Làm Mới", UIHelper.INFO_COLOR, ImageHelper.getRefreshIcon()); // Màu
                                                                                                               // xanh
                                                                                                               // nhạt

        // Gắn sự kiện click cho các nút
        btnThem.addActionListener(evt -> btnThemActionPerformed(evt));
        btnSua.addActionListener(evt -> btnSuaActionPerformed(evt));
        btnXoa.addActionListener(evt -> btnXoaActionPerformed(evt));
        btnLamMoi.addActionListener(evt -> btnLamMoiActionPerformed(evt));

        // Thêm nút vào panel
        actionPanel.add(btnThem);
        actionPanel.add(btnSua);
        actionPanel.add(btnXoa);
        actionPanel.add(btnLamMoi);

        topPanel.add(actionPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.CENTER);

        // ===== PHẦN BOTTOM: BẢNG HIỂN THỊ DỮ LIỆU =====
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);

        tblTheLoai = new JTable();
        UIHelper.styleTable(tblTheLoai); // Áp dụng style hiện đại

        JScrollPane scrollPane = new JScrollPane(tblTheLoai);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIHelper.BORDER_COLOR));
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        tablePanel.setPreferredSize(new Dimension(200, 490));

        add(tablePanel, BorderLayout.SOUTH);
    }

    /*
     * Phương thức khởi tạo cấu trúc bảng
     * Định nghĩa các cột, độ rộng và sự kiện khi chọn dòng
     */
    private void initTable() {
        // Tạo table model không cho phép chỉnh sửa
        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tất cả cell đều không thể sửa
            }
        };

        // Đặt tên các cột
        tableModel.setColumnIdentifiers(new String[] { "ID Thể Loại", "Tên Thể Loại" });

        // Gắn model vào bảng
        tblTheLoai.setModel(tableModel);

        // ===== ĐẶT CHIỀU RỘNG CÁC CỘT =====
        tblTheLoai.getColumnModel().getColumn(0).setPreferredWidth(100); // ID: 100px
        tblTheLoai.getColumnModel().getColumn(1).setPreferredWidth(400); // Tên: 400px

        // ===== THÊM SỰ KIỆN KHI CHỌN DÒNG =====
        // Khi người dùng click chọn một dòng, tự động điền thông tin lên form
        tblTheLoai.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblTheLoai.getSelectedRow() != -1) {
                fillFormFromTable(); // Điền dữ liệu từ bảng lên form
            }
        });
    }

    /*
     * Phương thức tải toàn bộ dữ liệu thể loại từ database lên bảng
     */
    private void loadDataToTable() {
        try {
            // Lấy danh sách tất cả thể loại từ database
            List<TheLoai> dsTheLoai = theLoaiDAO.getAll();

            // Xóa tất cả dòng hiện tại
            tableModel.setRowCount(0);

            // Duyệt qua từng thể loại và thêm vào bảng
            for (TheLoai tl : dsTheLoai) {
                tableModel.addRow(new Object[] {
                        tl.getTheLoaiId(), // Cột 0: ID
                        tl.getTenTheLoai() // Cột 1: Tên thể loại
                });
            }
        } catch (Exception e) {
            // Hiển thị thông báo lỗi nếu không tải được dữ liệu
            UIHelper.showError(this, "Không thể tải dữ liệu thể loại", e);
        }
    }

    /*
     * Phương thức điền dữ liệu từ dòng được chọn trên bảng lên form
     */
    private void fillFormFromTable() {
        // Lấy chỉ số dòng được chọn
        int selectedRow = tblTheLoai.getSelectedRow();

        if (selectedRow >= 0) {
            // Lấy dữ liệu từ bảng và điền vào form
            txtTheLoaiId.setText(tblTheLoai.getValueAt(selectedRow, 0).toString());
            txtTenTheLoai.setText(tblTheLoai.getValueAt(selectedRow, 1).toString());

            // Reset border về mặc định (xóa border đỏ báo lỗi nếu có)
            UIHelper.resetFieldBorder(txtTenTheLoai);
        }
    }

    /*
     * Phương thức xóa sạch form
     */
    private void clearForm() {
        // Xóa nội dung các ô nhập
        txtTheLoaiId.setText("");
        txtTenTheLoai.setText("");

        // Bỏ chọn dòng trên bảng
        tblTheLoai.clearSelection();

        // Reset border
        UIHelper.resetFieldBorder(txtTenTheLoai);
    }

    /*
     * Phương thức kiểm tra dữ liệu nhập trên form
     * 
     * @return true nếu hợp lệ, false nếu có lỗi
     */
    private boolean validateForm() {
        // Kiểm tra tên thể loại không được để trống
        if (!UIHelper.validateRequired(txtTenTheLoai, "Tên thể loại")) {
            UIHelper.showError(this, "Tên thể loại không được để trống");
            return false;
        }
        return true;
    }

    /*
     * Xử lý sự kiện khi nhấn nút "Thêm"
     * Thêm thể loại mới vào database
     */
    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {
        // Kiểm tra dữ liệu nhập
        if (!validateForm()) {
            return;
        }

        try {
            // Tạo đối tượng TheLoai mới
            TheLoai tl = new TheLoai();
            tl.setTenTheLoai(txtTenTheLoai.getText().trim());

            // Gọi DAO để thêm vào database
            theLoaiDAO.them(tl);

            // Tải lại dữ liệu lên bảng
            loadDataToTable();

            // Xóa sạch form
            clearForm();

            // Hiển thị thông báo thành công
            UIHelper.showSuccess(this, "Thêm thể loại thành công!");
        } catch (SQLException e) {
            // Hiển thị thông báo lỗi
            UIHelper.showError(this, "Lỗi khi thêm thể loại vào CSDL", e);
        }
    }

    /*
     * Xử lý sự kiện khi nhấn nút "Sửa"
     * Cập nhật thông tin thể loại đã chọn
     */
    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {
        // Kiểm tra xem đã chọn dòng chưa
        int selectedRow = tblTheLoai.getSelectedRow();
        if (selectedRow < 0) {
            UIHelper.showWarning(this, "Vui lòng chọn một thể loại trong bảng để sửa");
            return;
        }

        // Kiểm tra dữ liệu nhập
        if (!validateForm()) {
            return;
        }

        try {
            // Tạo đối tượng TheLoai và set thông tin
            TheLoai tl = new TheLoai();
            tl.setTheLoaiId(Integer.parseInt(txtTheLoaiId.getText()));
            tl.setTenTheLoai(txtTenTheLoai.getText().trim());

            // Gọi DAO để cập nhật
            theLoaiDAO.sua(tl);

            // Tải lại dữ liệu
            loadDataToTable();

            // ===== TỰ ĐỘNG CHỌN LẠI DÒNG VỪA CẬP NHẬT =====
            for (int i = 0; i < tblTheLoai.getRowCount(); i++) {
                if ((int) tblTheLoai.getValueAt(i, 0) == tl.getTheLoaiId()) {
                    tblTheLoai.setRowSelectionInterval(i, i);
                    break;
                }
            }

            // Hiển thị thông báo thành công
            UIHelper.showSuccess(this, "Cập nhật thể loại thành công!");
        } catch (SQLException e) {
            // Hiển thị thông báo lỗi
            UIHelper.showError(this, "Lỗi khi cập nhật thể loại", e);
        }
    }

    /*
     * Xử lý sự kiện khi nhấn nút "Xóa"
     * Xóa thể loại đã chọn khỏi database
     */
    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {
        // Kiểm tra xem đã chọn dòng chưa
        int selectedRow = tblTheLoai.getSelectedRow();
        if (selectedRow < 0) {
            UIHelper.showWarning(this, "Vui lòng chọn một thể loại trong bảng để xóa");
            return;
        }

        // ===== XÁC NHẬN TRƯỚC KHI XÓA =====
        int choice = UIHelper.showConfirmation(this,
                "Bạn có chắc chắn muốn xóa thể loại này không?\nThao tác này không thể hoàn tác.");

        if (choice == JOptionPane.YES_OPTION) {
            try {
                // Lấy ID thể loại cần xóa
                int theLoaiId = Integer.parseInt(txtTheLoaiId.getText());

                // Gọi DAO để xóa
                theLoaiDAO.xoa(theLoaiId);

                // Tải lại dữ liệu
                loadDataToTable();

                // Xóa sạch form
                clearForm();

                // Hiển thị thông báo thành công
                UIHelper.showSuccess(this, "Xóa thể loại thành công!");
            } catch (SQLException e) {
                // Hiển thị thông báo lỗi (có thể do thể loại đang được sử dụng bởi sách)
                UIHelper.showError(this,
                        "Lỗi khi xóa thể loại. Thể loại này có thể đang được sử dụng bởi một hoặc nhiều cuốn sách.", e);
            }
        }
    }

    /*
     * Xử lý sự kiện khi nhấn nút "Làm Mới"
     * Xóa sạch form và reload dữ liệu
     */
    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) {
        // Xóa sạch form
        clearForm();

        // Tải lại dữ liệu từ database
        loadDataToTable();
    }

    /*
     * Phương thức làm mới dữ liệu (public)
     * Được gọi bởi GiaoDienChinh mỗi khi người dùng chuyển sang panel này
     */
    public void lamMoi() {
        clearForm();
        loadDataToTable();
    }
}
