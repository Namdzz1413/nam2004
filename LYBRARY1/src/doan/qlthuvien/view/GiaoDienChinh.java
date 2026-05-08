/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package doan.qlthuvien.view;

/*
 * File này chứa giao diện chính của hệ thống quản lý thư viện
 * @author Admin
 */

// Import các thư viện cần thiết
import doan.qlthuvien.model.NguoiDung; // Model người dùng để lưu thông tin đăng nhập
import doan.qlthuvien.util.ImageHelper; // Lớp hỗ trợ hiển thị icon/hình ảnh
import javax.swing.*; // Thư viện Swing để tạo giao diện đồ họa
import java.awt.*; // Thư viện AWT để quản lý layout và màu sắc
import java.awt.event.ActionEvent; // Xử lý sự kiện khi người dùng click
import java.awt.event.ActionListener; // Interface để lắng nghe sự kiện

/*
 * Lớp GiaoDienChinh - Cửa sổ chính của ứng dụng với dashboard layout hiện đại
 * Đây là màn hình chính hiển thị sau khi đăng nhập thành công
 */
public class GiaoDienChinh extends JFrame {

    // ========== KHAI BÁO CÁC BIẾN THÀNH VIÊN ==========

    // Biến lưu thông tin người dùng hiện đang đăng nhập
    private NguoiDung nguoiDungHienTai;

    // ===== CÁC COMPONENTS CHÍNH CỦA GIAO DIỆN =====
    private JPanel sidebarPanel; // Panel bên trái chứa menu điều hướng
    private JPanel contentPanel; // Panel bên phải chứa nội dung chính
    private CardLayout cardLayout; // Layout để chuyển đổi giữa các panel

    // ===== CÁC NÚT ĐIỀU HƯỚNG TRÊN SIDEBAR =====
    private JButton btnTrangChu; // Nút điều hướng đến trang chủ
    private JButton btnQuanLySach; // Nút điều hướng đến quản lý sách
    private JButton btnQuanLyTheLoai; // Nút điều hướng đến quản lý thể loại
    private JButton btnQuanLyDocGia; // Nút điều hướng đến quản lý độc giả
    private JButton btnQuanLyMuonTra; // Nút điều hướng đến quản lý mượn - trả
    private JButton btnThongKe; // Nút điều hướng đến thống kê
    private JButton btnQuanLyNguoiDung; // Nút điều hướng đến quản lý người dùng (chỉ Admin)

    // ===== CÁC PANEL HIỂN THỊ NỘI DUNG =====
    private PanelTrangChu panelTrangChu; // Panel hiển thị trang chủ với thống kê tổng quan
    private PanelQuanLySach panelQuanLySach; // Panel quản lý sách (thêm, sửa, xóa)
    private PanelQuanLyTheLoai panelQuanLyTheLoai; // Panel quản lý thể loại sách
    private PanelQuanLyDocGia panelQuanLyDocGia; // Panel quản lý thông tin độc giả
    private PanelQuanLyMuonTra panelQuanLyMuonTra; // Panel quản lý mượn - trả sách
    private PanelThongKe panelThongKe; // Panel xem thống kê và báo cáo
    private PanelQuanLyNguoiDung panelQuanLyNguoiDung; // Panel quản lý người dùng hệ thống

    // ===== THANH MENU TRÊN CÙNG =====
    private JMenuBar menuBar; // Thanh menu chính
    private JMenu menuHeThong; // Menu "Hệ Thống"
    private JMenuItem menuItemDangXuat; // Mục menu "Đăng xuất"
    private JMenuItem menuItemThoat; // Mục menu "Thoát chương trình"
    private JMenu menuTroGiup; // Menu "Trợ Giúp"
    private JMenuItem menuItemGioiThieu; // Mục menu "Giới thiệu"

