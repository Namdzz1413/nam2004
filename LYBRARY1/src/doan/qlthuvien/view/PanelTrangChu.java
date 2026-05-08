package doan.qlthuvien.view;

// Import các lớp DAO để truy xuất thống kê
import doan.qlthuvien.dao.SachDAO; // DAO để lấy thống kê sách
import doan.qlthuvien.dao.DocGiaDAO; // DAO để lấy thống kê độc giả
import doan.qlthuvien.dao.PhieuMuonDAO; // DAO để lấy thống kê phiếu mượn

// Import model người dùng
import doan.qlthuvien.model.NguoiDung; //  Model chứa thông tin người đăng nhập
import doan.qlthuvien.util.ImageHelper;

// Import các lớp AWT và Swing
import java.awt.*; // Thư viện AWT cho layout, màu sắc

// Import các lớp xử lý dữ liệu
import java.text.SimpleDateFormat; // Format ngày tháng
import java.util.Date; // Kiểu dữ liệu Date
import java.util.List;
import java.util.Map;

// Import các component Swing
import javax.swing.*; // Thư viện Swing
import javax.swing.border.EmptyBorder; // Border trống để tạo padding
import javax.swing.table.DefaultTableModel; // Model cho bảng dữ liệu
import doan.qlthuvien.model.Sach;
import doan.qlthuvien.util.UIHelper;

/*
 * Lớp PanelTrangChu - Trang chủ hiển thị dashboard với thống kê tổng quan
 * Hiển thị 4 card thống kê chính:
 * - Tổng số sách trong thư viện
 * - Tổng số độc giả đã đăng ký
 * - Số sách đang được mượn
 * - Số sách bị mượn quá hạn
 */
public class PanelTrangChu extends JPanel {
    // ========== KHAI BÁO CÁC BIẾN THÀNH VIÊN ==========

    // Thông tin người dùng hiện tại
    private NguoiDung nguoiDung;

    // DAO để lấy thống kê từ database
    private SachDAO sachDAO; // DAO sách
    private DocGiaDAO docGiaDAO; // DAO độc giả
    private PhieuMuonDAO phieuMuonDAO; // DAO phiếu mượn

    // ===== CÁC LABEL HIỂN THỊ SỐ LIỆU THỐNG KÊ =====
    private JLabel lblTongSach; // Label hiển thị tổng số sách
    private JLabel lblTongDocGia; // Label hiển thị tổng số độc giả
    private JLabel lblSachDangMuon; // Label hiển thị số sách đang mượn
    private JLabel lblSachQuaHan; // Label hiển thị số sách quá hạn
    private JLabel lblTongTienPhat; // Label hiển thị doanh thu phạt

    // ===== COMPONENT BẢNG XếP HẠNG =====
    private JTable tblTopSach;          // Bảng Top 5 sách mượn nhiều
    private JTable tblTopDocGia;        // Bảng Top 5 độc giả mượn nhiều
    private DefaultTableModel topSachModel;
    private DefaultTableModel topDocGiaModel;

    // ===== COMPONENT CẢNH BÁO =====
    private JPanel alertsContentPanel; // Panel chứa danh sách các cảnh báo

    /*
     * CONSTRUCTOR mặc định (không có thông tin người dùng)
     */
    public PanelTrangChu() {
        this(null); // Gọi constructor chính với nguoiDung = null
    }

    /*
     * CONSTRUCTOR chính - Khởi tạo trang chủ với thông tin người dùng
     * 
     * @param nguoiDung - Thông tin người dùng đăng nhập (có thể null)
     */
    public PanelTrangChu(NguoiDung nguoiDung) {
        // Lưu thông tin người dùng
        this.nguoiDung = nguoiDung;

        // Khởi tạo các DAO
        this.sachDAO = new SachDAO();
        this.docGiaDAO = new DocGiaDAO();
        this.phieuMuonDAO = new PhieuMuonDAO();

        // Khởi tạo giao diện
        initComponents();

        // Tải dữ liệu thống kê từ database
        loadStatistics();
    }

    /*
     * Phương thức khởi tạo tất cả các components giao diện
     */
    private void initComponents() {
        // Sử dụng BorderLayout: chia panel thành 5 vùng
        setLayout(new BorderLayout(10, 10));

        // Đặt màu nền xám nhạt
        setBackground(new Color(245, 245, 245));

        // Tạo padding 20px xung quanh
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Khởi tạo mainContainer để bọc nội dung và cho vào JScrollPane
        JPanel mainContainer = new JPanel(new BorderLayout(10, 10));
        mainContainer.setOpaque(false);
        mainContainer.setBorder(new EmptyBorder(10, 10, 10, 10));

        // ===== PHẦN TOP: Gộp headerPanel và statsPanel =====
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);
        
