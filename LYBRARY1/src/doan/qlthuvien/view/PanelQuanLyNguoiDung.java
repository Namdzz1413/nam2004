package doan.qlthuvien.view;

// Import các lớp DAO để truy xuất dữ liệu
import doan.qlthuvien.dao.NguoiDungDAO;

// Import model
import doan.qlthuvien.model.NguoiDung;

// Import lớp tiện ích
import doan.qlthuvien.util.UIHelper;
import doan.qlthuvien.util.ImageHelper;

// Import các lớp AWT và Swing
import java.awt.*;

// Import các lớp xử lý SQL
import java.sql.SQLException;

// Import các lớp xử lý dữ liệu
import java.util.List;

// Import các component Swing
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/*
 * Lớp PanelQuanLyNguoiDung - Panel quản lý người dùng hệ thống
 * Chỉ dành cho ADMIN - quản lý tài khoản người dùng
 * Cho phép thêm, sửa (bao gồm đổi mật khẩu), xóa người dùng và phân quyền
 */
public class PanelQuanLyNguoiDung extends JPanel {

    // Model cho bảng hiển thị danh sách người dùng
    private DefaultTableModel tableModel;

    // DAO để thao tác với database
    private NguoiDungDAO nguoiDungDAO;

    // Các ô nhập liệu
    private JTextField txtUserId;
    private JTextField txtTenNguoiDung;
    private JPasswordField txtMatKhau;
    private JComboBox<String> cbxVaiTro;

    // Bảng hiển thị danh sách người dùng
    private JTable tblNguoiDung;

    // Các nút chức năng
    private JButton btnThem;
    private JButton btnSua;
    private JButton btnXoa;
    private JButton btnLamMoi;

    /*
     * CONSTRUCTOR
     */
    public PanelQuanLyNguoiDung() {
        nguoiDungDAO = new NguoiDungDAO();
        initComponents();
        initTable();
        loadDataToTable();
    }