    /*
     * CONSTRUCTOR - Khởi tạo giao diện chính
     * 
     * @param user - Đối tượng người dùng đã đăng nhập
     */
    public GiaoDienChinh(NguoiDung user) {
        // Lưu thông tin người dùng hiện tại
        this.nguoiDungHienTai = user;

        // Khởi tạo tất cả các thành phần giao diện
        initComponents();

        // Đặt tiêu đề cửa sổ với tên và vai trò người dùng
        setTitle("Hệ Thống Quản Lý Thư Viện - Chào " + user.getTenNguoiDung() + " [" + user.getVaiTro() + "]");

        // Hiển thị cửa sổ ở giữa màn hình
        setLocationRelativeTo(null);

        // Đóng chương trình khi đóng cửa sổ
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Phóng to toàn màn hình
        setExtendedState(MAXIMIZED_BOTH);

        // Phân quyền truy cập các chức năng theo vai trò
        phanQuyen();

        // Hiển thị trang chủ khi mở ứng dụng
        showPanel("TrangChu");

        // Đặt nút "Trang Chủ" ở trạng thái active (màu xanh)
        setActiveButton(btnTrangChu);
    }

    /*
     * Phương thức khởi tạo tất cả các thành phần giao diện
     * Được gọi trong constructor
     */
    private void initComponents() {
        // Lấy container chính của JFrame
        Container container = getContentPane();

        // Sử dụng BorderLayout: chia cửa sổ thành 5 vùng (North, South, East, West,
        // Center)
        container.setLayout(new BorderLayout());

        // Tạo sidebar (menu bên trái)
        createSidebar();
        container.add(sidebarPanel, BorderLayout.WEST); // Đặt sidebar ở phía Tây (bên trái)

        // Tạo panel nội dung chính (bên phải)
        createContentPanel();
        container.add(contentPanel, BorderLayout.CENTER); // Đặt content ở giữa

        // Tạo thanh menu trên cùng
        createMenuBar();
        setJMenuBar(menuBar); // Gắn menu bar vào JFrame

        // Tự động điều chỉnh kích thước cửa sổ vừa với các components
        pack();
    }

    /*
     * Phương thức tạo sidebar (thanh menu điều hướng bên trái)
     * Chứa logo và các nút điều hướng đến các chức năng
     */
    private void createSidebar() {
        // Tạo panel tùy chỉnh cho sidebar với gradient giống màn hình đăng nhập
        sidebarPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Chuyển đổi sang Graphics2D để vẽ nâng cao
                Graphics2D g2d = (Graphics2D) g;

                // Bật chế độ render chất lượng cao
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                // Tạo gradient từ góc trên xuống góc dưới
                // Màu chuyển từ xanh dương (52, 152, 219) sang tím (155, 89, 182)
                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(52, 152, 219), // Góc trên: màu xanh dương
                        0, getHeight(), new Color(155, 89, 182) // Góc dưới: màu tím
                );

                // Áp dụng gradient vào brush vẽ
                g2d.setPaint(gradient);

