package doan.qlthuvien.util;

// Import JFreeChart libraries
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.CategoryDataset;
import org.jfree.data.general.PieDataset;

// Import AWT và Swing
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;

/*
 * Lớp ChartHelper - Tiện ích tạo và tùy chỉnh các biểu đồ với JFreeChart
 * Hỗ trợ tạo:
 * - Biểu đồ cột (Bar Chart)
 * - Biểu đồ tròn (Pie Chart)
 * Áp dụng thiết kế hiện đại, màu sắc hài hòa với UIHelper
 */
public class ChartHelper {

    // Font chữ hiện đại
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font AXIS_FONT = new Font("Segoe UI", Font.PLAIN, 11);

    // Bảng màu hiện đại gradient - 10 màu đẹp
    private static final Color[] CHART_COLORS = {
            new Color(66, 133, 244), // Blue
            new Color(52, 168, 83), // Green
            new Color(251, 188, 5), // Yellow
            new Color(234, 67, 53), // Red
            new Color(156, 39, 176), // Purple
            new Color(0, 172, 193), // Cyan
            new Color(255, 112, 67), // Orange
            new Color(121, 134, 203), // Indigo
            new Color(244, 81, 108), // Pink
            new Color(142, 36, 170) // Deep Purple
    };

    /*
     * Tạo biểu đồ cột (Bar Chart) với thiết kế hiện đại
     * 
     * @param dataset - Dataset chứa dữ liệu cho biểu đồ
     * 
     * @param title - Tiêu đề biểu đồ
     * 
     * @param xLabel - Nhãn trục X (ví dụ: "Tiêu Đề Sách")
     * 
     * @param yLabel - Nhãn trục Y (ví dụ: "Số Lượt Mượn")
     * 
     * @return ChartPanel - Panel chứa biểu đồ sẵn sàng hiển thị
     */
    public static ChartPanel createBarChart(CategoryDataset dataset, String title, String xLabel, String yLabel) {
        // Tạo biểu đồ cột
        JFreeChart chart = ChartFactory.createBarChart(
                title, // Tiêu đề
                xLabel, // Nhãn trục X
                yLabel, // Nhãn trục Y
                dataset, // Dữ liệu
                PlotOrientation.VERTICAL, // Hướng biểu đồ (dọc)
                false, // Không hiển thị legend (vì chỉ 1 series)
                true, // Hiển thị tooltips
                false // Không URLs
        );

        // Áp dụng style hiện đại
        applyModernStyleToBarChart(chart);

        // Tạo ChartPanel với kích thước phù hợp
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new java.awt.Dimension(800, 400));
        chartPanel.setMouseWheelEnabled(true); // Cho phép zoom

