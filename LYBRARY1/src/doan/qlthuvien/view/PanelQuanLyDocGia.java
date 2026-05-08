package doan.qlthuvien.view;

// Import các lớp DAO để truy xuất dữ liệu từ database
import doan.qlthuvien.dao.DocGiaDAO; // DAO để thao tác với bảng độc giả

// Import model để lưu trữ dữ liệu
import doan.qlthuvien.model.DocGia; // Model độc giả chứa thông tin như họ tên, ngày sinh, email

// Import lớp tiện ích
import doan.qlthuvien.util.UIHelper; // Hỗ trợ tạo giao diện và hiển thị thông báo
import doan.qlthuvien.util.ImageHelper; // Hỗ trợ load icon

// Import thư viện JDateChooser để chọn ngày tháng
import com.toedter.calendar.JDateChooser; // Component chọn ngày sinh

// Import các lớp AWT và Swing
import java.awt.*; // Thư viện AWT cho layout, màu sắc
import java.awt.event.KeyAdapter; // Lắng nghe sự kiện bàn phím
import java.awt.event.KeyEvent; // Sự kiện nhấn phím

// Import các lớp xử lý SQL và dữ liệu
import java.sql.SQLException; // Exception khi thao tác database
import java.text.ParseException; // Exception khi parse date
import java.text.SimpleDateFormat; // Format ngày tháng theo định dạng
import java.util.Date; // Kiểu dữ liệu Date
import java.util.List; // Danh sách các đối tượng

// Import các component Swing
import javax.swing.*; // Thư viện Swing cho các component UI
import javax.swing.border.EmptyBorder; // Border trống để tạo padding
import javax.swing.table.DefaultTableModel; // Model cho JTable

/*
 * Lớp PanelQuanLyDocGia - Panel quản lý thông tin độc giả
 * Cho phép thêm, sửa, xóa và tìm kiếm độc giả trong hệ thống
 */
public class PanelQuanLyDocGia extends JPanel {
    // ========== KHAI BÁO CÁC BIẾN THÀNH VIÊN ==========

    // Model cho bảng hiển thị danh sách độc giả
    private DefaultTableModel tableModel;

    // DAO để thao tác với database (thêm, sửa, xóa, tìm kiếm độc giả)
    private DocGiaDAO docGiaDAO;

    // Định dạng ngày tháng: ngày/tháng/năm (ví dụ: 25/12/2000)
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

    // ===== CÁC COMPONENTS GIAO DIỆN =====
    // Các ô nhập liệu dạng text
    private JTextField txtDocGiaId; // Ô hiển thị ID độc giả (chỉ đọc, auto-increment)
    private JTextField txtHoTen; // Ô nhập họ tên độc giả
    private JTextField txtDienThoai; // Ô nhập số điện thoại
    private JTextField txtEmail; // Ô nhập email
    private JTextField txtTimKiem; // Ô nhập từ khóa tìm kiếm

    // Component chọn ngày sinh
    private JDateChooser dateNgaySinh; // DatePicker để chọn ngày sinh

    // Bảng hiển thị danh sách độc giả
    private JTable tblDocGia; // Bảng hiển thị thông tin tất cả độc giả

    // Các nút chức năng
    private JButton btnThem; // Nút thêm độc giả mới
    private JButton btnSua; // Nút sửa thông tin độc giả đã chọn
    private JButton btnXoa; // Nút xóa độc giả đã chọn
    private JButton btnLamMoi; // Nút làm mới form và reload dữ liệu
    private JButton btnTimKiem; // Nút tìm kiếm độc giả

    /*
     * CONSTRUCTOR - Khởi tạo panel quản lý độc giả
     */
    public PanelQuanLyDocGia() {
        // Khởi tạo DAO để thao tác với database
        docGiaDAO = new DocGiaDAO();

        // Khởi tạo các components giao diện
        initComponents();

        // Khởi tạo cấu trúc bảng (cột, model)
        initTable();

        // Tải dữ liệu từ database lên bảng
        loadDataToTable();

        // Thêm bộ lắng nghe sự kiện Enter cho ô tìm kiếm
        addSearchListener();
    }

    /*
     * Phương thức khởi tạo tất cả các components giao diện
     * Bao gồm: header, form nhập liệu, nút chức năng, tìm kiếm và bảng dữ liệu
     */
    private void initComponents() {
        // Sử dụng BorderLayout: chia panel thành 5 vùng (North, South, East, West,
        // Center)
        setLayout(new BorderLayout(10, 10)); // Khoảng cách 10px giữa các vùng

        // Đặt màu nền sáng
        setBackground(UIHelper.LIGHT_COLOR);

        // Tạo padding 20px xung quanh panel
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // ===== PHẦN TOP: HEADER + FORM NHẬP LIỆU + CÁC NÚT CHỨC NĂNG =====
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);

