package doan.qlthuvien.view;

// Import các lớp DAO (Data Access Object) để truy xuất cơ sở dữ liệu
import doan.qlthuvien.dao.NguoiDungDAO; // DAO để thao tác với bảng người dùng

// Import model để lưu trữ dữ liệu
import doan.qlthuvien.model.NguoiDung; // Model người dùng chứa thông tin đăng nhập

// Import các lớp tiện ích (utility)
import doan.qlthuvien.util.ImageHelper; // Hỗ trợ hiển thị hình ảnh/icon
import doan.qlthuvien.util.TrinhBaoMat; // Hỗ trợ mã hóa mật khẩu (hash password)
import doan.qlthuvien.util.UIHelper; // Hỗ trợ hiển thị thông báo, dialog

// Import các lớp Swing để tạo giao diện
import javax.swing.*; // Thư viện Swing cho các component giao diện
import javax.swing.border.AbstractBorder; // Lớp trừu tượng để tạo border tùy chỉnh
import javax.swing.border.EmptyBorder; // Border trong suốt để tạo padding

// Import các lớp AWT để quản lý layout và đồ họa
import java.awt.*; // Thư viện AWT cho layout, màu sắc
import java.awt.event.KeyAdapter; // Lớp adapter để lắng nghe sự kiện bàn phím
import java.awt.event.KeyEvent; // Sự kiện bàn phím (nhấn phím)
import java.awt.geom.RoundRectangle2D; // Hình chữ nhật bo góc 2D

/*
 * Lớp GiaoDienDangNhap - Giao diện đăng nhập hiện đại
 * Sử dụng thiết kế card với nền gradient và hiệu ứng bo góc
 */
public class GiaoDienDangNhap extends JFrame {
        // ========== KHAI BÁO CÁC BIẾN THÀNH VIÊN ==========

        // DAO để truy vấn và kiểm tra thông tin đăng nhập từ database
        private NguoiDungDAO nguoiDungDAO;

        // ===== CÁC COMPONENTS GIAO DIỆN ĐĂNG NHẬP =====
        private JTextField txtTenNguoiDung; // Ô nhập tên đăng nhập
        private JPasswordField txtMatKhau; // Ô nhập mật khẩu (hiển thị ký tự ẩn)
        private JButton btnDangNhap; // Nút bấm "Đăng nhập"
        private JButton btnThoat; // Nút bấm "Thoát"

        /*
         * CONSTRUCTOR - Khởi tạo giao diện đăng nhập
         */
        public GiaoDienDangNhap() {
                // Khởi tạo đối tượng DAO để thao tác với database
                nguoiDungDAO = new NguoiDungDAO();

                // Khởi tạo tất cả các components giao diện
                initComponents();

                // Hiển thị cửa sổ ở giữa màn hình
                setLocationRelativeTo(null);

                // Đóng ứng dụng khi đóng cửa sổ
                setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

                // Thêm sự kiện nhấn phím Enter để đăng nhập
                addEnterKeyListener();
        }

        /*
         * Phương thức khởi tạo tất cả các components giao diện
         */
        private void initComponents() {
                // Đặt tiêu đề cửa sổ
                setTitle("Đăng Nhập - Hệ Thống Quản Lý Thư Viện");

                // Đặt kích thước cửa sổ: rộng 900px, cao 600px
                setSize(900, 600);

                // Không cho phép thay đổi kích thước cửa sổ
                setResizable(true);

                // ===== TẠO PANEL CHÍNH VỚI NỀN GRADIENT =====
                // Tạo panel tùy chỉnh với phương thức vẽ nền gradient
                JPanel mainPanel = new JPanel() {
                        /*
                         * Ghi đè phương thức vẽ để tạo nền gradient đẹp mắt
                         */
                        @Override
                        protected void paintComponent(Graphics g) {
                                super.paintComponent(g);
                                // Chuyển đổi sang Graphics2D để vẽ nâng cao
                                Graphics2D g2d = (Graphics2D) g;

                                // Bật chế độ render chất lượng cao
                                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                                // Tạo gradient từ góc trên-trái đến góc dưới-phải
                                // Màu chuyển từ xanh dương (52, 152, 219) sang tím (155, 89, 182)
                                GradientPaint gradient = new GradientPaint(
                                                0, 0, new Color(52, 152, 219), // Góc trên-trái: màu xanh dương
                                                getWidth(), getHeight(), new Color(155, 89, 182) // Góc dưới-phải: màu
                                                                                                 // tím
                                );

                                // Áp dụng gradient vào brush vẽ
                                g2d.setPaint(gradient);

                                // Tô toàn bộ panel với gradient
                                g2d.fillRect(0, 0, getWidth(), getHeight());
                        }
                };

                // Sử dụng GridBagLayout để căn giữa login card
                mainPanel.setLayout(new GridBagLayout());

                // Tạo card đăng nhập (khung trắng bo góc ở giữa)
                JPanel loginCard = createLoginCard();

                // Thêm card vào panel chính (tự động căn giữa nhờ GridBagLayout)
                mainPanel.add(loginCard);

                // Đặt mainPanel làm nội dung chính của JFrame
                setContentPane(mainPanel);
        }

