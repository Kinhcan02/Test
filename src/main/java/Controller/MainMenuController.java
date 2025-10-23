package Controller;

import ShareInfo.Auth;
import View.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;

public class MainMenuController {

    private final MainMenuView view;

    public MainMenuController(MainMenuView view) {
        this.view = view;
        initController();
        setupPermissions();
    }

    private void initController() {
        // Sidebar navigation listeners
        view.getBtnDatDichVu().addActionListener(e -> moDichVu());
        view.getBtnQuanLyNhanVien().addActionListener(e -> moQuanLyNhanVien());
        view.getBtnQuanLyKhachHang().addActionListener(e -> moQuanLyKhachHang());
        view.getBtnQuanLyDichVu().addActionListener(e -> moQuanLyDichVu());
        view.getBtnThongKe().addActionListener(e -> moThongKe());
        view.getBtnCaiDat().addActionListener(e -> moCaiDat());
        view.getBtnThoat().addActionListener(e -> thoat());

    }

    private void setupPermissions() {
        boolean isQuanLy = "Quản lý".equals(Auth.loaiNguoiDung);
        boolean isNhanVien = "Nhân viên".equals(Auth.loaiNguoiDung);

        // Ẩn/hiện các nút theo quyền
        if (isNhanVien) {
            // Nhân viên chỉ được bán hàng và xem thống kê cơ bản
            view.getBtnQuanLyNhanVien().setEnabled(false);
            view.getBtnQuanLyKhachHang().setEnabled(false);
            view.getBtnQuanLyDichVu().setEnabled(false);
            view.getBtnQuanLyNhanVien().setToolTipText("Nhân viên không có quyền quản lý nhân viên");

            // Cập nhật tiêu đề
            view.setTitle("HỆ THỐNG SPA - Nhân viên: " + Auth.tenDangNhap);

        } else if (isQuanLy) {
            // Quản lý có đầy đủ quyền
            view.setTitle("HỆ THỐNG QUẢN LÝ SPA - Quản lý: " + Auth.tenDangNhap);
        }
    }

// Thêm phương thức này vào MainMenuController
    private void setInternalFrameMaximized(JInternalFrame internalFrame) {
        try {
            internalFrame.setMaximum(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void moQuanLyNhanVien() {
        if (!checkPermission("Quản lý")) {
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try {
                QuanLyNhanVienView nvView = new QuanLyNhanVienView();
                new QuanLyNhanVienController(nvView);

                JInternalFrame internalFrame = new JInternalFrame("QUẢN LÝ NHÂN VIÊN", true, true, true, true);
                internalFrame.setContentPane(nvView);
                internalFrame.setSize(1200, 750); // Set size cho internal frame
                internalFrame.setLocation(50, 50);
                internalFrame.setVisible(true);

                // Thêm sự kiện đóng cho internal frame
                internalFrame.addInternalFrameListener(new InternalFrameAdapter() {
                    @Override
                    public void internalFrameClosing(InternalFrameEvent e) {
                        confirmCloseInternalFrame(internalFrame);
                    }
                });

                view.showInternalFrame(internalFrame);

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(view,
                        "Lỗi khi mở màn hình bán hàng: " + e.getMessage(),
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void moQuanLyDichVu() {
        if (!checkPermission("Quản lý")) {
            return;
        }
        SwingUtilities.invokeLater(() -> {
            try {
                QuanLyDichVuView dvView = new QuanLyDichVuView();
                new QuanLyDichVuController(dvView);

                JInternalFrame internalFrame = new JInternalFrame("QUẢN LÝ DỊCH VỤ", true, true, true, true);
                internalFrame.setContentPane(dvView);
                internalFrame.setSize(1200, 750); // Set size cho internal frame
                internalFrame.setLocation(50, 50);
                internalFrame.setVisible(true);

                // Thêm sự kiện đóng cho internal frame
                internalFrame.addInternalFrameListener(new InternalFrameAdapter() {
                    @Override
                    public void internalFrameClosing(InternalFrameEvent e) {
                        confirmCloseInternalFrame(internalFrame);
                    }
                });

                view.showInternalFrame(internalFrame);

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(view,
                        "Lỗi khi mở màn hình bán hàng: " + e.getMessage(),
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void moQuanLyKhachHang() {
        if (!checkPermission("Quản lý")) {
            return;
        }
        SwingUtilities.invokeLater(() -> {
            try {
                QuanLyKhachHangView khView = new QuanLyKhachHangView();
                new QuanLyKhachHangController(khView);

                JInternalFrame internalFrame = new JInternalFrame("QUẢN LÝ KHÁCH HÀNG", true, true, true, true);
                internalFrame.setContentPane(khView);
                internalFrame.setSize(1200, 750); // Set size cho internal frame
                internalFrame.setLocation(50, 50);
                internalFrame.setVisible(true);

                // Thêm sự kiện đóng cho internal frame
                internalFrame.addInternalFrameListener(new InternalFrameAdapter() {
                    @Override
                    public void internalFrameClosing(InternalFrameEvent e) {
                        confirmCloseInternalFrame(internalFrame);
                    }
                });

                view.showInternalFrame(internalFrame);

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(view,
                        "Lỗi khi mở màn hình bán hàng: " + e.getMessage(),
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void moThongKe() {
        SwingUtilities.invokeLater(() -> {
            try {
                ThongKeView tkView = new ThongKeView();
                new ThongKeController(tkView);

                JInternalFrame internalFrame = new JInternalFrame("BÁO CÁO THỐNG KÊ", true, true, true, true);
                internalFrame.setContentPane(tkView);
                internalFrame.setSize(1200, 750); // Set size cho internal frame
                internalFrame.setLocation(50, 50);
                internalFrame.setVisible(true);

                // Thêm sự kiện đóng cho internal frame
                internalFrame.addInternalFrameListener(new InternalFrameAdapter() {
                    @Override
                    public void internalFrameClosing(InternalFrameEvent e) {
                        confirmCloseInternalFrame(internalFrame);
                    }
                });

                view.showInternalFrame(internalFrame);

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(view,
                        "Lỗi khi mở màn hình bán hàng: " + e.getMessage(),
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void moDichVu() {
        SwingUtilities.invokeLater(() -> {
            try {
                BanHangView banHangView = new BanHangView();
                new BanHangController(banHangView);

                JInternalFrame internalFrame = new JInternalFrame("QUẢN LÝ DỊCH VỤ SPA", true, true, true, true);
                internalFrame.setContentPane(banHangView);
                internalFrame.setSize(1200, 750); // Set size cho internal frame
                internalFrame.setLocation(50, 50);
                internalFrame.setVisible(true);

                // Thêm sự kiện đóng cho internal frame
                internalFrame.addInternalFrameListener(new InternalFrameAdapter() {
                    @Override
                    public void internalFrameClosing(InternalFrameEvent e) {
                        confirmCloseInternalFrameDichVu(internalFrame, banHangView);
                    }
                });

                view.showInternalFrame(internalFrame);

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(view,
                        "Lỗi khi mở màn hình bán hàng: " + e.getMessage(),
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void confirmCloseInternalFrameDichVu(JInternalFrame internalFrame, BanHangView banHangView) {
        boolean hasUnsavedData = !banHangView.getChiTietList().isEmpty();

        String message;
        if (hasUnsavedData) {
            message = "<html><b style='color:red'>CÓ DỮ LIỆU CHƯA LƯU!</b><br><br>"
                    + "Tổng tiền: " + banHangView.getLblTongTien().getText() + "<br>"
                    + "Số dịch vụ: " + banHangView.getChiTietList().size() + "<br><br>"
                    + "Bạn có chắc muốn đóng cửa sổ?<br>"
                    + "Tất cả dữ liệu sẽ bị mất!</html>";
        } else {
            message = "Bạn có chắc muốn đóng cửa sổ Quản lý dịch vụ SPA?";
        }

        int result = JOptionPane.showConfirmDialog(
                internalFrame,
                message,
                "Xác nhận đóng cửa sổ",
                JOptionPane.YES_NO_OPTION,
                hasUnsavedData ? JOptionPane.WARNING_MESSAGE : JOptionPane.QUESTION_MESSAGE
        );

        if (result == JOptionPane.YES_OPTION) {
            internalFrame.dispose();
        }
    }

    private void confirmCloseInternalFrame(JInternalFrame internalFrame) {

        String message = "Bạn có chắc muốn đóng cửa sổ Quản lý?";

        int result = JOptionPane.showConfirmDialog(
                internalFrame,
                message,
                "Xác nhận đóng cửa sổ",
                JOptionPane.YES_NO_OPTION
        );

        if (result == JOptionPane.YES_OPTION) {
            internalFrame.dispose();
        }
    }

    private void moCaiDat() {
        // Hiển thị menu cài đặt với các tùy chọn
        JPopupMenu settingsMenu = new JPopupMenu();

        JMenuItem mniDoiMatKhau = new JMenuItem("Đổi mật khẩu");
        JMenuItem mniDangXuat = new JMenuItem("Đăng xuất");
        JMenuItem mniTroGiup = new JMenuItem("Trợ giúp");
        JMenuItem mniGioiThieu = new JMenuItem("Giới thiệu");

        mniDoiMatKhau.addActionListener(e -> moDoiMatKhau());
        mniDangXuat.addActionListener(e -> dangXuat());
        mniTroGiup.addActionListener(e -> hienThiTroGiup());
        mniGioiThieu.addActionListener(e -> hienThiGioiThieu());

        settingsMenu.add(mniDoiMatKhau);
        settingsMenu.addSeparator();
        settingsMenu.add(mniTroGiup);
        settingsMenu.add(mniGioiThieu);
        settingsMenu.addSeparator();
        settingsMenu.add(mniDangXuat);

        // Hiển thị menu tại vị trí nút Cài đặt
        Component source = (Component) view.getBtnCaiDat();
        settingsMenu.show(source, 0, source.getHeight());
    }

    private void moDoiMatKhau() {
        try {
            DoiMatKhauView doiMatKhauView = new DoiMatKhauView(view);
            new DoiMatKhauController(doiMatKhauView);
            doiMatKhauView.setVisible(true);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(view, "Lỗi khi mở form đổi mật khẩu: " + e.getMessage());
        }
    }


    // Phương thức kiểm tra quyền
    private boolean checkPermission(String requiredRole) {
        if (!requiredRole.equals(Auth.loaiNguoiDung)) {
            JOptionPane.showMessageDialog(view,
                    "Bạn không có quyền truy cập chức năng này!\nChỉ " + requiredRole + " mới được sử dụng.",
                    "Không có quyền",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void hienThiTroGiup() {
        JTextArea helpText = new JTextArea();
        helpText.setText("HƯỚNG DẪN SỬ DỤNG HỆ THỐNG QUẢN LÝ BÁN SÁCH\n\n"
                + "1. TRANG CHỦ (HOME):\n"
                + "   - Xem tổng quan doanh thu và thống kê\n"
                + "   - Theo dõi mục tiêu doanh thu\n"
                + "   - Phân phối bán hàng theo kênh\n\n"
                + "2. BÁN HÀNG (HÓA ĐƠN):\n"
                + "   - Tạo hóa đơn bán sách/dịch vụ\n"
                + "   - Quản lý khách hàng và dịch vụ\n"
                + "   - Xuất QR Code và in hóa đơn\n\n"
                + "3. NHÂN VIÊN (Chỉ Quản lý):\n"
                + "   - Quản lý thông tin nhân viên\n"
                + "   - Phân quyền hệ thống\n"
                + "   - Theo dõi hiệu suất làm việc\n\n"
                + "4. THỐNG KÊ:\n"
                + "   - Báo cáo doanh thu theo thời gian\n"
                + "   - Thống kê sách bán chạy\n"
                + "   - Phân tích hiệu quả bán hàng\n\n"
                + "5. CÀI ĐẶT:\n"
                + "   - Đổi mật khẩu tài khoản\n"
                + "   - Quản lý mật khẩu (Quản lý)\n"
                + "   - Trợ giúp và giới thiệu\n\n"
                + "PHÂN QUYỀN:\n"
                + "   - Nhân viên: Bán hàng, xem thống kê\n"
                + "   - Quản lý: Toàn quyền hệ thống");
        helpText.setEditable(false);
        helpText.setFont(new Font("Arial", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(helpText);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(view, scrollPane, "Hướng Dẫn Sử Dụng", JOptionPane.INFORMATION_MESSAGE);
    }

    private void hienThiGioiThieu() {
        String aboutText = "<html><div style='text-align: center;'>"
                + "<h2>HỆ THỐNG QUẢN LÝ BÁN SÁCH</h2>"
                + "<p><b>Phiên bản:</b> 1.0</p>"
                + "<p><b>Phát triển bởi:</b> Team Developer</p>"
                + "<p><b>Mô tả:</b> Ứng dụng quản lý Spa</p>"
                + "<p>© 2024 - All rights reserved</p>"
                + "</div></html>";

        JOptionPane.showMessageDialog(view, aboutText, "Giới Thiệu", JOptionPane.INFORMATION_MESSAGE);
    }

    private void dangXuat() {
        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Bạn có chắc muốn đăng xuất khỏi hệ thống?",
                "Xác nhận đăng xuất",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            Auth.clear();
            view.dispose();

            // Quay lại màn hình đăng nhập
            LoginView loginView = new LoginView();
            new LoginController(loginView);
            loginView.setVisible(true);
        }
    }

    private void thoat() {
        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Bạn có chắc muốn thoát chương trình?",
                "Xác nhận thoát",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}
