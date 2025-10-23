package View;

import javax.swing.*;
import java.awt.*;
import java.util.Calendar;

public class ThongKeView extends JPanel {

    private JComboBox<Integer> cboNam;
    private JButton btnThongKe, btnXuatBaoCao;
    private JTextArea txtKetQua;
    private JTabbedPane tabbedPane;
    private JPanel pnTongQuan, pnDoanhThu, pnDichVu, pnNhanVien, pnHoaDonNhanVien;
    private JTextField txtDateFrom, txtDateTo;
    private JComboBox<String> cboNhanVien;
    private JButton btnXemHoaDon, btnChonLaiNhanVien;
    private JLabel lblThongTinNhanVien;

    public ThongKeView() {
        initUI();
    }

    private void initUI() {
        setSize(1200, 750);
        setLayout(new BorderLayout(10, 10));

        // Panel tiêu đề
        JPanel pnTitle = createTitlePanel();
        add(pnTitle, BorderLayout.NORTH);

        // Panel điều khiển
        JPanel pnControl = createControlPanel();
        add(pnControl, BorderLayout.NORTH);

        // Tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 12));

        // Tạo các tab
        createTabs();

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createTitlePanel() {
        JPanel pnTitle = new JPanel();
        pnTitle.setBackground(new Color(25, 25, 112));
        pnTitle.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

        JLabel lblTitle = new JLabel("THỐNG KÊ BÁO CÁO");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        pnTitle.add(lblTitle);

        return pnTitle;
    }

    private JPanel createControlPanel() {
        JPanel pnControl = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        pnControl.setBackground(Color.WHITE);
        pnControl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Ngày bắt đầu
        JLabel lblFrom = new JLabel("Từ ngày:");
        lblFrom.setFont(new Font("Arial", Font.BOLD, 12));
        pnControl.add(lblFrom);

        txtDateFrom = new JTextField(10);
        txtDateFrom.setText("01/01/2024");
        txtDateFrom.setPreferredSize(new Dimension(100, 30));
        pnControl.add(txtDateFrom);

        // Ngày kết thúc
        JLabel lblTo = new JLabel("Đến ngày:");
        lblTo.setFont(new Font("Arial", Font.BOLD, 12));
        pnControl.add(lblTo);

        txtDateTo = new JTextField(10);
        Calendar cal = Calendar.getInstance();
        String currentDate = String.format("%02d/%02d/%d",
                cal.get(Calendar.DAY_OF_MONTH),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.YEAR));
        txtDateTo.setText(currentDate);
        txtDateTo.setPreferredSize(new Dimension(100, 30));
        pnControl.add(txtDateTo);

        // Năm
        JLabel lblNam = new JLabel("Năm:");
        lblNam.setFont(new Font("Arial", Font.BOLD, 12));
        pnControl.add(lblNam);

        cboNam = new JComboBox<>();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int year = currentYear - 5; year <= currentYear; year++) {
            cboNam.addItem(year);
        }
        cboNam.setSelectedItem(currentYear);
        cboNam.setPreferredSize(new Dimension(80, 30));
        pnControl.add(cboNam);

        // Nút hôm nay
        JButton btnToday = createStyledButton("Hôm nay", new Color(70, 130, 180));
        btnToday.setPreferredSize(new Dimension(90, 30));
        btnToday.addActionListener(e -> {
            Calendar today = Calendar.getInstance();
            String todayStr = String.format("%02d/%02d/%d",
                    today.get(Calendar.DAY_OF_MONTH),
                    today.get(Calendar.MONTH) + 1,
                    today.get(Calendar.YEAR));
            txtDateTo.setText(todayStr);
        });
        pnControl.add(btnToday);

        // Nút thống kê
        btnThongKe = createStyledButton("Thống kê", new Color(34, 139, 34));
        btnThongKe.setPreferredSize(new Dimension(100, 30));
        pnControl.add(btnThongKe);

