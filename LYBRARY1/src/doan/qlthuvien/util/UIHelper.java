 package doan.qlthuvien.util;

// Import các lớp Swing và AWT
import javax.swing.*; // Các component Swing
import javax.swing.border.EmptyBorder; // Border trống
import javax.swing.table.DefaultTableCellRenderer; // Renderer cho cell trong table
import javax.swing.table.JTableHeader; // Header của JTable
import java.awt.*; // Các lớp AWT (Color, Font...)
import java.awt.event.FocusAdapter; // Adapter xử lý sự kiện focus
import java.awt.event.FocusEvent; // Event focus
import java.io.PrintWriter; // Để in stack trace
import java.io.StringWriter; // Để chuyển Exception thành String

/*
 * Lớp UIHelper - Tiện ích tạo các UI component hiện đại và nhất quán
 * Cung cấp:
 * - Bảng màu và font chuẩn cho toàn ứng dụng
 * - Các phương thức tạo button, field, label, table...
 * - Các phương thức validation
 * - Các phương thức hiển thị dialog thông báo
 */
public class UIHelper {

    // ========== BẢNG MÀU HIỆN ĐẠI ==========
    public static final Color PRIMARY_COLOR = new Color(52, 152, 219); // Xanh dương chính
    public static final Color SUCCESS_COLOR = new Color(46, 204, 113); // Xanh lá (thành công)
    public static final Color DANGER_COLOR = new Color(231, 76, 60); // Đỏ (nguy hiểm/lỗi)
    public static final Color WARNING_COLOR = new Color(241, 196, 15); // Vàng (cảnh báo)
    public static final Color INFO_COLOR = new Color(155, 89, 182); // Tím (thông tin)
    public static final Color DARK_COLOR = new Color(44, 62, 80); // Xám đen (text)
    public static final Color LIGHT_COLOR = new Color(236, 240, 241); // Xám sáng (background)
    public static final Color BORDER_COLOR = new Color(220, 220, 220); // Xám viền

    // ========== MÀU CHO BẢNG (TABLE) ==========
    public static final Color TABLE_ROW_EVEN = Color.WHITE; // Dòng chẵn: trắng
    public static final Color TABLE_ROW_ODD = new Color(249, 249, 249); // Dòng lẻ: xám nhạt
    public static final Color TABLE_HEADER_BG = new Color(52, 73, 94); // Background header
    public static final Color TABLE_HEADER_FG = Color.WHITE; // Text header
    public static final Color TABLE_SELECTION_BG = new Color(52, 152, 219, 50); // Background khi chọn (alpha=50)

