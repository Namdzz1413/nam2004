package doan.qlthuvien.view;

// Import các lớp DAO để truy xuất dữ liệu

import doan.qlthuvien.dao.SachDAO; // DAO để thao tác với bảng sách
import doan.qlthuvien.dao.TheLoaiDAO; // DAO để lấy danh sách thể loại

// Import các model
import doan.qlthuvien.model.Sach; // Model sách
import doan.qlthuvien.model.TheLoai; // Model thể loại
import doan.qlthuvien.model.LichSuNhapSach; // Model lịch sử nhập sách

// Import lớp tiện ích
import doan.qlthuvien.util.UIHelper; // Hỗ trợ tạo giao diện
import doan.qlthuvien.util.ImageHelper; // Hỗ trợ load icon

// Import các lớp AWT và Swing
import java.awt.*; // Thư viện AWT
import java.awt.event.KeyAdapter; // Xử lý sự kiện bàn phím
import java.awt.event.KeyEvent; // Event bàn phím

// Import các lớp xử lý SQL
import java.sql.SQLException; // Exception khi thao tác database

// Import các lớp xử lý dữ liệu
import java.text.SimpleDateFormat;
import java.util.List; // Danh sách

// Import các component Swing
import javax.swing.*; // Thư viện Swing
import javax.swing.border.EmptyBorder; // Border trống
import javax.swing.table.DefaultTableModel; // Model cho JTable
import com.toedter.calendar.JDateChooser; // Chọn ngày lịch sử nhập

/*
 * Lớp PanelQuanLySach - Panel quản lý sách trong thư viện
 * Chia thành 2 tab:
 *   - Tab 1 "Quản Lý": Thêm, sửa, xóa, tìm kiếm sách
 *   - Tab 2 "Lịch Sử Nhập Sách": Xem lịch sử mỗi lần số lượng sách được tăng
 */
public class PanelQuanLySach extends JPanel {
    // ========== KHAI BÁO CÁC BIẾN THÀNH VIÊN ==========

    // Model cho bảng và combobox
    private DefaultTableModel tableModel;               // Model cho bảng sách (tab 1)
    private DefaultTableModel historyTableModel;        // Model cho bảng lịch sử (tab 2)
    private DefaultComboBoxModel<TheLoai> comboBoxModel; // Model cho ComboBox thể loại

    // DAO để thao tác với database
    private SachDAO sachDAO;         // DAO để thao tác với bảng sách
    private TheLoaiDAO theLoaiDAO;   // DAO để lấy danh sách thể loại

    // ===== CÁC COMPONENTS GIAO DIỆN =====
    // Các ô nhập liệu thông tin sách
    private JTextField txtSachId;      // ID sách (tự động tăng, chỉ đọc)
    private JTextField txtTieuDe;      // Tiêu đề sách
    private JTextField txtTacGia;      // Tác giả
    private JTextField txtNhaXuatBan;  // Nhà xuất bản
    private JTextField txtNamXuatBan;  // Năm xuất bản
    private JTextField txtSoLuong;     // Số lượng sách trong kho

    // Ô tìm kiếm
    private JTextField txtTimKiem;     // Ô nhập từ khóa tìm kiếm

    // ComboBox chọn thể loại
    private JComboBox<TheLoai> cbxTheLoai; // ComboBox chọn thể loại sách

    // Bảng hiển thị danh sách sách (tab 1)
    private JTable tblSach;     // Bảng hiển thị tất cả sách
    // Bảng hiển thị lịch sử (tab 2)
    private JTable tblLichSu;

    // Các nút chức năng
    private JButton btnThem;     // Nút thêm sách mới
    private JButton btnSua;      // Nút sửa thông tin sách
    private JButton btnXoa;      // Nút xóa sách
    private JButton btnLamMoi;   // Nút làm mới
    private JButton btnTimKiem;  // Nút tìm kiếm

    // Tabbed Pane chứa 2 tab
    private JTabbedPane tabbedPane;

    // ===== COMPONENT TÌM KIẾM LỊCH SỬ =====
    private JTextField txtTimKiemLichSu;   // Ô tìm kiếm tên/tác giả
    private JDateChooser dateTimKiemLichSu; // Bộ chọn ngày nhập

