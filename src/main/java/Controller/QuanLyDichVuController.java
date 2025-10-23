package Controller;

import Model.DichVu;
import Service.DichVuService;
import View.QuanLyDichVuView;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.awt.*;

public class QuanLyDichVuController {
    private final QuanLyDichVuView view;
    private final DichVuService dichVuService;
    private List<DichVu> danhSachDichVu;
    private NumberFormat currencyFormat;

    public QuanLyDichVuController(QuanLyDichVuView view) {
        this.view = view;
        this.dichVuService = new DichVuService();
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        initController();
    }

    private void initController() {
        loadDichVu();
        
        view.getBtnThem().addActionListener(e -> themDichVu());
        view.getBtnSua().addActionListener(e -> suaDichVu());
        view.getBtnXoa().addActionListener(e -> xoaDichVu());
        view.getBtnLamMoi().addActionListener(e -> lamMoiDichVu());
        view.getBtnTimKiem().addActionListener(e -> timKiemDichVu());
    }

    private void loadDichVu() {
        danhSachDichVu = dichVuService.getAllDichVu();
        hienThiDanhSachDichVu(danhSachDichVu);
    }

    private void hienThiDanhSachDichVu(List<DichVu> danhSach) {
        DefaultTableModel model = view.getModel();
        model.setRowCount(0);
        
        for (DichVu dv : danhSach) {
            model.addRow(new Object[]{
                dv.getMaDV(),
                dv.getTenDV(),
                currencyFormat.format(dv.getDonGia()),
                dv.getThoiGianThucHien() + " phút",
                dv.getLoaiDV(),
                dv.getMoTa()
            });
        }
    }

