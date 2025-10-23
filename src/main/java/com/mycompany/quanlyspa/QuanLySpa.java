package com.mycompany.quanlyspa;

import Controller.BanHangController;
import Controller.LoginController;
import Controller.MainMenuController;
import ShareInfo.Auth;
import View.BanHangView;
import View.LoginView;
import View.MainMenuView;
import javax.swing.SwingUtilities;

public class QuanLySpa {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Chỉ tạo và hiển thị LoginView
            LoginView login = new LoginView();
            new LoginController(login);
            login.setVisible(true);

            // Xóa phần WindowListener gây lỗi hiển thị 2 cửa sổ
            // Việc chuyển sang MainMenuView sẽ được xử lý trong LoginController
        });
    }
}