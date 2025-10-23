package Controller;

import Model.*;
import Repository.*;
import Service.BanHangService;
import ShareInfo.Auth;
import View.BanHangView;
import Utils.QRGenerator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;

public class BanHangController {

    private final DichVuRepository dvRepo;
    private final KhachHangRepository khRepo;
    private final NhanVienRepository nvRepo;
    private final HoaDonRepository hdRepo;
    private final ChiTietHoaDonRepository cthdRepo;
    private final BanHangService banHangService;
    private final BanHangView view;

    public BanHangController(BanHangView view) {
        this.view = view;
        this.dvRepo = new DichVuRepository();
        this.khRepo = new KhachHangRepository();
        this.nvRepo = new NhanVienRepository();
        this.hdRepo = new HoaDonRepository();
        this.cthdRepo = new ChiTietHoaDonRepository();
        this.banHangService = new BanHangService();

        loadThoiGianComboBox();
        initController();
    }

    private void initController() {
        loadDichVu();
        loadKhachHang();
        loadNhanVien();

        view.getBtnThem().addActionListener(e -> themDichVu());
        view.getBtnLuu().addActionListener(e -> luuHoaDon());
        view.getBtnThemKhachHang().addActionListener(e -> themKhachHang());
        view.getBtnXuatQR().addActionListener(e -> xuatQR());
        view.getBtnInHoaDon().addActionListener(e -> inHoaDonPDF());
        view.getBtnXoa().addActionListener(e -> xoaDichVu());

        // Sự kiện khi chọn dịch vụ - kích hoạt combobox thời gian
        view.getCboDichVu().addActionListener(e -> {
            DichVu dv = (DichVu) view.getCboDichVu().getSelectedItem();
            if (dv != null) {
                view.getCboThoiGian().setEnabled(true);
                loadNhanVienTheoDichVu();
            } else {
                view.getCboThoiGian().setEnabled(false);
            }
        });

        // Double click để xóa dịch vụ khỏi bảng
        view.getTblChiTiet().addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    xoaDichVu();
                }
            }
        });
    }

    public void loadThoiGianComboBox() {
        List<DichVu> dsDichVu = banHangService.layTatCaDichVu(); // gọi service để lấy danh sách
        Set<Integer> thoiGianSet = new LinkedHashSet<>();

        // Loại bỏ trùng và chỉ lấy giá trị hợp lệ
        for (DichVu dv : dsDichVu) {
            if (dv != null && dv.getThoiGianThucHien() > 0) {
                thoiGianSet.add(dv.getThoiGianThucHien());
            }
        }

        // Nạp dữ liệu vào combo box
        JComboBox<String> cbo = view.getCboThoiGian();
        cbo.removeAllItems();
        for (Integer tg : thoiGianSet) {
            cbo.addItem(tg + " phút"); // Hiển thị có đơn vị phút
        }
    }


    private void loadDichVu() {
        JComboBox<DichVu> cbo = view.getCboDichVu();
        cbo.removeAllItems();
        List<DichVu> list = dvRepo.getAll();
        for (DichVu dv : list) {
            // Chỉ thêm dịch vụ vào combobox, không hiển thị giá
            cbo.addItem(dv);
        }
    }

    private void hienThiThongTinDichVu(DichVu dv) {
        // Có thể hiển thị thông tin dịch vụ ở đây nếu cần
        // Ví dụ: trong tooltip hoặc label thông tin
        String tooltip = String.format("Giá gốc: %,d VND\nThời gian: %s\nMô tả: %s",
                (int) dv.getDonGia(), dv.getThoiGianThucHien(), dv.getMoTa());
        view.getCboDichVu().setToolTipText(tooltip);
    }

    private void loadKhachHang() {
        JComboBox<KhachHang> cbo = view.getCboKhachHang();
        cbo.removeAllItems();
        List<KhachHang> list = khRepo.getAll();
        for (KhachHang kh : list) {
            cbo.addItem(kh);
        }
    }

    private void loadNhanVien() {
        JComboBox<NhanVien> cbo = view.getCboNhanVien();
        cbo.removeAllItems();

        // Load tất cả nhân viên thay vì theo chuyên môn
        List<NhanVien> list = nvRepo.getAllFull();
        for (NhanVien nv : list) {
            cbo.addItem(nv);
        }

        // Thêm item mặc định nếu có nhân viên
        if (!list.isEmpty()) {
            cbo.setSelectedIndex(0);
        }
    }

    private void loadNhanVienTheoDichVu() {
        DichVu dv = (DichVu) view.getCboDichVu().getSelectedItem();
        if (dv != null) {
            JComboBox<NhanVien> cbo = view.getCboNhanVien();
            cbo.removeAllItems();
            List<NhanVien> list = nvRepo.getNhanVienTheoChuyenMon(dv.getLoaiDV());
            for (NhanVien nv : list) {
                cbo.addItem(nv);
            }
            if (!list.isEmpty()) {
                cbo.setSelectedIndex(0);
            }
        }
    }

    private void themDichVu() {
        DichVu dv = (DichVu) view.getCboDichVu().getSelectedItem();
        NhanVien nv = (NhanVien) view.getCboNhanVien().getSelectedItem();
        String thoiGian = (String) view.getCboThoiGian().getSelectedItem();

        if (dv == null) {
            JOptionPane.showMessageDialog(view, "Vui lòng chọn dịch vụ!");
            return;
        }

        if (nv == null) {
            JOptionPane.showMessageDialog(view, "Vui lòng chọn nhân viên thực hiện!");
            return;
        }

        if (thoiGian == null) {
            JOptionPane.showMessageDialog(view, "Vui lòng chọn thời gian dịch vụ!");
            return;
        }

        try {
            int sl = Integer.parseInt(view.getTxtSoLuong().getText());
            if (sl <= 0) {
                JOptionPane.showMessageDialog(view, "Số lượng phải lớn hơn 0!");
                return;
            }

            // Tính giá theo thời gian
            double donGia = tinhGiaTheoThoiGian(dv.getDonGia(), thoiGian);
            double thanhTien = sl * donGia;

            // Xác nhận thêm dịch vụ
            int confirm = JOptionPane.showConfirmDialog(
                    view,
                    "Thêm dịch vụ: " + dv.getTenDV() + "\n"
                    + "Thời gian: " + thoiGian + "\n"
                    + "Đơn giá: " + String.format("%,.0f", donGia) + " VND\n"
                    + "Số lượng: " + sl + "\n"
                    + "Nhân viên: " + nv.getTenNV() + "\n"
                    + "Thành tiền: " + String.format("%,.0f", thanhTien) + " VND",
                    "Xác nhận thêm dịch vụ",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            ChiTietHoaDon ct = new ChiTietHoaDon();
            ct.setMaDV(dv.getMaDV());
            ct.setMaNVThucHien(nv.getMaNV());
            ct.setSoLuong(sl);
            ct.setDonGia(donGia);
            ct.setThanhTien(thanhTien);
            ct.setGhiChu("Thời gian: " + thoiGian); // Lưu thời gian vào ghi chú

            view.getChiTietList().add(ct);

            DefaultTableModel model = view.getModel();
            model.addRow(new Object[]{
                dv.getMaDV(),
                dv.getTenDV(),
                thoiGian,
                String.format("%,.0f", donGia) + " VND",
                sl,
                nv.getTenNV(),
                String.format("%,.0f", thanhTien) + " VND"
            });

            // Cập nhật tổng tiền
            capNhatTongTien();

            // Reset số lượng về 1
            view.getTxtSoLuong().setText("1");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(view, "Số lượng phải là số hợp lệ!");
        }
    }

    private double tinhGiaTheoThoiGian(double giaGoc, String thoiGian) {
        switch (thoiGian) {
            case "60 phút":
                return giaGoc;
            case "90 phút":
                return giaGoc * 1.5; // Tăng 50%
            case "120 phút":
                return giaGoc * 2.0; // Tăng 100%
            default:
                return giaGoc;
        }
    }

    private void xoaDichVu() {
        int selectedRow = view.getTblChiTiet().getSelectedRow();
        if (selectedRow >= 0) {
            DefaultTableModel model = view.getModel();
            String tenDichVu = (String) model.getValueAt(selectedRow, 1);
            String thoiGian = (String) model.getValueAt(selectedRow, 2);

            // Sửa lỗi: Ép kiểu đúng cách
            Object soLuongObj = model.getValueAt(selectedRow, 4);
            int soLuong = 0;
            if (soLuongObj instanceof Integer) {
                soLuong = (Integer) soLuongObj;
            } else if (soLuongObj instanceof String) {
                soLuong = Integer.parseInt(soLuongObj.toString());
            }

            Object thanhTienObj = model.getValueAt(selectedRow, 6);
            double thanhTien = 0;
            if (thanhTienObj instanceof Double) {
                thanhTien = (Double) thanhTienObj;
            } else if (thanhTienObj instanceof String) {
                String thanhTienStr = thanhTienObj.toString().replace(",", "").replace(" VND", "").trim();
                thanhTien = Double.parseDouble(thanhTienStr);
            }

            int confirm = JOptionPane.showConfirmDialog(
                    view,
                    "Bạn có chắc muốn xóa dịch vụ này?\n"
                    + "Dịch vụ: " + tenDichVu + "\n"
                    + "Thời gian: " + thoiGian + "\n"
                    + "Số lượng: " + soLuong + "\n"
                    + "Thành tiền: " + String.format("%,.0f", thanhTien) + " VND",
                    "Xác nhận xóa dịch vụ",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {
                view.getChiTietList().remove(selectedRow);
                model.removeRow(selectedRow);
                capNhatTongTien();
                JOptionPane.showMessageDialog(view, "Đã xóa dịch vụ khỏi danh sách!");
            }
        } else {
            JOptionPane.showMessageDialog(view, "Vui lòng chọn một dịch vụ để xóa!");
        }
    }

    private void capNhatTongTien() {
        double tongTien = view.getChiTietList().stream()
                .mapToDouble(ChiTietHoaDon::getThanhTien)
                .sum();
        view.getLblTongTien().setText(String.format("%,.0f", tongTien) + " VND");
    }

    private void themKhachHang() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));

        JTextField txtTenKH = new JTextField();
        JTextField txtSDT = new JTextField();
        JTextField txtEmail = new JTextField();
        JComboBox<String> cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
        JTextArea txtGhiChu = new JTextArea(3, 20);
        JScrollPane scrollGhiChu = new JScrollPane(txtGhiChu);

        panel.add(new JLabel("Tên khách hàng:"));
        panel.add(txtTenKH);
        panel.add(new JLabel("Số điện thoại:"));
        panel.add(txtSDT);
        panel.add(new JLabel("Email:"));
        panel.add(txtEmail);
        panel.add(new JLabel("Giới tính:"));
        panel.add(cboGioiTinh);
        panel.add(new JLabel("Ghi chú:"));
        panel.add(scrollGhiChu);

        int result = JOptionPane.showConfirmDialog(view, panel, "Thêm khách hàng mới",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            if (txtTenKH.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(view, "Tên khách hàng không được để trống!");
                return;
            }

            // Xác nhận thông tin khách hàng
            int confirm = JOptionPane.showConfirmDialog(
                    view,
                    "Xác nhận thêm khách hàng:\n"
                    + "Tên: " + txtTenKH.getText().trim() + "\n"
                    + "SĐT: " + txtSDT.getText().trim() + "\n"
                    + "Email: " + txtEmail.getText().trim() + "\n"
                    + "Giới tính: " + cboGioiTinh.getSelectedItem().toString(),
                    "Xác nhận thêm khách hàng",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            KhachHang kh = new KhachHang();
            kh.setTenKH(txtTenKH.getText().trim());
            kh.setSdt(txtSDT.getText().trim());
            kh.setEmail(txtEmail.getText().trim());
            kh.setGioiTinh(cboGioiTinh.getSelectedItem().toString());
            kh.setGhiChu(txtGhiChu.getText().trim());

            int maKH = khRepo.insert(kh);
            if (maKH != -1) {
                kh.setMaKH(maKH);
                view.getCboKhachHang().addItem(kh);
                view.getCboKhachHang().setSelectedItem(kh);
                JOptionPane.showMessageDialog(view, "Thêm khách hàng thành công!");
            } else {
                JOptionPane.showMessageDialog(view, "Lỗi khi thêm khách hàng!");
            }
        }
    }

    private void luuHoaDon() {
        if (view.getChiTietList().isEmpty()) {
            JOptionPane.showMessageDialog(view, "Vui lòng thêm ít nhất một dịch vụ!");
            return;
        }

        KhachHang kh = (KhachHang) view.getCboKhachHang().getSelectedItem();
        if (kh == null) {
            JOptionPane.showMessageDialog(view, "Vui lòng chọn khách hàng!");
            return;
        }

        // Xác nhận lưu hóa đơn
        StringBuilder confirmMessage = new StringBuilder();
        confirmMessage.append("Xác nhận lưu hóa đơn:\n\n");
        confirmMessage.append("Khách hàng: ").append(kh.getTenKH()).append("\n");
        confirmMessage.append("Số dịch vụ: ").append(view.getChiTietList().size()).append("\n");
        confirmMessage.append("Tổng tiền: ").append(view.getLblTongTien().getText()).append("\n\n");
        confirmMessage.append("Chi tiết dịch vụ:\n");

        for (int i = 0; i < view.getChiTietList().size(); i++) {
            ChiTietHoaDon ct = view.getChiTietList().get(i);
            DichVu dv = dvRepo.getById(ct.getMaDV());
            NhanVien nv = nvRepo.getById(ct.getMaNVThucHien());
            String tenDV = (dv != null) ? dv.getTenDV() : "Không rõ";

            // Lấy thời gian từ ghi chú
            String thoiGian = "60 phút";
            if (ct.getGhiChu() != null && ct.getGhiChu().contains("Thời gian:")) {
                thoiGian = ct.getGhiChu().replace("Thời gian:", "").trim();
            }

            confirmMessage.append(i + 1).append(". ").append(tenDV)
                    .append(" - ").append(thoiGian)
                    .append(" - ").append(ct.getSoLuong()).append(" lần\n");
        }

        int confirm = JOptionPane.showConfirmDialog(
                view,
                confirmMessage.toString(),
                "Xác nhận lưu hóa đơn",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int maHD = banHangService.taoHoaDon(
                    Auth.maTaiKhoan,
                    kh.getMaKH(),
                    view.getChiTietList(),
                    view.getTxtGhiChu().getText()
            );

            if (maHD != -1) {
                JOptionPane.showMessageDialog(view,
                        "Lưu hóa đơn thành công!\nMã HD: " + maHD
                        + "\nTổng tiền: " + view.getLblTongTien().getText());

                // Reset form
                resetForm();
            } else {
                JOptionPane.showMessageDialog(view, "Lỗi khi lưu hóa đơn!");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(view, "Lỗi: " + ex.getMessage());
        }
    }

    private void xuatQR() {
        if (view.getChiTietList().isEmpty()) {
            JOptionPane.showMessageDialog(view, "Chưa có dịch vụ nào trong hóa đơn!");
            return;
        }

        // Xác nhận xuất QR
        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Bạn có muốn xuất mã QR cho hóa đơn này?\n"
                + "Tổng tiền: " + view.getLblTongTien().getText() + "\n"
                + "Số dịch vụ: " + view.getChiTietList().size(),
                "Xác nhận xuất QR Code",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            // Lấy thông tin khách hàng
            KhachHang kh = (KhachHang) view.getCboKhachHang().getSelectedItem();
            String tenKH = (kh != null) ? kh.getTenKH() : "Khách lẻ";

            // Tạo nội dung QR code chi tiết và rõ ràng
            StringBuilder qrContent = new StringBuilder();
            qrContent.append("=== SPA BEAUTY CENTER ===\n");
            qrContent.append("HÓA ĐƠN DỊCH VỤ\n\n");
            qrContent.append("Khách hàng: ").append(tenKH).append("\n");
            qrContent.append("Thời gian: ").append(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date())).append("\n");
            qrContent.append("Số dịch vụ: ").append(view.getChiTietList().size()).append("\n");
            qrContent.append("Tổng tiền: ").append(view.getLblTongTien().getText()).append("\n\n");

            // Thêm chi tiết dịch vụ
            qrContent.append("Chi tiết dịch vụ:\n");
            int stt = 1;
            for (ChiTietHoaDon ct : view.getChiTietList()) {
                DichVu dv = dvRepo.getById(ct.getMaDV());
                NhanVien nv = nvRepo.getById(ct.getMaNVThucHien());

                String tenDV = (dv != null) ? dv.getTenDV() : "Không rõ";
                String tenNV = (nv != null) ? nv.getTenNV() : "Không rõ";

                // Lấy thời gian từ ghi chú
                String thoiGian = "60 phút";
                if (ct.getGhiChu() != null && ct.getGhiChu().contains("Thời gian:")) {
                    thoiGian = ct.getGhiChu().replace("Thời gian:", "").trim();
                }

                qrContent.append(stt).append(". ").append(tenDV)
                        .append(" - ").append(thoiGian)
                        .append(" - SL: ").append(ct.getSoLuong())
                        .append(" - NV: ").append(tenNV)
                        .append(" - ").append(String.format("%,.0f", ct.getThanhTien())).append(" VND\n");
                stt++;
            }

            qrContent.append("\nCảm ơn quý khách!");

            String path = "QRCode_Spa_" + System.currentTimeMillis() + ".png";

            // Cấu hình mã hóa QR code rõ ràng hơn
            java.util.Hashtable<EncodeHintType, Object> hints = new java.util.Hashtable<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 1);

            BitMatrix matrix = new MultiFormatWriter().encode(
                    qrContent.toString(),
                    BarcodeFormat.QR_CODE,
                    400,
                    400,
                    hints
            );

            Path filePath = FileSystems.getDefault().getPath(path);
            MatrixToImageWriter.writeToPath(matrix, "PNG", filePath);

            JOptionPane.showMessageDialog(view, "Xuất mã QR thành công: " + path);

            // Hiển thị QR code
            hienThiQRCode(path, qrContent.toString());

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(view, "Lỗi khi xuất mã QR: " + e.getMessage());
        }
    }

    private void hienThiQRCode(String filePath, String qrContent) {
        JFrame qrFrame = new JFrame("Mã QR - SPA Beauty Center");
        qrFrame.setSize(400, 500);
        qrFrame.setLocationRelativeTo(view);
        qrFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        try {
            BufferedImage img = ImageIO.read(new File(filePath));
            ImageIcon icon = new ImageIcon(img);
            JLabel lblQR = new JLabel(icon);

            JPanel panel = new JPanel(new BorderLayout());
            panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            // Tiêu đề
            JLabel lblTitle = new JLabel("Mã QR Hóa đơn Spa", JLabel.CENTER);
            lblTitle.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 16));
            panel.add(lblTitle, BorderLayout.NORTH);

            // QR code
            JPanel qrPanel = new JPanel();
            qrPanel.add(lblQR);
            panel.add(qrPanel, BorderLayout.CENTER);

            // Nội dung QR (có thể xem trước)
            JTextArea txtContent = new JTextArea(6, 30);
            txtContent.setText("Nội dung khi quét QR:\n" + qrContent);
            txtContent.setEditable(false);
            txtContent.setLineWrap(true);
            txtContent.setWrapStyleWord(true);
            txtContent.setBackground(new Color(240, 240, 240));
            JScrollPane scrollContent = new JScrollPane(txtContent);

            JLabel lblContent = new JLabel("Nội dung QR code:");
            lblContent.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 12));

            JPanel contentPanel = new JPanel(new BorderLayout());
            contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
            contentPanel.add(lblContent, BorderLayout.NORTH);
            contentPanel.add(scrollContent, BorderLayout.CENTER);

            panel.add(contentPanel, BorderLayout.SOUTH);

            qrFrame.add(panel);
            qrFrame.setVisible(true);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(view, "Lỗi khi hiển thị QR code: " + e.getMessage());
        }
    }

    private void inHoaDonPDF() {
        if (view.getChiTietList().isEmpty()) {
            JOptionPane.showMessageDialog(view, "Chưa có dịch vụ nào trong hóa đơn!");
            return;
        }

        KhachHang kh = (KhachHang) view.getCboKhachHang().getSelectedItem();
        if (kh == null) {
            JOptionPane.showMessageDialog(view, "Vui lòng chọn khách hàng!");
            return;
        }

        // Xác nhận in hóa đơn
        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Bạn có muốn in hóa đơn PDF?\n"
                + "Khách hàng: " + kh.getTenKH() + "\n"
                + "Tổng tiền: " + view.getLblTongTien().getText() + "\n"
                + "Số dịch vụ: " + view.getChiTietList().size(),
                "Xác nhận in hóa đơn PDF",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            // Tạo hóa đơn tạm để in
            HoaDon hd = new HoaDon();
            hd.setNgayLap(new Timestamp(System.currentTimeMillis()));
            hd.setMaNV(Auth.maTaiKhoan);
            hd.setMaKH(kh.getMaKH());
            hd.setTongTien(view.getChiTietList().stream().mapToDouble(ChiTietHoaDon::getThanhTien).sum());
            hd.setGhiChu(view.getTxtGhiChu().getText());

            inHoaDonPDF(hd, view.getChiTietList(), Auth.tenDangNhap, kh.getTenKH());
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(view, "Lỗi khi in hóa đơn!");
        }
    }