        /*
         * Phương thức tạo card đăng nhập (khung trắng bo góc chứa form đăng nhập)
         * 
         * @return JPanel - Card đăng nhập đã được thiết kế
         */
        private JPanel createLoginCard() {
                // Tạo panel tùy chỉnh với hiệu ứng bo góc và bóng đổ
                JPanel card = new JPanel() {
                        /*
                         * Ghi đè phương thức vẽ để tạo card bo góc với bóng đổ
                         */
                        @Override
                        protected void paintComponent(Graphics g) {
                                super.paintComponent(g);
                                Graphics2D g2d = (Graphics2D) g;

                                // Bật khử răng cưa (antialiasing) để bo góc mượt mà
                                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                                RenderingHints.VALUE_ANTIALIAS_ON);

                                // Vẽ bóng đổ: hình chữ nhật đen mờ (alpha=30) lệch 5px
                                g2d.setColor(new Color(0, 0, 0, 30));
                                g2d.fill(new RoundRectangle2D.Float(5, 5, getWidth() - 5, getHeight() - 5, 20, 20));

                                // Vẽ card chính: hình chữ nhật trắng bo góc bán kính 20px
                                g2d.setColor(Color.WHITE);
                                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 10, getHeight() - 10, 20, 20));
                        }
                };

                // Đặt nền trong suốt để hiện gradient phía sau
                card.setOpaque(false);

                // Đặt kích thước card: rộng 420px, cao 480px
                card.setPreferredSize(new Dimension(420, 480));

                // Sử dụng BoxLayout để xếp các components theo chiều dọc
                card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

                // Tạo padding xung quanh card: 40px từ mọi phía
                card.setBorder(new EmptyBorder(40, 40, 40, 40));

                // ===== PHẦN LOGO VÀ TIÊU ĐỀ =====
                // Panel chứa icon, tên hệ thống và mô tả
                JPanel logoPanel = new JPanel();
                logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));
                logoPanel.setOpaque(false); // Nền trong suốt
                logoPanel.setMaximumSize(new Dimension(340, 120));

                // Icon sách (64x64 pixels)
                JLabel iconLabel = new JLabel(ImageHelper.getBooksIcon(64, 64));
                iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT); // Căn giữa

                // Tiêu đề chính "HỆ THỐNG QUẢN LÝ THƯ VIỆN"
                JLabel lblTitle = new JLabel("HỆ THỐNG QUẢN LÝ THƯ VIỆN");
                lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20)); // Font đậm cỡ 20
                lblTitle.setForeground(new Color(44, 62, 80)); // Màu xanh đậm
                lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

                // Phụ đề "Đăng nhập để tiếp tục"
                JLabel lblSubtitle = new JLabel("Đăng nhập để tiếp tục");
                lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13)); // Font thường cỡ 13
                lblSubtitle.setForeground(new Color(127, 140, 141)); // Màu xám
                lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

                // Thêm các components vào logoPanel với khoảng cách
                logoPanel.add(iconLabel);
                logoPanel.add(Box.createRigidArea(new Dimension(0, 15))); // Khoảng cách 15px
                logoPanel.add(lblTitle);
                logoPanel.add(Box.createRigidArea(new Dimension(0, 5))); // Khoảng cách 5px
                logoPanel.add(lblSubtitle);

                // Thêm logoPanel vào card
                card.add(logoPanel);
                card.add(Box.createRigidArea(new Dimension(0, 35))); // Khoảng cách 35px

                // ===== Ô NHẬP TÊN ĐĂNG NHẬP =====
                txtTenNguoiDung = createUsernameField();
                card.add(createLabeledFieldPanel("Tên đăng nhập :", txtTenNguoiDung, ImageHelper.getUserIcon()));
                card.add(Box.createRigidArea(new Dimension(0, 15))); // Khoảng cách 15px

                // ===== Ô NHẬP MẬT KHẨU =====
                txtMatKhau = createPasswordField();
                card.add(createLabeledFieldPanel("Mật khẩu :", txtMatKhau, ImageHelper.getPasswordIcon()));
                card.add(Box.createRigidArea(new Dimension(0, 30))); // Khoảng cách 30px

                // ===== NÚT ĐĂNG NHẬP =====
                // Tạo nút màu xanh với chữ trắng
                btnDangNhap = createStyledButton("ĐĂNG NHẬP", new Color(52, 152, 219), Color.WHITE);
                btnDangNhap.addActionListener(evt -> performLogin()); // Gắn sự kiện click
                card.add(btnDangNhap);
                card.add(Box.createRigidArea(new Dimension(0, 12))); // Khoảng cách 12px

                // ===== NÚT THOÁT =====
                // Tạo nút màu xám với chữ đen
                btnThoat = createStyledButton("THOÁT", new Color(189, 195, 199), new Color(44, 62, 80));
                btnThoat.addActionListener(evt -> exitApplication()); // Gắn sự kiện click
                card.add(btnThoat);

                // Tạo vùng co giãn để đẩy footer xuống dưới cùng
                card.add(Box.createVerticalGlue());

                // ===== FOOTER - THÔNG TIN BẢN QUYỀN =====
                JLabel lblFooter = new JLabel("© 2024 Library Management System v1.0");
                lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 10)); // Font nhỏ cỡ 10
                lblFooter.setForeground(new Color(149, 165, 166)); // Màu xám nhạt
                lblFooter.setAlignmentX(Component.CENTER_ALIGNMENT);
                card.add(lblFooter);

                return card;
        }

        /**
         * Phương thức tạo ô nhập tên người dùng
         * 
         * @return JTextField - Ô nhập username đã được thiết kế
         */
        private JTextField createUsernameField() {
                JTextField field = new JTextField();

                // Cấu hình giao diện
                field.setFont(new Font("Segoe UI", Font.PLAIN, 15)); // Font Segoe UI cỡ 15
                field.setBackground(new Color(250, 250, 250)); // Nền xám nhạt

                // Tạo border bo góc với padding bên trong
                field.setBorder(BorderFactory.createCompoundBorder(
                                new RoundedBorder(new Color(220, 220, 220), 1, 8), // Viền xám, dày 1px, bo góc 8px
                                new EmptyBorder(12, 20, 12, 20))); // Padding: 12px trên/dưới, 20px trái/phải

                return field;
        }

        /*
         * Phương thức tạo ô nhập mật khẩu
         * 
         * @return JPasswordField - Ô nhập mật khẩu đã được thiết kế
         */
        /*
         * Phương thức tạo ô nhập mật khẩu
         * 
         * @return JPasswordField - Ô nhập mật khẩu đã được thiết kế
         */
        private JPasswordField createPasswordField() {
                JPasswordField field = new JPasswordField();

                // Cấu hình giao diện
                field.setFont(new Font("Segoe UI", Font.PLAIN, 15)); // Font Segoe UI cỡ 15
                field.setBackground(new Color(250, 250, 250)); // Nền xám nhạt

                // Tạo border bo góc với padding bên trong
                field.setBorder(BorderFactory.createCompoundBorder(
                                new RoundedBorder(new Color(220, 220, 220), 1, 8), // Viền xám, dày 1px, bo góc 8px
                                new EmptyBorder(12, 20, 12, 20)));

                // Đặt ký tự ẩn mật khẩu hiển thị bằng dấu chấm tròn ●
                field.setEchoChar('●');

                return field;
        }

        /*
         * Phương thức tạo panel chứa nhãn và ô nhập liệu
         * 
         * @param labelText - Văn bản hiển thị trên nhãn (ví dụ: "Tên đăng nhập :")
         * 
         * @param field - Component ô nhập (JTextField hoặc JPasswordField)
         * 
         * @param icon - Icon hiển thị bên cạnh label
         * 
         * @return JPanel - Panel chứa nhãn và field xếp hàng ngang
         */
        private JPanel createLabeledFieldPanel(String labelText, JComponent field, ImageIcon icon) {
                JPanel panel = new JPanel();

                // Xếp nhãn và field theo hàng ngang, căn trái
                panel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

                // Nền trong suốt để hiện nền card bên dưới
                panel.setOpaque(false);

                // Đặt kích thước cố định
                panel.setMaximumSize(new Dimension(340, 50));
                panel.setPreferredSize(new Dimension(340, 50));

                // Tạo nhãn với icon
                JLabel label = new JLabel(labelText, icon, SwingConstants.LEFT);
                label.setFont(new Font("Segoe UI", Font.BOLD, 13)); // Font đậm cỡ 13
                label.setForeground(new Color(52, 73, 94)); // Màu xanh đen
                label.setPreferredSize(new Dimension(140, 50)); // Chiều rộng 140px
                label.setVerticalAlignment(SwingConstants.CENTER); // Căn giữa theo chiều dọc
                label.setIconTextGap(8); // Khoảng cách 8px giữa icon và text

                // Đặt kích thước cho ô nhập
                field.setPreferredSize(new Dimension(200, 50)); // Chiều rộng 200px
                field.setMaximumSize(new Dimension(200, 50));

                // Thêm nhãn và field vào panel
                panel.add(label);
                panel.add(field);

                return panel;
        }

        /*
         * Phương thức tạo nút bấm có kiểu dáng tùy chỉnh
         * 
         * @param text - Văn bản hiển thị trên nút
         * 
         * @param bgColor - Màu nền của nút
         * 
         * @param fgColor - Màu chữ trên nút
         * 
         * @return JButton - Nút bấm đã được thiết kế
         */
        private JButton createStyledButton(String text, Color bgColor, Color fgColor) {
                JButton button = new JButton(text);

                // Cấu hình giao diện nút
                button.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Font đậm cỡ 14
                button.setForeground(fgColor); // Màu chữ
                button.setBackground(bgColor); // Màu nền
                button.setFocusPainted(false); // Tắt viền khi focus
                button.setBorderPainted(false); // Tắt viền nút
                button.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Con trỏ hình bàn tay

                // Đặt kích thước nút
                button.setMaximumSize(new Dimension(340, 48));
                button.setPreferredSize(new Dimension(340, 48));
                button.setAlignmentX(Component.CENTER_ALIGNMENT); // Căn giữa

                // ===== HIỆU ỨNG HOVER =====
                // Màu tối hơn khi hover (di chuột qua)
                Color hoverColor = bgColor.darker();
                button.addMouseListener(new java.awt.event.MouseAdapter() {
                        // Khi chuột vào vùng nút
                        public void mouseEntered(java.awt.event.MouseEvent evt) {
                                button.setBackground(hoverColor); // Đổi sang màu tối hơn
                        }

                        // Khi chuột rời khỏi vùng nút
                        public void mouseExited(java.awt.event.MouseEvent evt) {
                                button.setBackground(bgColor); // Trả về màu ban đầu
                        }
                });

                return button;
        }

        /*
         * Phương thức thêm bộ lắng nghe sự kiện phím Enter
         * Cho phép người dùng nhấn Enter để đăng nhập thay vì click nút
         */
        private void addEnterKeyListener() {
                // Tạo KeyAdapter để lắng nghe sự kiện phím
                KeyAdapter enterKeyListener = new KeyAdapter() {
                        @Override
                        public void keyPressed(KeyEvent e) {
                                // Nếu phím được nhấn là Enter
                                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                                        // Thực hiện đăng nhập
                                        performLogin();
                                }
                        }
                };

                // Gắn bộ lắng nghe vào cả 2 ô nhập
                txtTenNguoiDung.addKeyListener(enterKeyListener);
                txtMatKhau.addKeyListener(enterKeyListener);
        }

        /*
         * Phương thức thực hiện đăng nhập
         * Kiểm tra thông tin đăng nhập và chuyển sang giao diện chính nếu thành công
         */
        private void performLogin() {
                // Lấy tên người dùng từ ô nhập và loại bỏ khoảng trắng thừa
                String username = txtTenNguoiDung.getText().trim();

                // ===== KIỂM TRA VÀ LOẠI Bỏ PLACEHOLDER (nếu có) =====
                // Nếu có dùng placeholder effect, cần kiểm tra và loại bỏ
                if (username.equals("Nhập tên người dùng...")) {
                        username = "";
                }

                // Lấy mật khẩu từ JPasswordField (char[] chuyển sang String)
                String password = new String(txtMatKhau.getPassword());

                // ===== KIỂM TRA DỮ LIỆU NHẬP =====
                // Kiểm tra tên người dùng không được để trống
                if (username.isEmpty()) {
                        UIHelper.showError(this, "Tên người dùng không được để trống.");
                        txtTenNguoiDung.requestFocus(); // Focus vào ô tên đăng nhập
                        return; // Thoát khỏi phương thức
                }

                // Kiểm tra mật khẩu không được để trống
                if (password.isEmpty()) {
                        UIHelper.showError(this, "Mật khẩu không được để trống.");
                        txtMatKhau.requestFocus(); // Focus vào ô mật khẩu
                        return; // Thoát khỏi phương thức
                }

                // ===== MÃ HÓA MẬT KHẨU =====
                // Sử dụng thuật toán hash (ví dụ: SHA-256, BCrypt) để bảo mật
                String hashedPassword = TrinhBaoMat.hashPassword(password);

                // ===== KIỂM TRA ĐĂNG NHẬP VỚI DATABASE =====
                // Gọi DAO để kiểm tra username và hashed password
                NguoiDung user = nguoiDungDAO.checkLogin(username, hashedPassword);

                if (user != null) {
                        // ===== ĐĂNG NHẬP THÀNH CÔNG =====
                        // Đóng cửa sổ đăng nhập
                        this.dispose();

                        // Mở giao diện chính với thông tin người dùng
                        SwingUtilities.invokeLater(() -> {
                                new GiaoDienChinh(user).setVisible(true);
                        });
                } else {
                        // ===== ĐĂNG NHẬP THẤT BẠI =====
                        // Hiển thị thông báo lỗi
                        UIHelper.showError(this, "Tên người dùng hoặc mật khẩu không chính xác.");

                        // Xóa mật khẩu đã nhập
                        txtMatKhau.setText("");

                        // Focus vào ô tên đăng nhập để nhập lại
                        txtTenNguoiDung.requestFocus();
                }
        }

        /*
         * Phương thức thoát ứng dụng
         * Hiển thị hộp thoại xác nhận trước khi thoát
         */
        private void exitApplication() {
                // Hiển thị hộp thoại xác nhận với 2 nút Yes/No
                int choice = UIHelper.showConfirmation(this, "Bạn có chắc chắn muốn thoát chương trình?");

                // Nếu người dùng chọn "YES"
                if (choice == JOptionPane.YES_OPTION) {
                        // Thoát hoàn toàn khỏi ứng dụng (đóng JVM)
                        System.exit(0);
                }
        }

        /*
         * Lớp RoundedBorder - Tạo border tùy chỉnh với góc bo tròn
         * Kế thừa từ AbstractBorder để tạo border riêng
         */
        private static class RoundedBorder extends AbstractBorder {
                // ===== CÁC THUỘC TÍNH CỦA BORDER =====
                private Color color; // Màu của viền
                private int thickness; // Độ dày của viền (pixels)
                private int radius; // Bán kính bo góc (pixels)

                /*
                 * Constructor khởi tạo border bo góc
                 * 
                 * @param color - Màu viền
                 * 
                 * @param thickness - Độ dày viền
                 * 
                 * @param radius - Bán kính bo góc
                 */
                public RoundedBorder(Color color, int thickness, int radius) {
                        this.color = color;
                        this.thickness = thickness;
                        this.radius = radius;
                }

                /*
                 * Ghi đè phương thức vẽ border
                 * Vẽ hình chữ nhật bo góc xung quanh component
                 */
                @Override
                public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                        // Chuyển đổi sang Graphics2D để vẽ nâng cao
                        Graphics2D g2d = (Graphics2D) g.create();

                        // Bật khử răng cưa (antialiasing) để viền mượt mà
                        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                        // Đặt màu vẽ
                        g2d.setColor(color);

                        // Đặt độ dày nét vẽ
                        g2d.setStroke(new BasicStroke(thickness));

                        // Vẽ hình chữ nhật bo góc
                        g2d.drawRoundRect(x, y, width - 1, height - 1, radius, radius);

                        // Giải phóng tài nguyên Graphics
                        g2d.dispose();
                }

                /*
                 * Trả về khoảng cách từ viền đến nội dung (insets)
                 * 
                 * @return Insets - Khoảng cách từ viền (bằng độ dày viền)
                 */
                @Override
                public Insets getBorderInsets(Component c) {
                        return new Insets(thickness, thickness, thickness, thickness);
                }

                /*
                 * Đặt giá trị insets vào đối tượng Insets đã có
                 * 
                 * @return Insets - Khoảng cách từ viền
                 */
                @Override
                public Insets getBorderInsets(Component c, Insets insets) {
                        insets.left = insets.right = insets.top = insets.bottom = thickness;
                        return insets;
                }
        }

        /*
         * Phương thức main - Điểm khởi đầu của chương trình
         * Sử dụng để chạy thử giao diện đăng nhập
         */
        public static void main(String[] args) {
                try {
                        // Đặt giao diện theo hệ điều hành (Windows, Mac, Linux)
                        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception e) {
                        // In lỗi nếu không đặt được Look and Feel
                        e.printStackTrace();
                }

                // Tạo và hiển thị giao diện đăng nhập trên EDT (Event Dispatch Thread)
                SwingUtilities.invokeLater(() -> {
                        new GiaoDienDangNhap().setVisible(true);
                });
        }
}