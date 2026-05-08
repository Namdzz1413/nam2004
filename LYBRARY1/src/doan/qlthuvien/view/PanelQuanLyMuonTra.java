package doan.qlthuvien.view;

// Import các lớp DAO
import doan.qlthuvien.dao.DocGiaDAO; // DAO để lấy danh sách độc giả
import doan.qlthuvien.dao.PhieuMuonDAO; // DAO để thao tác với phiếu mượn
import doan.qlthuvien.dao.SachDAO; // DAO để lấy sách sẵn có

// Import các model
import doan.qlthuvien.model.ChiTietPhieuMuon; // Model chi tiết phiếu mượn (1 sách)
import doan.qlthuvien.model.DocGia; // Model độc giả
import doan.qlthuvien.model.PhieuMuon; // Model phiếu mượn
import doan.qlthuvien.model.Sach; // Model sách

// Import lớp tiện ích
import doan.qlthuvien.util.UIHelper; // Hỗ trợ tạo giao diện

// Import JDateChooser (thư viện bên ngoài)
import com.toedter.calendar.JDateChooser; // Component chọn ngày
import doan.qlthuvien.util.ImageHelper;

// Import các lớp AWT và Swing
import java.awt.*; // Thư viện AWT

// Import các lớp xử lý SQL và Date
import java.sql.SQLException; // Exception SQL
import java.text.SimpleDateFormat; // Format ngày
import java.util.ArrayList; // List động
import java.util.Calendar; // Calendar để tính toán ngày
import java.util.Date; // Kiểu Date
import java.util.List; // List interface

// Import các component Swing
import javax.swing.*; // Thư viện Swing
import javax.swing.border.EmptyBorder; // Border trống
import javax.swing.table.DefaultTableModel; // Model cho JTable

/*
 * Lớp PanelQuanLyMuonTra - Panel quản lý mượn và trả sách
 * Có 2 tab chính:
 * - Tab 1: Lập phiếu mượn (chọn độc giả, chọn sách vào giỏ, tạo phiếu)
 * - Tab 2: Tra cứu và trả sách (xem phiếu đang mượn, xác nhận trả sách)
 */
public class PanelQuanLyMuonTra extends JPanel {
    // ========== KHAI BÁO CÁC MODEL CHO BẢNG VÀ COMBOBOX ==========
    // Models cho 4 bảng
    private DefaultTableModel sachSanCoModel; // Model cho bảng sách sẵn có (còn trong kho)
    private DefaultTableModel gioHangModel; // Model cho bảng giỏ mượn (sách đã chọn)
    private DefaultTableModel phieuDangMuonModel; // Model cho bảng phiếu đang mượn
    private DefaultTableModel chiTietPhieuMuonModel; // Model cho bảng chi tiết phiếu mượn

    // Model cho ComboBox chọn độc giả
    private DefaultComboBoxModel<DocGia> docGiaComboBoxModel;

    // ========== CÁC DAO ==========
    private PhieuMuonDAO phieuMuonDAO; // DAO để thao tác phiếu mượn
    private SachDAO sachDAO; // DAO để lấy sách
    private DocGiaDAO docGiaDAO; // DAO để lấy độc giả

    // ========== CÁC DANH SÁCH DỮ LIỆU ==========
    private List<Sach> dsSachSanCo; // Danh sách sách sẵn có (còn trong kho)
    private List<ChiTietPhieuMuon> gioHangList; // Danh sách sách trong giỏ kèm số lượng
    private List<PhieuMuon> dsPhieuDangMuon; // Danh sách phiếu đang mượn

    // ========== CÁC HẰNG SỐ VÀ TIỆN ÍCH ==========
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy"); // Format hiển thị ngày
    private final int SO_SACH_MUON_TOI_DA = 5; // Giới hạn tối đa 5 quyển/phiếu

    // ========== CÁC COMPONENTS GIAO DIỆN ==========
    private JTabbedPane tabbedPane; // TabbedPane chứa 2 tab

    // Components cho tab Lập phiếu mượn
    private JComboBox<DocGia> cbxDocGia; // ComboBox chọn độc giả
    private JDateChooser dateNgayHenTra; // DateChooser chọn ngày hẹn trả

    // Các bảng
    private JTable tblSachSanCo; // Bảng sách sẵn có
    private JTable tblGioHang; // Bảng giỏ mượn
    private JTable tblPhieuDangMuon; // Bảng phiếu đang mượn
    private JTable tblChiTietPhieuMuon; // Bảng chi tiết phiếu mượn

    // Các nút
    private JButton btnThemVaoGio; // Nút thêm sách vào giỏ
    private JButton btnXoaKhoiGio; // Nút xóa sách khỏi giỏ
    private JButton btnLapPhieu; // Nút lập phiếu mượn
    private JButton btnTraSach; // Nút trả sách

    // Label hiển thị số sách đã chọn
    private JLabel lblSoSachDaChon; // Label "Đã chọn: X / 5 quyển"

    // TextField tìm kiếm sách
    private JTextField txtTimKiemSach; // Ô nhập từ khóa tìm kiếm sách