    /*
     * CONSTRUCTOR - Khởi tạo panel quản lý sách
     */
    public PanelQuanLySach() {
        // Khởi tạo các DAO
        sachDAO = new SachDAO();
        theLoaiDAO = new TheLoaiDAO();

        // Khởi tạo giao diện
        initComponents();

        // Khởi tạo cấu trúc bảng
        initTable();
        initHistoryTable();

        // Khởi tạo ComboBox thể loại
        initComboBox();

        // Tải dữ liệu sách từ database
        loadDataToTable();

        // Tải danh sách thể loại vào ComboBox
        loadTheLoaiToComboBox();

        // Thêm sự kiện Enter cho ô tìm kiếm
        addSearchListener();
    }

    /*
     * Phương thức khởi tạo tất cả các components giao diện
     */
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIHelper.LIGHT_COLOR);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // ===== TIÊU ĐỀ TRANG =====
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel lblTitle = new JLabel("QUẢN LÝ SÁCH");
        lblTitle.setIcon(ImageHelper.getBookIcon(30, 30));
        lblTitle.setFont(UIHelper.HEADER_FONT);
        lblTitle.setForeground(UIHelper.DARK_COLOR);
        headerPanel.add(lblTitle, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // ===== TABBED PANE =====
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Tab 1: Quản Lý
        JPanel quanLyPanel = createQuanLyPanel();
        tabbedPane.addTab(" Quản Lý", quanLyPanel);

        // Tab 2: Lịch Sử Nhập Sách
        JPanel lichSuPanel = createLichSuPanel();
        tabbedPane.addTab(" Lịch Sử Nhập Sách", lichSuPanel);

        // Khi chuyển sang tab Lịch Sử -> tải dữ liệu
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 1) {
                loadLichSuToTable();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
    }

    /*
     * Tạo nội dung Tab 1 (Quản Lý)
     */
    private JPanel createQuanLyPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        // ===== PANEL FORM + ACTIONS =====
        JPanel formAndActionsPanel = new JPanel(new BorderLayout(10, 0));
        formAndActionsPanel.setOpaque(false);

        // ===== PANEL FORM NHẬP LIỆU =====
        JPanel formPanel = UIHelper.createTitledPanel("Thông Tin Chi Tiết Sách");
        formPanel.setLayout(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(200, 180));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Dòng 1: ID Sách, Năm Xuất Bản, Số Lượng
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(UIHelper.createFieldLabel("ID Sách:"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.3;
        txtSachId = UIHelper.createTextField();
        txtSachId.setEditable(false);
        txtSachId.setBackground(new Color(230, 230, 230));
        formPanel.add(txtSachId, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(UIHelper.createFieldLabel("Năm XB:"), gbc);

        gbc.gridx = 3; gbc.weightx = 0.3;
        txtNamXuatBan = UIHelper.createTextField();
        formPanel.add(txtNamXuatBan, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        formPanel.add(UIHelper.createFieldLabel("Số Lượng:"), gbc);

        gbc.gridx = 5; gbc.weightx = 0.3;
        txtSoLuong = UIHelper.createTextField();
        formPanel.add(txtSoLuong, gbc);

        // Dòng 2: Tiêu Đề và Thể Loại
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(UIHelper.createFieldLabel("Tiêu Đề:"), gbc);

        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1;
        txtTieuDe = UIHelper.createTextField();
        formPanel.add(txtTieuDe, gbc);

        gbc.gridx = 4; gbc.gridwidth = 1; gbc.weightx = 0;
        formPanel.add(UIHelper.createFieldLabel("Thể Loại:"), gbc);

        gbc.gridx = 5; gbc.weightx = 0.3;
        cbxTheLoai = new JComboBox<>();
        cbxTheLoai.setFont(UIHelper.BODY_FONT);
        cbxTheLoai.setPreferredSize(new Dimension(200, 35));
        formPanel.add(cbxTheLoai, gbc);

        // Dòng 3: Tác Giả và Nhà Xuất Bản
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; gbc.gridwidth = 1;
        formPanel.add(UIHelper.createFieldLabel("Tác Giả:"), gbc);

        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 0.5;
        txtTacGia = UIHelper.createTextField();
        formPanel.add(txtTacGia, gbc);

        gbc.gridx = 4; gbc.gridwidth = 1; gbc.weightx = 0;
        formPanel.add(UIHelper.createFieldLabel("Nhà XB:"), gbc);

        gbc.gridx = 5; gbc.gridwidth = 2; gbc.weightx = 0.5;
        txtNhaXuatBan = UIHelper.createTextField();
        formPanel.add(txtNhaXuatBan, gbc);

        formAndActionsPanel.add(formPanel, BorderLayout.CENTER);

        // ===== PANEL CÁC NÚT CHỨC NĂNG =====
        JPanel actionPanel = UIHelper.createTitledPanel("Chức Năng");
        actionPanel.setLayout(new GridLayout(4, 1, 5, 10));
        actionPanel.setPreferredSize(new Dimension(150, 0));

        btnThem    = UIHelper.createStyledButton("Thêm",    UIHelper.SUCCESS_COLOR, ImageHelper.getAddIcon());
        btnSua     = UIHelper.createStyledButton("Sửa",     UIHelper.PRIMARY_COLOR, ImageHelper.getEditIcon());
        btnXoa     = UIHelper.createStyledButton("Xóa",     UIHelper.DANGER_COLOR,  ImageHelper.getDeleteIcon());
        btnLamMoi  = UIHelper.createStyledButton("Làm Mới", UIHelper.INFO_COLOR,    ImageHelper.getRefreshIcon());

        btnThem.addActionListener(evt -> btnThemActionPerformed(evt));
        btnSua.addActionListener(evt -> btnSuaActionPerformed(evt));
        btnXoa.addActionListener(evt -> btnXoaActionPerformed(evt));
        btnLamMoi.addActionListener(evt -> btnLamMoiActionPerformed(evt));

        actionPanel.add(btnThem);
        actionPanel.add(btnSua);
        actionPanel.add(btnXoa);
        actionPanel.add(btnLamMoi);

        formAndActionsPanel.add(actionPanel, BorderLayout.EAST);
        panel.add(formAndActionsPanel, BorderLayout.NORTH);

        // ===== KHU VỰC TÌM KIẾM =====
        JPanel searchPanel = UIHelper.createTitledPanel("Tìm Kiếm Sách");
        searchPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setPreferredSize(new Dimension(200, 100));

        searchPanel.add(UIHelper.createFieldLabel("Từ khóa (Tiêu đề, Tác giả, Thể loại):"));

        txtTimKiem = UIHelper.createSearchField("Nhập từ khóa...");
        txtTimKiem.setPreferredSize(new Dimension(350, 35));
        searchPanel.add(txtTimKiem);

        btnTimKiem = UIHelper.createStyledButton("Tìm", UIHelper.PRIMARY_COLOR, ImageHelper.getSearchIcon());
        btnTimKiem.setPreferredSize(new Dimension(150, 35));
        btnTimKiem.addActionListener(evt -> btnTimKiemActionPerformed(evt));
        searchPanel.add(btnTimKiem);

        panel.add(searchPanel, BorderLayout.CENTER);

        // ===== BẢNG HIỂN THỊ DỮ LIỆU =====
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);
        tablePanel.setPreferredSize(new Dimension(200, 350));

        tblSach = new JTable();
        UIHelper.styleTable(tblSach);
        JScrollPane scrollPane = new JScrollPane(tblSach);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIHelper.BORDER_COLOR));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        panel.add(tablePanel, BorderLayout.SOUTH);
        return panel;
    }

    /*
     * Tạo nội dung Tab 2 (Lịch Sử Nhập Sách)
     */
    private JPanel createLichSuPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        // ===== THANH TÌM KIẾM =====
        JPanel searchPanel = UIHelper.createTitledPanel("Tìm Kiếm Lịch Sử Nhập");
        searchPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 10));
        searchPanel.setPreferredSize(new Dimension(200, 150));

        searchPanel.add(UIHelper.createFieldLabel("Tên sách / Tác giả:"));

        txtTimKiemLichSu = UIHelper.createSearchField("");
        txtTimKiemLichSu.setPreferredSize(new Dimension(300, 35));
        // Lọc ngay khi gõ
        txtTimKiemLichSu.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) { loadLichSuToTable(); }
        });
        searchPanel.add(txtTimKiemLichSu);

        searchPanel.add(UIHelper.createFieldLabel("Ngày nhập sách:"));

        dateTimKiemLichSu = new JDateChooser();
        dateTimKiemLichSu.setDateFormatString("dd/MM/yyyy");
        dateTimKiemLichSu.setPreferredSize(new Dimension(140, 35));
        dateTimKiemLichSu.setFont(UIHelper.BODY_FONT);
        // Lọc khi chọn ngày
        dateTimKiemLichSu.getDateEditor().addPropertyChangeListener(evt -> {
            if ("date".equals(evt.getPropertyName())) {
                loadLichSuToTable();
            }
        });
        searchPanel.add(dateTimKiemLichSu);

        JButton btnXoaLocLichSu = UIHelper.createStyledButton("Bỏ Lọc", UIHelper.INFO_COLOR, ImageHelper.getRefreshIcon());
        btnXoaLocLichSu.setPreferredSize(new Dimension(110, 35));
        btnXoaLocLichSu.addActionListener(e -> {
            txtTimKiemLichSu.setText("");
            dateTimKiemLichSu.setDate(null);
            loadLichSuToTable();
        });
        searchPanel.add(btnXoaLocLichSu);

        panel.add(searchPanel, BorderLayout.NORTH);

        // Bảng lịch sử
        tblLichSu = new JTable();
        UIHelper.styleTable(tblLichSu);
        JScrollPane scrollPane = new JScrollPane(tblLichSu);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIHelper.BORDER_COLOR));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /*
     * Phương thức khởi tạo cấu trúc bảng Sách (Tab 1) 
     */
    private void initTable() {
        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        // 8 cột (bỏ "Ngày Nhập" so với phiên bản cũ)
        tableModel.setColumnIdentifiers(
                new String[]{"ID", "Tiêu Đề", "Tác Giả", "Nhà XB", "Năm XB", "Số Lượng", "Thể Loại", "Trạng Thái"});
        tblSach.setModel(tableModel);

        tblSach.getColumnModel().getColumn(0).setPreferredWidth(40);   // ID
        tblSach.getColumnModel().getColumn(1).setPreferredWidth(210);  // Tiêu đề
        tblSach.getColumnModel().getColumn(2).setPreferredWidth(130);  // Tác giả
        tblSach.getColumnModel().getColumn(3).setPreferredWidth(120);  // Nhà XB
        tblSach.getColumnModel().getColumn(4).setPreferredWidth(70);   // Năm
        tblSach.getColumnModel().getColumn(5).setPreferredWidth(75);   // Số lượng
        tblSach.getColumnModel().getColumn(6).setPreferredWidth(120);  // Thể loại
        tblSach.getColumnModel().getColumn(7).setPreferredWidth(90);   // Trạng thái

        // Cell renderer màu cột Trạng Thái (index 7)
        tblSach.getColumnModel().getColumn(7).setCellRenderer(
                new javax.swing.table.DefaultTableCellRenderer() {
                    @Override
                    public java.awt.Component getTableCellRendererComponent(
                            javax.swing.JTable table, Object value, boolean isSelected,
                            boolean hasFocus, int row, int column) {
                        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                        setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                        setFont(getFont().deriveFont(java.awt.Font.BOLD));
                        if (!isSelected) {
                            if ("Còn sách".equals(value)) {
                                setBackground(new java.awt.Color(39, 174, 96));
                                setForeground(java.awt.Color.WHITE);
                            } else if ("Hết sách".equals(value)) {
                                setBackground(new java.awt.Color(192, 57, 43));
                                setForeground(java.awt.Color.WHITE);
                            } else {
                                setBackground(table.getBackground());
                                setForeground(table.getForeground());
                            }
                        } else {
                            setBackground(table.getSelectionBackground());
                            setForeground(table.getSelectionForeground());
                        }
                        java.awt.Color gridColor = table.getGridColor();
                        setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 1, gridColor));
                        return this;
                    }
                });

        tblSach.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblSach.getSelectedRow() != -1) {
                fillFormFromTable();
            }
        });
    }

    /*
     * Phương thức khởi tạo cấu trúc bảng Lịch Sử (Tab 2)
     */
    private void initHistoryTable() {
        historyTableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        historyTableModel.setColumnIdentifiers(new String[]{
            "Thời Gian Nhập", "Tên Sách", "Tác Giả", "Nhà XB", "Năm XB", "Thể Loại", "SL Nhập Thêm"
        });
        tblLichSu.setModel(historyTableModel);

        tblLichSu.getColumnModel().getColumn(0).setPreferredWidth(140); // Thời gian
        tblLichSu.getColumnModel().getColumn(1).setPreferredWidth(200); // Tên sách
        tblLichSu.getColumnModel().getColumn(2).setPreferredWidth(130); // Tác giả
        tblLichSu.getColumnModel().getColumn(3).setPreferredWidth(120); // Nhà XB
        tblLichSu.getColumnModel().getColumn(4).setPreferredWidth(65);  // Năm XB
        tblLichSu.getColumnModel().getColumn(5).setPreferredWidth(120); // Thể loại
        tblLichSu.getColumnModel().getColumn(6).setPreferredWidth(100); // SL nhập thêm

        // Cell renderer cho cột "SL Nhập Thêm" - tô xanh lá đậm
        tblLichSu.getColumnModel().getColumn(6).setCellRenderer(
                new javax.swing.table.DefaultTableCellRenderer() {
                    @Override
                    public java.awt.Component getTableCellRendererComponent(
                            javax.swing.JTable table, Object value, boolean isSelected,
                            boolean hasFocus, int row, int column) {
                        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                        setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                        setFont(getFont().deriveFont(java.awt.Font.BOLD));
                        if (!isSelected) {
                            setBackground(new java.awt.Color(232, 245, 233));
                            setForeground(new java.awt.Color(27, 120, 60));
                        } else {
                            setBackground(table.getSelectionBackground());
                            setForeground(table.getSelectionForeground());
                        }
                        setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 1, table.getGridColor()));
                        return this;
                    }
                });
    }

    /*
     * Phương thức khởi tạo ComboBox thể loại
     */
    private void initComboBox() {
        comboBoxModel = new DefaultComboBoxModel<>();
        cbxTheLoai.setModel(comboBoxModel);
    }

    /*
     * Phương thức tải toàn bộ dữ liệu sách từ database lên bảng
     */
    private void loadDataToTable() {
        try {
            List<Sach> dsSach = sachDAO.getAll();
            updateTableData(dsSach);
        } catch (Exception e) {
            UIHelper.showError(this, "Không thể tải dữ liệu sách", e);
        }
    }

    /*
     * Phương thức cập nhật dữ liệu lên bảng Sách (Tab 1)
     */
    private void updateTableData(List<Sach> dsSach) {
        tableModel.setRowCount(0);
        for (Sach s : dsSach) {
            tableModel.addRow(new Object[]{
                    s.getSachId(),
                    s.getTieuDe(),
                    s.getTacGia(),
                    s.getNhaXuatBan(),
                    s.getNamXuatBan(),
                    s.getSoLuong(),
                    s.getTenTheLoai(),
                    s.getTrangThai()
            });
        }
    }

    /*
     * Phương thức tải dữ liệu lịch sử nhập sách lên bảng (Tab 2)
     * Có hỗ trợ lọc theo từ khóa tên sách/tác giả và ngày nhập
     */
    private void loadLichSuToTable() {
        historyTableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        SimpleDateFormat sdfDate = new SimpleDateFormat("dd/MM/yyyy");

        // Lấy bộ lọc từ thanh tìm kiếm
        String keyword = (txtTimKiemLichSu != null) ? txtTimKiemLichSu.getText().trim().toLowerCase() : "";
        java.util.Date filterDate = (dateTimKiemLichSu != null) ? dateTimKiemLichSu.getDate() : null;

        List<LichSuNhapSach> dsLichSu = sachDAO.getAllLichSuNhap();
        for (LichSuNhapSach ls : dsLichSu) {
            // Lọc theo từ khóa (tên sách hoặc tác giả)
            boolean matchKeyword = keyword.isEmpty()
                    || (ls.getTenSach() != null && ls.getTenSach().toLowerCase().contains(keyword))
                    || (ls.getTacGia() != null && ls.getTacGia().toLowerCase().contains(keyword));

            // Lọc theo ngày nhập
            boolean matchDate = true;
            if (filterDate != null && ls.getThoiGianNhap() != null) {
                matchDate = sdfDate.format(filterDate).equals(sdfDate.format(ls.getThoiGianNhap()));
            }

            if (matchKeyword && matchDate) {
                String thoiGian = (ls.getThoiGianNhap() != null) ? sdf.format(ls.getThoiGianNhap()) : "Không rõ";
                historyTableModel.addRow(new Object[]{
                        thoiGian,
                        ls.getTenSach(),
                        ls.getTacGia(),
                        ls.getNhaXuatBan(),
                        ls.getNamXuatBan(),
                        ls.getTenTheLoai(),
                        "+" + ls.getSoLuongNhap()
                });
            }
        }
    }

    /*
     * Phương thức tải danh sách thể loại vào ComboBox
     */
    private void loadTheLoaiToComboBox() {
        try {
            List<TheLoai> dsTheLoai = theLoaiDAO.getAll();
            comboBoxModel.removeAllElements();
            for (TheLoai tl : dsTheLoai) {
                comboBoxModel.addElement(tl);
            }
        } catch (Exception e) {
            UIHelper.showError(this, "Không thể tải dữ liệu thể loại", e);
        }
    }

    /*
     * Phương thức điền dữ liệu từ bảng lên form
     */
    private void fillFormFromTable() {
        int selectedRow = tblSach.getSelectedRow();
        if (selectedRow >= 0) {
            int sachId = (int) tblSach.getValueAt(selectedRow, 0);
            sachDAO.getAll().stream()
                    .filter(s -> s.getSachId() == sachId)
                    .findFirst()
                    .ifPresent(selectedSach -> {
                        txtSachId.setText(String.valueOf(selectedSach.getSachId()));
                        txtTieuDe.setText(selectedSach.getTieuDe());
                        txtTacGia.setText(selectedSach.getTacGia());
                        txtNhaXuatBan.setText(selectedSach.getNhaXuatBan());
                        txtNamXuatBan.setText(String.valueOf(selectedSach.getNamXuatBan()));
                        txtSoLuong.setText(String.valueOf(selectedSach.getSoLuong()));

                        String tenTheLoai = selectedSach.getTenTheLoai();
                        for (int i = 0; i < comboBoxModel.getSize(); i++) {
                            if (comboBoxModel.getElementAt(i).getTenTheLoai().equals(tenTheLoai)) {
                                cbxTheLoai.setSelectedIndex(i);
                                break;
                            }
                        }

                        UIHelper.resetFieldBorder(txtTieuDe);
                        UIHelper.resetFieldBorder(txtTacGia);
                        UIHelper.resetFieldBorder(txtNhaXuatBan);
                        UIHelper.resetFieldBorder(txtNamXuatBan);
                        UIHelper.resetFieldBorder(txtSoLuong);
                    });
        }
    }

    /*
     * Phương thức xóa sạch form
     */
    private void clearForm() {
        txtSachId.setText("");
        txtTieuDe.setText("");
        txtTacGia.setText("");
        txtNhaXuatBan.setText("");
        txtNamXuatBan.setText("");
        txtSoLuong.setText("");
        if (cbxTheLoai.getItemCount() > 0) {
            cbxTheLoai.setSelectedIndex(0);
        }
        tblSach.clearSelection();
        UIHelper.resetFieldBorder(txtTieuDe);
        UIHelper.resetFieldBorder(txtTacGia);
        UIHelper.resetFieldBorder(txtNhaXuatBan);
        UIHelper.resetFieldBorder(txtNamXuatBan);
        UIHelper.resetFieldBorder(txtSoLuong);
    }

    /*
     * Phương thức thêm sự kiện Enter cho ô tìm kiếm
     */
    private void addSearchListener() {
        txtTimKiem.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    btnTimKiemActionPerformed(null);
                }
            }
        });
    }

    /*
     * Phương thức kiểm tra dữ liệu nhập
     */
    private boolean validateForm() {
        boolean valid = true;
        if (!UIHelper.validateRequired(txtTieuDe, "Tiêu đề")) {
            UIHelper.showError(this, "Tiêu đề không được để trống");
            valid = false;
        }
        if (!UIHelper.validateNumber(txtNamXuatBan, "Năm xuất bản")) {
            UIHelper.showError(this, "Năm xuất bản phải là số hợp lệ");
            valid = false;
        }
        if (!UIHelper.validateNumber(txtSoLuong, "Số lượng")) {
            UIHelper.showError(this, "Số lượng phải là số hợp lệ");
            valid = false;
        }
        if (cbxTheLoai.getSelectedItem() == null) {
            UIHelper.showError(this, "Vui lòng chọn thể loại");
            valid = false;
        }
        return valid;
    }

    /*
     * Xử lý sự kiện khi nhấn nút "Thêm"
     * - Nếu tất cả thông tin trùng với sách đã có -> hỏi ghi nhận là 1 lần nhập sách
     * - Nếu chỉ trùng tên + tác giả (khác nhà XB / năm / thể loại) -> cảnh báo không cho thêm
     * - Nếu hoàn toàn mới -> thêm mới bình thường
     */
    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {
        if (!validateForm()) return;

        try {
            String tieuDe     = txtTieuDe.getText().trim();
            String tacGia     = txtTacGia.getText().trim();
            String nhaXuatBan = txtNhaXuatBan.getText().trim();
            int    namXuatBan = Integer.parseInt(txtNamXuatBan.getText().trim());
            int    soLuongNhap= Integer.parseInt(txtSoLuong.getText().trim());
            TheLoai tlChon    = (TheLoai) cbxTheLoai.getSelectedItem();
            int     theLoaiId = tlChon.getTheLoaiId();

            // === KIỂM TRA TRÙNG TOÀN BỘ THÔNG TIN ===
            Sach sachTrung = sachDAO.timSachTrungLap(tieuDe, tacGia, nhaXuatBan, namXuatBan, theLoaiId);

            if (sachTrung != null) {
                // Trùng hoàn toàn -> hỏi người dùng
                int choice = JOptionPane.showConfirmDialog(this,
                        "<html>Sách <b>\"" + tieuDe + "\"</b> với đầy đủ thông tin giống hệt đã tồn tại trong hệ thống.<br><br>"
                        + "Số lượng hiện có: <b>" + sachTrung.getSoLuong() + "</b> quyển<br>"
                        + "Số lượng muốn nhập thêm: <b>" + soLuongNhap + "</b> quyển<br><br>"
                        + "Bạn có muốn <b>ghi nhận đây là 1 lần nhập sách</b> và cộng dồn số lượng không?</html>",
                        "Sách đã tồn tại - Xác nhận nhập thêm",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);

                if (choice == JOptionPane.YES_OPTION) {
                    // Cộng dồn số lượng và ghi lịch sử qua sachDAO.sua()
                    sachTrung.setSoLuong(sachTrung.getSoLuong() + soLuongNhap);
                    sachDAO.sua(sachTrung); // sua() tự động ghi LichSuNhapSach khi SL tăng

                    loadDataToTable();
                    clearForm();
                    UIHelper.showSuccess(this,
                            "Đã ghi nhận nhập thêm " + soLuongNhap + " quyển vào sách \"" + tieuDe
                            + "\".\nLịch sử nhập sách đã được cập nhật tại Tab Lịch Sử Nhập Sách.");
                }
                // Nếu NO -> không làm gì, form giữ nguyên
                return;
            }

            // === KIỂM TRA TRÙNG TÊN + TÁC GIẢ (KHÁC THÔNG TIN KHÁC) ===
            if (sachDAO.kiemTraTonTai(tieuDe, tacGia)) {
                UIHelper.showWarning(this,
                        "Sách \"" + tieuDe + "\" của tác giả \"" + tacGia + "\" đã tồn tại nhưng có thông tin khác (nhà XB, năm, thể loại).\n"
                        + "Nếu đây là cùng 1 ấn bản, hãy chỉnh sửa trực tiếp qua chức năng Sửa.\n"
                        + "Nếu đây là ấn bản khác, vui lòng điền đầy đủ và đúng thông tin.");
                return;
            }

            // === HOÀN TOÀN MỚI -> THÊM BÌNH THƯỜNG ===
            Sach sach = new Sach();
            sach.setTieuDe(tieuDe);
            sach.setTacGia(tacGia);
            sach.setNhaXuatBan(nhaXuatBan);
            sach.setNamXuatBan(namXuatBan);
            sach.setSoLuong(soLuongNhap);
            sach.setTheLoaiId(theLoaiId);

            sachDAO.them(sach);
            loadDataToTable();
            clearForm();
            UIHelper.showSuccess(this, "Thêm sách mới thành công!");
        } catch (SQLException e) {
            UIHelper.showError(this, "Lỗi khi thêm sách vào CSDL", e);
        }
    }

    /*
     * Xử lý sự kiện khi nhấn nút "Sửa"
     * Nếu số lượng tăng -> tự động ghi lịch sử nhập sách
     */
    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {
        int selectedRow = tblSach.getSelectedRow();
        if (selectedRow < 0) {
            UIHelper.showWarning(this, "Vui lòng chọn một cuốn sách trong bảng để sửa");
            return;
        }
        if (!validateForm()) return;

        try {
            Sach sach = new Sach();
            sach.setSachId(Integer.parseInt(txtSachId.getText()));
            sach.setTieuDe(txtTieuDe.getText().trim());
            sach.setTacGia(txtTacGia.getText().trim());
            sach.setNhaXuatBan(txtNhaXuatBan.getText().trim());
            sach.setNamXuatBan(Integer.parseInt(txtNamXuatBan.getText().trim()));
            sach.setSoLuong(Integer.parseInt(txtSoLuong.getText().trim()));

            TheLoai tlChon = (TheLoai) cbxTheLoai.getSelectedItem();
            sach.setTheLoaiId(tlChon.getTheLoaiId());

            // Gọi DAO: sua() sẽ tự động ghi lịch sử nếu số lượng tăng
            sachDAO.sua(sach);

            loadDataToTable();

            for (int i = 0; i < tblSach.getRowCount(); i++) {
                if ((int) tblSach.getValueAt(i, 0) == sach.getSachId()) {
                    tblSach.setRowSelectionInterval(i, i);
                    break;
                }
            }

            UIHelper.showSuccess(this, "Cập nhật sách thành công!");
        } catch (SQLException e) {
            UIHelper.showError(this, "Lỗi khi cập nhật sách", e);
        }
    }

    /*
     * Xử lý sự kiện khi nhấn nút "Xóa"
     */
    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {
        int selectedRow = tblSach.getSelectedRow();
        if (selectedRow < 0) {
            UIHelper.showWarning(this, "Vui lòng chọn một cuốn sách trong bảng để xóa");
            return;
        }

        int choice = UIHelper.showConfirmation(this,
                "Bạn có chắc chắn muốn xóa cuốn sách này không?\nThao tác này không thể hoàn tác.");

        if (choice == JOptionPane.YES_OPTION) {
            try {
                int sachId = Integer.parseInt(txtSachId.getText());
                sachDAO.xoa(sachId);
                loadDataToTable();
                clearForm();
                UIHelper.showSuccess(this, "Xóa sách thành công!");
            } catch (SQLException e) {
                UIHelper.showError(this,
                        "Lỗi khi xóa sách. Sách có thể đang được tham chiếu trong phiếu mượn.", e);
            }
        }
    }

    /*
     * Xử lý sự kiện khi nhấn nút "Làm Mới"
     */
    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) {
        clearForm();
        loadDataToTable();
        txtTimKiem.setText("");
        txtTimKiem.setForeground(Color.GRAY);
        txtTimKiem.setText("Nhập từ khóa...");
    }

    /*
     * Xử lý sự kiện khi nhấn nút "Tìm"
     */
    private void btnTimKiemActionPerformed(java.awt.event.ActionEvent evt) {
        String keyword = txtTimKiem.getText().trim();
        if (keyword.isEmpty() || keyword.equals("Nhập từ khóa...")) {
            UIHelper.showWarning(this, "Vui lòng nhập từ khóa tìm kiếm");
            return;
        }

        try {
            List<Sach> dsKetQua = sachDAO.timKiem(keyword);
            updateTableData(dsKetQua);
            if (dsKetQua.isEmpty()) {
                UIHelper.showWarning(this, "Không tìm thấy sách nào khớp với từ khóa");
            } else {
                UIHelper.showSuccess(this, "Tìm thấy " + dsKetQua.size() + " kết quả");
            }
        } catch (Exception e) {
            UIHelper.showError(this, "Lỗi khi tìm kiếm", e);
        }
    }

    /*
     * Phương thức làm mới dữ liệu (public)
     * Được gọi bởi GiaoDienChinh mỗi khi người dùng chuyển sang panel này
     */
    public void lamMoi() {
        clearForm();
        loadDataToTable();
        loadTheLoaiToComboBox();
    }
}