    private void themDichVu() {
        int confirm = JOptionPane.showConfirmDialog(
            view,
            "Bạn có muốn thêm dịch vụ mới không?",
            "Xác nhận thêm dịch vụ",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        
        JTextField txtTenDV = new JTextField();
        JTextField txtDonGia = new JTextField();
        JTextField txtThoiGian = new JTextField();
        JComboBox<String> cboLoaiDV = new JComboBox<>(new String[]{
            "Massage", "Chăm sóc da", "Làm đẹp", "Thẩm mỹ", "Thư giãn", "Khác"
        });
        JTextArea txtMoTa = new JTextArea(3, 20);
        JScrollPane scrollMoTa = new JScrollPane(txtMoTa);

        // Thêm các component vào panel
        panel.add(new JLabel("Tên dịch vụ*:"));
        panel.add(txtTenDV);
        panel.add(new JLabel("Đơn giá (VND)*:"));
        panel.add(txtDonGia);
        panel.add(new JLabel("Thời gian (phút)*:"));
        panel.add(txtThoiGian);
        panel.add(new JLabel("Loại dịch vụ:"));
        panel.add(cboLoaiDV);
        panel.add(new JLabel("Mô tả:"));
        panel.add(scrollMoTa);

        int result = JOptionPane.showConfirmDialog(view, panel, "Thêm dịch vụ mới",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            if (txtTenDV.getText().trim().isEmpty() || txtDonGia.getText().trim().isEmpty() || 
                txtThoiGian.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(view, "Vui lòng điền đầy đủ thông tin bắt buộc!");
                return;
            }

            try {
                DichVu dv = new DichVu();
                dv.setTenDV(txtTenDV.getText().trim());
                dv.setDonGia(Double.parseDouble(txtDonGia.getText().trim().replace(",", "").replace(".", "")));
                dv.setThoiGianThucHien(Integer.parseInt(txtThoiGian.getText().trim()));
                dv.setLoaiDV(cboLoaiDV.getSelectedItem().toString());
                dv.setMoTa(txtMoTa.getText().trim());

                int maDV = dichVuService.addDichVu(dv);
                if (maDV != -1) {
                    JOptionPane.showMessageDialog(view, "Thêm dịch vụ thành công!");
                    loadDichVu();
                } else {
                    JOptionPane.showMessageDialog(view, "Lỗi khi thêm dịch vụ!");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(view, "Vui lòng nhập đúng định dạng số cho đơn giá và thời gian!");
            }
        }
    }

    private void suaDichVu() {
        int selectedRow = view.getTblDichVu().getSelectedRow();
        if (selectedRow >= 0) {
            int maDV = (int) view.getModel().getValueAt(selectedRow, 0);
            String tenDV = (String) view.getModel().getValueAt(selectedRow, 1);
            
            int confirm = JOptionPane.showConfirmDialog(
                view,
                "Bạn có muốn sửa thông tin dịch vụ: " + tenDV + "?",
                "Xác nhận sửa dịch vụ",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );
            
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
            
            DichVu dv = dichVuService.getDichVuById(maDV);
            
            if (dv != null) {
                hienThiFormSuaDichVu(dv);
            } else {
                JOptionPane.showMessageDialog(view, "Không tìm thấy dịch vụ!");
            }
        } else {
            JOptionPane.showMessageDialog(view, "Vui lòng chọn dịch vụ cần sửa!");
        }
    }

    private void hienThiFormSuaDichVu(DichVu dv) {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        
        JTextField txtTenDV = new JTextField(dv.getTenDV());
        JTextField txtDonGia = new JTextField(String.valueOf(dv.getDonGia()));
        JTextField txtThoiGian = new JTextField(String.valueOf(dv.getThoiGianThucHien()));
        JComboBox<String> cboLoaiDV = new JComboBox<>(new String[]{
            "Massage", "Chăm sóc da", "Làm đẹp", "Thẩm mỹ", "Thư giãn", "Khác"
        });
        cboLoaiDV.setSelectedItem(dv.getLoaiDV());
        JTextArea txtMoTa = new JTextArea(dv.getMoTa(), 3, 20);
        JScrollPane scrollMoTa = new JScrollPane(txtMoTa);

        panel.add(new JLabel("Tên dịch vụ*:"));
        panel.add(txtTenDV);
        panel.add(new JLabel("Đơn giá (VND)*:"));
        panel.add(txtDonGia);
        panel.add(new JLabel("Thời gian (phút)*:"));
        panel.add(txtThoiGian);
        panel.add(new JLabel("Loại dịch vụ:"));
        panel.add(cboLoaiDV);
        panel.add(new JLabel("Mô tả:"));
        panel.add(scrollMoTa);

        int result = JOptionPane.showConfirmDialog(view, panel, "Sửa thông tin dịch vụ",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            if (txtTenDV.getText().trim().isEmpty() || txtDonGia.getText().trim().isEmpty() || 
                txtThoiGian.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(view, "Vui lòng điền đầy đủ thông tin bắt buộc!");
                return;
            }

            try {
                dv.setTenDV(txtTenDV.getText().trim());
                dv.setDonGia(Double.parseDouble(txtDonGia.getText().trim().replace(",", "").replace(".", "")));
                dv.setThoiGianThucHien(Integer.parseInt(txtThoiGian.getText().trim()));
                dv.setLoaiDV(cboLoaiDV.getSelectedItem().toString());
                dv.setMoTa(txtMoTa.getText().trim());

                if (dichVuService.updateDichVu(dv)) {
                    JOptionPane.showMessageDialog(view, "Cập nhật dịch vụ thành công!");
                    loadDichVu();
                } else {
                    JOptionPane.showMessageDialog(view, "Lỗi khi cập nhật dịch vụ!");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(view, "Vui lòng nhập đúng định dạng số cho đơn giá và thời gian!");
            }
        }
    }

    private void xoaDichVu() {
        int selectedRow = view.getTblDichVu().getSelectedRow();
        if (selectedRow >= 0) {
            int maDV = (int) view.getModel().getValueAt(selectedRow, 0);
            String tenDV = (String) view.getModel().getValueAt(selectedRow, 1);

            int confirm = JOptionPane.showConfirmDialog(
                    view,
                    "Bạn có chắc muốn xóa dịch vụ: " + tenDV + "?\nHành động này không thể hoàn tác!",
                    "Xác nhận xóa",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {
                if (dichVuService.deleteDichVu(maDV)) {
                    JOptionPane.showMessageDialog(view, "Đã xóa dịch vụ: " + tenDV);
                    loadDichVu();
                } else {
                    JOptionPane.showMessageDialog(view, "Lỗi khi xóa dịch vụ!");
                }
            }
        } else {
            JOptionPane.showMessageDialog(view, "Vui lòng chọn dịch vụ cần xóa!");
        }
    }

    private void lamMoiDichVu() {
        int confirm = JOptionPane.showConfirmDialog(
            view,
            "Bạn có muốn làm mới danh sách dịch vụ?",
            "Xác nhận làm mới",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            loadDichVu();
            view.getTxtTimKiem().setText("");
            JOptionPane.showMessageDialog(view, "Đã làm mới danh sách dịch vụ!");
        }
    }

    private void timKiemDichVu() {
        String tuKhoa = view.getTxtTimKiem().getText().toLowerCase();
        List<DichVu> ketQua = dichVuService.searchDichVu(tuKhoa);
        hienThiDanhSachDichVu(ketQua);
    }
    
}