        JPanel headerPanel = createHeaderPanel();
        topPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel statsPanel = createStatsPanel();
        topPanel.add(statsPanel, BorderLayout.CENTER);

        mainContainer.add(topPanel, BorderLayout.NORTH);

        // ===== PHẦN CENTER: 2 BẢNG XếP HẠNG & CẢNH BÁO =====
        JPanel rankingPanel = createRankingPanel();
        JPanel alertsPanel = createAlertsPanel();
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, rankingPanel, alertsPanel);
        splitPane.setResizeWeight(0.65);
        splitPane.setDividerSize(10);
        splitPane.setContinuousLayout(true);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        splitPane.setPreferredSize(new Dimension(800, 500));
        mainContainer.add(splitPane, BorderLayout.CENTER);

        // ===== BỌC MAIN CONTAINER VÀO JSCROLLPANE =====
        JScrollPane mainScrollPane = new JScrollPane(mainContainer);
        mainScrollPane.setBorder(null);
        mainScrollPane.setOpaque(false);
        mainScrollPane.getViewport().setOpaque(false);
        mainScrollPane.getVerticalScrollBar().setUnitIncrement(20); // Tốc độ cuộn mượt bằng con lăn

        add(mainScrollPane, BorderLayout.CENTER);
    }

    /*
     * Phương thức tạo panel header (tiêu đề và thông tin người dùng)
     * 
     * @return JPanel chứa tiêu đề và thông tin người dùng
     */
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false); // Nền trong suốt

        // ===== TIÊU ĐỀ "TRANG CHỦ" =====
        JLabel lblTitle = new JLabel("Trang Chủ");
        lblTitle.setIcon(ImageHelper.getHomePageIcon(30, 30));
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28)); // Font lớn, đậm
        lblTitle.setForeground(new Color(44, 62, 80)); // Màu xanh đậm

        // ===== PANEL THÔNG TIN NGƯỜI DÙNG VÀ THỜI GIAN =====
        JPanel userInfoPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        userInfoPanel.setOpaque(false);

        // Lấy tên và vai trò người dùng (hoặc mặc định nếu null)
        String tenNguoiDung = nguoiDung != null ? nguoiDung.getTenNguoiDung() : "Người dùng";
        String vaiTro = nguoiDung != null ? nguoiDung.getVaiTro() : "";

        // Label chào mừng
        JLabel lblWelcome = new JLabel("Xin chào, " + tenNguoiDung + " [" + vaiTro + "]");
        lblWelcome.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblWelcome.setForeground(new Color(52, 73, 94));

        // Label hiển thị ngày giờ hiện tại
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd/MM/yyyy HH:mm");
        JLabel lblDate = new JLabel(sdf.format(new Date()));
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDate.setForeground(new Color(127, 140, 141)); // Màu xám

        // Thêm label vào panel thông tin
        userInfoPanel.add(lblWelcome);
        userInfoPanel.add(lblDate);

        // Thêm tiêu đề và thông tin vào panel header
        panel.add(lblTitle, BorderLayout.WEST);
        panel.add(userInfoPanel, BorderLayout.EAST);
        panel.setBorder(new EmptyBorder(0, 0, 20, 0)); // Khoảng cách dưới 20px

        return panel;
    }

    /*
     * Phương thức tạo panel thống kê (4 card hiển thị số liệu)
     * 
     * @return JPanel chứa 4 card thống kê
     */
    private JPanel createStatsPanel() {
        // Layout lưới 2x3 với khoảng cách 20px
        JPanel panel = new JPanel(new GridLayout(2, 3, 20, 20));
        panel.setOpaque(false);

        // ===== CARD 1: TỔNG SÁCH TRONG KHO - MÀU XANH DƯƠNG =====
        JPanel cardSach = createStatCard(
                "SÁCH TRONG KHO",
                "0",
                new Color(52, 152, 219), // Màu xanh dương sáng
                new Color(41, 128, 185) // Màu xanh dương đậm
        );
        // Lấy label số liệu để cập nhật sau
        lblTongSach = (JLabel) ((JPanel) cardSach.getComponent(0)).getComponent(1);

        // ===== CARD 2: TỔNG SỐ ĐỘC GIẢ - MÀU XANH LÁ =====
        JPanel cardDocGia = createStatCard(
                "TỔNG ĐỘC GIẢ",
                "0",
                new Color(46, 204, 113), // Màu xanh lá sáng
                new Color(39, 174, 96) // Màu xanh lá đậm
        );
        lblTongDocGia = (JLabel) ((JPanel) cardDocGia.getComponent(0)).getComponent(1);

        // ===== CARD 3: SÁCH ĐANG MƯỢN - MÀU VÀNG =====
        JPanel cardDangMuon = createStatCard(
                "ĐANG MƯỢN",
                "0",
                new Color(241, 196, 15), // Màu vàng sáng
                new Color(243, 156, 18) // Màu cam
        );
        lblSachDangMuon = (JLabel) ((JPanel) cardDangMuon.getComponent(0)).getComponent(1);

        // ===== CARD 4: SÁCH QUÁ HẠN - MÀU ĐỎ CẢNH BÁO =====
        JPanel cardQuaHan = createStatCard(
                "QUÁ HẠN",
                "0",
                new Color(231, 76, 60), // Màu đỏ sáng
                new Color(192, 57, 43) // Màu đỏ đậm
        );
        lblSachQuaHan = (JLabel) ((JPanel) cardQuaHan.getComponent(0)).getComponent(1);

        // ===== CARD 5: DOANH THU TIỀN PHẠT - MÀU TÍM =====
        JPanel cardDoanhThu = createStatCard(
                "DOANH THU PHẠT",
                "0 đ",
                new Color(155, 89, 182), // Màu tím sáng
                new Color(142, 68, 173) // Màu tím đậm
        );
        lblTongTienPhat = (JLabel) ((JPanel) cardDoanhThu.getComponent(0)).getComponent(1);

        // Thêm 5 card vào panel
        panel.add(cardSach);
        panel.add(cardDocGia);
        panel.add(cardDangMuon);
        panel.add(cardQuaHan);
        panel.add(cardDoanhThu);

        return panel;
    }

    /*
     * Phương thức tạo một card thống kê với gradient background
     * 
     * @param title - Tiêu đề card (ví dụ: "📚 TỔNG SỐ SÁCH")
     * 
     * @param value - Giá trị ban đầu (ví dụ: "0")
     * 
     * @param startColor - Màu gradient bắt đầu
     * 
     * @param endColor - Màu gradient kết thúc
     * 
     * @return JPanel card thống kê đã được thiết kế
     */
    private JPanel createStatCard(String title, String value, Color startColor, Color endColor) {
        // Tạo panel với gradient background
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;

                // Bật render chất lượng cao
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                // Lấy kích thước card
                int w = getWidth();
                int h = getHeight();

                // Tạo gradient từ góc trên-trái đến góc dưới-phải
                GradientPaint gp = new GradientPaint(0, 0, startColor, w, h, endColor);
                g2d.setPaint(gp);

                // Vẽ hình chữ nhật bo góc
                g2d.fillRoundRect(0, 0, w, h, 15, 15);
            }
        };

        // Cấu hình card
        card.setPreferredSize(new Dimension(250, 120)); // Kích thước
        card.setBorder(new EmptyBorder(20, 20, 20, 20)); // Padding
        card.setOpaque(false); // Nền trong suốt để hiện gradient

        // ===== PANEL NỘI DUNG CHỨA TIÊU ĐỀ VÀ GIÁ TRỊ =====
        JPanel contentPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        contentPanel.setOpaque(false);

        // Label tiêu đề
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setForeground(Color.WHITE); // Chữ trắng

        // Label giá trị (số liệu)
        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 36)); // Font rất lớn
        lblValue.setForeground(Color.WHITE);

        // Thêm label vào content panel
        contentPanel.add(lblTitle);
        contentPanel.add(lblValue);

        // Thêm content panel vào card
        card.add(contentPanel, BorderLayout.CENTER);

        return card;
    }

    /*
     * Tạo panel chứa 2 bảng xếp hạng: Top 5 Sách Mượn Nhiều và Top 5 Độc Giả Mượn Nhiều
     */
    private JPanel createRankingPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 15));
        panel.setOpaque(false);

        // ===== BẢNG 1: TOP 5 SÁCH MƯỢN NHIỀU NHẤT =====
        JPanel topSachPanel = new JPanel(new BorderLayout(0, 5));
        topSachPanel.setBackground(Color.WHITE);
        topSachPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(41, 128, 185), 2),
            new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblTopSach = new JLabel("📈  TOP 5 SÁCH ĐƯỢC MƯỢN NHIỀU NHẤT");
        lblTopSach.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTopSach.setForeground(new Color(41, 128, 185));
        lblTopSach.setBorder(new EmptyBorder(0, 0, 8, 0));
        topSachPanel.add(lblTopSach, BorderLayout.NORTH);

        topSachModel = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        topSachModel.setColumnIdentifiers(new String[]{"Hạng", "Tên Sách", "Tác Giả", "Lượt Mượn"});
        tblTopSach = new JTable(topSachModel);
        UIHelper.styleTable(tblTopSach);
        tblTopSach.setRowHeight(30);
        tblTopSach.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblTopSach.getColumnModel().getColumn(1).setPreferredWidth(250);
        tblTopSach.getColumnModel().getColumn(2).setPreferredWidth(150);
        tblTopSach.getColumnModel().getColumn(3).setPreferredWidth(90);

        // Renderer đặc biệt cho cột Hạng (tô vàng cho top 3)
        tblTopSach.getColumnModel().getColumn(0).setCellRenderer(
            new javax.swing.table.DefaultTableCellRenderer() {
                private final Color[] RANK_COLORS = {
                    new Color(255, 215, 0),   // Vàng - hạng 1
                    new Color(192, 192, 192), // Bạc - hạng 2
                    new Color(205, 127, 50),  // Đồng - hạng 3
                };
                @Override
                public java.awt.Component getTableCellRendererComponent(
                        JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                    super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                    setHorizontalAlignment(SwingConstants.CENTER);
                    setFont(getFont().deriveFont(Font.BOLD));
                    if (!sel && row < 3) {
                        setBackground(RANK_COLORS[row]);
                        setForeground(Color.BLACK);
                    } else if (!sel) {
                        setBackground(t.getBackground());
                        setForeground(t.getForeground());
                    }
                    return this;
                }
            });

        JScrollPane scroll1 = new JScrollPane(tblTopSach);
        scroll1.setBorder(BorderFactory.createLineBorder(UIHelper.BORDER_COLOR));
        topSachPanel.add(scroll1, BorderLayout.CENTER);
        panel.add(topSachPanel);

        // ===== BẢNG 2: TOP 5 ĐỘC GIẢ MƯỢN NHIỀU NHẤT =====
        JPanel topDocGiaPanel = new JPanel(new BorderLayout(0, 5));
        topDocGiaPanel.setBackground(Color.WHITE);
        topDocGiaPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(39, 174, 96), 2),
            new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblTopDocGia = new JLabel("🏆  TOP 5 ĐỘC GIẢ MƯỢN NHIỀU NHẤT");
        lblTopDocGia.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTopDocGia.setForeground(new Color(39, 174, 96));
        lblTopDocGia.setBorder(new EmptyBorder(0, 0, 8, 0));
        topDocGiaPanel.add(lblTopDocGia, BorderLayout.NORTH);

        topDocGiaModel = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        topDocGiaModel.setColumnIdentifiers(new String[]{"Hạng", "Họ Tên", "Email", "Lượt Mượn", "Đang Mượn"});
        tblTopDocGia = new JTable(topDocGiaModel);
        UIHelper.styleTable(tblTopDocGia);
        tblTopDocGia.setRowHeight(30);
        tblTopDocGia.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblTopDocGia.getColumnModel().getColumn(1).setPreferredWidth(180);
        tblTopDocGia.getColumnModel().getColumn(2).setPreferredWidth(180);
        tblTopDocGia.getColumnModel().getColumn(3).setPreferredWidth(90);
        tblTopDocGia.getColumnModel().getColumn(4).setPreferredWidth(90);

        // Renderer hạng cho bảng độc giả
        tblTopDocGia.getColumnModel().getColumn(0).setCellRenderer(
            new javax.swing.table.DefaultTableCellRenderer() {
                private final Color[] RANK_COLORS = {
                    new Color(255, 215, 0),
                    new Color(192, 192, 192),
                    new Color(205, 127, 50),
                };
                @Override
                public java.awt.Component getTableCellRendererComponent(
                        JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                    super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                    setHorizontalAlignment(SwingConstants.CENTER);
                    setFont(getFont().deriveFont(Font.BOLD));
                    if (!sel && row < 3) {
                        setBackground(RANK_COLORS[row]);
                        setForeground(Color.BLACK);
                    } else if (!sel) {
                        setBackground(t.getBackground());
                        setForeground(t.getForeground());
                    }
                    return this;
                }
            });

        JScrollPane scroll2 = new JScrollPane(tblTopDocGia);
        scroll2.setBorder(BorderFactory.createLineBorder(UIHelper.BORDER_COLOR));
        topDocGiaPanel.add(scroll2, BorderLayout.CENTER);
        panel.add(topDocGiaPanel);

        return panel;
    }

    /*
     * Tải dữ liệu 2 bảng xếp hạng từ CSDL
     */
    private void loadRankingData() {
        // Top 5 sách mượn nhiều
        topSachModel.setRowCount(0);
        List<Map<String, Object>> topSach = sachDAO.thongKeTopSachMuonNhieuNhat(5);
        // Lấy tên tác giả qua JOIN với bảng Sach
        List<Sach> allSach = sachDAO.getAll();
        int rank = 1;
        for (Map<String, Object> row : topSach) {
            String tieuDe = (String) row.get("tieu_de");
            String tacGia = allSach.stream()
                    .filter(s -> s.getTieuDe().equals(tieuDe))
                    .map(Sach::getTacGia)
                    .findFirst().orElse("-");
            topSachModel.addRow(new Object[]{
                rank++, tieuDe, tacGia, row.get("so_luot_muon")
            });
        }

        // Top 5 độc giả mượn nhiều
        topDocGiaModel.setRowCount(0);
        List<Map<String, Object>> topDocGia = docGiaDAO.thongKeTopDocGia(5);
        rank = 1;
        for (Map<String, Object> row : topDocGia) {
            topDocGiaModel.addRow(new Object[]{
                rank++,
                row.get("ho_ten"),
                row.get("email"),
                row.get("so_luot_muon"),
                row.get("so_dang_muon")
            });
        }
    }

    /*
     * Phương thức tạo khung panel chứa danh sách các cảnh báo (Hết sách, Quá hạn)
     */
    private JPanel createAlertsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(223, 230, 233)),
            new EmptyBorder(10, 10, 10, 10)
        ));

        // Tiêu đề Cảnh Báo
        JLabel lblTitle = new JLabel("TRUNG TÂM CẢNH BÁO");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setForeground(new Color(211, 84, 0)); // Màu cam nhấn
        lblTitle.setIcon(UIManager.getIcon("OptionPane.warningIcon")); // Icon warning tích hợp
        
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setOpaque(false);
        headerPanel.add(lblTitle);
        panel.add(headerPanel, BorderLayout.NORTH);

        // Khung chứa danh sách alerts
        alertsContentPanel = new JPanel();
        alertsContentPanel.setLayout(new BoxLayout(alertsContentPanel, BoxLayout.Y_AXIS));
        alertsContentPanel.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(alertsContentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /*
     * Hàm quét và nạp dữ liệu các cảnh báo thực tế
     */
    private void loadAlerts() {
        if (alertsContentPanel == null) return;
        alertsContentPanel.removeAll();

        boolean hasAlert = false;

        // 1. Cảnh báo quá hạn
        List<java.util.Map<String, Object>> dsQuaHan = phieuMuonDAO.thongKeSachQuaHan();
        for (java.util.Map<String, Object> qh : dsQuaHan) {
            hasAlert = true;
            String msg = String.format("<html><b>[QUÁ HẠN]</b> Phiếu của <b>%s</b> trễ <b>%d</b> ngày.</html>", 
                                        qh.get("ho_ten_doc_gia"), qh.get("so_ngay_tre"));
            alertsContentPanel.add(createAlertItem(msg, new Color(255, 235, 238), new Color(192, 57, 43)));
        }

        // 2. Cảnh báo sắp hết sách (<3 quyển)
        List<Sach> dsSach = sachDAO.getAll();
        for (Sach s : dsSach) {
            if (s.getSoLuong() > 0 && s.getSoLuong() < 3) {
                hasAlert = true;
                String msg = String.format("<html><b>[SẮP HẾT]</b> Sách <i>%s</i> chỉ còn <b>%d</b> quyển.</html>", 
                                            s.getTieuDe(), s.getSoLuong());
                alertsContentPanel.add(createAlertItem(msg, new Color(255, 243, 205), new Color(133, 100, 4)));
            } else if (s.getSoLuong() == 0) {
                hasAlert = true;
                String msg = String.format("<html><b>[HẾT SÁCH]</b> Sách <i>%s</i> đã hết trong kho.</html>", 
                                            s.getTieuDe());
                alertsContentPanel.add(createAlertItem(msg, new Color(248, 215, 218), new Color(114, 28, 36)));
            }
        }

        if (!hasAlert) {
            JLabel lblOk = new JLabel("<html><i>Mọi thứ đều ổn! Không có cảnh báo nào.</i></html>");
            lblOk.setForeground(new Color(39, 174, 96));
            lblOk.setBorder(new EmptyBorder(10, 10, 10, 10));
            alertsContentPanel.add(lblOk);
        }

        alertsContentPanel.revalidate();
        alertsContentPanel.repaint();
    }

    private JPanel createAlertItem(String msg, Color bgColor, Color fgColor) {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(bgColor);
        pnl.setBorder(new EmptyBorder(8, 10, 8, 10));
        pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel lbl = new JLabel(msg);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(fgColor);
        pnl.add(lbl, BorderLayout.CENTER);

        // Wrapper để tạo khoảng cách giữa các item
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(0, 0, 5, 0));
        wrapper.add(pnl, BorderLayout.CENTER);
        return wrapper;
    }

    /*
     * Phương thức tải dữ liệu thống kê từ database
     * Cập nhật số liệu lên các label trong 4 card thống kê
     */
    private void loadStatistics() {
        try {
            // ===== ĐẾM TỔNG SỐ SÁCH TRONG KHO =====
            // Gọi DAO để lấy tất cả sách, tính tổng so_luong
            int tongSachTonKho = 0;
            List<Sach> allBooks = sachDAO.getAll();
            for (Sach s : allBooks) {
                tongSachTonKho += s.getSoLuong();
            }
            lblTongSach.setText(String.valueOf(tongSachTonKho)); // Cập nhật label

            // Cập nhật lên 2 bảng xếp hạng
            loadRankingData();

            // ===== ĐẾM TỔNG SỐ ĐỘC GIẢ =====
            int tongDocGia = docGiaDAO.getAll().size();
            lblTongDocGia.setText(String.valueOf(tongDocGia));

            // ===== ĐẾM SỐ SÁCH ĐANG MƯỢN =====
            // Lấy tất cả phiếu có trạng thái "đang mượn"
            int sachDangMuon = phieuMuonDAO.getAllDangMuon().size();
            lblSachDangMuon.setText(String.valueOf(sachDangMuon));

            // ===== ĐẾM SỐ SÁCH QUÁ HẠN =====
            // Lấy danh sách sách quá hạn từ DAO
            int sachQuaHan = phieuMuonDAO.thongKeSachQuaHan().size();
            lblSachQuaHan.setText(String.valueOf(sachQuaHan));

            // ===== LẤY TỔNG TIỀN PHẠT =====
            java.util.Map<String, Object> tq = phieuMuonDAO.thongKeTongQuan();
            if (tq.containsKey("tong_tien_phat")) {
                int tongTienPhat = (Integer) tq.get("tong_tien_phat");
                lblTongTienPhat.setText(String.format("%,d đ", tongTienPhat));
            }

            // ===== NẠP CẢNH BÁO =====
            loadAlerts();

        } catch (Exception e) {
            // In lỗi ra console
            e.printStackTrace();

            // Hiển thị thông báo lỗi cho người dùng
            JOptionPane.showMessageDialog(this,
                    "Lỗi khi tải thống kê: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /*
     * Phương thức cập nhật lại thống kê (public)
     * Được gọi từ GiaoDienChinh khi người dùng quay lại trang chủ
     */
    public void refreshStatistics() {
        loadStatistics(); // Tải lại dữ liệu từ database
    }

    /*
     * Phương thức cập nhật thông tin người dùng
     * 
     * @param nguoiDung - Thông tin người dùng mới
     */
    public void setNguoiDung(NguoiDung nguoiDung) {
        // Cập nhật thông tin người dùng
        this.nguoiDung = nguoiDung;

        // ===== LÀM MỚI TOÀN BỘ GIAO DIỆN =====
        // Xóa tất cả components cũ
        removeAll();

        // Khởi tạo lại giao diện với thông tin mới
        initComponents();

        // Tải lại thống kê
        loadStatistics();

        // Vẽ lại panel
        revalidate();
        repaint();
    }
}
