package View;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class QuanLyKhachHangView extends JPanel {

    private JTable tblKhachHang;
    private DefaultTableModel model;
    private JTextField txtTimKiem;
    private JButton btnThem, btnSua, btnXoa, btnLamMoi, btnTimKiem;
    private JComboBox<String> cboGioiTinhFilter;

    public QuanLyKhachHangView() {
        initUI();
    }

    private void initUI() {
        setSize(1200, 750);
        setLayout(new BorderLayout(10, 10));

        // Panel tiêu đề
        JPanel pnTitle = createTitlePanel();
        add(pnTitle, BorderLayout.NORTH);

        // Panel tìm kiếm và lọc
        JPanel pnSearch = createSearchPanel();
        add(pnSearch, BorderLayout.NORTH);

        // Bảng khách hàng
        createTable();
        JScrollPane sp = new JScrollPane(tblKhachHang);
        sp.setBorder(BorderFactory.createTitledBorder("Danh sách khách hàng"));
        add(sp, BorderLayout.CENTER);

        // Panel nút bấm
        JPanel pnButton = createButtonPanel();
        add(pnButton, BorderLayout.SOUTH);
    }

    private JPanel createTitlePanel() {
        JPanel pnTitle = new JPanel();
        pnTitle.setBackground(new Color(25, 25, 112));
        pnTitle.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        
        JLabel lblTitle = new JLabel("QUẢN LÝ KHÁCH HÀNG");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        pnTitle.add(lblTitle);
        
        return pnTitle;
    }

    private JPanel createSearchPanel() {
        JPanel pnSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        pnSearch.setBackground(Color.WHITE);
        pnSearch.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel lblTimKiem = new JLabel("Tìm kiếm:");
        lblTimKiem.setFont(new Font("Arial", Font.BOLD, 12));
        pnSearch.add(lblTimKiem);
        
        txtTimKiem = new JTextField(20);
        txtTimKiem.setPreferredSize(new Dimension(200, 30));
        pnSearch.add(txtTimKiem);

        JLabel lblGioiTinh = new JLabel("Giới tính:");
        lblGioiTinh.setFont(new Font("Arial", Font.BOLD, 12));
        pnSearch.add(lblGioiTinh);
        
        cboGioiTinhFilter = new JComboBox<>(new String[]{"Tất cả", "Nam", "Nữ", "Khác"});
        cboGioiTinhFilter.setPreferredSize(new Dimension(100, 30));
        pnSearch.add(cboGioiTinhFilter);

        btnTimKiem = createStyledButton("Tìm kiếm", new Color(70, 130, 180));
        btnTimKiem.setPreferredSize(new Dimension(100, 30));
        pnSearch.add(btnTimKiem);

        return pnSearch;
    }

    private void createTable() {
        String[] cols = {"Mã KH", "Tên khách hàng", "SĐT", "Email", "Giới tính", "Ngày sinh", "Địa chỉ", "Ngày đăng ký"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblKhachHang = new JTable(model) {
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(240, 240, 240));
                }
                
                return c;
            }
        };

        // Cấu hình bảng
        tblKhachHang.setRowHeight(35);
        tblKhachHang.setSelectionBackground(new Color(173, 216, 230));
        tblKhachHang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKhachHang.setFont(new Font("Arial", Font.PLAIN, 12));
        tblKhachHang.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tblKhachHang.getTableHeader().setBackground(new Color(70, 130, 180));
        tblKhachHang.getTableHeader().setForeground(Color.WHITE);
        
        // Đặt độ rộng cột
        tblKhachHang.getColumnModel().getColumn(0).setPreferredWidth(80);  // Mã KH
        tblKhachHang.getColumnModel().getColumn(1).setPreferredWidth(150); // Tên KH
        tblKhachHang.getColumnModel().getColumn(2).setPreferredWidth(120); // SĐT
        tblKhachHang.getColumnModel().getColumn(3).setPreferredWidth(150); // Email
        tblKhachHang.getColumnModel().getColumn(4).setPreferredWidth(80);  // Giới tính
        tblKhachHang.getColumnModel().getColumn(5).setPreferredWidth(100); // Ngày sinh
        tblKhachHang.getColumnModel().getColumn(6).setPreferredWidth(200); // Địa chỉ
        tblKhachHang.getColumnModel().getColumn(7).setPreferredWidth(100); // Ngày ĐK
    }

    private JPanel createButtonPanel() {
        JPanel pnButton = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        pnButton.setBackground(Color.WHITE);
        pnButton.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        btnThem = createStyledButton("Thêm mới", new Color(34, 139, 34));
        btnSua = createStyledButton("Sửa thông tin", new Color(255, 140, 0));
        btnXoa = createStyledButton("Xóa", new Color(220, 20, 60));
        btnLamMoi = createStyledButton("Làm mới", new Color(70, 130, 180));

        pnButton.add(btnThem);
        pnButton.add(btnSua);
        pnButton.add(btnXoa);
        pnButton.add(btnLamMoi);

        return pnButton;
    }

    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor);
            }
        });
        
        return button;
    }

    // Getter methods
    public JTable getTblKhachHang() { return tblKhachHang; }
    public DefaultTableModel getModel() { return model; }
    public JTextField getTxtTimKiem() { return txtTimKiem; }
    public JComboBox<String> getCboGioiTinhFilter() { return cboGioiTinhFilter; }
    public JButton getBtnThem() { return btnThem; }
    public JButton getBtnSua() { return btnSua; }
    public JButton getBtnXoa() { return btnXoa; }
    public JButton getBtnLamMoi() { return btnLamMoi; }
    public JButton getBtnTimKiem() { return btnTimKiem; }
}