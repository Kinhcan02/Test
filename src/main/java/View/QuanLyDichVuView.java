package View;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class QuanLyDichVuView extends JPanel {

    private JTable tblDichVu;
    private DefaultTableModel model;
    private JTextField txtTimKiem;
    private JButton btnThem, btnSua, btnXoa, btnLamMoi, btnTimKiem;
    private JComboBox<String> cboLoaiFilter;

    public QuanLyDichVuView() {
        initUI();
    }

    private void initUI() {
        setSize(1200, 750);
        setLayout(new BorderLayout(10, 10));

        // Panel tiêu đề
        JPanel pnTitle = createTitlePanel();
        add(pnTitle, BorderLayout.NORTH);

        // Panel tìm kiếm
        JPanel pnSearch = createSearchPanel();
        add(pnSearch, BorderLayout.NORTH);

        // Bảng dịch vụ
        createTable();
        JScrollPane sp = new JScrollPane(tblDichVu);
        sp.setBorder(BorderFactory.createTitledBorder("Danh sách dịch vụ"));
        add(sp, BorderLayout.CENTER);

        // Panel nút bấm
        JPanel pnButton = createButtonPanel();
        add(pnButton, BorderLayout.SOUTH);
    }

    private JPanel createTitlePanel() {
        JPanel pnTitle = new JPanel();
        pnTitle.setBackground(new Color(25, 25, 112));
        pnTitle.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        
        JLabel lblTitle = new JLabel("QUẢN LÝ DỊCH VỤ");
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

        JLabel lblLoai = new JLabel("Loại dịch vụ:");
        lblLoai.setFont(new Font("Arial", Font.BOLD, 12));
        pnSearch.add(lblLoai);
        
        cboLoaiFilter = new JComboBox<>(new String[]{"Tất cả", "Massage", "Chăm sóc da", "Làm đẹp", "Thẩm mỹ", "Thư giãn", "Khác"});
        cboLoaiFilter.setPreferredSize(new Dimension(120, 30));
        pnSearch.add(cboLoaiFilter);

        btnTimKiem = createStyledButton("Tìm kiếm", new Color(70, 130, 180));
        btnTimKiem.setPreferredSize(new Dimension(100, 30));
        pnSearch.add(btnTimKiem);

        return pnSearch;
    }

    private void createTable() {
        String[] cols = {"Mã DV", "Tên dịch vụ", "Đơn giá", "Thời gian", "Loại DV", "Mô tả"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblDichVu = new JTable(model) {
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
        tblDichVu.setRowHeight(35);
        tblDichVu.setSelectionBackground(new Color(173, 216, 230));
        tblDichVu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblDichVu.setFont(new Font("Arial", Font.PLAIN, 12));
        tblDichVu.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tblDichVu.getTableHeader().setBackground(new Color(70, 130, 180));
        tblDichVu.getTableHeader().setForeground(Color.WHITE);
        
        // Đặt độ rộng cột
        tblDichVu.getColumnModel().getColumn(0).setPreferredWidth(80);  // Mã DV
        tblDichVu.getColumnModel().getColumn(1).setPreferredWidth(200); // Tên dịch vụ
        tblDichVu.getColumnModel().getColumn(2).setPreferredWidth(120); // Đơn giá
        tblDichVu.getColumnModel().getColumn(3).setPreferredWidth(100); // Thời gian
        tblDichVu.getColumnModel().getColumn(4).setPreferredWidth(120); // Loại DV
        tblDichVu.getColumnModel().getColumn(5).setPreferredWidth(300); // Mô tả
    }

    private JPanel createButtonPanel() {
        JPanel pnButton = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        pnButton.setBackground(Color.WHITE);
        pnButton.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        btnThem = createStyledButton("Thêm mới", new Color(34, 139, 34));
        btnSua = createStyledButton("Sửa", new Color(255, 140, 0));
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
    public JTable getTblDichVu() { return tblDichVu; }
    public DefaultTableModel getModel() { return model; }
    public JTextField getTxtTimKiem() { return txtTimKiem; }
    public JComboBox<String> getCboLoaiFilter() { return cboLoaiFilter; }
    public JButton getBtnThem() { return btnThem; }
    public JButton getBtnSua() { return btnSua; }
    public JButton getBtnXoa() { return btnXoa; }
    public JButton getBtnLamMoi() { return btnLamMoi; }
    public JButton getBtnTimKiem() { return btnTimKiem; }
}