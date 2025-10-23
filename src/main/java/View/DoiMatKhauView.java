package View;

import javax.swing.*;
import java.awt.*;

public class DoiMatKhauView extends JDialog {
    private JPasswordField txtMatKhauCu;
    private JPasswordField txtMatKhauMoi;
    private JPasswordField txtXacNhanMatKhau;
    private JButton btnDoiMatKhau;
    private JButton btnHuy;

    public DoiMatKhauView(Frame parent) {
        super(parent, "Đổi Mật Khẩu", true);
        initUI();
    }

    private void initUI() {
        setSize(400, 250);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
        setResizable(false);

        // Panel chính
        JPanel mainPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Mật khẩu cũ
        JLabel lblMatKhauCu = new JLabel("Mật khẩu cũ:");
        txtMatKhauCu = new JPasswordField();
        mainPanel.add(lblMatKhauCu);
        mainPanel.add(txtMatKhauCu);

        // Mật khẩu mới
        JLabel lblMatKhauMoi = new JLabel("Mật khẩu mới:");
        txtMatKhauMoi = new JPasswordField();
        mainPanel.add(lblMatKhauMoi);
        mainPanel.add(txtMatKhauMoi);

        // Xác nhận mật khẩu mới
        JLabel lblXacNhan = new JLabel("Xác nhận mật khẩu:");
        txtXacNhanMatKhau = new JPasswordField();
        mainPanel.add(lblXacNhan);
        mainPanel.add(txtXacNhanMatKhau);

        // Panel button
        JPanel buttonPanel = new JPanel(new FlowLayout());
        btnDoiMatKhau = new JButton("Đổi Mật Khẩu");
        btnHuy = new JButton("Hủy");

        buttonPanel.add(btnDoiMatKhau);
        buttonPanel.add(btnHuy);

        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    // Getter methods
    public String getMatKhauCu() {
        return new String(txtMatKhauCu.getPassword());
    }

    public String getMatKhauMoi() {
        return new String(txtMatKhauMoi.getPassword());
    }

    public String getXacNhanMatKhau() {
        return new String(txtXacNhanMatKhau.getPassword());
    }

    public JButton getBtnDoiMatKhau() {
        return btnDoiMatKhau;
    }

    public JButton getBtnHuy() {
        return btnHuy;
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public void clearFields() {
        txtMatKhauCu.setText("");
        txtMatKhauMoi.setText("");
        txtXacNhanMatKhau.setText("");
    }
}