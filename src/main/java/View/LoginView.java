package View;

import javax.swing.*;

public class LoginView extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public LoginView() {
        initUI();
    }

    private void initUI() {
        setTitle("Đăng nhập hệ thống Spa");
        setSize(400, 250);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel lblUser = new JLabel("Tên đăng nhập:");
        lblUser.setBounds(50, 50, 120, 25);
        add(lblUser);

        txtUsername = new JTextField();
        txtUsername.setBounds(180, 50, 150, 25);
        add(txtUsername);

        JLabel lblPass = new JLabel("Mật khẩu:");
        lblPass.setBounds(50, 90, 120, 25);
        add(lblPass);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(180, 90, 150, 25);
        add(txtPassword);

        btnLogin = new JButton("Đăng nhập");
        btnLogin.setBounds(140, 140, 120, 30);
        add(btnLogin);
    }

    public JButton getBtnLogin() { return btnLogin; }
    public String getUsername() { return txtUsername.getText().trim(); }
    public String getPassword() { return new String(txtPassword.getPassword()); }
    
    public void showMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }

    public void close() {
        this.dispose();
    }
}