    // ========== FONT CỦA ỨNG DỤNG ==========
    public static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 18); // Font tiêu đề lớn
    public static final Font SUBHEADER_FONT = new Font("Segoe UI", Font.BOLD, 14); // Font tiêu đề phụ
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14); // Font nội dung
    public static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 12); // Font nhỏ

    /*
     * Phương thức tạo button hiện đại với màu nền tùy chỉnh
     * 
     * @param text - Text hiển thị trên button
     * 
     * @param bgColor - Màu nền của button
     * 
     * @return JButton - Button đã được style
     */
    public static JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(BODY_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false); // Không vẽ focus border
        button.setBorderPainted(false); // Không vẽ border mặc định
        button.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Con trỏ tay khi hover
        button.setPreferredSize(new Dimension(120, 40));
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15)); // Padding

        // ===== HIỆU ỨNG HOVER =====
        // Màu tối hơn khi di chuột vào
        Color hoverColor = bgColor.darker();
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    /*
     * Phương thức tạo button hiện đại với màu nền và icon tùy chỉnh
     * 
     * @param text - Text hiển thị trên button
     * 
     * @param bgColor - Màu nền của button
     * 
     * @param icon - Icon hiển thị trên button (có thể null nếu chỉ muốn text)
     * 
     * @return JButton - Button đã được style với icon
     */
    public static JButton createStyledButton(String text, Color bgColor, ImageIcon icon) {
        JButton button = new JButton(text, icon);
        button.setFont(BODY_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false); // Không vẽ focus border
        button.setBorderPainted(false); // Không vẽ border mặc định
        button.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Con trỏ tay khi hover
        button.setPreferredSize(new Dimension(120, 40));
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15)); // Padding

        // Đặt vị trí icon trước text
        button.setHorizontalTextPosition(SwingConstants.RIGHT);
        button.setIconTextGap(8); // Khoảng cách giữa icon và text: 8px

        // ===== HIỆU ỨNG HOVER =====
        // Màu tối hơn khi di chuột vào
        Color hoverColor = bgColor.darker();
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    /*
     * Phương thức tạo ô tìm kiếm hiện đại với placeholder
     * 
     * @param placeholder - Text gợi ý hiển thị khi ô trống
     * 
     * @return JTextField - Ô tìm kiếm đã được style
     */
    public static JTextField createSearchField(String placeholder) {
        JTextField searchField = new JTextField();
        searchField.setFont(BODY_FONT);
        searchField.setPreferredSize(new Dimension(250, 35));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));

        // ===== THIẾT LẬP PLACEHOLDER =====
        searchField.setForeground(Color.GRAY);
        searchField.setText(placeholder);

        // ===== XỬ LÝ SỰ KIỆN FOCUS =====
        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                // Khi focus vào: xóa placeholder
                if (searchField.getText().equals(placeholder)) {
                    searchField.setText("");
                    searchField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                // Khi mất focus: hiện lại placeholder nếu trống
                if (searchField.getText().isEmpty()) {
                    searchField.setForeground(Color.GRAY);
                    searchField.setText(placeholder);
                }
            }
        });

        return searchField;
    }

    /*
     * Phương thức style một JTable với giao diện hiện đại
     * 
     * @param table - JTable cần style
     */
    public static void styleTable(JTable table) {
        table.setFont(BODY_FONT);
        table.setRowHeight(35); // Chiều cao mỗi dòng: 35px
        table.setShowGrid(true); // Hiển thị lưới
        table.setGridColor(BORDER_COLOR); // Màu lưới
        table.setSelectionBackground(TABLE_SELECTION_BG); // Màu nền khi chọn
        table.setSelectionForeground(Color.BLACK); // Màu chữ khi chọn
        table.setIntercellSpacing(new Dimension(0, 0)); // Khoảng cách cell

        // ===== STYLE HEADER =====
        JTableHeader header = table.getTableHeader();
        header.setFont(SUBHEADER_FONT);
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(Color.BLACK); // Màu chữ header: đen (dễ đọc hơn)
        header.setPreferredSize(new Dimension(header.getWidth(), 40));
        header.setBorder(BorderFactory.createLineBorder(TABLE_HEADER_BG));

        // ===== MÀU DÒNG XEN KẼ (ALTERNATING ROWS) =====
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    // Dòng chẵn: trắng, dòng lẻ: xám nhạt
                    c.setBackground(row % 2 == 0 ? TABLE_ROW_EVEN : TABLE_ROW_ODD);
                    c.setForeground(Color.BLACK); // Màu chữ: đen
                }

                setBorder(new EmptyBorder(5, 10, 5, 10)); // Padding cho cell
                return c;
            }
        });
    }

    /*
     * Phương thức tạo badge trạng thái (label nhỏ có màu nền)
     * 
     * @param text - Text hiển thị trong badge
     * 
     * @param bgColor - Màu nền badge
     * 
     * @return JLabel - Badge đã được style
     */
    public static JLabel createBadge(String text, Color bgColor) {
        JLabel badge = new JLabel(text);
        badge.setFont(SMALL_FONT);
        badge.setForeground(Color.WHITE);
        badge.setBackground(bgColor);
        badge.setOpaque(true); // Bắt buộc để hiển thị màu nền
        badge.setHorizontalAlignment(SwingConstants.CENTER);
        badge.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        return badge;
    }

    /*
     * Phương thức tạo panel hiện đại với tiêu đề
     * 
     * @param title - Tiêu đề của panel
     * 
     * @return JPanel - Panel đã được style với titled border
     */
    public static JPanel createTitledPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR, 1),
                        title,
                        0, // TitleJustification: DEFAULT
                        0, // TitlePosition: DEFAULT
                        SUBHEADER_FONT,
                        DARK_COLOR),
                new EmptyBorder(10, 10, 10, 10))); // Padding bên trong
        return panel;
    }

    /*
     * Phương thức hiển thị thông báo thành công
     * 
     * @param parent - Component cha (để định vị dialog)
     * 
     * @param message - Thông điệp hiển thị
     */
    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(
                parent,
                message,
                "✓ Thành Công",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /*
     * Phương thức hiển thị thông báo lỗi với chi tiết Exception
     * 
     * @param parent - Component cha
     * 
     * @param message - Thông điệp lỗi
     * 
     * @param e - Exception (hoặc null nếu chỉ hiển thị message)
     */
    public static void showError(Component parent, String message, Exception e) {
        String errorDetails = message;
        if (e != null) {
            // Chuyển stack trace của Exception thành String
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            errorDetails += "\n\nChi tiết lỗi:\n" + e.getMessage();
        }

        JOptionPane.showMessageDialog(
                parent,
                errorDetails,
                "✖ Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

    /*
     * Phương thức hiển thị thông báo lỗi đơn giản (không có Exception)
     * 
     * @param parent - Component cha
     * 
     * @param message - Thông điệp lỗi
     */
    public static void showError(Component parent, String message) {
        showError(parent, message, null);
    }

    /*
     * Phương thức hiển thị dialog xác nhận (Yes/No)
     * 
     * @param parent - Component cha
     * 
     * @param message - Câu hỏi xác nhận
     * 
     * @return int - JOptionPane.YES_OPTION (0) hoặc JOptionPane.NO_OPTION (1)
     */
    public static int showConfirmation(Component parent, String message) {
        return JOptionPane.showConfirmDialog(
                parent,
                message,
                "Xác Nhận",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
    }

    /*
     * Phương thức hiển thị cảnh báo
     * 
     * @param parent - Component cha
     * 
     * @param message - Thông điệp cảnh báo
     */
    public static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(
                parent,
                message,
                "⚠ Cảnh Báo",
                JOptionPane.WARNING_MESSAGE);
    }

    /*
     * Phương thức kiểm tra field không được để trống
     * 
     * @param field - JTextField cần kiểm tra
     * 
     * @param fieldName - Tên field (để hiển thị lỗi)
     * 
     * @return boolean - true nếu hợp lệ, false nếu trống
     */
    public static boolean validateRequired(JTextField field, String fieldName) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            // Đổi border thành màu đỏ để báo lỗi
            field.setBorder(BorderFactory.createLineBorder(DANGER_COLOR, 2));
            field.requestFocus();
            return false;
        } else {
            // Đổi border về màu bình thường
            field.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
            return true;
        }
    }

    /*
     * Phương thức kiểm tra định dạng email
     * 
     * @param field - JTextField chứa email
     * 
     * @return boolean - true nếu email hợp lệ, false nếu không
     */
    public static boolean validateEmail(JTextField field) {
        String email = field.getText().trim();
        // Regex kiểm tra email cơ bản
        if (email.isEmpty() || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            field.setBorder(BorderFactory.createLineBorder(DANGER_COLOR, 2));
            field.requestFocus();
            return false;
        } else {
            // Đổi border thành màu xanh lá để chỉ hợp lệ
            field.setBorder(BorderFactory.createLineBorder(SUCCESS_COLOR, 1));
            return true;
        }
    }

    /*
     * Phương thức kiểm tra số điện thoại Việt Nam
     * Format: 0xxx-xxx-xxx hoặc +84xxx-xxx-xxx
     * 
     * @param field - JTextField chứa số điện thoại
     * 
     * @return boolean - true nếu hợp lệ, false nếu không
     */
    public static boolean validatePhone(JTextField field) {
        String phone = field.getText().trim();
        // Regex kiểm tra số điện thoại Việt Nam
        // Hỗ trợ: 03x, 05x, 07x, 08x, 09x (10 chữ số)
        if (phone.isEmpty() || !phone.matches(
                "^(0|\\+84)(\\s|\\.)?((3[2-9])|(5[689])|(7[06-9])|(8[1-689])|(9[0-46-9]))(\\d)(\\s|\\.)?(\\d{3})(\\s|\\.)?(\\d{3})$")) {
            field.setBorder(BorderFactory.createLineBorder(DANGER_COLOR, 2));
            field.requestFocus();
            return false;
        } else {
            field.setBorder(BorderFactory.createLineBorder(SUCCESS_COLOR, 1));
            return true;
        }
    }

    /*
     * Phương thức kiểm tra field là số nguyên hợp lệ
     * 
     * @param field - JTextField cần kiểm tra
     * 
     * @param fieldName - Tên field
     * 
     * @return boolean - true nếu là số nguyên >= 0, false nếu không
     */
    public static boolean validateNumber(JTextField field, String fieldName) {
        String text = field.getText().trim();
        try {
            // Parse thành số nguyên
            int value = Integer.parseInt(text);

            // Kiểm tra không âm
            if (value < 0) {
                field.setBorder(BorderFactory.createLineBorder(DANGER_COLOR, 2));
                field.requestFocus();
                return false;
            } else {
                field.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
                return true;
            }
        } catch (NumberFormatException e) {
            // Không phải là số hợp lệ
            field.setBorder(BorderFactory.createLineBorder(DANGER_COLOR, 2));
            field.requestFocus();
            return false;
        }
    }

    /*
     * Phương thức reset border của field về trạng thái bình thường
     * 
     * @param field - JTextField cần reset border
     */
    public static void resetFieldBorder(JTextField field) {
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(5, 10, 5, 10)));
    }

    /*
     * Phương thức tạo JTextField hiện đại với style mặc định
     * 
     * @return JTextField - TextField đã được style
     */
    public static JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(BODY_FONT);
        field.setPreferredSize(new Dimension(200, 35));
        resetFieldBorder(field); // Áp dụng border mặc định
        return field;
    }

    /*
     * Phương thức tạo label tiêu đề section
     * 
     * @param text - Text của label
     * 
     * @return JLabel - Label tiêu đề với font lớn hơn
     */
    public static JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SUBHEADER_FONT);
        label.setForeground(DARK_COLOR);
        return label;
    }

    /*
     * Phương thức tạo label cho field
     * 
     * @param text - Text của label
     * 
     * @return JLabel - Label với font và màu chuẩn
     */
    public static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BODY_FONT);
        label.setForeground(DARK_COLOR);
        return label;
    }
}
