package doan.qlthuvien.util;

// Import các lớp Swing và AWT
import javax.swing.*; // ImageIcon
import java.awt.*; // Image
import java.net.URL; // URL để load resource

/*
 * Lớp ImageHelper - Tiện ích để load và quản lý hình ảnh/icon
 * Hỗ trợ load icon từ resources và resize theo kích thước mong muốn
 */
public class ImageHelper {
    // ========== ĐƯỜNG DẪN ICON ==========
    // Đường dẫn thư mục chứa các icon trong resources
    private static final String ICON_PATH = "/doan/qlthuvien/resources/icons/";

    /*
     * Phương thức load icon từ resources và resize
     * 
     * @param iconName - Tên file icon (ví dụ: "books1.png")
     * 
     * @param width - Chiều rộng mong muốn (pixels)
     * 
     * @param height - Chiều cao mong muốn (pixels)
     * 
     * @return ImageIcon - Icon đã được resize (hoặc null nếu không tìm thấy)
     */
    public static ImageIcon loadIcon(String iconName, int width, int height) {
        try {
            // Tạo URL từ đường dẫn resource
            URL iconURL = ImageHelper.class.getResource(ICON_PATH + iconName);

            if (iconURL != null) {
                // Load icon gốc từ URL
                ImageIcon originalIcon = new ImageIcon(iconURL);

                // Resize image với thuật toán SCALE_SMOOTH (chất lượng cao)
                Image scaledImage = originalIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);

                // Tạo ImageIcon mới từ image đã resize
                return new ImageIcon(scaledImage);
            }
        } catch (Exception e) {
            // In lỗi ra console nếu không load được
            System.err.println("Không thể load icon: " + iconName);
            e.printStackTrace();
        }

        // Trả về null nếu không tìm thấy icon
        return null;
    }

    /*
     * Phương thức load icon sách với kích thước mặc định 19x19
     * 
     * @return ImageIcon - Icon books1.png kích thước 19x19
     */
    public static ImageIcon getBooksIcon() {
        return loadIcon("books1.png", 19, 19);
    }

    /*
     * Phương thức load icon sách với kích thước tùy chỉnh
     * 
     * @param width - Chiều rộng mong muốn
     * 
     * @param height - Chiều cao mong muốn
     * 
     * @return ImageIcon - Icon books1.png với kích thước tùy chỉnh
     */
    public static ImageIcon getBooksIcon(int width, int height) {
        return loadIcon("books1.png", width, height);
    }

    // ========== ICON CHO CÁC NÚT CHỨC NĂNG ==========

    /*
     * Phương thức load icon nút "Thêm" với kích thước mặc định 20x20
     * 
     * @return ImageIcon - Icon add_button.png kích thước 20x20
     */
    public static ImageIcon getAddIcon() {
        return loadIcon("add_button.png", 20, 20);
    }

    /*
     * Phương thức load icon nút "Sửa" với kích thước mặc định 20x20
     * 
     * @return ImageIcon - Icon wrench.png kích thước 20x20
     */
    public static ImageIcon getEditIcon() {
        return loadIcon("wrench.png", 20, 20);
    }

    /*
     * Phương thức load icon nút "Xóa" với kích thước mặc định 20x20
     * 
     * @return ImageIcon - Icon eraser.png kích thước 20x20
     */
    public static ImageIcon getDeleteIcon() {
        return loadIcon("eraser.png", 20, 20);
    }

    /*
     * Phương thức load icon nút "Làm Mới" với kích thước mặc định 20x20
     * 
     * @return ImageIcon - Icon refresh.png kích thước 20x20
     */
    public static ImageIcon getRefreshIcon() {
        return loadIcon("refresh.png", 20, 20);
    }

    public static ImageIcon getSearchIcon() {
        return loadIcon("search.png", 20, 20);
    }

    // ========== ICON CHO FORM ĐĂNG NHẬP ==========

    /*
     * Phương thức load icon người dùng với kích thước mặc định 20x20
     * 
     * @return ImageIcon - Icon user.png kích thước 20x20
     */
    public static ImageIcon getUserIcon() {
        return loadIcon("user.png", 20, 20);
    }

    /*
     * Phương thức load icon mật khẩu với kích thước mặc định 20x20
     * 
     * @return ImageIcon - Icon password.png kích thước 20x20
     */
    public static ImageIcon getPasswordIcon() {
        return loadIcon("password.png", 20, 20);
    }

    // ========== ICON CHO CÁC NÚT SIDEBAR ==========

    /*
     * Phương thức load icon trang chủ với kích thước mặc định 16x16
     * 
     * @return ImageIcon - Icon home_page.png kích thước 16x16
     */
    public static ImageIcon getHomePageIcon() {
        return loadIcon("home_page.png", 16, 16);
    }
    public static ImageIcon getHomePageIcon(int width, int height) {
        return loadIcon("home_page.png", width, height);
    }

    /*
     * Phương thức load icon sách với kích thước mặc định 16x16
     * 
     * @return ImageIcon - Icon book.png kích thước 16x16
     */
    public static ImageIcon getBookIcon() {
        return loadIcon("book.png", 16, 16);
    }
    
    public static ImageIcon getBookIcon(int width, int height) {
        return loadIcon("book.png", width, height);
    }
    /*
     * Phương thức load icon thể loại với kích thước mặc định 16x16
     * 
     * @return ImageIcon - Icon category.png kích thước 16x16
     */
    public static ImageIcon getCategoryIcon() {
        return loadIcon("category.png", 16, 16);
    }
    public static ImageIcon getCategoryIcon(int width, int height) {
        return loadIcon("category.png", width, height);
    }

    /*
     * Phương thức load icon độc giả với kích thước mặc định 16x16
     * 
     * @return ImageIcon - Icon readers.png kích thước 16x16
     */
    public static ImageIcon getReadersIcon() {
        return loadIcon("readers.png", 16, 16);
    }
    public static ImageIcon getReadersIcon(int width, int height) {
        return loadIcon("readers.png", width, height);
    }

    /*
     * Phương thức load icon mượn trả với kích thước mặc định 16x16
     * 
     * @return ImageIcon - Icon borrow.png kích thước 16x16
     */
    public static ImageIcon getBorrowIcon() {
        return loadIcon("borrow.png", 16, 16);
    }
    public static ImageIcon getBorrowIcon(int width, int height) {
        return loadIcon("borrow.png", width, height);
    }

    /*
     * Phương thức load icon thống kê với kích thước mặc định 16x16
     * 
     * @return ImageIcon - Icon analytics.png kích thước 16x16
     */
    public static ImageIcon getAnalyticsIcon() {
        return loadIcon("analytics.png", 16, 16);
    }
    public static ImageIcon getAnalyticsIcon(int width, int height) {
        return loadIcon("analytics.png", width, height);
    }

    /*
     * Phương thức load icon quản lý người dùng với kích thước mặc định 16x16
     * 
     * @return ImageIcon - Icon user1.png kích thước 16x16
     */
    public static ImageIcon getUserManagementIcon() {
        return loadIcon("user1.png", 16, 16);
    }
    public static ImageIcon getUserManagementIcon(int width, int height) {
        return loadIcon("user1.png", width, height);
    }

}
