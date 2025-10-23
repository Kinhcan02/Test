package Controller;

import Model.KhachHang;
import Service.KhachHangService;
import View.QuanLyKhachHangView;
import java.awt.GridLayout;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.text.SimpleDateFormat;
import java.util.List;

public class QuanLyKhachHangController {

    private final QuanLyKhachHangView view;
    private final KhachHangService khachHangService;
    private List<KhachHang> danhSachKhachHang;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

    public QuanLyKhachHangController(QuanLyKhachHangView view) {
        this.view = view;
        this.khachHangService = new KhachHangService();
        initController();
    }

    private void initController() {
        loadKhachHang();

        view.getBtnThem().addActionListener(e -> themKhachHang());
        view.getBtnSua().addActionListener(e -> suaKhachHang());
        view.getBtnXoa().addActionListener(e -> xoaKhachHang());
        view.getBtnLamMoi().addActionListener(e -> lamMoiKhachHang());
        view.getBtnTimKiem().addActionListener(e -> timKiemKhachHang());
    }

    private void loadKhachHang() {
        danhSachKhachHang = khachHangService.getAllKhachHang();
        hienThiDanhSachKhachHang(danhSachKhachHang);
    }

    private void hienThiDanhSachKhachHang(List<KhachHang> danhSach) {
        DefaultTableModel model = view.getModel();
        model.setRowCount(0);

        for (KhachHang kh : danhSach) {
            model.addRow(new Object[]{
                kh.getMaKH(),
                kh.getTenKH(),
                kh.getSdt(),
                kh.getEmail(),
                kh.getGioiTinh(),
                kh.getNgaySinh() != null ? dateFormat.format(kh.getNgaySinh()) : "",
                kh.getDiaChi(),
                kh.getNgayDangKy() != null ? dateFormat.format(kh.getNgayDangKy()) : ""
            });
        }
    }

    private void themKhachHang() {
        int confirm = JOptionPane.showConfirmDialog(
            view,
            "Bạn có muốn thêm khách hàng mới không?",
            "Xác nhận thêm khách hàng",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));

        JTextField txtTenKH = new JTextField();
        JTextField txtSDT = new JTextField();
        JTextField txtEmail = new JTextField();
        JComboBox<String> cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
        JTextField txtNgaySinh = new JTextField();
        JTextField txtDiaChi = new JTextField();
        JTextArea txtGhiChu = new JTextArea(3, 20);
        JScrollPane scrollGhiChu = new JScrollPane(txtGhiChu);

        panel.add(new JLabel("Tên khách hàng*:"));
        panel.add(txtTenKH);
        panel.add(new JLabel("Số điện thoại:"));
        panel.add(txtSDT);
        panel.add(new JLabel("Email:"));
        panel.add(txtEmail);
        panel.add(new JLabel("Giới tính:"));
        panel.add(cboGioiTinh);
        panel.add(new JLabel("Ngày sinh (dd/MM/yyyy):"));
        panel.add(txtNgaySinh);
        panel.add(new JLabel("Địa chỉ:"));
        panel.add(txtDiaChi);
        panel.add(new JLabel("Ghi chú:"));
        panel.add(scrollGhiChu);

