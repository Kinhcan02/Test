package View;

import Model.*;
import ShareInfo.Auth;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

public class BanHangView extends JPanel {

    private JComboBox<DichVu> cboDichVu;
    private JComboBox<KhachHang> cboKhachHang;
    private JComboBox<NhanVien> cboNhanVien;
    private JComboBox<String> cboThoiGian;
    private JTextField txtSoLuong;
    private JTable tblChiTiet;
    private DefaultTableModel model;
    private JButton btnThem, btnLuu, btnThemKhachHang, btnXuatQR, btnInHoaDon, btnXoa;
    private JTextArea txtGhiChu;
    private JLabel lblTongTien;
    private final List<ChiTietHoaDon> chiTietList;

    public BanHangView() {
        this.chiTietList = new ArrayList<>();
        initUI();
    }

    private void initUI() {
        setSize(1200, 750);
        setLayout(null);

        // Tiêu đề
        JLabel lblTitle = new JLabel("QUẢN LÝ DỊCH VỤ SPA", JLabel.CENTER);
        lblTitle.setBounds(0, 10, 1200, 30);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(new Color(25, 25, 112));
        add(lblTitle);

        // Khách hàng
        JLabel lblKH = new JLabel("Khách hàng:");
        lblKH.setBounds(30, 60, 80, 25);
        add(lblKH);

        cboKhachHang = new JComboBox<>();
        cboKhachHang.setBounds(120, 60, 250, 25);
        add(cboKhachHang);

        btnThemKhachHang = new JButton("+ Thêm KH");
        btnThemKhachHang.setBounds(380, 60, 100, 25);
        btnThemKhachHang.setBackground(new Color(70, 130, 180));
        btnThemKhachHang.setForeground(Color.WHITE);
        add(btnThemKhachHang);

        // Dịch vụ
        JLabel lblDV = new JLabel("Dịch vụ:");
        lblDV.setBounds(30, 100, 80, 25);
        add(lblDV);

        cboDichVu = new JComboBox<>();
        cboDichVu.setBounds(120, 100, 250, 25);

        // Custom Renderer cho combobox dịch vụ - Chỉ hiển thị tên dịch vụ
        cboDichVu.setRenderer(new DichVuRenderer());
        add(cboDichVu);

        // Thời gian dịch vụ
        JLabel lblThoiGian = new JLabel("Thời gian:");
        lblThoiGian.setBounds(380, 100, 80, 25);
        add(lblThoiGian);

        cboThoiGian = new JComboBox<>(new String[]{"60 phút", "90 phút", "120 phút"});
        cboThoiGian.setBounds(450, 100, 100, 25);
        cboThoiGian.setEnabled(false); // Ban đầu disabled
        add(cboThoiGian);

        JLabel lblSL = new JLabel("Số lượng:");
        lblSL.setBounds(560, 100, 80, 25);
        add(lblSL);

        txtSoLuong = new JTextField("1");
        txtSoLuong.setBounds(640, 100, 80, 25);
        add(txtSoLuong);

        // Nhân viên thực hiện
        JLabel lblNV = new JLabel("NV thực hiện:");
        lblNV.setBounds(30, 140, 80, 25);
        add(lblNV);

        cboNhanVien = new JComboBox<>();
        cboNhanVien.setBounds(120, 140, 250, 25);
        add(cboNhanVien);

        btnThem = new JButton("Thêm vào danh sách");
        btnThem.setBounds(740, 100, 150, 25);
        btnThem.setBackground(new Color(34, 139, 34));
        btnThem.setForeground(Color.WHITE);
        add(btnThem);

        // Bảng chi tiết - Cập nhật cột
        JLabel lblDanhSach = new JLabel("Danh sách dịch vụ đã chọn:");
        lblDanhSach.setBounds(30, 180, 200, 25);
        lblDanhSach.setFont(new Font("Arial", Font.BOLD, 14));
        add(lblDanhSach);

        String[] cols = {"Mã DV", "Tên dịch vụ", "Thời gian", "Đơn giá", "Số lượng", "Nhân viên", "Thành tiền"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblChiTiet = new JTable(model);
        tblChiTiet.setSelectionBackground(new Color(173, 216, 230));
        tblChiTiet.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane sp = new JScrollPane(tblChiTiet);
        sp.setBounds(30, 210, 1100, 250);
        add(sp);

        // Nút xóa dịch vụ
        btnXoa = new JButton("Xóa dịch vụ");
        btnXoa.setBounds(900, 470, 120, 30);
        btnXoa.setBackground(new Color(220, 20, 60));
        btnXoa.setForeground(Color.WHITE);
        add(btnXoa);

        // Tổng tiền
        JLabel lblTong = new JLabel("Tổng tiền:");
        lblTong.setBounds(30, 480, 80, 25);
        lblTong.setFont(new Font("Arial", Font.BOLD, 14));
        add(lblTong);

        lblTongTien = new JLabel("0 VND");
        lblTongTien.setBounds(120, 480, 200, 25);
        lblTongTien.setFont(new Font("Arial", Font.BOLD, 16));
        lblTongTien.setForeground(new Color(178, 34, 34));
        add(lblTongTien);

        // Ghi chú
        JLabel lblGhiChu = new JLabel("Ghi chú:");
        lblGhiChu.setBounds(30, 520, 80, 25);
        add(lblGhiChu);

        txtGhiChu = new JTextArea();
        txtGhiChu.setLineWrap(true);
        txtGhiChu.setWrapStyleWord(true);
        JScrollPane spGhiChu = new JScrollPane(txtGhiChu);
        spGhiChu.setBounds(120, 520, 400, 80);
        add(spGhiChu);

        // Panel nút bấm
        JPanel panelButton = new JPanel();
        panelButton.setBounds(600, 520, 500, 120);
        panelButton.setLayout(new GridLayout(2, 2, 10, 10));
        panelButton.setBackground(new Color(240, 248, 255));

        btnXuatQR = new JButton("Xuất QR Code");
        btnXuatQR.setBackground(new Color(255, 140, 0));
        btnXuatQR.setForeground(Color.WHITE);

        btnInHoaDon = new JButton("In Hóa đơn PDF");
        btnInHoaDon.setBackground(new Color(75, 0, 130));
        btnInHoaDon.setForeground(Color.WHITE);

        btnLuu = new JButton("Lưu Hóa đơn");
        btnLuu.setBackground(new Color(50, 205, 50));
        btnLuu.setForeground(Color.WHITE);

        panelButton.add(btnXuatQR);
        panelButton.add(btnInHoaDon);
        panelButton.add(btnLuu);

        add(panelButton);

        // Hướng dẫn
        JLabel lblHuongDan = new JLabel("💡 Chọn dịch vụ và click 'Xóa dịch vụ' hoặc Double-click để xóa");
        lblHuongDan.setBounds(30, 610, 500, 20);
        lblHuongDan.setForeground(Color.GRAY);
        add(lblHuongDan);

        JLabel lblHuongDan2 = new JLabel("💡 Đảm bảo chọn khách hàng trước khi lưu hóa đơn");
        lblHuongDan2.setBounds(30, 630, 400, 20);
        lblHuongDan2.setForeground(Color.GRAY);
        add(lblHuongDan2);
    }

    // Custom Renderer cho combobox dịch vụ
    private class DichVuRenderer extends DefaultListCellRenderer {

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

            if (value instanceof DichVu) {
                DichVu dv = (DichVu) value;
                // Chỉ hiển thị tên dịch vụ, không hiển thị giá
                setText(dv.getTenDV());

                // Thêm tooltip với thông tin chi tiết
                String tooltip = String.format("<html>"
                        + "<b>%s</b><br>"
                        + "Giá gốc: %,d VND<br>"
                        + "Thời gian: %s<br>"
                        + "Loại: %s<br>"
                        + "Mô tả: %s"
                        + "</html>",
                        dv.getTenDV(),
                        (int) dv.getDonGia(),
                        dv.getThoiGianThucHien(),
                        dv.getLoaiDV(),
                        dv.getMoTa() != null ? dv.getMoTa() : "Không có mô tả");

                setToolTipText(tooltip);
            } else if (value == null) {
                setText("Chọn dịch vụ...");
                setToolTipText("Vui lòng chọn một dịch vụ");
            }

            // Thiết lập màu sắc khi được chọn
            if (isSelected) {
                setBackground(new Color(173, 216, 230)); // Màu xanh nhạt khi chọn
                setForeground(Color.BLACK);
            } else {
                setBackground(Color.WHITE);
                setForeground(Color.BLACK);
            }

            // Thiết lập font
            setFont(new Font("Arial", Font.PLAIN, 14));

            return this;
        }
    }