                // Tô toàn bộ panel với gradient
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        // Sử dụng BoxLayout để xếp các components theo chiều dọc (trục Y)
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));

        // Đặt nền trong suốt để hiện gradient
        sidebarPanel.setOpaque(false);

        // Đặt kích thước sidebar: rộng 300px, cao 600px (tăng để nút hiển thị đủ text)
        sidebarPanel.setPreferredSize(new Dimension(300, 600));

        // Tạo khoảng trống xung quanh: trên-trái-dưới-phải = 20-10-20-10 pixels
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        // ===== TẠO PHẦN LOGO/TIÊU ĐỀ Ở ĐẦU SIDEBAR =====
        JPanel logoPanel = new JPanel();
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));
        logoPanel.setOpaque(false); // Nền trong suốt để hiện gradient
        logoPanel.setMaximumSize(new Dimension(300, 80)); // Giới hạn chiều cao 80px
        logoPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0)); // Khoảng cách dưới 30px

        // Tạo nhãn hiển thị "THƯ VIỆN"
        JLabel lblLogo = new JLabel("THƯ VIỆN");
        lblLogo.setIcon(ImageHelper.getBooksIcon(50, 50)); // Thêm icon sách 24x24px
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 28)); // Font chữ đậm, cỡ 22
        lblLogo.setForeground(Color.WHITE); // Màu chữ trắng
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT); // Căn giữa

        // Tạo nhãn phụ "Hệ Thống Quản Lý"
        JLabel lblSubtitle = new JLabel("Hệ Thống Quản Lý");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16)); // Font chữ thường, cỡ 12
        lblSubtitle.setForeground(new Color(189, 195, 199)); // Màu xám nhạt
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT); // Căn giữa

        // Thêm các components vào logoPanel
        logoPanel.add(lblLogo);
        logoPanel.add(Box.createRigidArea(new Dimension(0, 5))); // Khoảng cách 5px
        logoPanel.add(lblSubtitle);

        // Thêm logoPanel vào sidebar
        sidebarPanel.add(logoPanel);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Khoảng cách 10px

        // ===== TẠO CÁC NÚT ĐIỀU HƯỚNG =====
        // Mỗi nút được tạo với tên hiển thị, tên panel và icon tương ứng
        btnTrangChu = createNavButton("Trang Chủ", "TrangChu", ImageHelper.getHomePageIcon());
        btnQuanLySach = createNavButton("Quản lý Sách", "QuanLySach", ImageHelper.getBookIcon());
        btnQuanLyTheLoai = createNavButton("Quản lý Thể Loại", "QuanLyTheLoai", ImageHelper.getCategoryIcon());
        btnQuanLyDocGia = createNavButton("Quản lý Độc Giả", "QuanLyDocGia", ImageHelper.getReadersIcon());
        btnQuanLyMuonTra = createNavButton("Quản lý Mượn - Trả", "QuanLyMuonTra", ImageHelper.getBorrowIcon());
        btnThongKe = createNavButton("Thống Kê & Báo Cáo", "ThongKe", ImageHelper.getAnalyticsIcon());
        btnQuanLyNguoiDung = createNavButton("Quản lý Người Dùng", "QuanLyNguoiDung",
                ImageHelper.getUserManagementIcon());

        // Thêm các nút vào sidebar với khoảng cách 5px giữa mỗi nút
        sidebarPanel.add(btnTrangChu);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebarPanel.add(btnQuanLySach);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebarPanel.add(btnQuanLyTheLoai);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebarPanel.add(btnQuanLyDocGia);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebarPanel.add(btnQuanLyMuonTra);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebarPanel.add(btnThongKe);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebarPanel.add(btnQuanLyNguoiDung);

        // Glue: tạo vùng co giãn để đẩy các nút lên trên, phần còn lại ở dưới
        sidebarPanel.add(Box.createVerticalGlue());

        // ===== HIỂN THỊ PHIÊN BẢN Ở DƯỚI CÙNG =====
        JLabel lblVersion = new JLabel("v1.0");
        lblVersion.setFont(new Font("Segoe UI", Font.PLAIN, 10)); // Font nhỏ cỡ 10
        lblVersion.setForeground(new Color(127, 140, 141)); // Màu xám mờ
        lblVersion.setAlignmentX(Component.CENTER_ALIGNMENT); // Căn giữa
        sidebarPanel.add(lblVersion);
    }

    /*
     * Phương thức tạo một nút điều hướng trên sidebar
     * 
     * @param text - Văn bản hiển thị trên nút
     * 
     * @param panelName - Tên panel sẽ hiển thị khi click nút
     * 
     * @param icon - Icon hiển thị trên nút
     * 
     * @return JButton - Nút điều hướng đã được cấu hình
     */
    private JButton createNavButton(String text, String panelName, ImageIcon icon) {
        // Tạo nút tùy chỉnh với vẽ nền trong suốt
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                // Vẽ nền trong suốt
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Vẽ hình chữ nhật bo góc với màu nền
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                g2d.dispose();
                super.paintComponent(g);
            }
        };

        // ===== CẤU HÌNH GIAO DIỆN NÚT =====
        button.setIcon(icon); // Thêm icon tương ứng với chức năng
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14)); // Font Segoe UI, cỡ 14
        button.setForeground(Color.WHITE); // Màu chữ trắng
        button.setBackground(new Color(255, 255, 255, 30)); // Nền trắng trong suốt (alpha=30)
        button.setOpaque(false); // Cho phép nền trong suốt
        button.setContentAreaFilled(false); // Không tô nền mặc định - vẽ riêng trong paintComponent
        button.setFocusPainted(false); // Tắt viền khi focus
        button.setBorderPainted(false); // Tắt viền nút
        button.setHorizontalAlignment(SwingConstants.CENTER); // Căn text vào giữa
        button.setAlignmentX(Component.CENTER_ALIGNMENT); // Căn nút vào giữa sidebar
        button.setMaximumSize(new Dimension(280, 45)); // Kích thước tối đa vừa với sidebar 300px
        button.setPreferredSize(new Dimension(280, 45)); // Kích thước ưu tiên vừa với sidebar
        button.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Con trỏ hình bàn tay khi hover
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15)); // Padding: 10-15-10-15px

        // ===== HIỆU ỨNG HOVER (DI CHUỘT QUA NÚT) =====
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            // Khi chuột vào vùng nút
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                // Nếu nút không đang ở trạng thái active
                if (!button.getBackground().equals(new Color(255, 255, 255, 100))) {
                    // Đổi sang màu trắng mờ hơn (alpha=60)
                    button.setBackground(new Color(255, 255, 255, 60));
                    button.repaint(); // Vẽ lại nút
                }
            }

            // Khi chuột rời khỏi vùng nút
            public void mouseExited(java.awt.event.MouseEvent evt) {
                // Nếu nút không đang ở trạng thái active
                if (!button.getBackground().equals(new Color(255, 255, 255, 100))) {
                    // Trả về màu nền ban đầu (alpha=30)
                    button.setBackground(new Color(255, 255, 255, 30));
                    button.repaint(); // Vẽ lại nút
                }
            }
        });

        // ===== XỬ LÝ Sự KIỆN CLICK NÚT =====
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Hiển thị panel tương ứng với tên panel
                showPanel(panelName);

                // Đặt nút này ở trạng thái active (màu xanh sáng)
                setActiveButton(button);
            }
        });

        return button;
    }

    /*
     * Phương thức đặt trạng thái active cho một nút
     * Nút active sẽ có màu trắng mờ hơn, các nút khác về màu mặc định
     * 
     * @param activeButton - Nút cần đặt active
     */
    private void setActiveButton(JButton activeButton) {
        // Tạo mảng chứa tất cả các nút điều hướng
        JButton[] buttons = { btnTrangChu, btnQuanLySach, btnQuanLyTheLoai,
                btnQuanLyDocGia, btnQuanLyMuonTra, btnThongKe, btnQuanLyNguoiDung };

        // Duyệt qua tất cả các nút
        for (JButton btn : buttons) {
            if (btn != null) {
                // Reset về màu nền mặc định (trắng mờ, alpha=30)
                btn.setBackground(new Color(255, 255, 255, 30));
                btn.repaint(); // Vẽ lại nút
            }
        }

        // Đặt màu active (trắng đậm hơn, alpha=100) cho nút được chọn
        if (activeButton != null) {
            activeButton.setBackground(new Color(255, 255, 255, 100));
            activeButton.repaint(); // Vẽ lại nút
        }
    }

    /*
     * Phương thức tạo panel nội dung chính (bên phải)
     * Sử dụng CardLayout để chuyển đổi giữa các panel
     */
    private void createContentPanel() {
        // Khởi tạo CardLayout - cho phép hiển thị một panel tại một thời điểm
        cardLayout = new CardLayout();

        // Tạo panel nội dung với CardLayout
        contentPanel = new JPanel(cardLayout);

        // Màu nền xám nhạt hiện đại (236, 240, 241)
        contentPanel.setBackground(new Color(236, 240, 241));

        // ===== KHỞI TẠO TẤT CẢ CÁC PANEL CON =====
        panelTrangChu = new PanelTrangChu(nguoiDungHienTai); // Truyền thông tin người dùng
        panelQuanLySach = new PanelQuanLySach();
        panelQuanLyTheLoai = new PanelQuanLyTheLoai();
        panelQuanLyDocGia = new PanelQuanLyDocGia();
        panelQuanLyMuonTra = new PanelQuanLyMuonTra();
        panelThongKe = new PanelThongKe();
        panelQuanLyNguoiDung = new PanelQuanLyNguoiDung();

        // ===== THÊM CÁC PANEL VÀO CARDLAYOUT =====
        // Mỗi panel được gắn với một key (String) để sau này gọi hiển thị
        contentPanel.add(panelTrangChu, "TrangChu");
        contentPanel.add(panelQuanLySach, "QuanLySach");
        contentPanel.add(panelQuanLyTheLoai, "QuanLyTheLoai");
        contentPanel.add(panelQuanLyDocGia, "QuanLyDocGia");
        contentPanel.add(panelQuanLyMuonTra, "QuanLyMuonTra");
        contentPanel.add(panelThongKe, "ThongKe");
        contentPanel.add(panelQuanLyNguoiDung, "QuanLyNguoiDung");
    }

    /*
     * Phương thức hiển thị panel theo tên
     * 
     * @param panelName - Tên panel cần hiển thị (key trong CardLayout)
     */
    private void showPanel(String panelName) {
        // ===== TẢI LẠI DỮ LIỆU MỚI NHẤT KHI CHUYỂN PANEL =====
        // Đảm bảo mọi panel luôn hiển thị thông tin cập nhật khi người dùng điều hướng

        switch (panelName) {
            case "TrangChu":
                // Làm mới thống kê tổng quan
                if (panelTrangChu != null) panelTrangChu.refreshStatistics();
                break;
            case "QuanLySach":
                // Làm mới danh sách sách + ComboBox thể loại
                if (panelQuanLySach != null) panelQuanLySach.lamMoi();
                break;
            case "QuanLyTheLoai":
                // Làm mới danh sách thể loại
                if (panelQuanLyTheLoai != null) panelQuanLyTheLoai.lamMoi();
                break;
            case "QuanLyDocGia":
                // Làm mới danh sách độc giả
                if (panelQuanLyDocGia != null) panelQuanLyDocGia.lamMoi();
                break;
            case "QuanLyMuonTra":
                // Làm mới sách sẵn có, độc giả, phiếu đang mượn
                if (panelQuanLyMuonTra != null) panelQuanLyMuonTra.lamMoi();
                break;
            case "ThongKe":
                // Reset bảng thống kê (dữ liệu sẽ tải khi click báo cáo cụ thể)
                if (panelThongKe != null) panelThongKe.lamMoi();
                break;
            case "QuanLyNguoiDung":
                // Làm mới danh sách người dùng
                if (panelQuanLyNguoiDung != null) panelQuanLyNguoiDung.lamMoi();
                break;
        }

        // Sử dụng CardLayout để hiển thị panel tương ứng
        cardLayout.show(contentPanel, panelName);
    }

    /*
     * Phương thức tạo thanh menu trên cùng
     * Chứa các menu: Hệ Thống, Trợ Giúp
     */
    private void createMenuBar() {
        // Tạo thanh menu chính
        menuBar = new JMenuBar();

        // ===== MENU "HỆ THỐNG" =====
        menuHeThong = new JMenu("Hệ Thống");
        menuHeThong.setIcon(ImageHelper.getBooksIcon(16, 16)); // Icon sách 16x16px
        menuHeThong.setFont(new Font("Segoe UI", Font.PLAIN, 14)); // Font Segoe UI, cỡ 14

        // Mục menu "Đăng xuất"
        menuItemDangXuat = new JMenuItem("Đăng xuất");
        menuItemDangXuat.setIcon(ImageHelper.getBooksIcon(16, 16));
        menuItemDangXuat.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        // Thêm sự kiện click cho "Đăng xuất"
        menuItemDangXuat.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                menuItemDangXuatActionPerformed(evt);
            }
        });

        // Mục menu "Thoát chương trình"
        menuItemThoat = new JMenuItem("Thoát chương trình");
        menuItemThoat.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        // Thêm sự kiện click cho "Thoát"
        menuItemThoat.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                menuItemThoatActionPerformed(evt);
            }
        });

        // Thêm các mục vào menu "Hệ Thống"
        menuHeThong.add(menuItemDangXuat);
        menuHeThong.add(new JSeparator()); // Đường phân cách
        menuHeThong.add(menuItemThoat);

        // ===== MENU "TRỢ GIÚP" =====
        menuTroGiup = new JMenu("Trợ Giúp");
        menuTroGiup.setIcon(ImageHelper.getBooksIcon(16, 16));
        menuTroGiup.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Mục menu "Giới thiệu"
        menuItemGioiThieu = new JMenuItem("Giới thiệu");
        menuItemGioiThieu.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        menuTroGiup.add(menuItemGioiThieu);

        // Thêm các menu vào thanh menu chính
        menuBar.add(menuHeThong);
        menuBar.add(menuTroGiup);
    }

    /*
     * Phương thức phân quyền truy cập dựa trên vai trò người dùng
     * Chỉ Admin mới được phép truy cập "Quản lý Người Dùng"
     */
    private void phanQuyen() {
        // Kiểm tra nếu vai trò KHÔNG PHẢI là "ADMIN"
        if (!"ADMIN".equals(nguoiDungHienTai.getVaiTro())) {
            // Vô hiệu hóa nút "Quản lý Người Dùng"
            btnQuanLyNguoiDung.setEnabled(false);

            // Hiển thị tooltip khi di chuột qua
            btnQuanLyNguoiDung.setToolTipText("Chức năng này chỉ dành cho Admin");

            // Đổi màu chữ sang xám mờ để người dùng biết nút bị vô hiệu hóa
            btnQuanLyNguoiDung.setForeground(new Color(127, 140, 141));
        }
    }

    /*
     * Xử lý sự kiện khi click "Đăng xuất"
     * Hiển thị hộp thoại xác nhận, nếu đồng ý thì đóng cửa sổ này và mở lại màn
     * hình đăng nhập
     * 
     * @param evt - Sự kiện ActionEvent
     */
    private void menuItemDangXuatActionPerformed(ActionEvent evt) {
        // Hiển thị hộp thoại xác nhận với 2 nút Yes/No
        int choice = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn đăng xuất?", "Xác nhận",
                JOptionPane.YES_NO_OPTION);

        // Nếu người dùng chọn "YES"
        if (choice == JOptionPane.YES_OPTION) {
            // Đóng cửa sổ hiện tại (GiaoDienChinh)
            this.dispose();

            // Mở lại cửa sổ đăng nhập
            new GiaoDienDangNhap().setVisible(true);
        }
    }

    /*
     * Xử lý sự kiện khi click "Thoát chương trình"
     * Hiển thị hộp thoại xác nhận, nếu đồng ý thì thoát hoàn toàn khỏi ứng dụng
     * 
     * @param evt - Sự kiện ActionEvent
     */
    private void menuItemThoatActionPerformed(ActionEvent evt) {
        // Hiển thị hộp thoại xác nhận với 2 nút Yes/No
        int choice = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn thoát chương trình?", "Xác nhận",
                JOptionPane.YES_NO_OPTION);

        // Nếu người dùng chọn "YES"
        if (choice == JOptionPane.YES_OPTION) {
            // Thoát hoàn toàn khỏi ứng dụng (đóng JVM)
            System.exit(0);
        }
    }
}
