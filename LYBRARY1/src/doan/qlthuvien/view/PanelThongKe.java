package doan.qlthuvien.view;

// Import các lớp DAO để truy xuất dữ liệu thống kê
import doan.qlthuvien.dao.DocGiaDAO;
import doan.qlthuvien.dao.PhieuMuonDAO;
import doan.qlthuvien.dao.SachDAO;

// Import lớp tiện ích
import doan.qlthuvien.util.ChartHelper;
import doan.qlthuvien.util.ImageHelper;
import doan.qlthuvien.util.UIHelper;

// Import JFreeChart
import org.jfree.chart.ChartPanel;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

// Import các lớp AWT và Swing
import java.awt.*;

// Import các lớp xử lý dữ liệu
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

// Import các component Swing
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/*
 * Lớp PanelThongKe - Panel hiển thị thống kê và báo cáo
 * Hiện đại hóa với thiết kế dashboard, hiển thị 6 loại báo cáo:
 * 1. Top 5 sách được mượn nhiều nhất
 * 2. Danh sách sách bị mượn quá hạn
 * 3. Thống kê theo thể loại sách
 * 4. Tình trạng kho sách
 * 5. Top độc giả mượn nhiều nhất
 * 6. Dashboard tổng quan
 * 
 * Mỗi báo cáo hỗ trợ xem dạng bảng hoặc biểu đồ
 */
public class PanelThongKe extends JPanel {
    // ========== KHAI BÁO CÁC BIẾN THÀNH VIÊN ==========

    // DAO để thao tác với database
    private SachDAO sachDAO;
    private PhieuMuonDAO phieuMuonDAO;
    private DocGiaDAO docGiaDAO;

    // Định dạng ngày tháng: ngày/tháng/năm
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

    // ===== CÁC COMPONENTS GIAO DIỆN =====
    private JTable tblKetQua; // Bảng hiển thị kết quả thống kê
    private JLabel lblTieuDeBang; // Label tiêu đề bảng
    private JPanel resultsPanel; // Panel chứa kết quả
    private CardLayout cardLayout; // Layout để chuyển đổi giữa bảng và biểu đồ
    private JPanel cardPanel; // Panel chứa cards (TABLE và CHART)
    private ChartPanel currentChartPanel; // Panel biểu đồ hiện tại

    // Các nút báo cáo
    private JButton btnXepHangSach;
    private JButton btnXepHangDocGia;
    private JButton btnSachQuaHan;
    private JButton btnTheLoai;
    private JButton btnKhoSach;

    // Bảng trong khu vực Xếp Hạng
    private JTable tblRankSach;
    private JTable tblRankDocGia;
    private DefaultTableModel rankSachModel;
    private DefaultTableModel rankDocGiaModel;

    // Toggle buttons để chuyển đổi view
    private JToggleButton btnViewTable;
    private JToggleButton btnViewChart;

    /*
     * CONSTRUCTOR - Khởi tạo panel thống kê
     */
    public PanelThongKe() {
        // Khởi tạo các DAO
        sachDAO = new SachDAO();
        phieuMuonDAO = new PhieuMuonDAO();
        docGiaDAO = new DocGiaDAO();

        // Khởi tạo giao diện
        initComponents();
    }

