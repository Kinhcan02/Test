package View;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.table.DefaultTableCellRenderer;

public class QuanLyNhanVienView extends JPanel {

    private JTable tblNhanVien;
    private DefaultTableModel model;
    private JTextField txtTimKiem;
    private JButton btnThem, btnSua, btnXoa, btnLamMoi, btnTimKiem;
    private JComboBox<String> cboVaiTroFilter, cboChuyenMonFilter;

    public QuanLyNhanVienView() {
        initUI();
    }

    private void initUI() {
        setSize(1400, 800); // Tăng kích thước để hiển thị nhiều cột hơn
        setLayout(new BorderLayout(10, 10));

        // Panel tiêu đề
        JPanel pnTitle = createTitlePanel();
        add(pnTitle, BorderLayout.NORTH);

        // Panel tìm kiếm và lọc
        JPanel pnSearch = createSearchPanel();
        add(pnSearch, BorderLayout.NORTH);

        // Bảng nhân viên
        createTable();
        JScrollPane sp = new JScrollPane(tblNhanVien);
        sp.setBorder(BorderFactory.createTitledBorder("Danh sách nhân viên"));
        add(sp, BorderLayout.CENTER);

        // Panel nút bấm
        JPanel pnButton = createButtonPanel();
        add(pnButton, BorderLayout.SOUTH);
    }

    private JPanel createTitlePanel() {
        JPanel pnTitle = new JPanel();
        pnTitle.setBackground(new Color(25, 25, 112));
        pnTitle.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

        JLabel lblTitle = new JLabel("QUẢN LÝ NHÂN VIÊN");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        pnTitle.add(lblTitle);

        return pnTitle;
    }

    private JPanel createSearchPanel() {
        JPanel pnSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        pnSearch.setBackground(Color.WHITE);
        pnSearch.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Tìm kiếm
        JLabel lblTimKiem = new JLabel("Tìm kiếm:");
        lblTimKiem.setFont(new Font("Arial", Font.BOLD, 12));
        pnSearch.add(lblTimKiem);

        txtTimKiem = new JTextField(20);
        txtTimKiem.setPreferredSize(new Dimension(200, 30));
        pnSearch.add(txtTimKiem);

        // Bộ lọc vai trò
        JLabel lblVaiTro = new JLabel("Vai trò:");
        lblVaiTro.setFont(new Font("Arial", Font.BOLD, 12));
        pnSearch.add(lblVaiTro);

        cboVaiTroFilter = new JComboBox<>(new String[]{"Tất cả", "Quản lý", "Nhân viên"});
        cboVaiTroFilter.setPreferredSize(new Dimension(120, 30));
        pnSearch.add(cboVaiTroFilter);

        // Bộ lọc chuyên môn
        JLabel lblChuyenMon = new JLabel("Chuyên môn:");
        lblChuyenMon.setFont(new Font("Arial", Font.BOLD, 12));
        pnSearch.add(lblChuyenMon);

        cboChuyenMonFilter = new JComboBox<>(new String[]{"Tất cả"});
        cboChuyenMonFilter.setPreferredSize(new Dimension(120, 30));
        pnSearch.add(cboChuyenMonFilter);

        // Nút tìm kiếm
        btnTimKiem = createStyledButton("Tìm kiếm", new Color(70, 130, 180));
        btnTimKiem.setPreferredSize(new Dimension(100, 30));
        pnSearch.add(btnTimKiem);

        return pnSearch;
    }

    public void updateChuyenMonFilter(List<String> danhSachChuyenMon) {
        cboChuyenMonFilter.removeAllItems();
        cboChuyenMonFilter.addItem("Tất cả");

        for (String chuyenMon : danhSachChuyenMon) {
            cboChuyenMonFilter.addItem(chuyenMon);
        }
    }