        // ===== PHẦN HEADER - TIÊU ĐỀ TRANG =====
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel lblTitle = new JLabel("QUẢN LÝ ĐỘC GIẢ");
        lblTitle.setIcon(ImageHelper.getReadersIcon(30, 30));
        lblTitle.setFont(UIHelper.HEADER_FONT);
        lblTitle.setForeground(UIHelper.DARK_COLOR);
        headerPanel.add(lblTitle, BorderLayout.WEST);
        topPanel.add(headerPanel, BorderLayout.NORTH);

        // ===== PANEL FORM + ACTIONS =====
        JPanel formAndActionsPanel = new JPanel(new BorderLayout(10, 0));
        formAndActionsPanel.setOpaque(false);

        // Form Panel
        JPanel formPanel = UIHelper.createTitledPanel("Thông Tin Chi Tiết Độc Giả");
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        formPanel.setPreferredSize(new Dimension(200, 180));
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 1: ID, Full Name, Birth Date
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        formPanel.add(UIHelper.createFieldLabel("ID Độc Giả:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.2;
        txtDocGiaId = UIHelper.createTextField();
        txtDocGiaId.setEditable(false);
        txtDocGiaId.setBackground(new Color(230, 230, 230));
        txtDocGiaId.setPreferredSize(new Dimension(100, 35));
        formPanel.add(txtDocGiaId, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        formPanel.add(UIHelper.createFieldLabel("Họ Tên:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.4;
        txtHoTen = UIHelper.createTextField();
        txtHoTen.setPreferredSize(new Dimension(250, 35));
        formPanel.add(txtHoTen, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        formPanel.add(UIHelper.createFieldLabel("Ngày Sinh:"), gbc);
        gbc.gridx = 5;
        gbc.weightx = 0.3;
        dateNgaySinh = new JDateChooser();
        dateNgaySinh.setDateFormatString("dd/MM/yyyy");
        dateNgaySinh.setFont(UIHelper.BODY_FONT);
        dateNgaySinh.setPreferredSize(new Dimension(150, 35));
        formPanel.add(dateNgaySinh, gbc);

        // Row 2: Phone and Email
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(UIHelper.createFieldLabel("Điện Thoại:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 0.4;
        txtDienThoai = UIHelper.createTextField();
        txtDienThoai.setPreferredSize(new Dimension(200, 35));
        formPanel.add(txtDienThoai, gbc);

        gbc.gridx = 4;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        formPanel.add(UIHelper.createFieldLabel("Email:"), gbc);
        gbc.gridx = 5;
        gbc.gridwidth = 2;
        gbc.weightx = 0.6;
        txtEmail = UIHelper.createTextField();
        txtEmail.setPreferredSize(new Dimension(300, 35));
        formPanel.add(txtEmail, gbc);

        formAndActionsPanel.add(formPanel, BorderLayout.CENTER);

        // Action Buttons Panel
        JPanel actionPanel = UIHelper.createTitledPanel("Chức Năng");
        actionPanel.setLayout(new GridLayout(4, 1, 5, 10));
        actionPanel.setPreferredSize(new Dimension(150, 0));

        btnThem = UIHelper.createStyledButton("Thêm", UIHelper.SUCCESS_COLOR, ImageHelper.getAddIcon());
        btnSua = UIHelper.createStyledButton("Sửa", UIHelper.PRIMARY_COLOR, ImageHelper.getEditIcon());
        btnXoa = UIHelper.createStyledButton("Xóa", UIHelper.DANGER_COLOR, ImageHelper.getDeleteIcon());
        btnLamMoi = UIHelper.createStyledButton("Làm Mới", UIHelper.INFO_COLOR, ImageHelper.getRefreshIcon());

        btnThem.addActionListener(evt -> btnThemActionPerformed(evt));
        btnSua.addActionListener(evt -> btnSuaActionPerformed(evt));
        btnXoa.addActionListener(evt -> btnXoaActionPerformed(evt));
        btnLamMoi.addActionListener(evt -> btnLamMoiActionPerformed(evt));

        actionPanel.add(btnThem);
        actionPanel.add(btnSua);
        actionPanel.add(btnXoa);
        actionPanel.add(btnLamMoi);

        formAndActionsPanel.add(actionPanel, BorderLayout.EAST);
        topPanel.add(formAndActionsPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Middle Panel: Search
        JPanel searchPanel = UIHelper.createTitledPanel("Tìm Kiếm Độc Giả");
        searchPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setPreferredSize(new Dimension(200, 100));
        searchPanel.add(UIHelper.createFieldLabel("Từ khóa (Tên, Email, SĐT):"));
        txtTimKiem = UIHelper.createSearchField("Nhập từ khóa...");
        txtTimKiem.setPreferredSize(new Dimension(350, 35));
        searchPanel.add(txtTimKiem);

        btnTimKiem = UIHelper.createStyledButton("Tìm", UIHelper.PRIMARY_COLOR, ImageHelper.getSearchIcon());
        btnTimKiem.setPreferredSize(new Dimension(150, 35));
        btnTimKiem.addActionListener(evt -> btnTimKiemActionPerformed(evt));
        searchPanel.add(btnTimKiem);

        add(searchPanel, BorderLayout.CENTER);

        // Bottom Panel: Table
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);

        tblDocGia = new JTable();
        UIHelper.styleTable(tblDocGia);
        JScrollPane scrollPane = new JScrollPane(tblDocGia);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIHelper.BORDER_COLOR));
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        tablePanel.setPreferredSize(new Dimension(200, 390));

        add(tablePanel, BorderLayout.SOUTH);
    }

    /*
     * Phương thức khởi tạo cấu trúc bảng
     * Định nghĩa các cột, độ rộng và sự kiện khi chọn dòng
     */
    private void initTable() {
        // Tạo table model tùy chỉnh không cho phép chỉnh sửa trực tiếp trên bảng
        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tất cả các cell đều không thể chỉnh sửa
            }
        };

        // Đặt tên các cột cho bảng
        tableModel.setColumnIdentifiers(new String[] { "ID Độc Giả", "Họ Tên", "Ngày Sinh", "Điện Thoại", "Email"});

        // Gắn model vào bảng
        tblDocGia.setModel(tableModel);

        // ===== ĐẶT CHIỀU RỘNG CỦA CÁC CỘT =====
        tblDocGia.getColumnModel().getColumn(0).setPreferredWidth(80); // ID: 80px
        tblDocGia.getColumnModel().getColumn(1).setPreferredWidth(200); // Họ Tên: 200px
        tblDocGia.getColumnModel().getColumn(2).setPreferredWidth(100); // Ngày Sinh: 100px
        tblDocGia.getColumnModel().getColumn(3).setPreferredWidth(120); // Điện Thoại: 120px
        tblDocGia.getColumnModel().getColumn(4).setPreferredWidth(200); // Email: 200px

        // ===== THÊM SỰ KIỆN KHI CHỌN DÒNG TRÊN BẢNG =====
        // Khi người dùng click chọn một dòng, tự động điền thông tin lên form
        tblDocGia.getSelectionModel().addListSelectionListener(e -> {
            // Chỉ xử lý khi đã chọn xong (không đang điều chỉnh) và có dòng được chọn
            if (!e.getValueIsAdjusting() && tblDocGia.getSelectedRow() != -1) {
                fillFormFromTable(); // Điền dữ liệu từ bảng lên form
            }
        });
    }

    /*
     * Phương thức tải toàn bộ dữ liệu độc giả từ database lên bảng
     */
    private void loadDataToTable() {
        try {
            // Lấy danh sách tất cả độc giả từ database
            List<DocGia> dsDocGia = docGiaDAO.getAll();

            // Cập nhật bảng với dữ liệu vừa lấy
            updateTable(dsDocGia);
        } catch (Exception e) {
            // Hiển thị thông báo lỗi nếu không tải được dữ liệu
            UIHelper.showError(this, "Không thể tải dữ liệu độc giả", e);
        }
    }

    /*
     * Phương thức cập nhật dữ liệu lên bảng
     * 
     * @param dsDocGia - Danh sách độc giả cần hiển thị
     */
    private void updateTable(List<DocGia> dsDocGia) {
        // Xóa tất cả các dòng hiện tại trong bảng
        tableModel.setRowCount(0);

        // Duyệt qua từng độc giả trong danh sách
        for (DocGia dg : dsDocGia) {
            // Format ngày sinh sang chuỗi "dd/MM/yyyy", nếu null thì để trống
            String ngaySinhFormatted = (dg.getNgaySinh() != null) ? dateFormat.format(dg.getNgaySinh()) : "";

            // Thêm một dòng mới vào bảng với thông tin độc giả
            tableModel.addRow(new Object[] {
                    dg.getDocGiaId(), // Cột 0: ID độc giả
                    dg.getHoTen(), // Cột 1: Họ tên
                    ngaySinhFormatted, // Cột 2: Ngày sinh (đã format)
                    dg.getDienThoai(), // Cột 3: Số điện thoại
                    dg.getEmail() // Cột 4: Email
            });
        }
    }

    /*
     * Phương thức điền dữ liệu từ dòng được chọn trên bảng lên form
     * Được gọi tự động khi người dùng click chọn một dòng trên bảng
     */
    private void fillFormFromTable() {
        // Lấy chỉ số dòng được chọn
        int selectedRow = tblDocGia.getSelectedRow();

        // Nếu có dòng được chọn (index >= 0)
        if (selectedRow >= 0) {
            // Lấy dữ liệu từ các cột và điền vào các ô nhập tương ứng
            txtDocGiaId.setText(tblDocGia.getValueAt(selectedRow, 0).toString()); // ID
            txtHoTen.setText(tblDocGia.getValueAt(selectedRow, 1).toString()); // Họ tên

            // ===== XỬ LÝ NGÀY SINH =====
            try {
                // Lấy chuỗi ngày sinh từ bảng
                String ngaySinhStr = tblDocGia.getValueAt(selectedRow, 2).toString();

                if (!ngaySinhStr.isEmpty()) {
                    // Parse chuỗi "dd/MM/yyyy" thành Date
                    Date ngaySinh = dateFormat.parse(ngaySinhStr);

                    // Set date vào JDateChooser
                    dateNgaySinh.setDate(ngaySinh);
                } else {
                    // Nếu ngày sinh trống, set null
                    dateNgaySinh.setDate(null);
                }
            } catch (ParseException e) {
                // Nếu parse lỗi, set null
                dateNgaySinh.setDate(null);
            }

            // Điền số điện thoại và email
            txtDienThoai.setText(tblDocGia.getValueAt(selectedRow, 3).toString()); // Điện thoại
            txtEmail.setText(tblDocGia.getValueAt(selectedRow, 4).toString()); // Email

            // ===== RESET BORDER CỦA CÁC FIELD VỀ MẶC ĐỊNH =====
            // Xóa border đỏ báo lỗi (nếu có) khi điền dữ liệu hợp lệ
            UIHelper.resetFieldBorder(txtHoTen);
            UIHelper.resetFieldBorder(txtDienThoai);
            UIHelper.resetFieldBorder(txtEmail);
        }
    }

    /*
     * Phương thức xóa sạch form (clear tất cả các ô nhập)
     * Được gọi sau khi thêm, xóa hoặc khi nhấn nút "Làm Mới"
     */
    private void clearForm() {
        // Xóa nội dung tất cả các ô nhập
        txtDocGiaId.setText(""); // Xóa ID
        txtHoTen.setText(""); // Xóa họ tên
        dateNgaySinh.setDate(null); // Xóa ngày sinh
        txtDienThoai.setText(""); // Xóa số điện thoại
        txtEmail.setText(""); // Xóa email

        // Bỏ chọn dòng trên bảng (nếu có)
        tblDocGia.clearSelection();

        // ===== RESET BORDER VỀ MẶC ĐỊNH =====
        // Xóa border đỏ báo lỗi (nếu có)
        UIHelper.resetFieldBorder(txtHoTen);
        UIHelper.resetFieldBorder(txtDienThoai);
        UIHelper.resetFieldBorder(txtEmail);
    }

    /*
     * Phương thức thêm bộ lắng nghe sự kiện Enter trên ô tìm kiếm
     * Cho phép người dùng nhấn Enter để tìm kiếm thay vì click nút
     */
    private void addSearchListener() {
        // Thêm KeyAdapter để lắng nghe sự kiện bàn phím
        txtTimKiem.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                // Nếu phím được nhấn là Enter
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    // Thực hiện tìm kiếm
                    btnTimKiemActionPerformed(null);
                }
            }
        });
    }

    /*
     * Phương thức kiểm tra dữ liệu nhập trên form
     * 
     * @return true nếu dữ liệu hợp lệ, false nếu có lỗi
     */
    private boolean validateForm() {
        boolean valid = true;

        // ===== KIỂM TRA HỌ TÊN KHÔNG ĐƯỢC ĐỂ TRỐNG =====
        if (!UIHelper.validateRequired(txtHoTen, "Họ tên")) {
            UIHelper.showError(this, "Họ tên độc giả không được để trống");
            valid = false;
        }

        // ===== KIỂM TRA PHẢI CHỌN NGÀY SINH =====
        if (dateNgaySinh.getDate() == null) {
            UIHelper.showError(this, "Vui lòng chọn ngày sinh");
            valid = false;
        }

        // ===== KIỂM TRA ĐỊNH DẠNG SỐ ĐIỆN THOẠI (NẾU CÓ NHẬP) =====
        // Chỉ kiểm tra nếu ô điện thoại không rỗng
        if (!txtDienThoai.getText().trim().isEmpty() && !UIHelper.validatePhone(txtDienThoai)) {
            UIHelper.showError(this, "Số điện thoại không hợp lệ");
            valid = false;
        }

        // ===== KIỂM TRA ĐỊNH DẠNG EMAIL (NẾU CÓ NHẬP) =====
        // Chỉ kiểm tra nếu ô email không rỗng
        if (!txtEmail.getText().trim().isEmpty() && !UIHelper.validateEmail(txtEmail)) {
            UIHelper.showError(this, "Email không hợp lệ");
            valid = false;
        }

        return valid; // Trả về kết quả validate
    }

    /*
     * Xử lý sự kiện khi nhấn nút "Thêm"
     * Thêm độc giả mới vào database
     */
    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {
        // Kiểm tra dữ liệu nhập trước khi thêm
        if (!validateForm()) {
            return; // Nếu dữ liệu không hợp lệ, thoát khỏi phương thức
        }

        try {
            // Tạo đối tượng DocGia mới
            DocGia dg = new DocGia();

            // Lấy dữ liệu từ form và set vào đối tượng DocGia
            dg.setHoTen(txtHoTen.getText().trim());
            dg.setNgaySinh(dateNgaySinh.getDate());
            dg.setDienThoai(txtDienThoai.getText().trim());
            dg.setEmail(txtEmail.getText().trim());

            // Gọi DAO để thêm vào database
            docGiaDAO.them(dg);

            // Tải lại dữ liệu lên bảng để hiển thị độc giả mới thêm
            loadDataToTable();

            // Xóa sạch form sau khi thêm thành công
            clearForm();

            // Hiển thị thông báo thành công
            UIHelper.showSuccess(this, "Thêm độc giả thành công!");
        } catch (SQLException e) {
            // Hiển thị thông báo lỗi nếu không thêm được
            UIHelper.showError(this, "Lỗi khi thêm độc giả vào CSDL", e);
        }
    }

    /*
     * Xử lý sự kiện khi nhấn nút "Sửa"
     * Cập nhật thông tin độc giả đã chọn
     */
    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {
        // Kiểm tra xem đã chọn dòng nào chưa
        int selectedRow = tblDocGia.getSelectedRow();
        if (selectedRow < 0) {
            UIHelper.showWarning(this, "Vui lòng chọn một độc giả trong bảng để sửa");
            return; // Thoát nếu chưa chọn dòng
        }

        // Kiểm tra dữ liệu nhập
        if (!validateForm()) {
            return; // Nếu dữ liệu không hợp lệ, thoát
        }

        try {
            // Tạo đối tượng DocGia và set thông tin từ form
            DocGia dg = new DocGia();
            dg.setDocGiaId(Integer.parseInt(txtDocGiaId.getText())); // Lấy ID để update
            dg.setHoTen(txtHoTen.getText().trim());
            dg.setNgaySinh(dateNgaySinh.getDate());
            dg.setDienThoai(txtDienThoai.getText().trim());
            dg.setEmail(txtEmail.getText().trim());

            // Gọi DAO để cập nhật thông tin trong database
            docGiaDAO.sua(dg);

            // Tải lại dữ liệu lên bảng
            loadDataToTable();

            // ===== TỰ ĐỘNG CHỌN LẠI DÒNG VỬA CẬP NHẬT =====
            // Tìm và chọn lại dòng đã cập nhật để người dùng thấy thông tin mới
            for (int i = 0; i < tblDocGia.getRowCount(); i++) {
                if ((int) tblDocGia.getValueAt(i, 0) == dg.getDocGiaId()) {
                    tblDocGia.setRowSelectionInterval(i, i);
                    break;
                }
            }

            // Hiển thị thông báo thành công
            UIHelper.showSuccess(this, "Cập nhật thông tin độc giả thành công!");
        } catch (SQLException e) {
            // Hiển thị thông báo lỗi
            UIHelper.showError(this, "Lỗi khi cập nhật độc giả", e);
        }
    }

    /*
     * Xử lý sự kiện khi nhấn nút "Xóa"
     * Xóa độc giả đã chọn khỏi database
     */
    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {
        // Kiểm tra xem đã chọn dòng nào chưa
        int selectedRow = tblDocGia.getSelectedRow();
        if (selectedRow < 0) {
            UIHelper.showWarning(this, "Vui lòng chọn một độc giả trong bảng để xóa");
            return; // Thoát nếu chưa chọn dòng
        }

        // ===== XÁC NHẬN TRƯỚC KHI XÓA =====
        // Hiển thị hộp thoại xác nhận và cảnh báo không thể hoàn tác
        int choice = UIHelper.showConfirmation(this,
                "Bạn có chắc chắn muốn xóa độc giả này không?\nThao tác này không thể hoàn tác.");

        // Nếu người dùng chọn "YES"
        if (choice == JOptionPane.YES_OPTION) {
            try {
                // Lấy ID độc giả cần xóa
                int docGiaId = Integer.parseInt(txtDocGiaId.getText());

                // Gọi DAO để xóa khỏi database
                docGiaDAO.xoa(docGiaId);

                // Tải lại dữ liệu lên bảng
                loadDataToTable();

                // Xóa sạch form
                clearForm();

                // Hiển thị thông báo thành công
                UIHelper.showSuccess(this, "Xóa độc giả thành công!");
            } catch (SQLException e) {
                // Hiển thị thông báo lỗi (có thể do độc giả đang có phiếu mượn)
                UIHelper.showError(this,
                        "Lỗi khi xóa độc giả. Độc giả có thể đang có phiếu mượn chưa trả.", e);
            }
        }
    }

    /*
     * Xử lý sự kiện khi nhấn nút "Làm Mới"
     * Xóa sạch form, reload dữ liệu và reset ô tìm kiếm
     */
    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) {
        // Xóa sạch form nhập liệu
        clearForm();

        // Tải lại toàn bộ dữ liệu từ database
        loadDataToTable();

        // Reset ô tìm kiếm về trạng thái ban đầu
        txtTimKiem.setText(""); // Xóa nội dung
        txtTimKiem.setForeground(Color.GRAY); // Đặt màu xám cho placeholder
        txtTimKiem.setText("Nhập từ khóa..."); // Đặt lại text placeholder
    }

    /*
     * Xử lý sự kiện khi nhấn nút "Tìm Kiếm"
     * Tìm kiếm độc giả theo tên, email hoặc số điện thoại
     */
    private void btnTimKiemActionPerformed(java.awt.event.ActionEvent evt) {
        // Lấy từ khóa tìm kiếm và loại bỏ khoảng trắng thừa
        String keyword = txtTimKiem.getText().trim();

        // Kiểm tra từ khóa không được để trống hoặc là placeholder
        if (keyword.isEmpty() || keyword.equals("Nhập từ khóa...")) {
            UIHelper.showWarning(this, "Vui lòng nhập từ khóa tìm kiếm");
            return; // Thoát nếu chưa nhập từ khóa
        }

        try {
            // Gọi DAO để tìm kiếm theo từ khóa
            List<DocGia> dsKetQua = docGiaDAO.timKiem(keyword);

            // Cập nhật bảng với kết quả tìm kiếm
            updateTable(dsKetQua);

            // ===== HIỂN THỊ THÔNG BÁO KẾT QUẢ =====
            if (dsKetQua.isEmpty()) {
                // Không tìm thấy kết quả nào
                UIHelper.showWarning(this, "Không tìm thấy độc giả nào khớp với từ khóa");
            } else {
                // Hiển thị số lượng kết quả tìm được
                UIHelper.showSuccess(this, "Tìm thấy " + dsKetQua.size() + " kết quả");
            }
        } catch (Exception e) {
            // Hiển thị thông báo lỗi nếu tìm kiếm thất bại
            UIHelper.showError(this, "Lỗi khi tìm kiếm", e);
        }
    }

    /*
     * Phương thức làm mới dữ liệu (public)
     * Được gọi bởi GiaoDienChinh mỗi khi người dùng chuyển sang panel này
     * Đảm bảo danh sách độc giả luôn cập nhật mới nhất
     */
    public void lamMoi() {
        clearForm();
        loadDataToTable();
    }
}