    /*
     * Phương thức khởi tạo tất cả các components giao diện
     */
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIHelper.LIGHT_COLOR);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // ===== PHẦN HEADER - TIÊU ĐỀ TRANG =====
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("THỐNG KÊ & BÁO CÁO");
        lblTitle.setIcon(ImageHelper.getAnalyticsIcon(30, 30));
        lblTitle.setFont(UIHelper.HEADER_FONT);
        lblTitle.setForeground(UIHelper.DARK_COLOR);
        headerPanel.add(lblTitle, BorderLayout.WEST);

        add(headerPanel, BorderLayout.NORTH);

        // ===== PANEL CHỨA CÁC NÚT BÁO CÁO (6 NÚT) =====
        JPanel buttonPanel = UIHelper.createTitledPanel("Chọn Loại Báo Cáo");
        buttonPanel.setLayout(new GridLayout(2, 3, 15, 15)); // 2 hàng, 3 cột

        buttonPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(UIHelper.BORDER_COLOR, 1),
                        "Chọn Loại Báo Cáo",
                        0, 0,
                        UIHelper.SUBHEADER_FONT,
                        UIHelper.DARK_COLOR),
                new EmptyBorder(15, 15, 15, 15)));

        // Tạo các nút báo cáo - 6 nút, layout 2x3 đầy đủ
        btnXepHangSach = createReportButton(
                "📈 Xếp Hạng Sách",
                "Tất cả sách theo lượt mượn",
                UIHelper.PRIMARY_COLOR);

        btnXepHangDocGia = createReportButton(
                "🏆 Xếp Hạng Độc Giả",
                "Tất cả độc giả theo lượt mượn",
                new Color(251, 188, 5)); // Gold

        btnSachQuaHan = createReportButton(
                "⏰ Danh Sách Sách Quá Hạn",
                "",
                UIHelper.DANGER_COLOR);

        btnTheLoai = createReportButton(
                "📚 Thống Kê theo thể loại  loại",
                "",
                new Color(156, 39, 176)); // Purple

        btnKhoSach = createReportButton(
                "📦 Tình Trạng Kho Sách",
                "",
                new Color(0, 172, 193)); // Cyan


        // Gắn sự kiện click
        btnXepHangSach.addActionListener(evt -> showXepHangSach());
        btnXepHangDocGia.addActionListener(evt -> showXepHangDocGia());
        btnSachQuaHan.addActionListener(evt -> btnSachQuaHanActionPerformed(evt));
        btnTheLoai.addActionListener(evt -> btnTheLoaiActionPerformed(evt));
        btnKhoSach.addActionListener(evt -> btnKhoSachActionPerformed(evt));

        // Thêm 5 nút + 1 ô trống vào panel 2x3
        buttonPanel.add(btnXepHangSach);
        buttonPanel.add(btnXepHangDocGia);
        buttonPanel.add(btnTheLoai);
        buttonPanel.add(btnKhoSach);
        buttonPanel.add(btnSachQuaHan);
        buttonPanel.add(new JLabel()); // ô trống

        add(buttonPanel, BorderLayout.CENTER);

        // ===== PANEL HIỂN THỊ KẾT QUẢ =====
        resultsPanel = UIHelper.createTitledPanel("Kết Quả Thống Kê");
        resultsPanel.setLayout(new BorderLayout(5, 5));

        // Toolbar với toggle buttons
        JPanel toolbarPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        toolbarPanel.setOpaque(false);

        ButtonGroup viewGroup = new ButtonGroup();
        btnViewTable = new JToggleButton("Xem Bảng", true);
        btnViewChart = new JToggleButton("Xem Biểu Đồ");

        styleToggleButton(btnViewTable);
        styleToggleButton(btnViewChart);

        viewGroup.add(btnViewTable);
        viewGroup.add(btnViewChart);

        btnViewTable.addActionListener(evt -> switchToTableView());
        btnViewChart.addActionListener(evt -> switchToChartView());

        toolbarPanel.add(btnViewTable);
        toolbarPanel.add(btnViewChart);

        // Tiêu đề bảng
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);

        lblTieuDeBang = new JLabel("VUI LÒNG CHỌN MỘT LOẠI THỐNG KÊ ĐỂ XEM KẾT QUẢ");
        lblTieuDeBang.setFont(UIHelper.SUBHEADER_FONT);
        lblTieuDeBang.setForeground(UIHelper.DARK_COLOR);
        lblTieuDeBang.setHorizontalAlignment(SwingConstants.CENTER);
        lblTieuDeBang.setBorder(new EmptyBorder(5, 0, 10, 0));

        titlePanel.add(lblTieuDeBang, BorderLayout.CENTER);
        titlePanel.add(toolbarPanel, BorderLayout.EAST);
        resultsPanel.add(titlePanel, BorderLayout.NORTH);

        // CardLayout để chuyển đổi giữa bảng và biểu đồ
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        // Card 1: TABLE - Bảng kết quả
        tblKetQua = new JTable();
        UIHelper.styleTable(tblKetQua);
        tblKetQua.setModel(new DefaultTableModel());

        JScrollPane scrollPane = new JScrollPane(tblKetQua);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIHelper.BORDER_COLOR));
        cardPanel.add(scrollPane, "TABLE");

        // Card 2: CHART - Panel biểu đồ (ban đầu trống)
        JPanel chartContainer = new JPanel(new BorderLayout());
        chartContainer.setBackground(Color.WHITE);
        JLabel lblChartPlaceholder = new JLabel("Chọn 'Xem Biểu Đồ' để hiển thị biểu đồ", SwingConstants.CENTER);
        lblChartPlaceholder.setFont(UIHelper.SUBHEADER_FONT);
        lblChartPlaceholder.setForeground(Color.GRAY);
        chartContainer.add(lblChartPlaceholder, BorderLayout.CENTER);
        cardPanel.add(chartContainer, "CHART");

        resultsPanel.add(cardPanel, BorderLayout.CENTER);
        add(resultsPanel, BorderLayout.SOUTH);

        // Mặc định hiển thị bảng
        cardLayout.show(cardPanel, "TABLE");
    }

    /*
     * Style cho toggle button
     */
    private void styleToggleButton(JToggleButton button) {
        button.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIHelper.PRIMARY_COLOR, 1),
                new EmptyBorder(5, 15, 5, 15)));

        button.addItemListener(e -> {
            if (button.isSelected()) {
                button.setBackground(UIHelper.PRIMARY_COLOR);
                button.setForeground(Color.WHITE);
            } else {
                button.setBackground(Color.WHITE);
                button.setForeground(UIHelper.PRIMARY_COLOR);
            }
        });

        // Trigger màu ban đầu
        button.setBackground(button.isSelected() ? UIHelper.PRIMARY_COLOR : Color.WHITE);
        button.setForeground(button.isSelected() ? Color.WHITE : UIHelper.PRIMARY_COLOR);
    }

    /*
     * Chuyển sang chế độ xem bảng
     */
    private void switchToTableView() {
        cardLayout.show(cardPanel, "TABLE");
    }

    /*
     * Chuyển sang chế độ xem biểu đồ
     */
    private void switchToChartView() {
        if (currentChartPanel != null) {
            // Cập nhật card CHART với biểu đồ hiện tại
            cardPanel.remove(1); // Remove card thứ 2 (CHART)
            cardPanel.add(currentChartPanel, "CHART");
            cardLayout.show(cardPanel, "CHART");
        } else {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn một báo cáo để xem biểu đồ!",
                    "Thông Báo",
                    JOptionPane.INFORMATION_MESSAGE);
            btnViewTable.setSelected(true);
        }
    }

    /*
     * Tạo nút báo cáo hiện đại với HTML text
     */
    private JButton createReportButton(String title, String description, Color color) {
        // Sử dụng HTML để format text trong button
        String colorHex = String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
        String html = "<html><div style='text-align: left; padding: 5px;'>" +
                "<b style='font-size: 10px; color: " + colorHex + ";'>" + title + "</b><br/>" +
                "<span style='font-size: 11px; color: #333333;'>" + description + "</span>" +
                "</div></html>";

        JButton button = new JButton(html);

        button.setBackground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 2),
                new EmptyBorder(10, 15, 10, 15)));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setVerticalAlignment(SwingConstants.TOP);
        button.setContentAreaFilled(true);
        button.setOpaque(true);

        Color hoverColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), 20);
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.WHITE);
            }
        });

        return button;
    }

    // ========== CÁC PHƯƠNG THỨC XỬ LÝ SỰ KIỆN ==========

    private void btnSachQuaHanActionPerformed(java.awt.event.ActionEvent evt) {
        showSachQuaHan();
    }

    private void btnTheLoaiActionPerformed(java.awt.event.ActionEvent evt) {
        showThongKeTheLoai();
    }

    private void btnKhoSachActionPerformed(java.awt.event.ActionEvent evt) {
        showTinhTrangKho();
    }

    private void btnDashboardActionPerformed(java.awt.event.ActionEvent evt) {
        showDashboard();
    }

    // ========== CÁC PHƯƠNG THỨC HIỂN THỊ BÁO CÁO ==========

    /*
     * Báo cáo: Tất cả sách xếp hạng theo lượt mượn (nhiều → ít)
     */
    private void showXepHangSach() {
        lblTieuDeBang.setText("📈 SÁCH XếP HẠNG THEO LƯỢT MƯỢN");
        lblTieuDeBang.setForeground(UIHelper.PRIMARY_COLOR);
        currentChartPanel = null;
        btnViewTable.setSelected(true);

        DefaultTableModel model = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        model.setColumnIdentifiers(new String[]{"Hạng", "Tên Sách", "Tác Giả", "Lượt Mượn"});
        tblKetQua.setModel(model);

        // Gắn renderer tô vàng/bạc/đồng cho cột Hạng
        applyCellrenHang(tblKetQua, 0);
        tblKetQua.getColumnModel().getColumn(0).setPreferredWidth(55);
        tblKetQua.getColumnModel().getColumn(1).setPreferredWidth(280);
        tblKetQua.getColumnModel().getColumn(2).setPreferredWidth(160);
        tblKetQua.getColumnModel().getColumn(3).setPreferredWidth(100);

        List<Map<String, Object>> data = sachDAO.thongKeTatCaSachTheoLuotMuon();
        int rank = 1;
        for (Map<String, Object> row : data) {
            model.addRow(new Object[]{rank++, row.get("tieu_de"), row.get("tac_gia"), row.get("so_luot_muon")});
        }

        // Phục hồi card panel về dạng TABLE thường
        ensureTableCard();
        switchToTableView();
    }

    /*
     * Báo cáo: Tất cả độc giả xếp hạng theo lượt mượn (nhiều → ít)
     */
    private void showXepHangDocGia() {
        lblTieuDeBang.setText("🏆 ĐỘC GIẢ XếP HẠNG THEO LƯỢT MƯỢN");
        lblTieuDeBang.setForeground(new Color(251, 188, 5));
        currentChartPanel = null;
        btnViewTable.setSelected(true);

        DefaultTableModel model = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        model.setColumnIdentifiers(new String[]{"Hạng", "Họ Tên", "Email", "Lượt Mượn", "Đang Mượn"});
        tblKetQua.setModel(model);

        // Gắn renderer tô vàng/bạc/đồng
        applyCellrenHang(tblKetQua, 0);
        tblKetQua.getColumnModel().getColumn(0).setPreferredWidth(55);
        tblKetQua.getColumnModel().getColumn(1).setPreferredWidth(180);
        tblKetQua.getColumnModel().getColumn(2).setPreferredWidth(200);
        tblKetQua.getColumnModel().getColumn(3).setPreferredWidth(100);
        tblKetQua.getColumnModel().getColumn(4).setPreferredWidth(100);

        List<Map<String, Object>> data = docGiaDAO.thongKeTatCaDocGiaTheoLuotMuon();
        int rank = 1;
        for (Map<String, Object> row : data) {
            model.addRow(new Object[]{
                rank++, row.get("ho_ten"), row.get("email"),
                row.get("so_luot_muon"), row.get("so_dang_muon")
            });
        }

        ensureTableCard();
        switchToTableView();
    }

    /*
     * Đảm bảo card TABLE vẫn là JScrollPane chứa tblKetQua thường (không phải JSplitPane từ showXepHang cũ)
     */
    private void ensureTableCard() {
        // Kiểm tra nếu card 0 không chứa JScrollPane -> khôi phục lại
        if (cardPanel.getComponentCount() > 0 && !(cardPanel.getComponent(0) instanceof JScrollPane)) {
            cardPanel.remove(0);
            JScrollPane scrollPane = new JScrollPane(tblKetQua);
            scrollPane.setBorder(BorderFactory.createLineBorder(UIHelper.BORDER_COLOR));
            cardPanel.add(scrollPane, "TABLE", 0);
        }
    }


    // Helper: gắn renderer tô vàng/bạc/đồng cho cột hạng
    private void applyCellrenHang(JTable table, int col) {
        table.getColumnModel().getColumn(col).setCellRenderer(
            new javax.swing.table.DefaultTableCellRenderer() {
                private final Color[] C = {
                    new Color(255, 215, 0), new Color(192, 192, 192), new Color(205, 127, 50)
                };
                @Override
                public java.awt.Component getTableCellRendererComponent(
                        JTable t, Object v, boolean sel, boolean foc, int row, int c) {
                    super.getTableCellRendererComponent(t, v, sel, foc, row, c);
                    setHorizontalAlignment(SwingConstants.CENTER);
                    setFont(getFont().deriveFont(Font.BOLD));
                    if (!sel && row < 3) { setBackground(C[row]); setForeground(Color.BLACK); }
                    else if (!sel) { setBackground(t.getBackground()); setForeground(t.getForeground()); }
                    return this;
                }
            }
        );
    }

    /*
     * Báo cáo #1 - Top 5 sách (giữ lại để Dashboard vẫn dùng dữ liệu này)
     */
    private void showTopSachMuonNhieuNhat() {
        List<Map<String, Object>> data = sachDAO.thongKeTopSachMuonNhieuNhat(5);

        // Hiển thị bảng
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        model.setColumnIdentifiers(new String[] { "STT", "Tiêu Đề Sách", "Số Lượt Mượn" });

        int stt = 1;
        for (Map<String, Object> row : data) {
            model.addRow(new Object[] {
                    stt++,
                    row.get("tieu_de"),
                    row.get("so_luot_muon")
            });
        }

        tblKetQua.setModel(model);
        tblKetQua.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblKetQua.getColumnModel().getColumn(1).setPreferredWidth(400);
        tblKetQua.getColumnModel().getColumn(2).setPreferredWidth(100);

        lblTieuDeBang.setText("TOP 5 SÁCH ĐƯỢC MƯỢN NHIỀU NHẤT");
        lblTieuDeBang.setForeground(UIHelper.PRIMARY_COLOR);

        // Tạo biểu đồ
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map<String, Object> row : data) {
            dataset.addValue(
                    (Number) row.get("so_luot_muon"),
                    "Lượt mượn",
                    (String) row.get("tieu_de"));
        }

        currentChartPanel = ChartHelper.createBarChart(
                dataset,
                "Top 5 Sách Được Mượn Nhiều Nhất",
                "Tiêu Đề Sách",
                "Số Lượt Mượn");

        // Chuyển về chế độ bảng
        btnViewTable.setSelected(true);
        switchToTableView();
    }

    /*
     * Báo cáo #2: Danh sách sách quá hạn
     */
    private void showSachQuaHan() {
        List<Map<String, Object>> data = phieuMuonDAO.thongKeSachQuaHan();

        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        model.setColumnIdentifiers(new String[] {
                "Tiêu Đề Sách",
                "Độc Giả Mượn",
                "Ngày Mượn",
                "Ngày Hẹn Trả",
                "Số Ngày Trễ"
        });

        for (Map<String, Object> row : data) {
            model.addRow(new Object[] {
                    row.get("tieu_de"),
                    row.get("ho_ten_doc_gia"),
                    dateFormat.format((Date) row.get("ngay_muon")),
                    dateFormat.format((Date) row.get("ngay_hen_tra")),
                    row.get("so_ngay_tre")
            });
        }

        tblKetQua.setModel(model);
        tblKetQua.getColumnModel().getColumn(0).setPreferredWidth(250);
        tblKetQua.getColumnModel().getColumn(1).setPreferredWidth(150);
        tblKetQua.getColumnModel().getColumn(2).setPreferredWidth(100);
        tblKetQua.getColumnModel().getColumn(3).setPreferredWidth(100);
        tblKetQua.getColumnModel().getColumn(4).setPreferredWidth(100);

        lblTieuDeBang.setText("DANH SÁCH SÁCH BỊ MƯỢN QUÁ HẠN");
        lblTieuDeBang.setForeground(UIHelper.DANGER_COLOR);

        // Tạo biểu đồ tròn - phân bổ theo sách
        DefaultPieDataset dataset = new DefaultPieDataset();
        for (Map<String, Object> row : data) {
            String key = (String) row.get("tieu_de");
            int ngayTre = (Integer) row.get("so_ngay_tre");

            // Nếu đã có key, cộng thêm
            if (dataset.getKeys().contains(key)) {
                dataset.setValue(key, dataset.getValue(key).intValue() + ngayTre);
            } else {
                dataset.setValue(key, ngayTre);
            }
        }

        currentChartPanel = ChartHelper.createPieChart(
                dataset,
                "Phân Bổ Sách Quá Hạn (theo số ngày trễ)");

        btnViewTable.setSelected(true);
        switchToTableView();
    }

    /*
     * Báo cáo #3: Thống kê theo thể loại
     */
    private void showThongKeTheLoai() {
        List<Map<String, Object>> data = sachDAO.thongKeTheoTheLoai();

        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        model.setColumnIdentifiers(new String[] { "Thể Loại", "Số Đầu Sách", "Tổng Lượt Mượn" });

        for (Map<String, Object> row : data) {
            model.addRow(new Object[] {
                    row.get("ten_the_loai"),
                    row.get("so_dau_sach"),
                    row.get("tong_luot_muon")
            });
        }

        tblKetQua.setModel(model);
        tblKetQua.getColumnModel().getColumn(0).setPreferredWidth(200);
        tblKetQua.getColumnModel().getColumn(1).setPreferredWidth(150);
        tblKetQua.getColumnModel().getColumn(2).setPreferredWidth(150);

        lblTieuDeBang.setText("THỐNG KÊ THEO THỂ LOẠI SÁCH");
        lblTieuDeBang.setForeground(new Color(156, 39, 176));

        // Tạo biểu đồ tròn
        DefaultPieDataset dataset = new DefaultPieDataset();
        for (Map<String, Object> row : data) {
            dataset.setValue(
                    (String) row.get("ten_the_loai"),
                    (Number) row.get("tong_luot_muon"));
        }

        currentChartPanel = ChartHelper.createPieChart(
                dataset,
                "Phân Bổ Lượt Mượn Theo Thể Loại");

        btnViewTable.setSelected(true);
        switchToTableView();
    }

    /*
     * Báo cáo #4: Tình trạng kho sách
     */
    private void showTinhTrangKho() {
        Map<String, Object> data = sachDAO.thongKeTinhTrangKho();

        // Hiển thị dạng cards thay vì bảng
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        model.setColumnIdentifiers(new String[] { "Chỉ Số", "Giá Trị" });
        model.addRow(new Object[] { "Tổng Số Đầu Sách", data.get("tong_dau_sach") });
        model.addRow(new Object[] { "Tổng Số Lượng Sách", data.get("tong_so_luong") });
        model.addRow(new Object[] { "Số Sách Đang Mượn", data.get("so_dang_muon") });
        model.addRow(new Object[] { "Số Sách Còn Lại Trong Kho", data.get("so_con_lai") });
        model.addRow(new Object[] { "Tỷ Lệ Sử Dụng (%)", data.get("ty_le_su_dung") + "%" });

        tblKetQua.setModel(model);
        tblKetQua.getColumnModel().getColumn(0).setPreferredWidth(300);
        tblKetQua.getColumnModel().getColumn(1).setPreferredWidth(200);

        lblTieuDeBang.setText("TÌNH TRẠNG KHO SÁCH");
        lblTieuDeBang.setForeground(new Color(0, 172, 193));

        // Tạo biểu đồ tròn
        DefaultPieDataset dataset = new DefaultPieDataset();
        dataset.setValue("Đang Mượn", (Number) data.get("so_dang_muon"));
        dataset.setValue("Còn Lại Trong Kho", (Number) data.get("so_con_lai"));

        currentChartPanel = ChartHelper.createPieChart(
                dataset,
                "Tình Trạng Kho Sách");

        btnViewTable.setSelected(true);
        switchToTableView();
    }

    /*
     * Báo cáo #5: Top độc giả mượn nhiều
     */
    private void showTopDocGia() {
        List<Map<String, Object>> data = docGiaDAO.thongKeTopDocGia(10);

        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        model.setColumnIdentifiers(new String[] { "STT", "Họ Tên", "Email", "Số Lượt Mượn", "Đang Mượn" });

        int stt = 1;
        for (Map<String, Object> row : data) {
            model.addRow(new Object[] {
                    stt++,
                    row.get("ho_ten"),
                    row.get("email"),
                    row.get("so_luot_muon"),
                    row.get("so_dang_muon")
            });
        }

        tblKetQua.setModel(model);
        tblKetQua.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblKetQua.getColumnModel().getColumn(1).setPreferredWidth(200);
        tblKetQua.getColumnModel().getColumn(2).setPreferredWidth(200);
        tblKetQua.getColumnModel().getColumn(3).setPreferredWidth(100);
        tblKetQua.getColumnModel().getColumn(4).setPreferredWidth(100);

        lblTieuDeBang.setText("TOP 10 ĐỘC GIẢ MƯỢN SÁCH NHIỀU NHẤT");
        lblTieuDeBang.setForeground(new Color(251, 188, 5));

        // Tạo biểu đồ cột
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map<String, Object> row : data) {
            dataset.addValue(
                    (Number) row.get("so_luot_muon"),
                    "Lượt mượn",
                    (String) row.get("ho_ten"));
        }

        currentChartPanel = ChartHelper.createBarChart(
                dataset,
                "Top 10 Độc Giả Mượn Nhiều Nhất",
                "Họ Tên Độc Giả",
                "Số Lượt Mượn");

        btnViewTable.setSelected(true);
        switchToTableView();
    }

    /*
     * Báo cáo #6: Dashboard tổng quan
     */
    private void showDashboard() {
        Map<String, Object> dataPM = phieuMuonDAO.thongKeTongQuan();
        Map<String, Object> dataSach = sachDAO.thongKeTinhTrangKho();

        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        model.setColumnIdentifiers(new String[] { "Chỉ Số", "Giá Trị" });

        // Thống kê phiếu mượn
        model.addRow(new Object[] { "=== THỐNG KÊ PHIẾU MƯỢN ===", "" });
        model.addRow(new Object[] { "Tổng Số Phiếu Mượn", dataPM.get("tong_phieu_muon") });
        model.addRow(new Object[] { "Số Phiếu Đang Mượn", dataPM.get("so_dang_muon") });
        model.addRow(new Object[] { "Số Phiếu Đã Trả", dataPM.get("so_da_tra") });
        model.addRow(new Object[] { "Số Phiếu Quá Hạn", dataPM.get("so_qua_han") });
        model.addRow(new Object[] { "Lượt Mượn Tháng Này", dataPM.get("luot_muon_thang_nay") });

        // Thống kê sách
        model.addRow(new Object[] { "=== THỐNG KÊ KHO SÁCH ===", "" });
        model.addRow(new Object[] { "Tổng Số Đầu Sách", dataSach.get("tong_dau_sach") });
        model.addRow(new Object[] { "Tổng Số Lượng Sách", dataSach.get("tong_so_luong") });
        model.addRow(new Object[] { "Số Sách Đang Mượn", dataSach.get("so_dang_muon") });
        model.addRow(new Object[] { "Tỷ Lệ Sử Dụng (%)", dataSach.get("ty_le_su_dung") + "%" });

        tblKetQua.setModel(model);
        tblKetQua.getColumnModel().getColumn(0).setPreferredWidth(350);
        tblKetQua.getColumnModel().getColumn(1).setPreferredWidth(150);

        lblTieuDeBang.setText("DASHBOARD TỔNG QUAN");
        lblTieuDeBang.setForeground(new Color(52, 168, 83));

        // Tạo biểu đồ tròn cho trạng thái phiếu
        DefaultPieDataset dataset = new DefaultPieDataset();
        dataset.setValue("Đang Mượn", (Number) dataPM.get("so_dang_muon"));
        dataset.setValue("Đã Trả", (Number) dataPM.get("so_da_tra"));

        currentChartPanel = ChartHelper.createPieChart(
                dataset,
                "Trạng Thái Phiếu Mượn");

        btnViewTable.setSelected(true);
        switchToTableView();
    }

    /*
     * Phương thức làm mới panel (public)
     * Được gọi bởi GiaoDienChinh mỗi khi người dùng chuyển sang tab Thống Kê
     * Reset về trạng thái ban đầu để dữ liệu được tải mới khi người dùng click báo cáo
     */
    public void lamMoi() {
        // Reset tiêu đề và bảng kết quả về mặc định
        lblTieuDeBang.setText("VUI LÒNG CHỌN MỘT LOẠI THỐNG KÊ ĐỂ XEM KẾT QUẢ");
        lblTieuDeBang.setForeground(UIHelper.DARK_COLOR);
        tblKetQua.setModel(new javax.swing.table.DefaultTableModel());
        currentChartPanel = null;
        btnViewTable.setSelected(true);
        switchToTableView();
    }
}