    private void createTable() {
        // Thêm các cột mới để hiển thị đầy đủ thông tin
        String[] cols = {
            "Mã NV", 
            "Hình ảnh", 
            "Tên nhân viên", 
            "Tên đăng nhập", 
            "Mật khẩu",
            "Vai trò", 
            "Chuyên môn", 
            "Giới tính",
            "Ngày sinh",
            "SĐT", 
            "Email", 
            "Địa chỉ",
            "Lương cơ bản", 
            "Ngày vào làm"
        };
        
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 1) {
                    return ImageIcon.class;
                }
                return Object.class;
            }
        };

        tblNhanVien = new JTable(model) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);

                // Zebra striping
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(240, 240, 240));
                }

                return c;
            }
        };

        // Đặt renderer cho cột hình ảnh
        tblNhanVien.getColumnModel().getColumn(1).setCellRenderer(new ImageRenderer());
        tblNhanVien.getColumnModel().getColumn(1).setPreferredWidth(80);
        tblNhanVien.getColumnModel().getColumn(1).setMinWidth(60);
        tblNhanVien.getColumnModel().getColumn(1).setMaxWidth(100);

        // Thiết lập độ rộng cho các cột
        tblNhanVien.getColumnModel().getColumn(0).setPreferredWidth(60); // Mã NV
        tblNhanVien.getColumnModel().getColumn(2).setPreferredWidth(150); // Tên nhân viên
        tblNhanVien.getColumnModel().getColumn(3).setPreferredWidth(100); // Tên đăng nhập
        tblNhanVien.getColumnModel().getColumn(4).setPreferredWidth(80); // Mật khẩu
        tblNhanVien.getColumnModel().getColumn(5).setPreferredWidth(80); // Vai trò
        tblNhanVien.getColumnModel().getColumn(6).setPreferredWidth(120); // Chuyên môn
        tblNhanVien.getColumnModel().getColumn(7).setPreferredWidth(60); // Giới tính
        tblNhanVien.getColumnModel().getColumn(8).setPreferredWidth(80); // Ngày sinh
        tblNhanVien.getColumnModel().getColumn(9).setPreferredWidth(100); // SĐT
        tblNhanVien.getColumnModel().getColumn(10).setPreferredWidth(150); // Email
        tblNhanVien.getColumnModel().getColumn(11).setPreferredWidth(200); // Địa chỉ
        tblNhanVien.getColumnModel().getColumn(12).setPreferredWidth(100); // Lương
        tblNhanVien.getColumnModel().getColumn(13).setPreferredWidth(100); // Ngày vào làm

        // Cấu hình bảng
        tblNhanVien.setRowHeight(60);
        tblNhanVien.setSelectionBackground(new Color(173, 216, 230));
        tblNhanVien.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblNhanVien.setFont(new Font("Arial", Font.PLAIN, 11)); // Giảm font size để hiển thị nhiều cột
        tblNhanVien.getTableHeader().setFont(new Font("Arial", Font.BOLD, 11));
        tblNhanVien.getTableHeader().setBackground(new Color(70, 130, 180));
        tblNhanVien.getTableHeader().setForeground(Color.WHITE);
        
        // Cho phép cuộn ngang
        tblNhanVien.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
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

        // Hiệu ứng hover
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

    // Custom renderer cho hình ảnh
    class ImageRenderer extends DefaultTableCellRenderer {

        private JLabel label = new JLabel();

        public ImageRenderer() {
            label.setOpaque(true);
            label.setHorizontalAlignment(JLabel.CENTER);
            label.setVerticalAlignment(JLabel.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {

            if (value instanceof ImageIcon) {
                label.setIcon((ImageIcon) value);
                label.setText("");
            } else {
                label.setIcon(createDefaultImageIcon());
                label.setText("No Image");
                label.setHorizontalTextPosition(JLabel.CENTER);
                label.setVerticalTextPosition(JLabel.BOTTOM);
            }

            if (isSelected) {
                label.setBackground(table.getSelectionBackground());
                label.setForeground(table.getSelectionForeground());
            } else {
                label.setBackground(row % 2 == 0 ? Color.WHITE : new Color(240, 240, 240));
                label.setForeground(table.getForeground());
            }

            return label;
        }

        private ImageIcon createDefaultImageIcon() {
            BufferedImage image = new BufferedImage(50, 50, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = image.createGraphics();

            g2d.setColor(Color.LIGHT_GRAY);
            g2d.fillRect(0, 0, 50, 50);

            g2d.setColor(Color.DARK_GRAY);
            g2d.fillOval(10, 5, 30, 30);
            g2d.fillRect(20, 35, 10, 15);

            g2d.dispose();
            return new ImageIcon(image);
        }
    }

    // Phương thức để tạo ImageIcon từ đường dẫn file
    public static ImageIcon createImageIcon(String path) {
        if (path != null && !path.trim().isEmpty()) {
            try {
                File file = new File(path);
                if (file.exists()) {
                    ImageIcon originalIcon = new ImageIcon(path);
                    Image originalImage = originalIcon.getImage();
                    Image scaledImage = originalImage.getScaledInstance(50, 50, Image.SCALE_SMOOTH);
                    return new ImageIcon(scaledImage);
                }
            } catch (Exception e) {
                System.err.println("Lỗi khi load hình ảnh: " + path);
            }
        }
        return null;
    }

    // Getter methods
    public JTable getTblNhanVien() {
        return tblNhanVien;
    }

    public DefaultTableModel getModel() {
        return model;
    }

    public JTextField getTxtTimKiem() {
        return txtTimKiem;
    }

    public JComboBox<String> getCboVaiTroFilter() {
        return cboVaiTroFilter;
    }

    public JComboBox<String> getCboChuyenMonFilter() {
        return cboChuyenMonFilter;
    }

    public JButton getBtnThem() {
        return btnThem;
    }

    public JButton getBtnSua() {
        return btnSua;
    }

    public JButton getBtnXoa() {
        return btnXoa;
    }

    public JButton getBtnLamMoi() {
        return btnLamMoi;
    }

    public JButton getBtnTimKiem() {
        return btnTimKiem;
    }
}