    // Phương thức xác nhận thoát cửa sổ bán hàng
    // Getter methods mới
    public JComboBox<String> getCboThoiGian() {
        return cboThoiGian;
    }
    
    // Getter methods cũ
    public JComboBox<DichVu> getCboDichVu() {
        return cboDichVu;
    }

    public JComboBox<KhachHang> getCboKhachHang() {
        return cboKhachHang;
    }

    public JComboBox<NhanVien> getCboNhanVien() {
        return cboNhanVien;
    }

    public JTextField getTxtSoLuong() {
        return txtSoLuong;
    }

    public JTable getTblChiTiet() {
        return tblChiTiet;
    }

    public DefaultTableModel getModel() {
        return model;
    }

    public JButton getBtnThem() {
        return btnThem;
    }

    public JButton getBtnLuu() {
        return btnLuu;
    }

    public JButton getBtnThemKhachHang() {
        return btnThemKhachHang;
    }

    public JButton getBtnXuatQR() {
        return btnXuatQR;
    }

    public JButton getBtnInHoaDon() {
        return btnInHoaDon;
    }

    public JButton getBtnXoa() {
        return btnXoa;
    }

    public JTextArea getTxtGhiChu() {
        return txtGhiChu;
    }

    public JLabel getLblTongTien() {
        return lblTongTien;
    }

    public List<ChiTietHoaDon> getChiTietList() {
        return chiTietList;
    }
}