    /*
     * Khởi tạo giao diện
     */
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIHelper.LIGHT_COLOR);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel lblTitle = new JLabel("QUẢN LÝ NGƯỜI DÙNG");
        lblTitle.setIcon(ImageHelper.getUserManagementIcon(30, 30));
        lblTitle.setFont(UIHelper.HEADER_FONT);
        lblTitle.setForeground(UIHelper.DARK_COLOR);
        headerPanel.add(lblTitle, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // Top panel: form + nút
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setOpaque(false);

        // ===== FORM NHẬP LIỆU =====
        JPanel formPanel = UIHelper.createTitledPanel("Thông Tin Người Dùng");
        formPanel.setLayout(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(200, 180));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Dòng 1: ID User | Mật Khẩu
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(UIHelper.createFieldLabel("ID User:"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.3;
        txtUserId = UIHelper.createTextField();
        txtUserId.setEditable(false);
        txtUserId.setBackground(new Color(230, 230, 230));
        txtUserId.setPreferredSize(new Dimension(100, 35));
        formPanel.add(txtUserId, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(UIHelper.createFieldLabel("Mật Khẩu:"), gbc);

        gbc.gridx = 3; gbc.weightx = 0.7;
        txtMatKhau = new JPasswordField();
        txtMatKhau.setFont(UIHelper.BODY_FONT);
        txtMatKhau.setPreferredSize(new Dimension(200, 35));
        txtMatKhau.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIHelper.BORDER_COLOR, 1),
                new EmptyBorder(5, 10, 5, 10)));
        // Tooltip hướng dẫn: để trống khi sửa = giữ nguyên mật khẩu cũ
        txtMatKhau.setToolTipText("Khi sửa: để trống = giữ nguyên mật khẩu cũ. Nhập mới = đổi mật khẩu.");
        formPanel.add(txtMatKhau, gbc);

        // Dòng 2: Tên Người Dùng | Vai Trò
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(UIHelper.createFieldLabel("Tên Người Dùng:"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.3;
        txtTenNguoiDung = UIHelper.createTextField();
        formPanel.add(txtTenNguoiDung, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(UIHelper.createFieldLabel("Vai Trò:"), gbc);

        gbc.gridx = 3; gbc.weightx = 0.7;
        cbxVaiTro = new JComboBox<>(new String[]{"LIBRARIAN", "ADMIN"});
        cbxVaiTro.setFont(UIHelper.BODY_FONT);
        cbxVaiTro.setPreferredSize(new Dimension(200, 35));
        formPanel.add(cbxVaiTro, gbc);

        topPanel.add(formPanel, BorderLayout.CENTER);

        // ===== PANEL CÁC NÚT =====
        JPanel actionPanel = UIHelper.createTitledPanel("Chức Năng");
        actionPanel.setLayout(new GridLayout(4, 1, 5, 10));
        actionPanel.setPreferredSize(new Dimension(150, 0));

        btnThem   = UIHelper.createStyledButton("Thêm",    UIHelper.SUCCESS_COLOR, ImageHelper.getAddIcon());
        btnSua    = UIHelper.createStyledButton("Sửa",     UIHelper.PRIMARY_COLOR, ImageHelper.getEditIcon());
        btnXoa    = UIHelper.createStyledButton("Xóa",     UIHelper.DANGER_COLOR,  ImageHelper.getDeleteIcon());
        btnLamMoi = UIHelper.createStyledButton("Làm Mới", UIHelper.INFO_COLOR,    ImageHelper.getRefreshIcon());

        btnThem.addActionListener(evt   -> btnThemActionPerformed(evt));
        btnSua.addActionListener(evt    -> btnSuaActionPerformed(evt));
        btnXoa.addActionListener(evt    -> btnXoaActionPerformed(evt));
        btnLamMoi.addActionListener(evt -> btnLamMoiActionPerformed(evt));

        actionPanel.add(btnThem);
        actionPanel.add(btnSua);
        actionPanel.add(btnXoa);
        actionPanel.add(btnLamMoi);

        topPanel.add(actionPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.CENTER);

        // ===== BẢNG HIỂN THỊ =====
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);

        tblNguoiDung = new JTable();
        UIHelper.styleTable(tblNguoiDung);
        JScrollPane scrollPane = new JScrollPane(tblNguoiDung);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIHelper.BORDER_COLOR));
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        tablePanel.setPreferredSize(new Dimension(200, 490));
        add(tablePanel, BorderLayout.SOUTH);
    }

    /*
     * Khởi tạo cấu trúc bảng
     */
    private void initTable() {
        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableModel.setColumnIdentifiers(new String[]{"ID User", "Tên Người Dùng", "Vai Trò"});
        tblNguoiDung.setModel(tableModel);

        tblNguoiDung.getColumnModel().getColumn(0).setPreferredWidth(80);
        tblNguoiDung.getColumnModel().getColumn(1).setPreferredWidth(250);
        tblNguoiDung.getColumnModel().getColumn(2).setPreferredWidth(150);

        tblNguoiDung.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblNguoiDung.getSelectedRow() != -1) {
                fillFormFromTable();
            }
        });
    }

    /*
     * Tải toàn bộ dữ liệu người dùng lên bảng
     */
    private void loadDataToTable() {
        try {
            List<NguoiDung> dsNguoiDung = nguoiDungDAO.getAll();
            tableModel.setRowCount(0);
            for (NguoiDung user : dsNguoiDung) {
                tableModel.addRow(new Object[]{
                        user.getUserId(),
                        user.getTenNguoiDung(),
                        user.getVaiTro()
                });
            }
        } catch (Exception e) {
            UIHelper.showError(this, "Không thể tải dữ liệu người dùng", e);
        }
    }

    /*
     * Điền dữ liệu từ dòng được chọn lên form.
     * Ô Mật Khẩu sẽ để trống và vẫn nhập được:
     *   - Để trống → nhấn Sửa sẽ GIỮ NGUYÊN mật khẩu cũ
     *   - Nhập mới → nhấn Sửa sẽ ĐỔI mật khẩu (hash SHA-256)
     */
    private void fillFormFromTable() {
        int row = tblNguoiDung.getSelectedRow();
        if (row >= 0) {
            txtUserId.setText(tblNguoiDung.getValueAt(row, 0).toString());
            txtTenNguoiDung.setText(tblNguoiDung.getValueAt(row, 1).toString());
            cbxVaiTro.setSelectedItem(tblNguoiDung.getValueAt(row, 2).toString());

            // Xóa và bật ô mật khẩu - admin có thể nhập mật khẩu mới hoặc để trống
            txtMatKhau.setText("");
            txtMatKhau.setEnabled(true);

            UIHelper.resetFieldBorder(txtTenNguoiDung);
        }
    }

    /*
     * Xóa sạch form
     */
    private void clearForm() {
        txtUserId.setText("");
        txtTenNguoiDung.setText("");
        txtMatKhau.setText("");
        cbxVaiTro.setSelectedIndex(0);
        tblNguoiDung.clearSelection();
        txtMatKhau.setEnabled(true);
        UIHelper.resetFieldBorder(txtTenNguoiDung);
    }

    /*
     * Kiểm tra dữ liệu nhập
     */
    private boolean validateForm(boolean isAdd) {
        if (!UIHelper.validateRequired(txtTenNguoiDung, "Tên người dùng")) {
            UIHelper.showError(this, "Tên người dùng không được để trống");
            return false;
        }
        // Khi thêm mới bắt buộc phải có mật khẩu
        if (isAdd && new String(txtMatKhau.getPassword()).trim().isEmpty()) {
            UIHelper.showError(this, "Mật khẩu không được để trống khi thêm người dùng mới");
            txtMatKhau.setBorder(BorderFactory.createLineBorder(UIHelper.DANGER_COLOR, 2));
            return false;
        }
        return true;
    }

    /*
     * Thêm người dùng mới
     */
    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {
        if (!validateForm(true)) return;

        try {
            NguoiDung user = new NguoiDung();
            user.setTenNguoiDung(txtTenNguoiDung.getText().trim());
            user.setMatKhau(new String(txtMatKhau.getPassword())); // DAO sẽ hash
            user.setVaiTro(cbxVaiTro.getSelectedItem().toString());

            nguoiDungDAO.them(user);
            loadDataToTable();
            clearForm();
            UIHelper.showSuccess(this, "Thêm người dùng mới thành công!");
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE KEY constraint")) {
                UIHelper.showError(this, "Tên người dùng này đã tồn tại. Vui lòng chọn tên khác.");
            } else {
                UIHelper.showError(this, "Lỗi khi thêm người dùng", e);
            }
        }
    }

    /*
     * Sửa thông tin người dùng.
     * - Luôn cập nhật tên đăng nhập và vai trò.
     * - Nếu ô Mật Khẩu có nội dung → đổi mật khẩu (hash SHA-256).
     * - Nếu ô Mật Khẩu để trống → giữ nguyên mật khẩu cũ.
     */
    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {
        int selectedRow = tblNguoiDung.getSelectedRow();
        if (selectedRow < 0) {
            UIHelper.showWarning(this, "Vui lòng chọn một người dùng trong bảng để sửa");
            return;
        }
        if (!validateForm(false)) return;

        try {
            NguoiDung user = new NguoiDung();
            user.setUserId(Integer.parseInt(txtUserId.getText()));
            user.setTenNguoiDung(txtTenNguoiDung.getText().trim());
            user.setVaiTro(cbxVaiTro.getSelectedItem().toString());

            // Cập nhật tên + vai trò
            nguoiDungDAO.sua(user);

            // Kiểm tra ô mật khẩu
            String matKhauMoi = new String(txtMatKhau.getPassword()).trim();
            if (!matKhauMoi.isEmpty()) {
                if (matKhauMoi.length() < 6) {
                    UIHelper.showError(this, "Mật khẩu phải có ít nhất 6 ký tự!");
                    return;
                }
                nguoiDungDAO.doiMatKhau(user.getUserId(), matKhauMoi);
            }

            loadDataToTable();

            // Chọn lại dòng vừa cập nhật
            for (int i = 0; i < tblNguoiDung.getRowCount(); i++) {
                if ((int) tblNguoiDung.getValueAt(i, 0) == user.getUserId()) {
                    tblNguoiDung.setRowSelectionInterval(i, i);
                    break;
                }
            }

            String msg = matKhauMoi.isEmpty()
                    ? "Cập nhật thông tin người dùng thành công!"
                    : "Cập nhật thông tin và mật khẩu thành công!";
            UIHelper.showSuccess(this, msg);

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE KEY constraint")) {
                UIHelper.showError(this, "Tên người dùng này đã tồn tại. Vui lòng chọn tên khác.");
            } else {
                UIHelper.showError(this, "Lỗi khi cập nhật người dùng", e);
            }
        }
    }

    /*
     * Xóa người dùng
     */
    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {
        int selectedRow = tblNguoiDung.getSelectedRow();
        if (selectedRow < 0) {
            UIHelper.showWarning(this, "Vui lòng chọn một người dùng trong bảng để xóa");
            return;
        }

        int choice = UIHelper.showConfirmation(this,
                "Bạn có chắc chắn muốn xóa người dùng này không?\nThao tác này không thể hoàn tác.");

        if (choice == JOptionPane.YES_OPTION) {
            try {
                int userId = Integer.parseInt(txtUserId.getText());
                nguoiDungDAO.xoa(userId);
                loadDataToTable();
                clearForm();
                UIHelper.showSuccess(this, "Xóa người dùng thành công!");
            } catch (SQLException e) {
                UIHelper.showError(this, "Lỗi khi xóa người dùng", e);
            }
        }
    }

    /*
     * Làm mới form và tải lại dữ liệu
     */
    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) {
        clearForm();
        loadDataToTable();
    }

    /*
     * Phương thức public - được gọi khi chuyển sang panel này
     */
    public void lamMoi() {
        clearForm();
        loadDataToTable();
    }
}
