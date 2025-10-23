package Controller;

import Model.TaiKhoan;
import Repository.TaiKhoanRepository;
import ShareInfo.Auth;
import View.LoginView;
import View.MainMenuView;
import javax.swing.SwingUtilities;

public class LoginController {
    private final LoginView view;
    private final TaiKhoanRepository taiKhoanRepo;

    public LoginController(LoginView view) {
        this.view = view;
        this.taiKhoanRepo = new TaiKhoanRepository();
        initController();
    }

    private void initController() {
        view.getBtnLogin().addActionListener(e -> handleLogin());
    }

    private void handleLogin() {
        String username = view.getUsername();
        String password = view.getPassword();

        if (username.isEmpty() || password.isEmpty()) {
            view.showMessage("Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        TaiKhoan tk = taiKhoanRepo.dangNhap(username, password);
        if (tk != null) {
            Auth.maTaiKhoan = tk.getMaTK();
            Auth.tenDangNhap = tk.getTenDangNhap();
            Auth.loaiNguoiDung = tk.getVaiTro(); // Lưu vai trò
            Auth.dangNhap = true;

            view.showMessage("Đăng nhập thành công! Chào " + username + " (" + tk.getVaiTro() + ")");
            
            // Đóng LoginView trước khi mở MainMenuView
            view.dispose(); // Sửa từ close() sang dispose()
            
            // Mở menu chính
            SwingUtilities.invokeLater(() -> {
                MainMenuView mainMenu = new MainMenuView();
                new MainMenuController(mainMenu);
                mainMenu.setVisible(true);
            });
        } else {
            view.showMessage("Sai tài khoản hoặc mật khẩu!");
        }
    }
}