public void inHoaDonPDF(HoaDon hd, List<ChiTietHoaDon> chiTietList, String tenNV, String tenKH) {
    FileOutputStream fos = null;
    try {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
        String fileName = "HoaDon_Spa_" + sdf.format(new Date()) + ".pdf";
        fos = new FileOutputStream(fileName);

        Document doc = new Document();
        PdfWriter writer = PdfWriter.getInstance(doc, fos);
        doc.open();

        // Sử dụng font Unicode để hỗ trợ tiếng Việt - FIXED
        BaseFont baseFont;
        try {
            // Cách 1: Thử sử dụng font Arial với đúng đường dẫn và extension
            baseFont = BaseFont.createFont("c:/windows/fonts/arial.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        } catch (Exception e1) {
            try {
                // Cách 2: Thử sử dụng font Times New Roman với đúng đường dẫn
                baseFont = BaseFont.createFont("c:/windows/fonts/times.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            } catch (Exception e2) {
                try {
                    // Cách 3: Sử dụng font mặc định với encoding CP1252 (Windows Latin-1)
                    baseFont = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.CP1252, BaseFont.EMBEDDED);
                } catch (Exception e3) {
                    // Cách 4: Sử dụng font mặc định không embed
                    baseFont = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
                }
            }
        }

        Font fontNormal = new Font(baseFont, 12);
        Font fontBold = new Font(baseFont, 12, Font.BOLD);
        Font fontTitle = new Font(baseFont, 18, Font.BOLD);
        Font fontHeader = new Font(baseFont, 10, Font.BOLD);

        // Tiêu đề - sử dụng tiếng Việt không dấu hoặc mã hóa đơn giản
        Paragraph title = new Paragraph("HOÁ ĐƠN DỊCH VỤ SPA", fontTitle);
        title.setAlignment(Element.ALIGN_CENTER);
        doc.add(title);

        doc.add(new Paragraph(" "));
        doc.add(new Paragraph("Ngày lập: " + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()), fontNormal));
        doc.add(new Paragraph("Nhân viên lập: " + tenNV, fontNormal));
        doc.add(new Paragraph("Khách hàng: " + tenKH, fontNormal));
        doc.add(new Paragraph("---------------------------------------------", fontNormal));

        // Bảng dịch vụ - thêm cột STT
        PdfPTable table = new PdfPTable(8); // Tăng từ 7 lên 8 cột
        table.setWidthPercentage(100);
        float[] columnWidths = {0.8f, 1f, 3f, 2f, 2f, 1.5f, 2f, 2f}; // Thêm width cho cột STT
        table.setWidths(columnWidths);

        // Header bảng - sử dụng tiếng Việt không dấu
        table.addCell(new Phrase("STT", fontHeader));
        table.addCell(new Phrase("Mã DV", fontHeader));
        table.addCell(new Phrase("Tên dịch vụ", fontHeader));
        table.addCell(new Phrase("Thời gian", fontHeader));
        table.addCell(new Phrase("Đơn giá", fontHeader));
        table.addCell(new Phrase("Số lượng", fontHeader));
        table.addCell(new Phrase("NV thực hiện", fontHeader));
        table.addCell(new Phrase("Thành tiền", fontHeader));

        // Thêm dữ liệu với số thứ tự
        int stt = 1;
        for (ChiTietHoaDon ct : chiTietList) {
            DichVu dv = dvRepo.getById(ct.getMaDV());
            NhanVien nv = nvRepo.getById(ct.getMaNVThucHien());

            String tenDV = (dv != null) ? dv.getTenDV() : "Không rõ";
            String tenNVT = (nv != null) ? nv.getTenNV() : "Không rõ";

            // Lấy thời gian từ ghi chú
            String thoiGian = "60 phút";
            if (ct.getGhiChu() != null && ct.getGhiChu().contains("Thời gian:")) {
                thoiGian = ct.getGhiChu().replace("Thời gian:", "").trim();
            }

            // Thêm các cell với STT
            table.addCell(new Phrase(String.valueOf(stt++), fontNormal));
            table.addCell(new Phrase(String.valueOf(ct.getMaDV()), fontNormal));
            table.addCell(new Phrase(tenDV, fontNormal));
            table.addCell(new Phrase(thoiGian, fontNormal));
            table.addCell(new Phrase(String.format("%,.0f", ct.getDonGia()), fontNormal));
            table.addCell(new Phrase(String.valueOf(ct.getSoLuong()), fontNormal));
            table.addCell(new Phrase(tenNVT, fontNormal));
            table.addCell(new Phrase(String.format("%,.0f", ct.getThanhTien()), fontNormal));
        }

        doc.add(table);
        doc.add(new Paragraph("---------------------------------------------", fontNormal));
        doc.add(new Paragraph(String.format("Tổng cộng: %s VND", String.format("%,.0f", hd.getTongTien())), fontBold));

        // Thêm QR Code thanh toán
        if (hd.getTongTien() > 0) {
            try {
                String bankBin = "970422";
                String accountNumber = "0367224107";
                String accountName = "SPA BEAUTY CENTER";
                double amount = hd.getTongTien();
                String addInfo = "Thanh toán dịch vụ spa #" + System.currentTimeMillis();

                String qrUrl = "https://img.vietqr.io/image/"
                        + bankBin + "-" + accountNumber
                        + "-compact.png?amount=" + amount
                        + "&addInfo=" + URLEncoder.encode(addInfo, StandardCharsets.UTF_8)
                        + "&accountName=" + URLEncoder.encode(accountName, StandardCharsets.UTF_8);

                BufferedImage qrBufferedImage = ImageIO.read(new URL(qrUrl));
                String qrPath = "VietQR_Spa_" + System.currentTimeMillis() + ".png";
                ImageIO.write(qrBufferedImage, "PNG", new File(qrPath));

                com.itextpdf.text.Image qrImage = com.itextpdf.text.Image.getInstance(qrPath);
                qrImage.scaleToFit(120, 120);
                qrImage.setAlignment(Element.ALIGN_CENTER);

                doc.add(new Paragraph("\nMã QR thanh toán:", fontBold));
                doc.add(qrImage);

                doc.add(new Paragraph("Ngân hàng: MBBank", fontNormal));
                doc.add(new Paragraph("Chủ tài khoản: " + accountName, fontNormal));
                doc.add(new Paragraph("Số tài khoản: " + accountNumber, fontNormal));
                
                // Xóa file QR tạm
                new File(qrPath).delete();
            } catch (Exception e) {
                System.err.println("Không thể tạo QR thanh toán: " + e.getMessage());
            }
        }

        doc.close();

        // Mở file PDF
        JOptionPane.showMessageDialog(view, "Đã in hóa đơn ra file: " + fileName);
        try {
            Desktop.getDesktop().open(new File(fileName));
        } catch (Exception e) {
            System.err.println("Không thể mở file PDF: " + e.getMessage());
        }

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(view, "Lỗi khi in hóa đơn PDF: " + e.getMessage());
    } finally {
        if (fos != null) {
            try {
                fos.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}

    private void resetForm() {
        // Xác nhận reset form
        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Bạn có chắc muốn reset form?\nTất cả dữ liệu chưa lưu sẽ bị mất!",
                "Xác nhận reset form",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        view.getChiTietList().clear();
        view.getModel().setRowCount(0);
        view.getTxtGhiChu().setText("");
        view.getTxtSoLuong().setText("1");
        view.getLblTongTien().setText("0 VND");
        view.getCboKhachHang().setSelectedIndex(-1);
        view.getCboThoiGian().setEnabled(false);
        view.getCboThoiGian().setSelectedIndex(-1);
    }

}