        return chartPanel;
    }

    /*
     * Tạo biểu đồ tròn (Pie Chart) với thiết kế hiện đại
     * 
     * @param dataset - Dataset chứa dữ liệu cho biểu đồ
     * 
     * @param title - Tiêu đề biểu đồ
     * 
     * @return ChartPanel - Panel chứa biểu đồ sẵn sàng hiển thị
     */
    public static ChartPanel createPieChart(PieDataset dataset, String title) {
        // Tạo biểu đồ tròn
        JFreeChart chart = ChartFactory.createPieChart(
                title, // Tiêu đề
                dataset, // Dữ liệu
                true, // Hiển thị legend
                true, // Hiển thị tooltips
                false // Không URLs
        );

        // Áp dụng style hiện đại
        applyModernStyleToPieChart(chart);

        // Tạo ChartPanel
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new java.awt.Dimension(800, 400));
        chartPanel.setMouseWheelEnabled(true);

        return chartPanel;
    }

    /*
     * Áp dụng style hiện đại cho biểu đồ cột
     * - Font chữ rõ ràng
     * - Màu sắc gradient đẹp mắt
     * - Nền trắng/trong suốt
     */
    private static void applyModernStyleToBarChart(JFreeChart chart) {
        // ===== CẤU HÌNH CHART =====
        chart.setBackgroundPaint(Color.WHITE); // Nền trắng
        chart.getTitle().setFont(TITLE_FONT); // Font tiêu đề
        chart.getTitle().setPaint(UIHelper.DARK_COLOR); // Màu tiêu đề
        chart.setBorderVisible(false); // Tắt viền

        // ===== CẤU HÌNH PLOT (vùng vẽ) =====
        CategoryPlot plot = (CategoryPlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE); // Nền trắng
        plot.setDomainGridlinePaint(new Color(200, 200, 200)); // Lưới ngang màu xám nhạt
        plot.setRangeGridlinePaint(new Color(200, 200, 200)); // Lưới dọc màu xám nhạt
        plot.setOutlineVisible(false); // Tắt viền plot

        // ===== CẤU HÌNH TRỤC (Axis) =====
        plot.getDomainAxis().setLabelFont(LABEL_FONT); // Font nhãn trục X
        plot.getDomainAxis().setTickLabelFont(AXIS_FONT); // Font giá trị trục X
        plot.getRangeAxis().setLabelFont(LABEL_FONT); // Font nhãn trục Y
        plot.getRangeAxis().setTickLabelFont(AXIS_FONT); // Font giá trị trục Y

        // ===== CẤU HÌNH RENDERER (vẽ cột) =====
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setDrawBarOutline(false); // Không vẽ viền cột
        renderer.setShadowVisible(false); // Không bóng đổ

        // Áp dụng gradient đẹp cho từng cột
        for (int i = 0; i < CHART_COLORS.length; i++) {
            Color baseColor = CHART_COLORS[i % CHART_COLORS.length];
            renderer.setSeriesPaint(i, baseColor);
        }
    }

    /*
     * Áp dụng style hiện đại cho biểu đồ tròn
     * - Font chữ rõ ràng
     * - Màu sắc đa dạng
     * - Hiển thị % trên từng phần
     */
    private static void applyModernStyleToPieChart(JFreeChart chart) {
        // ===== CẤU HÌNH CHART =====
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(TITLE_FONT);
        chart.getTitle().setPaint(UIHelper.DARK_COLOR);
        chart.setBorderVisible(false);

        // ===== CẤU HÌNH PLOT =====
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setLabelFont(AXIS_FONT);
        plot.setLabelBackgroundPaint(new Color(255, 255, 255, 180)); // Nền label trong suốt
        plot.setLabelOutlinePaint(null); // Không viền label
        plot.setLabelShadowPaint(null); // Không bóng label

        // Hiển thị % trên biểu đồ
        plot.setLabelGenerator(new org.jfree.chart.labels.StandardPieSectionLabelGenerator(
                "{0}: {1} ({2})", // Format: Tên: Giá trị (%)
                new java.text.DecimalFormat("0"), // Format cho số nguyên
                new java.text.DecimalFormat("0.0%") // Format cho phần trăm
        ));

        // Áp dụng màu sắc đẹp cho từng phần
        int colorIndex = 0;
        for (Object key : plot.getDataset().getKeys()) {
            plot.setSectionPaint((Comparable) key, CHART_COLORS[colorIndex % CHART_COLORS.length]);
            colorIndex++;
        }
    }

    /*
     * Phương thức helper: Làm sáng màu (lighten)
     * Dùng để tạo gradient
     * 
     * @param color - Màu gốc
     * 
     * @param factor - Hệ số làm sáng (0.0 - 1.0, ví dụ 0.3 = sáng 30%)
     * 
     * @return Color - Màu đã làm sáng
     */
    private static Color lightenColor(Color color, float factor) {
        int r = Math.min(255, (int) (color.getRed() + (255 - color.getRed()) * factor));
        int g = Math.min(255, (int) (color.getGreen() + (255 - color.getGreen()) * factor));
        int b = Math.min(255, (int) (color.getBlue() + (255 - color.getBlue()) * factor));
        return new Color(r, g, b);
    }
}
