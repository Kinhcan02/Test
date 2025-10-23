package Controller;

import Model.NhanVien;
import Service.DichVuService;
import Service.NhanVienService;
import View.QuanLyNhanVienView;
import java.awt.BorderLayout; // Thêm import này
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter; // Thêm import này
import javax.swing.table.DefaultTableModel;
import java.text.SimpleDateFormat;
import java.util.List;
import java.io.File; // Thêm import này

public class QuanLyNhanVienController {

    private final QuanLyNhanVienView view;
    private final NhanVienService nhanVienService;
    private final DichVuService dichVuService; // Thêm service cho dịch vụ
    private List<NhanVien> danhSachNhanVien;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

    public QuanLyNhanVienController(QuanLyNhanVienView view) {
        this.view = view;
        this.dichVuService = new DichVuService(); // Khởi tạo service dịch vụ
        this.nhanVienService = new NhanVienService();
        initController();
    }

    private void initController() {
        loadNhanVien();
        loadChuyenMonFilter();

        view.getBtnThem().addActionListener(e -> themNhanVien());
        view.getBtnSua().addActionListener(e -> suaNhanVien());
        view.getBtnXoa().addActionListener(e -> xoaNhanVien());
        view.getBtnLamMoi().addActionListener(e -> lamMoiNhanVien());
        view.getBtnTimKiem().addActionListener(e -> timKiemNhanVien());
    }

    private void loadChuyenMonFilter() {
        List<String> danhSachDichVu = dichVuService.getAllTenDichVu();
        view.updateChuyenMonFilter(danhSachDichVu);
    }

    private void loadNhanVien() {
        danhSachNhanVien = nhanVienService.getAllNhanVien();
        hienThiDanhSachNhanVien(danhSachNhanVien);
    }

    private void hienThiDanhSachNhanVien(List<NhanVien> danhSach) {
        DefaultTableModel model = view.getModel();
        model.setRowCount(0);

        for (NhanVien nv : danhSach) {
            // Tạo ImageIcon từ đường dẫn hình ảnh
            ImageIcon hinhAnh = QuanLyNhanVienView.createImageIcon(nv.getHinhAnh());

            model.addRow(new Object[]{
                nv.getMaNV(),
                hinhAnh, // Thêm hình ảnh vào cột thứ 2
                nv.getTenNV(),
                nv.getTenDangNhap(),
                "******", // Hiển thị mật khẩu dạng ẩn
                nv.getVaiTro(),
                nv.getChuyenMon(),
                nv.getGioiTinh(),
                nv.getNgaySinh() != null ? dateFormat.format(nv.getNgaySinh()) : "",
                nv.getSdt(),
                nv.getEmail(),
                nv.getDiaChi(),
                String.format("%,.0f", nv.getLuongCoBan()),
                nv.getNgayVaoLam() != null ? dateFormat.format(nv.getNgayVaoLam()) : ""
            });
        }
    }

    private boolean validatePassword(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }

        // Kiểm tra có ít nhất 1 ký tự viết hoa
        boolean hasUpperCase = !password.equals(password.toLowerCase());

        // Kiểm tra có cả chữ và số
        boolean hasLetter = password.matches(".*[a-zA-Z].*");
        boolean hasDigit = password.matches(".*\\d.*");
        boolean hasLetterAndDigit = hasLetter && hasDigit;

        // Kiểm tra có ký tự đặc biệt
        boolean hasSpecialChar = password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*");