    /*
     * CONSTRUCTOR - Khởi tạo panel quản lý mượn trả
     */
    public PanelQuanLyMuonTra() {
        // Khởi tạo các DAO
        phieuMuonDAO = new PhieuMuonDAO();
        sachDAO = new SachDAO();
        docGiaDAO = new DocGiaDAO();

        // Khởi tạo giỏ hàng rỗng
        gioHangList = new ArrayList<>();

        // Khởi tạo giao diện
        initComponents();

        // Khởi tạo các model cho bảng và ComboBox
        initModels();

        // Tải dữ liệu ban đầu
        loadInitialData();

        // Thêm các listener
        addListeners();
    }

    /*
     * Phương thức khởi tạo tất cả các components giao diện
     */
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIHelper.LIGHT_COLOR);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // ===== PHẦN HEADER - TIÊU ĐỀ =====
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel lblTitle = new JLabel("QUẢN LÝ MƯỢN TRẢ SÁCH");
        lblTitle.setIcon(ImageHelper.getBorrowIcon(30, 30));
        lblTitle.setFont(UIHelper.HEADER_FONT);
        lblTitle.setForeground(UIHelper.DARK_COLOR);
        headerPanel.add(lblTitle, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // ===== TẠO TABBED PANE (2 TAB) =====
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UIHelper.BODY_FONT);
        tabbedPane.setBackground(Color.WHITE);

        // ===== TAB 1: LẬP PHIẾU MƯỢN =====
        JPanel borrowTab = createBorrowTab();
        tabbedPane.addTab("Lập Phiếu Mượn", borrowTab);

        // ===== TAB 2: TRA CỨU & TRẢ SÁCH =====
        JPanel returnTab = createReturnTab();
        tabbedPane.addTab("Tra Cứu & Trả Sách", returnTab);

        add(tabbedPane, BorderLayout.CENTER);
    }

    /*
     * Phương thức t
     * 
     * ạo TAB 1: LẬP PHIẾU MƯỢN
     * Bao gồm:
     * - Form chọn độc giả và ngày hẹn trả
     * - Bảng sách sẵn có (bên trái)
     * - Giỏ mượn (bên phải)
     * - Nút xác nhận lập phiếu
     */
    private JPanel createBorrowTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIHelper.LIGHT_COLOR);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // ===== PANEL FORM THÔNG TIN PHIẾU MƯỢN =====
        JPanel formPanel = UIHelper.createTitledPanel("Thông Tin Phiếu Mượn");
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ===== ComboBox chọn độc giả =====
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        formPanel.add(UIHelper.createFieldLabel("Độc Giả Mượn:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.5;
        cbxDocGia = new JComboBox<>();
        cbxDocGia.setFont(UIHelper.BODY_FONT);
        cbxDocGia.setPreferredSize(new Dimension(300, 35));
        formPanel.add(cbxDocGia, gbc);

        // ===== DateChooser chọn ngày hẹn trả =====
        gbc.gridx = 2;
        gbc.weightx = 0;
        formPanel.add(UIHelper.createFieldLabel("Ngày Hẹn Trả:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.3;
        dateNgayHenTra = new JDateChooser();
        dateNgayHenTra.setDateFormatString("dd/MM/yyyy");
        dateNgayHenTra.setFont(UIHelper.BODY_FONT);
        dateNgayHenTra.setMinSelectableDate(new Date()); // Chặn chọn ngày trong quá khứ
        dateNgayHenTra.setPreferredSize(new Dimension(150, 35));
        formPanel.add(dateNgayHenTra, gbc);

        panel.add(formPanel, BorderLayout.NORTH);

        // ===== SPLIT PANE: Chia đôi màn hình (Sách sẵn có | Giỏ mượn) =====
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400); // Vị trí chia: 400px từ trái
        splitPane.setResizeWeight(0.5); // Tỉ lệ resize 50-50
        splitPane.setBorder(null);

        // ===== PANEL BÊN TRÁI: SÁCH SẴN CÓ =====
        JPanel availableBooksPanel = UIHelper.createTitledPanel("Sách Sẵn Có (Còn Trong Kho)");
        availableBooksPanel.setLayout(new BorderLayout(5, 5));

        // ===== PANEL TÌM KIẾM =====
        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.setOpaque(false);
        searchPanel.setBorder(new EmptyBorder(5, 5, 5, 5));

        JLabel lblTimKiem = new JLabel(" Tìm kiếm:");
        lblTimKiem.setFont(UIHelper.BODY_FONT);
        searchPanel.add(lblTimKiem, BorderLayout.WEST);

        txtTimKiemSach = new JTextField();
        txtTimKiemSach.setFont(UIHelper.BODY_FONT);
        txtTimKiemSach.setPreferredSize(new Dimension(250, 30));
        searchPanel.add(txtTimKiemSach, BorderLayout.CENTER);

        availableBooksPanel.add(searchPanel, BorderLayout.NORTH);

        // Bảng hiển thị sách sẵn có (còn tồn kho > 0)
        tblSachSanCo = new JTable();
        UIHelper.styleTable(tblSachSanCo);
        JScrollPane scrollAvailable = new JScrollPane(tblSachSanCo);
        scrollAvailable.setBorder(BorderFactory.createLineBorder(UIHelper.BORDER_COLOR));
        availableBooksPanel.add(scrollAvailable, BorderLayout.CENTER);

        // Nút "Thêm Vào Giỏ"
        btnThemVaoGio = UIHelper.createStyledButton("Thêm Vào Giỏ", UIHelper.SUCCESS_COLOR);
        btnThemVaoGio.setPreferredSize(new Dimension(150, 40));
        btnThemVaoGio.addActionListener(evt -> btnThemVaoGioActionPerformed(evt));
        JPanel btnPanel1 = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel1.setOpaque(false);
        btnPanel1.add(btnThemVaoGio);
        availableBooksPanel.add(btnPanel1, BorderLayout.SOUTH);

        splitPane.setLeftComponent(availableBooksPanel);

        // ===== PANEL BÊN PHẢI: GIỎ MƯỢN =====
        JPanel cartPanel = UIHelper.createTitledPanel("Sách Được Chọn (Giỏ Mượn)");
        cartPanel.setLayout(new BorderLayout(5, 5));

        // Bảng hiển thị sách đã chọn
        tblGioHang = new JTable();
        UIHelper.styleTable(tblGioHang);
        JScrollPane scrollCart = new JScrollPane(tblGioHang);
        scrollCart.setBorder(BorderFactory.createLineBorder(UIHelper.BORDER_COLOR));
        cartPanel.add(scrollCart, BorderLayout.CENTER);

        // Panel chứa nút xóa và label số sách
        JPanel bottomCartPanel = new JPanel(new BorderLayout());
        bottomCartPanel.setOpaque(false);

        // Nút "Xóa Khỏi Giỏ"
        btnXoaKhoiGio = UIHelper.createStyledButton("Xóa Khỏi Giỏ", UIHelper.DANGER_COLOR);
        btnXoaKhoiGio.setPreferredSize(new Dimension(150, 40));
        btnXoaKhoiGio.addActionListener(evt -> btnXoaKhoiGioActionPerformed(evt));
        bottomCartPanel.add(btnXoaKhoiGio, BorderLayout.WEST);

        // Label hiển thị số sách đã chọn / tối đa
        lblSoSachDaChon = new JLabel("Đã chọn: 0 / 5 quyển");
        lblSoSachDaChon.setFont(UIHelper.SUBHEADER_FONT);
        lblSoSachDaChon.setForeground(UIHelper.PRIMARY_COLOR);
        bottomCartPanel.add(lblSoSachDaChon, BorderLayout.EAST);

        cartPanel.add(bottomCartPanel, BorderLayout.SOUTH);

        splitPane.setRightComponent(cartPanel);

        panel.add(splitPane, BorderLayout.CENTER);

        // ===== NÚT XÁC NHẬN LẬP PHIẾU =====
        btnLapPhieu = UIHelper.createStyledButton("XÁC NHẬN LẬP PHIẾU", UIHelper.PRIMARY_COLOR);
        btnLapPhieu.setPreferredSize(new Dimension(200, 40));
        btnLapPhieu.addActionListener(evt -> btnLapPhieuActionPerformed(evt));

        JPanel submitPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        submitPanel.setOpaque(false);
        submitPanel.add(btnLapPhieu);
        panel.add(submitPanel, BorderLayout.SOUTH);

        return panel;
    }

    /*
     * Phương thức tạo TAB 2: TRA CỨU & TRẢ SÁCH
     * Bao gồm:
     * - Bảng phiếu đang mượn (bên trái)
     * - Bảng chi tiết sách trong phiếu (bên phải)
     * - Nút xác nhận trả sách
     */
    private JPanel createReturnTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIHelper.LIGHT_COLOR);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // ===== SPLIT PANE: Chia đôi màn hình (Phiếu đang mượn | Chi tiết) =====
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(550); // Vị trí chia: 550px từ trái
        splitPane.setResizeWeight(0.6); // Tỉ lệ resize 60-40
        splitPane.setBorder(null);

        // ===== PANEL BÊN TRÁI: DANH SÁCH BẢNG PHIẾU MƯỢN =====
        JPanel loansPanel = UIHelper.createTitledPanel("Danh Sách Phiếu Mượn");
        loansPanel.setLayout(new BorderLayout(5, 5));

        // Bảng hiển thị các phiếu chưa trả
        tblPhieuDangMuon = new JTable();
        UIHelper.styleTable(tblPhieuDangMuon);
        JScrollPane scrollLoans = new JScrollPane(tblPhieuDangMuon);
        scrollLoans.setBorder(BorderFactory.createLineBorder(UIHelper.BORDER_COLOR));
        loansPanel.add(scrollLoans, BorderLayout.CENTER);

        // Nút "Thực Hiện Trả Sách"
        btnTraSach = UIHelper.createStyledButton("Thực Hiện Trả Sách", UIHelper.SUCCESS_COLOR);
        btnTraSach.setPreferredSize(new Dimension(150, 40));
        btnTraSach.addActionListener(evt -> btnTraSachActionPerformed(evt));
        JPanel btnPanel2 = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel2.setOpaque(false);
        btnPanel2.add(btnTraSach);
        loansPanel.add(btnPanel2, BorderLayout.SOUTH);

        splitPane.setLeftComponent(loansPanel);

        // ===== PANEL BÊN PHẢI: CHI TIẾT CÁC SÁCH TRONG PHIẾU =====
        JPanel detailsPanel = UIHelper.createTitledPanel("Chi Tiết Các Sách Đã Mượn Trong Phiếu");
        detailsPanel.setLayout(new BorderLayout(5, 5));

        // Bảng hiển thị chi tiết sách của phiếu được chọn
        tblChiTietPhieuMuon = new JTable();
        UIHelper.styleTable(tblChiTietPhieuMuon);
        JScrollPane scrollDetails = new JScrollPane(tblChiTietPhieuMuon);
        scrollDetails.setBorder(BorderFactory.createLineBorder(UIHelper.BORDER_COLOR));
        detailsPanel.add(scrollDetails, BorderLayout.CENTER);

        splitPane.setRightComponent(detailsPanel);

        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    /*
     * Phương thức khởi tạo các model cho bảng và ComboBox
     * Thiết lập cấu trúc cột và độ rộng cho 4 bảng
     */
    private void initModels() {
        // ===== BẢNG SÁCH SẴN CÓ =====
        sachSanCoModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Không cho sửa trực tiếp
            }
        };
        // 3 cột: ID Sách | Tiêu Đề | Tồn Kho
        sachSanCoModel.setColumnIdentifiers(new String[] { "ID Sách", "Tiêu Đề", "Tồn Kho" });
        tblSachSanCo.setModel(sachSanCoModel);
        tblSachSanCo.getColumnModel().getColumn(0).setPreferredWidth(70);
        tblSachSanCo.getColumnModel().getColumn(1).setPreferredWidth(250);
        tblSachSanCo.getColumnModel().getColumn(2).setPreferredWidth(80);

        // ===== BẢNG GIỎ MƯỢN =====
        gioHangModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        // 3 cột: ID Sách | Tiêu Đề | SL Mượn
        gioHangModel.setColumnIdentifiers(new String[] { "ID Sách", "Tiêu Đề", "SL Mượn" });
        tblGioHang.setModel(gioHangModel);
        tblGioHang.getColumnModel().getColumn(0).setPreferredWidth(60);
        tblGioHang.getColumnModel().getColumn(1).setPreferredWidth(210);
        tblGioHang.getColumnModel().getColumn(2).setPreferredWidth(80);

        // ===== BẢNG PHIẾU ĐANG MƯỢN =====
        phieuDangMuonModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        // 6 cột: ID Phiếu | Độc Giả | Ngày Mượn | Ngày Hẹn Trả | Trạng Thái | Tiền Phạt
        phieuDangMuonModel.setColumnIdentifiers(new String[] { "ID Phiếu", "Độc Giả", "Ngày Mượn", "Ngày Hẹn Trả", "Trạng Thái", "Tiền Phạt" });
        tblPhieuDangMuon.setModel(phieuDangMuonModel);
        tblPhieuDangMuon.getColumnModel().getColumn(0).setPreferredWidth(60);
        tblPhieuDangMuon.getColumnModel().getColumn(1).setPreferredWidth(130);
        tblPhieuDangMuon.getColumnModel().getColumn(2).setPreferredWidth(80);
        tblPhieuDangMuon.getColumnModel().getColumn(3).setPreferredWidth(80);
        tblPhieuDangMuon.getColumnModel().getColumn(4).setPreferredWidth(85);
        tblPhieuDangMuon.getColumnModel().getColumn(5).setPreferredWidth(85);

        // ===== CELL RENDERER MÀU SẮC CHO CỘT TRẠNG THÁI (index 4) =====
        tblPhieuDangMuon.getColumnModel().getColumn(4).setCellRenderer(
            new javax.swing.table.DefaultTableCellRenderer() {
                @Override
                public java.awt.Component getTableCellRendererComponent(
                        javax.swing.JTable table, Object value, boolean isSelected,
                        boolean hasFocus, int row, int column) {
                    super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                    setFont(getFont().deriveFont(java.awt.Font.BOLD));
                    if (!isSelected) {
                        if ("Đã trả".equals(value)) {
                            setBackground(new java.awt.Color(39, 174, 96)); // Xanh lá
                            setForeground(java.awt.Color.WHITE);
                        } else if ("Quá hạn".equals(value)) {
                            setBackground(new java.awt.Color(192, 57, 43)); // Đỏ
                            setForeground(java.awt.Color.WHITE);
                        } else if ("Đang mượn".equals(value)) {
                            setBackground(new java.awt.Color(243, 156, 18)); // Cam/Vàng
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
            }
        );

        // ===== BẢNG CHI TIẾT PHIẾU MƯỢN =====
        chiTietPhieuMuonModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        // 4 cột: ID Sách | Tiêu Đề | SL Mượn | Tiền Phạt
        chiTietPhieuMuonModel.setColumnIdentifiers(new String[] { "ID Sách", "Tiêu Đề", "SL Mượn", "Tiền Phạt" });
        tblChiTietPhieuMuon.setModel(chiTietPhieuMuonModel);

        // ===== COMBOBOX ĐỘC GIẢ =====
        docGiaComboBoxModel = new DefaultComboBoxModel<>();
        cbxDocGia.setModel(docGiaComboBoxModel);
    }

    /*
     * Phương thức tải dữ liệu ban đầu
     * Gọi khi khởi tạo panel để hiển thị dữ liệu mặc định
     */
    private void loadInitialData() {
        // Tải danh sách độc giả vào ComboBox
        loadDocGiaToComboBox();

        // Tải danh sách sách sẵn có (còn trong kho)
        loadSachSanCoToTable();

        // Tải danh sách phiếu đang mượn
        loadPhieuDangMuonToTable();

        // Xóa bảng chi tiết (chưa chọn phiếu nào)
        chiTietPhieuMuonModel.setRowCount(0);

        // ===== THIẾT LẬP NGÀY HẸN TRẢ MẶC ĐỊNH: +7 NGÀY =====
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 7); // Thêm 7 ngày
        dateNgayHenTra.setDate(cal.getTime());
    }

    /*
     * Phương thức thêm các listener cho các component
     */
    private void addListeners() {
        // ===== Listener cho bảng phiếu đang mượn =====
        // Khi chọn phiếu -> tự động hiển thị chi tiết sách
        tblPhieuDangMuon.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPhieuDangMuon.getSelectedRow() != -1) {
                int selectedRow = tblPhieuDangMuon.getSelectedRow();
                PhieuMuon selectedPhieu = dsPhieuDangMuon.get(selectedRow);
                loadChiTietPhieuMuon(selectedPhieu.getPhieuMuonId());

                // Vô hiệu hóa nút Trả sách nếu phiếu ĐÃ TRẢ
                if ("Đã trả".equals(selectedPhieu.getTrangThaiHienThi())) {
                    btnTraSach.setEnabled(false);
                    btnTraSach.setBackground(java.awt.Color.GRAY);
                } else {
                    btnTraSach.setEnabled(true);
                    btnTraSach.setBackground(UIHelper.SUCCESS_COLOR);
                }
            }
        });

        // ===== Listener cho ô tìm kiếm sách =====
        // Tự động lọc bảng sách khi người dùng nhập/xóa ký tự
        txtTimKiemSach.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                loadSachSanCoToTable(txtTimKiemSach.getText());
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                loadSachSanCoToTable(txtTimKiemSach.getText());
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                loadSachSanCoToTable(txtTimKiemSach.getText());
            }
        });
    }

    /*
     * Phương thức tải danh sách độc giả vào ComboBox
     */
    private void loadDocGiaToComboBox() {
        // Xóa tất cả item hiện tại
        docGiaComboBoxModel.removeAllElements();

        // Lấy danh sách độc giả từ database
        List<DocGia> dsDocGia = docGiaDAO.getAll();

        // Thêm từng độc giả vào ComboBox
        for (DocGia dg : dsDocGia) {
            docGiaComboBoxModel.addElement(dg);
        }
    }

    /*
     * Phương thức tải danh sách sách sẵn có lên bảng
     * CHỈ hiển thị những sách còn tồn kho (số lượng > 0)
     */
    private void loadSachSanCoToTable() {
        loadSachSanCoToTable(""); // Gọi phương thức overload với từ khóa rỗng
    }

    /*
     * Phương thức tải danh sách sách sẵn có lên bảng với từ khóa tìm kiếm
     * CHỈ hiển thị những sách còn tồn kho (số lượng > 0) VÀ khớp với từ khóa
     * 
     * @param keyword - Từ khóa tìm kiếm (tìm theo tiêu đề sách)
     */
    private void loadSachSanCoToTable(String keyword) {
        sachSanCoModel.setRowCount(0);

        // Lấy tất cả sách từ database
        dsSachSanCo = sachDAO.getAll();

        // Chuẩn hóa từ khóa (chuyển thành chữ thường, trim khoảng trắng)
        String normalizedKeyword = keyword.trim().toLowerCase();

        // Chỉ thêm những sách còn tồn kho > 0 và khớp với từ khóa
        for (Sach s : dsSachSanCo) {
            if (s.getSoLuong() > 0) {
                // Nếu từ khóa rỗng hoặc tiêu đề chứa từ khóa thì hiển thị
                if (normalizedKeyword.isEmpty() ||
                        s.getTieuDe().toLowerCase().contains(normalizedKeyword)) {
                    sachSanCoModel.addRow(new Object[] { s.getSachId(), s.getTieuDe(), s.getSoLuong() });
                }
            }
        }
    }

    /*
     * Phương thức tải danh sách tất cả phiếu mượn lên bảng
     */
    private void loadPhieuDangMuonToTable() {
        phieuDangMuonModel.setRowCount(0);

        // Lấy danh sách tất cả phiếu mượn
        dsPhieuDangMuon = phieuMuonDAO.getAll();

        // Thêm từng phiếu vào bảng
        for (PhieuMuon pm : dsPhieuDangMuon) {
            String tienPhatStr = "-";
            if ("Đã trả".equals(pm.getTrangThaiHienThi())) {
                tienPhatStr = String.format("%,d đ", pm.getTienPhat());
            }

            phieuDangMuonModel.addRow(new Object[] {
                    pm.getPhieuMuonId(),
                    pm.getTenDocGia(),
                    dateFormat.format(pm.getNgayMuon()), // Format: dd/MM/yyyy
                    dateFormat.format(pm.getNgayHenTra()),
                    pm.getTrangThaiHienThi(), // Thêm cột Trạng thái
                    tienPhatStr
            });
        }
    }

    /*
     * Phương thức tải chi tiết các sách trong phiếu mượn
     * 
     * @param phieuMuonId - ID của phiếu mượn cần xem chi tiết
     */
    private void loadChiTietPhieuMuon(int phieuMuonId) {
        chiTietPhieuMuonModel.setRowCount(0);

        // Tìm phiếu mượn tương ứng để lấy thông tin trạng thái
        PhieuMuon pm = null;
        for (PhieuMuon item : dsPhieuDangMuon) {
            if (item.getPhieuMuonId() == phieuMuonId) {
                pm = item;
                break;
            }
        }

        long daysLate = 0;
        if (pm != null && "Quá hạn".equals(pm.getTrangThaiHienThi())) {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
            cal.set(java.util.Calendar.MINUTE, 0);
            cal.set(java.util.Calendar.SECOND, 0);
            cal.set(java.util.Calendar.MILLISECOND, 0);
            long diff = Math.abs(cal.getTime().getTime() - pm.getNgayHenTra().getTime());
            daysLate = java.util.concurrent.TimeUnit.DAYS.convert(diff, java.util.concurrent.TimeUnit.MILLISECONDS);
        }

        // Lấy danh sách chi tiết từ phiếu mượn
        List<ChiTietPhieuMuon> dsChiTiet = phieuMuonDAO.getChiTietByPhieuMuonId(phieuMuonId);

        // Tính tổng số sách trong phiếu (nếu cần phân bổ tiền phạt)
        int tongSach = 0;
        if (pm != null && "Đã trả".equals(pm.getTrangThaiHienThi())) {
            for (ChiTietPhieuMuon ct : dsChiTiet) {
                tongSach += ct.getSoLuongMuon();
            }
        }

        // Thêm từng sách vào bảng chi tiết
        for (ChiTietPhieuMuon ct : dsChiTiet) {
            String tienPhatStr = "-";
            if (pm != null) {
                if ("Đã trả".equals(pm.getTrangThaiHienThi())) {
                    if (tongSach > 0) {
                        int phat = (pm.getTienPhat() / tongSach) * ct.getSoLuongMuon();
                        tienPhatStr = String.format("%,d đ", phat);
                    }
                } else if ("Quá hạn".equals(pm.getTrangThaiHienThi())) {
                    long phat = daysLate * ct.getSoLuongMuon() * 2000;
                    tienPhatStr = String.format("%,d đ", phat);
                }
            }
            chiTietPhieuMuonModel.addRow(new Object[] { ct.getSachId(), ct.getTenSach(), ct.getSoLuongMuon(), tienPhatStr });
        }
    }

    /*
     * Phương thức cập nhật bảng giỏ mượn và label số lượng
     */
    private void updateGioHangTable() {
        // Xóa tất cả dòng hiện tại
        gioHangModel.setRowCount(0);

        int currentTotal = 0;
        // Thêm từng sách trong giỏ vào bảng
        for (ChiTietPhieuMuon ct : gioHangList) {
            gioHangModel.addRow(new Object[] { ct.getSachId(), ct.getTenSach(), ct.getSoLuongMuon() });
            currentTotal += ct.getSoLuongMuon();
        }

        // Cập nhật label hiển thị: "Đã chọn: X / 5 quyển"
        lblSoSachDaChon.setText(String.format("Đã chọn: %d / %d quyển", currentTotal, SO_SACH_MUON_TOI_DA));
    }

    private void btnThemVaoGioActionPerformed(java.awt.event.ActionEvent evt) {
        // Kiểm tra đã chọn sách chưa
        int selectedRow = tblSachSanCo.getSelectedRow();
        if (selectedRow < 0) {
            UIHelper.showWarning(this, "Vui lòng chọn một cuốn sách từ danh sách sách sẵn có");
            return;
        }

        // Lấy sách đang được chọn
        int sachId = (int) tblSachSanCo.getValueAt(selectedRow, 0);
        Sach sachChon = null;
        for (Sach s : dsSachSanCo) {
            if (s.getSachId() == sachId) {
                sachChon = s;
                break;
            }
        }

        if (sachChon == null) return;

        // Tính tổng lượng sách hiện tại trong giỏ mượn
        int currentTotal = 0;
        for (ChiTietPhieuMuon ct : gioHangList) {
            currentTotal += ct.getSoLuongMuon();
        }

        if (currentTotal >= SO_SACH_MUON_TOI_DA) {
            UIHelper.showWarning(this, "Giỏ mượn đã đầy! Chỉ được mượn tối đa " + SO_SACH_MUON_TOI_DA + " quyển sách.");
            return;
        }

        // Mở hộp thoại nhập số lượng
        String qtyString = JOptionPane.showInputDialog(this, 
                "Nhập số lượng mượn (đang có sẵn: " + sachChon.getSoLuong() + "):", 
                "Nhập Số Lượng", 
                JOptionPane.QUESTION_MESSAGE);
                
        if (qtyString == null || qtyString.trim().isEmpty()) {
            return; // Người dùng ấn Cancel
        }

        try {
            int qty = Integer.parseInt(qtyString.trim());
            
            if (qty <= 0) {
                UIHelper.showWarning(this, "Số lượng mượn phải lớn hơn 0!");
                return;
            }

            if (qty > sachChon.getSoLuong()) {
                UIHelper.showWarning(this, "Số lượng trong kho không đủ! Chỉ còn " + sachChon.getSoLuong() + " quyển.");
                return;
            }

            if ((currentTotal + qty) > SO_SACH_MUON_TOI_DA) {
                UIHelper.showWarning(this, "Số lượng bạn chọn vượt quá hạn mức mượn. (Chỉ mượn thêm tối đa " + (SO_SACH_MUON_TOI_DA - currentTotal) + " quyển)");
                return;
            }

            // ===== KIỂM TRA SÁCH ĐÃ CÓ TRONG GIỎ CHƯA =====
            ChiTietPhieuMuon existingItem = null;
            for (ChiTietPhieuMuon ct : gioHangList) {
                if (ct.getSachId() == sachId) {
                    existingItem = ct;
                    break;
                }
            }

            if (existingItem != null) {
                // Nếu đã có, cộng dồn số lượng
                if (existingItem.getSoLuongMuon() + qty > sachChon.getSoLuong()) {
                    UIHelper.showWarning(this, "Nếu công thêm số lượng này sẽ vượt quá tồn kho!");
                    return;
                }
                existingItem.setSoLuongMuon(existingItem.getSoLuongMuon() + qty);
            } else {
                // Nếu chưa có, thêm mới
                ChiTietPhieuMuon ct = new ChiTietPhieuMuon();
                ct.setSachId(sachId);
                ct.setTenSach(sachChon.getTieuDe());
                ct.setSoLuongMuon(qty);
                gioHangList.add(ct);
            }

            updateGioHangTable();
            UIHelper.showSuccess(this, "Đã thêm vào giỏ mượn");

        } catch (NumberFormatException e) {
            UIHelper.showWarning(this, "Vui lòng nhập một con số hợp lệ!");
        }
    }

    /*
     * Xử lý sự kiện khi nhấn nút "Xóa Khỏi Giỏ"
     * Xóa sách đã chọn khỏi giỏ mượn
     */
    private void btnXoaKhoiGioActionPerformed(java.awt.event.ActionEvent evt) {
        // Kiểm tra đã chọn sách trong giỏ chưa
        int selectedRow = tblGioHang.getSelectedRow();
        if (selectedRow < 0) {
            UIHelper.showWarning(this, "Vui lòng chọn một cuốn sách từ giỏ mượn để xóa");
            return;
        }

        // Xóa khỏi giỏ theo index
        gioHangList.remove(selectedRow);

        // Cập nhật lại bảng
        updateGioHangTable();

        UIHelper.showSuccess(this, "Đã xóa sách khỏi giỏ mượn");
    }

    /*
     * Xử lý sự kiện khi nhấn nút "Xác Nhận Lập Phiếu"
     * Tạo phiếu mượn mới và lưu vào database
     */
    private void btnLapPhieuActionPerformed(java.awt.event.ActionEvent evt) {
        // ===== KIỂM TRA DỮ LIỆU NHẬP =====
        // Kiểm tra đã chọn độc giả chưa
        if (cbxDocGia.getSelectedItem() == null) {
            UIHelper.showWarning(this, "Vui lòng chọn độc giả mượn sách");
            return;
        }

        // Kiểm tra giỏ mượn có sách không
        if (gioHangList.isEmpty()) {
            UIHelper.showWarning(this, "Giỏ mượn đang trống. Vui lòng chọn ít nhất một cuốn sách");
            return;
        }

        // Kiểm tra ngày hẹn trả hợp lệ
        if (dateNgayHenTra.getDate() == null || dateNgayHenTra.getDate().before(new Date())) {
            UIHelper.showWarning(this, "Ngày hẹn trả phải sau ngày hiện tại");
            return;
        }

        try {
            // Lấy độc giả được chọn
            DocGia docGiaChon = (DocGia) cbxDocGia.getSelectedItem();

            // ===== TẠO ĐỐI TƯỢNG PHIẾU MƯỢN =====
            PhieuMuon phieuMuon = new PhieuMuon();
            phieuMuon.setDocGiaId(docGiaChon.getDocGiaId());
            phieuMuon.setNgayMuon(new Date()); // Ngày mượn là hôm nay
            phieuMuon.setNgayHenTra(dateNgayHenTra.getDate());

            // ===== CHUYỂN ĐỔI GIỎ MƯỢN THÀNH DANH SÁCH CHI TIẾT =====
            phieuMuon.setDanhSachChiTiet(gioHangList); // Trực tiếp truyền vì giỏ hàng giờ là List<ChiTietPhieuMuon>

            // ===== LƯU VÀO DATABASE =====
            phieuMuonDAO.themPhieuMuon(phieuMuon);

            // ===== RESET VÀ TẢI LẠI DỮ LIỆU =====
            gioHangList.clear(); // Xóa giỏ mượn
            updateGioHangTable(); // Cập nhật bảng giỏ
            loadSachSanCoToTable(); // Reload sách sẵn có (số lượng đã giảm)
            loadPhieuDangMuonToTable(); // Reload phiếu đang mượn

            UIHelper.showSuccess(this, "Lập phiếu mượn thành công!");
        } catch (Exception e) {
            UIHelper.showError(this, "Lỗi khi lập phiếu mượn", e);
        }
    }

    /*
     * Xử lý sự kiện khi nhấn nút "Thực Hiện Trả Sách"
     * Đánh dấu phiếu mượn đã trả và hoàn số lượng sách về kho
     */
    private void btnTraSachActionPerformed(java.awt.event.ActionEvent evt) {
        // Kiểm tra đã chọn phiếu chưa
        int selectedRow = tblPhieuDangMuon.getSelectedRow();
        if (selectedRow < 0) {
            UIHelper.showWarning(this, "Vui lòng chọn một phiếu mượn để trả sách");
            return;
        }

        // Lấy phiếu được chọn
        PhieuMuon selectedPhieu = dsPhieuDangMuon.get(selectedRow);

        // Kiểm tra block cứng nếu đã duyệt bypass
        if ("Đã trả".equals(selectedPhieu.getTrangThaiHienThi())) {
            UIHelper.showWarning(this, "Phiếu mượn này đã được trả sách từ trước!");
            return;
        }

        // ===== XÁC NHẬN VÀ TÍNH TOÁN TIỀN PHẠT TRƯỚC KHI TRẢ =====
        int tienPhat = 0;
        if ("Quá hạn".equals(selectedPhieu.getTrangThaiHienThi())) {
            // Chuẩn hóa ngày hiện hành
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
            cal.set(java.util.Calendar.MINUTE, 0);
            cal.set(java.util.Calendar.SECOND, 0);
            cal.set(java.util.Calendar.MILLISECOND, 0);
            Date today = cal.getTime();
            
            // Tính số ngày lệch
            long diffInMillies = Math.abs(today.getTime() - selectedPhieu.getNgayHenTra().getTime());
            long daysLate = java.util.concurrent.TimeUnit.DAYS.convert(diffInMillies, java.util.concurrent.TimeUnit.MILLISECONDS);
            
            // Tính tổng số sách đang mượn trong phiếu
            int tongSach = 0;
            List<ChiTietPhieuMuon> dsChiTiet = phieuMuonDAO.getChiTietByPhieuMuonId(selectedPhieu.getPhieuMuonId());
            for (ChiTietPhieuMuon ct : dsChiTiet) {
                tongSach += ct.getSoLuongMuon();
            }
            
            // Công thức: Tổng số ngày trễ x Tổng số sách x 2000đ/ngày
            tienPhat = (int) (daysLate * tongSach * 2000);
            
            int confirmPhat = UIHelper.showConfirmation(this, 
                    "Phiếu mượn này đã TRỄ HẠN " + daysLate + " ngày.\n" +
                    "Số tiền phạt cần thu từ độc giả là: " + String.format("%,d", tienPhat) + " VNĐ.\n\n" +
                    "Bạn đã thu tiền và xác nhận tất toán trả sách?");
            
            if (confirmPhat != JOptionPane.YES_OPTION) {
                return;
            }
        } else {
            int choice = UIHelper.showConfirmation(this, "Bạn có chắc chắn muốn xác nhận trả sách cho phiếu này không?");
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            // Gọi DAO để trả sách kèm tiền phạt
            phieuMuonDAO.traSach(selectedPhieu.getPhieuMuonId(), tienPhat);

            // ===== TẢI LẠI DỮ LIỆU =====
            loadSachSanCoToTable(); // Reload sách sẵn có (số lượng đã tăng)
            loadPhieuDangMuonToTable(); // Reload phiếu đang mượn (phiếu này đã biến mất)
            chiTietPhieuMuonModel.setRowCount(0); // Xóa bảng chi tiết

            UIHelper.showSuccess(this, "Trả sách thành công!");
        } catch (SQLException e) {
            UIHelper.showError(this, "Lỗi khi trả sách", e);
        }
    }

    /*
     * Phương thức làm mới toàn bộ dữ liệu trong panel
     * Được gọi bởi GiaoDienChinh mỗi khi người dùng chuyển sang tab này
     * Đảm bảo danh sách sách và phiếu mượn luôn cập nhật mới nhất
     */
    public void lamMoi() {
        // Tải lại danh sách sách sẵn có (phản ánh thêm/xóa sách từ màn hình Quản lý Sách)
        loadSachSanCoToTable();

        // Tải lại danh sách độc giả (phản ánh thêm/xóa độc giả từ màn hình Quản lý Độc Giả)
        loadDocGiaToComboBox();

        // Tải lại phiếu đang mượn
        loadPhieuDangMuonToTable();

        // Xóa bảng chi tiết (tránh hiển thị thông tin cũ)
        chiTietPhieuMuonModel.setRowCount(0);
    }
}