        int result = JOptionPane.showConfirmDialog(view, panel, "Thêm khách hàng mới",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            if (txtTenKH.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(view, "Tên khách hàng không được để trống!");
                return;
            }

            try {
                KhachHang kh = new KhachHang();
                kh.setTenKH(txtTenKH.getText().trim());
                kh.setSdt(txtSDT.getText().trim());
                kh.setEmail(txtEmail.getText().trim());
                kh.setGioiTinh(cboGioiTinh.getSelectedItem().toString());

                if (!txtNgaySinh.getText().trim().isEmpty()) {
                    kh.setNgaySinh(dateFormat.parse(txtNgaySinh.getText().trim()));
                }

                kh.setDiaChi(txtDiaChi.getText().trim());
                kh.setGhiChu(txtGhiChu.getText().trim());

                int maKH = khachHangService.addKhachHang(kh);
                if (maKH != -1) {
                    JOptionPane.showMessageDialog(view, "Thêm khách hàng thành công!");
                    loadKhachHang();
                } else {
                    JOptionPane.showMessageDialog(view, "Lỗi khi thêm khách hàng!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(view, "Lỗi định dạng ngày sinh! Vui lòng nhập đúng định dạng dd/MM/yyyy");
            }
        }
    }

    private void suaKhachHang() {
        int selectedRow = view.getTblKhachHang().getSelectedRow();
        if (selectedRow >= 0) {
            int maKH = (int) view.getModel().getValueAt(selectedRow, 0);
            String tenKH = (String) view.getModel().getValueAt(selectedRow, 1);
            
            int confirm = JOptionPane.showConfirmDialog(
                view,
                "Bạn có muốn sửa thông tin khách hàng: " + tenKH + "?",
                "Xác nhận sửa khách hàng",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );
            
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
            
            // Tìm khách hàng trong danh sách hiện tại
            KhachHang kh = danhSachKhachHang.stream()
                    .filter(k -> k.getMaKH() == maKH)
                    .findFirst()
                    .orElse(null);

            if (kh != null) {
                hienThiFormSuaKhachHang(kh);
            } else {
                JOptionPane.showMessageDialog(view, "Không tìm thấy khách hàng!");
            }
        } else {
            JOptionPane.showMessageDialog(view, "Vui lòng chọn khách hàng cần sửa!");
        }
    }

    private void hienThiFormSuaKhachHang(KhachHang kh) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));

        JTextField txtTenKH = new JTextField(kh.getTenKH());
        JTextField txtSDT = new JTextField(kh.getSdt());
        JTextField txtEmail = new JTextField(kh.getEmail());
        JComboBox<String> cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
        cboGioiTinh.setSelectedItem(kh.getGioiTinh());
        JTextField txtNgaySinh = new JTextField(kh.getNgaySinh() != null ? dateFormat.format(kh.getNgaySinh()) : "");
        JTextField txtDiaChi = new JTextField(kh.getDiaChi());
        JTextArea txtGhiChu = new JTextArea(kh.getGhiChu(), 3, 20);
        JScrollPane scrollGhiChu = new JScrollPane(txtGhiChu);

        panel.add(new JLabel("Tên khách hàng*:"));
        panel.add(txtTenKH);
        panel.add(new JLabel("Số điện thoại:"));
        panel.add(txtSDT);
        panel.add(new JLabel("Email:"));
        panel.add(txtEmail);
        panel.add(new JLabel("Giới tính:"));
        panel.add(cboGioiTinh);
        panel.add(new JLabel("Ngày sinh (dd/MM/yyyy):"));
        panel.add(txtNgaySinh);
        panel.add(new JLabel("Địa chỉ:"));
        panel.add(txtDiaChi);
        panel.add(new JLabel("Ghi chú:"));
        panel.add(scrollGhiChu);

        int result = JOptionPane.showConfirmDialog(view, panel, "Sửa thông tin khách hàng",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            if (txtTenKH.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(view, "Tên khách hàng không được để trống!");
                return;
            }

            try {
                kh.setTenKH(txtTenKH.getText().trim());
                kh.setSdt(txtSDT.getText().trim());
                kh.setEmail(txtEmail.getText().trim());
                kh.setGioiTinh(cboGioiTinh.getSelectedItem().toString());

                if (!txtNgaySinh.getText().trim().isEmpty()) {
                    kh.setNgaySinh(dateFormat.parse(txtNgaySinh.getText().trim()));
                }

                kh.setDiaChi(txtDiaChi.getText().trim());
                kh.setGhiChu(txtGhiChu.getText().trim());

                if (khachHangService.updateKhachHang(kh)) {
                    JOptionPane.showMessageDialog(view, "Cập nhật khách hàng thành công!");
                    loadKhachHang();
                } else {
                    JOptionPane.showMessageDialog(view, "Lỗi khi cập nhật khách hàng!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(view, "Lỗi định dạng ngày sinh! Vui lòng nhập đúng định dạng dd/MM/yyyy");
            }
        }
    }

    private void xoaKhachHang() {
        int selectedRow = view.getTblKhachHang().getSelectedRow();
        if (selectedRow >= 0) {
            int maKH = (int) view.getModel().getValueAt(selectedRow, 0);
            String tenKH = (String) view.getModel().getValueAt(selectedRow, 1);

            int confirm = JOptionPane.showConfirmDialog(
                    view,
                    "Bạn có chắc muốn xóa khách hàng: " + tenKH + "?\nHành động này không thể hoàn tác!",
                    "Xác nhận xóa",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {
                if (khachHangService.deleteKhachHang(maKH)) {
                    JOptionPane.showMessageDialog(view, "Đã xóa khách hàng: " + tenKH);
                    loadKhachHang();
                } else {
                    JOptionPane.showMessageDialog(view, "Lỗi khi xóa khách hàng!");
                }
            }
        } else {
            JOptionPane.showMessageDialog(view, "Vui lòng chọn khách hàng cần xóa!");
        }
    }

    private void lamMoiKhachHang() {
        int confirm = JOptionPane.showConfirmDialog(
            view,
            "Bạn có muốn làm mới danh sách khách hàng?",
            "Xác nhận làm mới",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            loadKhachHang();
            view.getTxtTimKiem().setText("");
            JOptionPane.showMessageDialog(view, "Đã làm mới danh sách khách hàng!");
        }
    }

    private void timKiemKhachHang() {
        String tuKhoa = view.getTxtTimKiem().getText().toLowerCase();
        String gioiTinhFilter = view.getCboGioiTinhFilter().getSelectedItem().toString();

        List<KhachHang> ketQua = danhSachKhachHang.stream()
                .filter(kh -> {
                    boolean matchSearch = kh.getTenKH().toLowerCase().contains(tuKhoa)
                            || (kh.getSdt() != null && kh.getSdt().toLowerCase().contains(tuKhoa))
                            || (kh.getEmail() != null && kh.getEmail().toLowerCase().contains(tuKhoa));

                    boolean matchGender = gioiTinhFilter.equals("Tất cả")
                            || (kh.getGioiTinh() != null && kh.getGioiTinh().equals(gioiTinhFilter));

                    return matchSearch && matchGender;
                })
                .toList();
        hienThiDanhSachKhachHang(ketQua);
        
        if (ketQua.isEmpty() && !tuKhoa.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Không tìm thấy khách hàng phù hợp với từ khóa: " + tuKhoa);
        }
    }
    
}