        // Nút xuất báo cáo
        btnXuatBaoCao = createStyledButton("Xuất báo cáo", new Color(255, 140, 0));
        btnXuatBaoCao.setPreferredSize(new Dimension(120, 30));
        pnControl.add(btnXuatBaoCao);

        return pnControl;
    }

    private void createTabs() {
        // Tab tổng quan
        pnTongQuan = createTongQuanPanel();
        tabbedPane.addTab("Tổng quan", pnTongQuan);

        // Tab doanh thu
        pnDoanhThu = createDoanhThuPanel();
        tabbedPane.addTab("Doanh thu", pnDoanhThu);

        // Tab dịch vụ
        pnDichVu = createDichVuPanel();
        tabbedPane.addTab("Dịch vụ", pnDichVu);

        // Tab nhân viên
        pnNhanVien = createNhanVienPanel();
        tabbedPane.addTab("Nhân viên", pnNhanVien);

        // Tab hóa đơn nhân viên
        pnHoaDonNhanVien = createHoaDonNhanVienPanel();
        tabbedPane.addTab("Hóa đơn NV", pnHoaDonNhanVien);
    }

    private JPanel createTongQuanPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // Kết quả chi tiết
        txtKetQua = new JTextArea();
        txtKetQua.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtKetQua.setEditable(false);
        txtKetQua.setText("Chọn khoảng thời gian và nhấn 'Thống kê' để xem báo cáo chi tiết...\n\n");
        txtKetQua.setBackground(new Color(248, 248, 248));

        JScrollPane scrollPane = new JScrollPane(txtKetQua);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Thống kê tổng quan"));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDoanhThuPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // Panel doanh thu sẽ được ThongKeController cập nhật
        pnDoanhThu = new JPanel(new BorderLayout());
        pnDoanhThu.setBackground(Color.WHITE);

        JTextArea txtDoanhThu = new JTextArea();
        txtDoanhThu.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtDoanhThu.setEditable(false);
        txtDoanhThu.setText("DOANH THU THEO THÁNG\n\n"
                + "Dữ liệu doanh thu sẽ được hiển thị tại đây sau khi thống kê...");

        JScrollPane scrollPane = new JScrollPane(txtDoanhThu);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Doanh thu theo tháng"));
        pnDoanhThu.add(scrollPane, BorderLayout.CENTER);

        panel.add(pnDoanhThu, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDichVuPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // Panel dịch vụ sẽ được ThongKeController cập nhật
        pnDichVu = new JPanel(new BorderLayout());
        pnDichVu.setBackground(Color.WHITE);

        JTextArea txtDichVu = new JTextArea();
        txtDichVu.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtDichVu.setEditable(false);
        txtDichVu.setText("TOP DỊCH VỤ CHẠY NHẤT\n\n"
                + "Dữ liệu dịch vụ sẽ được hiển thị tại đây sau khi thống kê...");

        JScrollPane scrollPane = new JScrollPane(txtDichVu);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Top dịch vụ"));
        pnDichVu.add(scrollPane, BorderLayout.CENTER);

        panel.add(pnDichVu, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createNhanVienPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // Panel nhân viên sẽ được ThongKeController cập nhật
        pnNhanVien = new JPanel(new BorderLayout());
        pnNhanVien.setBackground(Color.WHITE);

        JTextArea txtNhanVien = new JTextArea();
        txtNhanVien.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtNhanVien.setEditable(false);
        txtNhanVien.setText("THỐNG KÊ HOÁ CỦA TẤT CẢ NHÂN VIÊN\n\n"
                + "Dữ liệu nhân viên sẽ được hiển thị tại đây sau khi thống kê...");

        JScrollPane scrollPane = new JScrollPane(txtNhanVien);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Hoá đơn của tất cả nhân viên"));
        pnNhanVien.add(scrollPane, BorderLayout.CENTER);

        panel.add(pnNhanVien, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createHoaDonNhanVienPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel chọn nhân viên
        JPanel pnSelectNV = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        pnSelectNV.setBackground(Color.WHITE);
        pnSelectNV.setBorder(BorderFactory.createTitledBorder("Chọn nhân viên"));

        JLabel lblNhanVien = new JLabel("Nhân viên:");
        lblNhanVien.setFont(new Font("Arial", Font.BOLD, 12));
        pnSelectNV.add(lblNhanVien);

        cboNhanVien = new JComboBox<>();
        cboNhanVien.setPreferredSize(new Dimension(200, 30));
        pnSelectNV.add(cboNhanVien);

        btnXemHoaDon = createStyledButton("Xem hóa đơn", new Color(70, 130, 180));
        btnXemHoaDon.setPreferredSize(new Dimension(120, 30));
        pnSelectNV.add(btnXemHoaDon);

        btnChonLaiNhanVien = createStyledButton("Chọn lại", new Color(255, 140, 0));
        btnChonLaiNhanVien.setPreferredSize(new Dimension(100, 30));
        btnChonLaiNhanVien.setEnabled(false);
        pnSelectNV.add(btnChonLaiNhanVien);

        panel.add(pnSelectNV, BorderLayout.NORTH);

        // Thông tin nhân viên
        JPanel pnThongTin = new JPanel(new BorderLayout());
        pnThongTin.setBackground(Color.WHITE);
        pnThongTin.setBorder(BorderFactory.createTitledBorder("Thông tin nhân viên"));

        lblThongTinNhanVien = new JLabel("Chưa chọn nhân viên", JLabel.CENTER);
        lblThongTinNhanVien.setFont(new Font("Arial", Font.BOLD, 14));
        lblThongTinNhanVien.setForeground(new Color(70, 130, 180));
        lblThongTinNhanVien.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        pnThongTin.add(lblThongTinNhanVien, BorderLayout.CENTER);

        panel.add(pnThongTin, BorderLayout.CENTER);

        // Panel hiển thị hóa đơn
        pnHoaDonNhanVien = new JPanel(new BorderLayout());
        pnHoaDonNhanVien.setBackground(Color.WHITE);
        pnHoaDonNhanVien.setBorder(BorderFactory.createTitledBorder("Danh sách hóa đơn"));

        JTextArea txtHoaDon = new JTextArea();
        txtHoaDon.setFont(new Font("Monospaced", Font.PLAIN, 11));
        txtHoaDon.setEditable(false);
        txtHoaDon.setText("Chọn nhân viên và nhấn 'Xem hóa đơn' để xem chi tiết hóa đơn...");

        JScrollPane scrollHoaDon = new JScrollPane(txtHoaDon);
        pnHoaDonNhanVien.add(scrollHoaDon, BorderLayout.CENTER);

        panel.add(pnHoaDonNhanVien, BorderLayout.SOUTH);

        return panel;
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
    public JComboBox<Integer> getCboNam() {
        return cboNam;
    }

    public JButton getBtnThongKe() {
        return btnThongKe;
    }

    public JButton getBtnXuatBaoCao() {
        return btnXuatBaoCao;
    }

    public JTextArea getTxtKetQua() {
        return txtKetQua;
    }

    public JTextField getTxtDateFrom() {
        return txtDateFrom;
    }

    public JTextField getTxtDateTo() {
        return txtDateTo;
    }

    public JComboBox<String> getCboNhanVien() {
        return cboNhanVien;
    }

    public JButton getBtnXemHoaDon() {
        return btnXemHoaDon;
    }

    public JButton getBtnChonLaiNhanVien() {
        return btnChonLaiNhanVien;
    }

    public JLabel getLblThongTinNhanVien() {
        return lblThongTinNhanVien;
    }

    public JTabbedPane getTabbedPane() {
        return tabbedPane;
    }

    public JPanel getPnTongQuan() {
        return pnTongQuan;
    }

    public JPanel getPnDoanhThu() {
        return pnDoanhThu;
    }

    public JPanel getPnDichVu() {
        return pnDichVu;
    }

    public JPanel getPnNhanVien() {
        return pnNhanVien;
    }

    public JPanel getPnHoaDonNhanVien() {
        return pnHoaDonNhanVien;
    }
}
