package Controller;

import Repository.TaiKhoanRepository;
import ShareInfo.Auth;
import View.DoiMatKhauView;

public class DoiMatKhauController {

    private final DoiMatKhauView view;
    private final TaiKhoanRepository taiKhoanRepo;

    public DoiMatKhauController(DoiMatKhauView view) {
        this.view = view;
        this.taiKhoanRepo = new TaiKhoanRepository();
        initController();
    }

    private void initController() {
        view.getBtnDoiMatKhau().addActionListener(e -> handleDoiMatKhau());
        view.getBtnHuy().addActionListener(e -> view.dispose());
    }

    private void handleDoiMatKhau() {
        String matKhauCu = view.getMatKhauCu();
        String matKhauMoi = view.getMatKhauMoi();
        String xacNhanMatKhau = view.getXacNhanMatKhau();

        // Kiểm tra dữ liệu nhập
        if (matKhauCu.isEmpty() || matKhauMoi.isEmpty() || xacNhanMatKhau.isEmpty()) {
            view.showMessage("Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        if (!matKhauMoi.equals(xacNhanMatKhau)) {
            view.showMessage("Mật khẩu mới và xác nhận mật khẩu không khớp!");
            return;
        }

        // Kiểm tra điều kiện mật khẩu mới
        String passwordError = validatePassword(matKhauMoi);
        if (passwordError != null) {
            view.showMessage(passwordError);
            return;
        }

        // Thực hiện đổi mật khẩu
        boolean success = taiKhoanRepo.doiMatKhau(Auth.maTaiKhoan, matKhauCu, matKhauMoi);

        if (success) {
            view.showMessage("Đổi mật khẩu thành công!");
            view.clearFields();
            view.dispose();
        } else {
            view.showMessage("Đổi mật khẩu thất bại! Vui lòng kiểm tra lại mật khẩu cũ.");
        }
    }

    private String validatePassword(String password) {
        // Kiểm tra độ dài tối thiểu
        if (password.length() < 6 || !password.matches(".*[A-Z].*") || !password.matches(".*[a-zA-Z].*") || !password.matches(".*\\d.*")) {
            return "Mật khẩu phải có ít nhất 6 ký tự!\n"+
                    "Mật khẩu phải có ít nhất 1 ký tự viết hoa!\n"+
                    "Mật khẩu phải có cả chữ và số!\n";
                    
        }
        return null; // Mật khẩu hợp lệ
    }
}