        return hasUpperCase && hasLetterAndDigit && hasSpecialChar;
    }

    private void themNhanVien() {
        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Bạn có muốn thêm nhân viên mới không?",
                "Xác nhận thêm nhân viên",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        List<String> danhSachDichVu = dichVuService.getAllTenDichVu();
        String[] chuyenMonOptions = danhSachDichVu.toArray(new String[0]);
        // Tạo panel chính với BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        // Panel form với GridLayout
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));

        // Các trường nhập liệu
        JTextField txtTenNV = new JTextField();
        JTextField txtTenDangNhap = new JTextField();
        JPasswordField txtMatKhau = new JPasswordField(); // Đổi thành JPasswordField
        JComboBox<String> cboVaiTro = new JComboBox<>(new String[]{"Nhân viên", "Quản lý"});
        JComboBox<String> cboChuyenMon = new JComboBox<>(chuyenMonOptions);
        JTextField txtSDT = new JTextField();
        JTextField txtEmail = new JTextField();
        JComboBox<String> cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
        JTextField txtNgaySinh = new JTextField();
        JTextField txtDiaChi = new JTextField();
        JTextField txtLuong = new JTextField();
        JTextField txtNgayVaoLam = new JTextField();
        JTextField txtHinhAnh = new JTextField();
        JButton btnChonHinh = new JButton("Chọn hình...");

        // Thêm các trường vào form
        formPanel.add(new JLabel("Tên nhân viên*:"));
        formPanel.add(txtTenNV);
        formPanel.add(new JLabel("Tên đăng nhập*:"));
        formPanel.add(txtTenDangNhap);
        formPanel.add(new JLabel("Mật khẩu*:"));
        formPanel.add(txtMatKhau); // Sử dụng JPasswordField
        formPanel.add(new JLabel("Vai trò:"));
        formPanel.add(cboVaiTro);
        formPanel.add(new JLabel("Chuyên môn:"));
        formPanel.add(cboChuyenMon);
        formPanel.add(new JLabel("Giới tính:"));
        formPanel.add(cboGioiTinh);
        formPanel.add(new JLabel("Ngày sinh (dd/MM/yyyy):"));
        formPanel.add(txtNgaySinh);
        formPanel.add(new JLabel("Số điện thoại:"));
        formPanel.add(txtSDT);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(txtEmail);
        formPanel.add(new JLabel("Địa chỉ:"));
        formPanel.add(txtDiaChi);
        formPanel.add(new JLabel("Lương cơ bản:"));
        formPanel.add(txtLuong);
        formPanel.add(new JLabel("Ngày vào làm (dd/MM/yyyy):"));
        formPanel.add(txtNgayVaoLam);

        // Panel hình ảnh
        JPanel pnHinhAnh = new JPanel(new BorderLayout(5, 0));
        pnHinhAnh.add(txtHinhAnh, BorderLayout.CENTER);
        pnHinhAnh.add(btnChonHinh, BorderLayout.EAST);

        formPanel.add(new JLabel("Hình ảnh:"));
        formPanel.add(pnHinhAnh);

        // Sự kiện chọn hình ảnh
        btnChonHinh.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new FileNameExtensionFilter(
                    "Image files", "jpg", "jpeg", "png", "gif"));
            int result = fileChooser.showOpenDialog(view);
            if (result == JFileChooser.APPROVE_OPTION) {
                txtHinhAnh.setText(fileChooser.getSelectedFile().getAbsolutePath());
            }
        });

        // Thêm form panel vào main panel
        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Thêm label hướng dẫn
        JLabel lblNote = new JLabel("(*) là các trường bắt buộc");
        lblNote.setFont(new Font("Arial", Font.ITALIC, 11));
        lblNote.setForeground(Color.RED);
        mainPanel.add(lblNote, BorderLayout.SOUTH);

        // Tạo scroll pane để cuộn nếu form quá dài
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setPreferredSize(new Dimension(1000, 600));

        int result = JOptionPane.showConfirmDialog(view, scrollPane, "Thêm nhân viên mới",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            // Validate dữ liệu
            String tenNV = txtTenNV.getText().trim();
            String tenDangNhap = txtTenDangNhap.getText().trim();
            String matKhau = new String(txtMatKhau.getPassword());

            // Kiểm tra các trường bắt buộc không được để trống
            if (tenNV.isEmpty() || tenDangNhap.isEmpty() || matKhau.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Các trường bắt buộc (*) không được để trống!");
                return;
            }

            // Kiểm tra mật khẩu đáp ứng yêu cầu
            if (!validatePassword(matKhau)) {
                JOptionPane.showMessageDialog(view,
                        "Mật khẩu không đáp ứng yêu cầu!\n\n"
                        + "Yêu cầu mật khẩu:\n"
                        + "- Tối thiểu 6 ký tự\n"
                        + "- Có ít nhất 1 ký tự viết hoa\n"
                        + "- Có cả chữ và số\n"
                        + "- Có ít nhất 1 ký tự đặc biệt (!@#$%^&*()_+-=[]{};':\"|,.<>/?)\n\n"
                        + "Ví dụ: Abc@123, Hello#2024, User$2024");
                return;
            }

            try {
                NhanVien nv = new NhanVien();
                nv.setTenNV(txtTenNV.getText().trim());
                nv.setTenDangNhap(txtTenDangNhap.getText().trim());
                nv.setMatKhau(new String(txtMatKhau.getPassword())); // Lấy mật khẩu từ JPasswordField
                nv.setVaiTro(cboVaiTro.getSelectedItem().toString());
                nv.setChuyenMon(cboChuyenMon.getSelectedItem().toString());
                nv.setGioiTinh(cboGioiTinh.getSelectedItem().toString());
                nv.setSdt(txtSDT.getText().trim());
                nv.setEmail(txtEmail.getText().trim());
                nv.setDiaChi(txtDiaChi.getText().trim());
                nv.setHinhAnh(txtHinhAnh.getText().trim());

                // Xử lý lương
                if (!txtLuong.getText().trim().isEmpty()) {
                    nv.setLuongCoBan(Double.parseDouble(txtLuong.getText().trim()));
                } else {
                    nv.setLuongCoBan(0);
                }

                // Xử lý ngày sinh
                if (!txtNgaySinh.getText().trim().isEmpty()) {
                    nv.setNgaySinh(dateFormat.parse(txtNgaySinh.getText().trim()));
                }

                if (!txtNgayVaoLam.getText().trim().isEmpty()) {
                    nv.setNgayVaoLam(dateFormat.parse(txtNgayVaoLam.getText().trim()));
                } else {
                    // Nếu không nhập, set ngày hiện tại
                    nv.setNgayVaoLam(new java.util.Date());
                }

                int maNV = nhanVienService.addNhanVien(nv);
                if (maNV != -1) {
                    JOptionPane.showMessageDialog(view, "Thêm nhân viên thành công với mã: " + maNV);
                    loadNhanVien();
                } else {
                    JOptionPane.showMessageDialog(view, "Lỗi khi thêm nhân viên! Có thể tên đăng nhập đã tồn tại.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(view, "Lỗi định dạng số! Vui lòng kiểm tra lại lương.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(view, "Lỗi định dạng ngày! Vui lòng kiểm tra lại định dạng dd/MM/yyyy.");
            }
        }
    }

    private void suaNhanVien() {
        int selectedRow = view.getTblNhanVien().getSelectedRow();
        if (selectedRow >= 0) {
            // Lấy model từ bảng
            DefaultTableModel model = (DefaultTableModel) view.getTblNhanVien().getModel();

            // Lấy mã NV từ cột 0 và tên NV từ cột 2 (đúng vị trí)
            int maNV = (int) model.getValueAt(selectedRow, 0);
            String tenNV = (String) model.getValueAt(selectedRow, 2); // Sửa từ cột 1 thành cột 2

            // Kiểm tra nếu tên NV là null thì hiển thị thông báo khác
            String message;
            if (tenNV != null && !tenNV.trim().isEmpty()) {
                message = "Bạn có muốn sửa thông tin nhân viên: " + tenNV + "?";
            } else {
                message = "Bạn có muốn sửa thông tin nhân viên có mã: " + maNV + "?";
            }

            int confirm = JOptionPane.showConfirmDialog(
                    view,
                    message,
                    "Xác nhận sửa nhân viên",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            NhanVien nv = nhanVienService.getNhanVienById(maNV);

            if (nv != null) {
                hienThiFormSuaNhanVien(nv);
            } else {
                JOptionPane.showMessageDialog(view, "Không tìm thấy nhân viên!");
            }
        } else {
            JOptionPane.showMessageDialog(view, "Vui lòng chọn nhân viên cần sửa!");
        }
    }

    private void hienThiFormSuaNhanVien(NhanVien nv) {
        List<String> danhSachDichVu = dichVuService.getAllTenDichVu();
        String[] chuyenMonOptions = danhSachDichVu.toArray(new String[0]);
        // Tạo panel chính với BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        // Panel form với GridLayout
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));

        // Các trường nhập liệu
        JTextField txtTenNV = new JTextField(nv.getTenNV());
        JTextField txtTenDangNhap = new JTextField(nv.getTenDangNhap());
        JPasswordField txtMatKhau = new JPasswordField(nv.getMatKhau());
        JComboBox<String> cboVaiTro = new JComboBox<>(new String[]{"Nhân viên", "Quản lý"});
        cboVaiTro.setSelectedItem(nv.getVaiTro());
        JComboBox<String> cboChuyenMon = new JComboBox<>(chuyenMonOptions);
        cboChuyenMon.setSelectedItem(nv.getChuyenMon());
        JTextField txtSDT = new JTextField(nv.getSdt());
        JTextField txtEmail = new JTextField(nv.getEmail());
        JComboBox<String> cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
        if (nv.getGioiTinh() != null) {
            cboGioiTinh.setSelectedItem(nv.getGioiTinh());
        }
        JTextField txtNgaySinh = new JTextField(nv.getNgaySinh() != null ? dateFormat.format(nv.getNgaySinh()) : "");
        JTextField txtDiaChi = new JTextField(nv.getDiaChi() != null ? nv.getDiaChi() : "");
        JTextField txtLuong = new JTextField(String.valueOf(nv.getLuongCoBan()));
        JTextField txtNgayVaoLam = new JTextField(nv.getNgayVaoLam() != null ? dateFormat.format(nv.getNgayVaoLam()) : "");
        JTextField txtHinhAnh = new JTextField(nv.getHinhAnh() != null ? nv.getHinhAnh() : "");
        JButton btnChonHinh = new JButton("Chọn hình...");

        // Thêm các trường vào form
        formPanel.add(new JLabel("Mã nhân viên:"));
        formPanel.add(new JLabel(String.valueOf(nv.getMaNV())));

        formPanel.add(new JLabel("Tên nhân viên*:"));
        formPanel.add(txtTenNV);
        formPanel.add(new JLabel("Tên đăng nhập*:"));
        formPanel.add(txtTenDangNhap);
        formPanel.add(new JLabel("Mật khẩu*:"));
        formPanel.add(txtMatKhau); // Sử dụng JPasswordField
        formPanel.add(new JLabel("Vai trò:"));
        formPanel.add(cboVaiTro);
        formPanel.add(new JLabel("Chuyên môn:"));
        formPanel.add(cboChuyenMon);
        formPanel.add(new JLabel("Giới tính:"));
        formPanel.add(cboGioiTinh);
        formPanel.add(new JLabel("Ngày sinh (dd/MM/yyyy):"));
        formPanel.add(txtNgaySinh);
        formPanel.add(new JLabel("Số điện thoại:"));
        formPanel.add(txtSDT);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(txtEmail);
        formPanel.add(new JLabel("Địa chỉ:"));
        formPanel.add(txtDiaChi);
        formPanel.add(new JLabel("Lương cơ bản:"));
        formPanel.add(txtLuong);
        formPanel.add(new JLabel("Ngày vào làm (dd/MM/yyyy):"));
        formPanel.add(txtNgayVaoLam);

        // Panel hình ảnh
        JPanel pnHinhAnh = new JPanel(new BorderLayout(5, 0));
        pnHinhAnh.add(txtHinhAnh, BorderLayout.CENTER);
        pnHinhAnh.add(btnChonHinh, BorderLayout.EAST);

        formPanel.add(new JLabel("Hình ảnh:"));
        formPanel.add(pnHinhAnh);

        // Panel xem trước hình ảnh
        JPanel previewPanel = new JPanel(new FlowLayout());
        JLabel lblPreview = new JLabel();
        lblPreview.setPreferredSize(new Dimension(100, 100));
        lblPreview.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        lblPreview.setHorizontalAlignment(JLabel.CENTER);
        lblPreview.setVerticalAlignment(JLabel.CENTER);

        // Hiển thị hình ảnh hiện tại
        if (nv.getHinhAnh() != null && !nv.getHinhAnh().trim().isEmpty()) {
            ImageIcon currentImage = QuanLyNhanVienView.createImageIcon(nv.getHinhAnh());
            if (currentImage != null) {
                lblPreview.setIcon(currentImage);
            } else {
                lblPreview.setText("No Image");
            }
        } else {
            lblPreview.setText("No Image");
        }

        previewPanel.add(new JLabel("Xem trước:"));
        previewPanel.add(lblPreview);

        // Sự kiện chọn hình ảnh
        btnChonHinh.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new FileNameExtensionFilter(
                    "Image files", "jpg", "jpeg", "png", "gif"));
            int result = fileChooser.showOpenDialog(view);
            if (result == JFileChooser.APPROVE_OPTION) {
                String imagePath = fileChooser.getSelectedFile().getAbsolutePath();
                txtHinhAnh.setText(imagePath);

                // Cập nhật xem trước
                ImageIcon newImage = QuanLyNhanVienView.createImageIcon(imagePath);
                if (newImage != null) {
                    lblPreview.setIcon(newImage);
                    lblPreview.setText("");
                }
            }
        });

        // Thêm các panel vào main panel
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(previewPanel, BorderLayout.SOUTH);

        // Thêm label hướng dẫn
        JLabel lblNote = new JLabel("(*) là các trường bắt buộc");
        lblNote.setFont(new Font("Arial", Font.ITALIC, 11));
        lblNote.setForeground(Color.RED);
        JPanel notePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        notePanel.add(lblNote);
        mainPanel.add(notePanel, BorderLayout.NORTH);

        // Tạo scroll pane
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setPreferredSize(new Dimension(1100, 700));

        JOptionPane optionPane = new JOptionPane(scrollPane, JOptionPane.PLAIN_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
        JDialog dialog = optionPane.createDialog(view, "Sửa thông tin nhân viên - Mã: " + nv.getMaNV());
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);
        Object result = optionPane.getValue();
        if (result != null && result instanceof Integer) {
            int resultValue = (Integer) result;
            if (resultValue == JOptionPane.OK_OPTION) {
                // Xử lý khi nhấn OK
                String tenNV = txtTenNV.getText().trim();
                String tenDangNhap = txtTenDangNhap.getText().trim();
                String matKhau = new String(txtMatKhau.getPassword());

                // Kiểm tra các trường bắt buộc
                if (tenNV.isEmpty() || tenDangNhap.isEmpty() || matKhau.isEmpty()) {
                    JOptionPane.showMessageDialog(view, "Các trường bắt buộc (*) không được để trống!");
                    return;
                }

                // Kiểm tra mật khẩu hợp lệ
                if (!validatePassword(matKhau)) {
                    JOptionPane.showMessageDialog(view,
                            "Mật khẩu không đáp ứng yêu cầu!\n"
                            + "- Tối thiểu 6 ký tự\n"
                            + "- Có ít nhất 1 ký tự viết hoa\n"
                            + "- Có cả chữ và số\n"
                            + "- Có ít nhất 1 ký tự đặc biệt (!@#$%^&*()_+-=[]{};':\"|,.<>/?)\n"
                            + "Ví dụ: Abc@123, Hello#2024");
                    return;
                }

                try {
                    nv.setTenNV(txtTenNV.getText().trim());
                    nv.setTenDangNhap(txtTenDangNhap.getText().trim());
                    nv.setMatKhau(new String(txtMatKhau.getPassword()));
                    nv.setVaiTro(cboVaiTro.getSelectedItem().toString());
                    nv.setChuyenMon(cboChuyenMon.getSelectedItem().toString());
                    nv.setGioiTinh(cboGioiTinh.getSelectedItem().toString());
                    nv.setSdt(txtSDT.getText().trim());
                    nv.setEmail(txtEmail.getText().trim());
                    nv.setDiaChi(txtDiaChi.getText().trim());
                    nv.setLuongCoBan(Double.parseDouble(txtLuong.getText().trim()));
                    nv.setHinhAnh(txtHinhAnh.getText().trim());

                    // Xử lý ngày sinh
                    if (!txtNgaySinh.getText().trim().isEmpty()) {
                        nv.setNgaySinh(dateFormat.parse(txtNgaySinh.getText().trim()));
                    } else {
                        nv.setNgaySinh(null);
                    }

                    if (!txtNgayVaoLam.getText().trim().isEmpty()) {
                        nv.setNgayVaoLam(dateFormat.parse(txtNgayVaoLam.getText().trim()));
                    } else {
                        // Nếu không nhập, set ngày hiện tại
                        nv.setNgayVaoLam(new java.util.Date());
                    }

                    if (nhanVienService.updateNhanVien(nv)) {
                        JOptionPane.showMessageDialog(view, "Cập nhật nhân viên thành công!");
                        loadNhanVien();
                    } else {
                        JOptionPane.showMessageDialog(view, "Lỗi khi cập nhật nhân viên!");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(view, "Lỗi định dạng số! Vui lòng kiểm tra lại lương.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(view, "Lỗi định dạng ngày! Vui lòng kiểm tra lại định dạng dd/MM/yyyy.");
                }
            }
        }
    }

    private void xoaNhanVien() {
        int selectedRow = view.getTblNhanVien().getSelectedRow();
        if (selectedRow >= 0) {
            // Lấy model từ bảng
            DefaultTableModel model = (DefaultTableModel) view.getTblNhanVien().getModel();

            // Lấy mã NV từ cột 0 và tên NV từ cột 2 (đúng vị trí)
            int maNV = (int) model.getValueAt(selectedRow, 0);
            String tenNV = (String) model.getValueAt(selectedRow, 2); // Sửa từ cột 1 thành cột 2

            int confirm = JOptionPane.showConfirmDialog(
                    view,
                    "Bạn có chắc muốn xóa nhân viên: " + tenNV + "?\nHành động này không thể hoàn tác!",
                    "Xác nhận xóa",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {
                if (nhanVienService.deleteNhanVien(maNV)) {
                    JOptionPane.showMessageDialog(view, "Đã xóa nhân viên: " + tenNV);
                    loadNhanVien();
                } else {
                    JOptionPane.showMessageDialog(view, "Lỗi khi xóa nhân viên!");
                }
            }
        } else {
            JOptionPane.showMessageDialog(view, "Vui lòng chọn nhân viên cần xóa!");
        }
    }

    private void lamMoiNhanVien() {
        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Bạn có muốn làm mới danh sách nhân viên?",
                "Xác nhận làm mới",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            loadNhanVien();
            view.getTxtTimKiem().setText("");
            JOptionPane.showMessageDialog(view, "Đã làm mới danh sách nhân viên!");
        }
    }

    private void timKiemNhanVien() {
        String tuKhoa = view.getTxtTimKiem().getText().toLowerCase();
        String vaiTroFilter = view.getCboVaiTroFilter().getSelectedItem().toString();
        String chuyenMonFilter = view.getCboChuyenMonFilter().getSelectedItem().toString();

        List<NhanVien> ketQua = danhSachNhanVien.stream()
                .filter(nv -> {
                    boolean matchSearch = nv.getTenNV().toLowerCase().contains(tuKhoa)
                            || nv.getSdt().toLowerCase().contains(tuKhoa)
                            || nv.getEmail().toLowerCase().contains(tuKhoa)
                            || nv.getChuyenMon().toLowerCase().contains(tuKhoa);

                    boolean matchVaiTro = vaiTroFilter.equals("Tất cả")
                            || nv.getVaiTro().equals(vaiTroFilter);

                    boolean matchChuyenMon = chuyenMonFilter.equals("Tất cả")
                            || nv.getChuyenMon().equals(chuyenMonFilter);

                    return matchSearch && matchVaiTro && matchChuyenMon;
                })
                .toList();

        // Hiển thị kết quả với hình ảnh
        DefaultTableModel model = view.getModel();
        model.setRowCount(0);

        for (NhanVien nv : ketQua) {
            ImageIcon hinhAnh = QuanLyNhanVienView.createImageIcon(nv.getHinhAnh());

            model.addRow(new Object[]{
                nv.getMaNV(),
                hinhAnh,
                nv.getTenNV(),
                nv.getTenDangNhap(),
                nv.getVaiTro(),
                nv.getChuyenMon(),
                nv.getSdt(),
                nv.getEmail(),
                String.format("%,.0f", nv.getLuongCoBan()),
                nv.getNgayVaoLam() != null ? dateFormat.format(nv.getNgayVaoLam()) : ""
            });
        }

        if (ketQua.isEmpty() && !tuKhoa.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Không tìm thấy nhân viên phù hợp với từ khóa: " + tuKhoa);
        }
    }

}
