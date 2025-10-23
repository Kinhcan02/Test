package View;

import ShareInfo.Auth;
import Utils.IconFactory;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class MainMenuView extends JFrame {

    private JDesktopPane desktopPane;
    private JButton btnDatDichVu, btnQuanLyNhanVien, btnQuanLyKhachHang, btnQuanLyDichVu, btnThongKe, btnCaiDat, btnThoat;
    private JLabel lblUserInfo, lblVersion;

    public MainMenuView() {
        initUI();
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                int confirm = JOptionPane.showConfirmDialog(
                        MainMenuView.this,
                        "Bạn có chắc muốn thoát chương trình không?",
                        "Xác nhận thoát",
                        JOptionPane.YES_NO_OPTION
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });
    }

    private void initUI() {
        setTitle("HỆ THỐNG QUẢN LÝ SPA");
        setSize(1400, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // Main layout
        setLayout(new BorderLayout());

        createSidebar();
        createMainContent();
        createHeader();
    }

    private void createHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(44, 62, 80));
        headerPanel.setPreferredSize(new Dimension(getWidth(), 70));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

        // Title
        JLabel lblTitle = new JLabel("HỆ THỐNG QUẢN LÝ SPA BEAUTY");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        // User info
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setBackground(new Color(44, 62, 80));

        lblUserInfo = new JLabel("Xin chào: " + Auth.tenDangNhap + " | " + Auth.loaiNguoiDung);
        lblUserInfo.setForeground(Color.WHITE);
        lblUserInfo.setFont(new Font("Arial", Font.PLAIN, 14));

        userPanel.add(lblUserInfo);

        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(userPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void createSidebar() {
        JPanel sidebarPanel = new JPanel();
        sidebarPanel.setBackground(new Color(52, 73, 94));
        sidebarPanel.setPreferredSize(new Dimension(300, getHeight()));
        sidebarPanel.setLayout(new BorderLayout());

        // Logo/Title area
        JPanel logoPanel = new JPanel();
        logoPanel.setBackground(new Color(44, 62, 80));
        logoPanel.setPreferredSize(new Dimension(300, 150));
        logoPanel.setLayout(new GridLayout(3, 1));

        JLabel lblLogo = new JLabel("💆", JLabel.CENTER);
        lblLogo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));

        JLabel lblMainTitle = new JLabel("SPA BEAUTY", JLabel.CENTER);
        lblMainTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblMainTitle.setForeground(Color.WHITE);

        JLabel lblSubTitle = new JLabel("Management System", JLabel.CENTER);
        lblSubTitle.setFont(new Font("Arial", Font.PLAIN, 12));
        lblSubTitle.setForeground(new Color(189, 195, 199));

        logoPanel.add(lblLogo);
        logoPanel.add(lblMainTitle);
        logoPanel.add(lblSubTitle);

        // Navigation buttons - Menu mới theo yêu cầu
        JPanel navPanel = new JPanel();
        navPanel.setBackground(new Color(52, 73, 94));
        navPanel.setLayout(new GridLayout(9, 1, 0, 2));
        navPanel.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        // Tạo các nút menu theo thứ tự yêu cầu
        btnDatDichVu = createNavButton("ĐẶT DỊCH VỤ", "Đặt lịch và quản lý dịch vụ", "booking");
        btnQuanLyNhanVien = createNavButton("QUẢN LÝ NHÂN VIÊN", "Quản lý thông tin nhân viên", "staff");
        btnQuanLyKhachHang = createNavButton("QUẢN LÝ KHÁCH HÀNG", "Quản lý thông tin khách hàng", "customers");
        btnQuanLyDichVu = createNavButton("QUẢN LÝ DỊCH VỤ", "Quản lý danh mục dịch vụ", "services");
        btnThongKe = createNavButton("THỐNG KÊ", "Báo cáo và thống kê", "stats");
        btnCaiDat = createNavButton("CÀI ĐẶT", "Cài đặt hệ thống", "settings");

        // Separator
        JPanel separator = new JPanel();
        separator.setBackground(new Color(44, 62, 80));
        separator.setPreferredSize(new Dimension(270, 2));

        btnThoat = createNavButton("THOÁT", "Đóng hệ thống", "exit");

        // Thêm các nút vào panel theo đúng thứ tự
        navPanel.add(btnDatDichVu);
        navPanel.add(btnQuanLyNhanVien);
        navPanel.add(btnQuanLyKhachHang);
        navPanel.add(btnQuanLyDichVu);
        navPanel.add(btnThongKe);
        navPanel.add(btnCaiDat);
        navPanel.add(separator);
        navPanel.add(btnThoat);

        // Version info
        JPanel versionPanel = new JPanel();
        versionPanel.setBackground(new Color(44, 62, 80));
        versionPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));
        lblVersion = new JLabel("Phiên bản 1.0 - SPA Management", JLabel.CENTER);
        lblVersion.setForeground(new Color(189, 195, 199));
        lblVersion.setFont(new Font("Arial", Font.PLAIN, 11));
        versionPanel.add(lblVersion);

        sidebarPanel.add(logoPanel, BorderLayout.NORTH);
        sidebarPanel.add(navPanel, BorderLayout.CENTER);
        sidebarPanel.add(versionPanel, BorderLayout.SOUTH);

        add(sidebarPanel, BorderLayout.WEST);
    }

    private JButton createNavButton(String title, String tooltip, String iconType) {
        JButton button = new JButton(title);
        button.setBackground(new Color(52, 73, 94));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        button.setFocusPainted(false);
        button.setToolTipText(tooltip);

        // Set icon
        ImageIcon icon = createIcon(iconType, 24);
        if (icon != null) {
            button.setIcon(icon);
            button.setIconTextGap(20);
        }

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(41, 128, 185));
                button.setForeground(Color.WHITE);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(52, 73, 94));
                button.setForeground(Color.WHITE);
            }
        });

        return button;
    }

    private void createMainContent() {
        desktopPane = new JDesktopPane();
        desktopPane.setBackground(new Color(240, 245, 249));

        add(desktopPane, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private JPanel createServiceItem(String serviceName, String usage, String emoji, Color color) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(Color.WHITE);
        item.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

        JLabel lblEmoji = new JLabel(emoji);
        lblEmoji.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));

        JLabel lblService = new JLabel(serviceName);
        lblService.setFont(new Font("Arial", Font.BOLD, 13));
        lblService.setForeground(new Color(44, 62, 80));

        JLabel lblUsage = new JLabel(usage);
        lblUsage.setFont(new Font("Arial", Font.PLAIN, 11));
        lblUsage.setForeground(color);

        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setBackground(Color.WHITE);
        textPanel.add(lblService, BorderLayout.NORTH);
        textPanel.add(lblUsage, BorderLayout.SOUTH);

        item.add(lblEmoji, BorderLayout.WEST);
        item.add(textPanel, BorderLayout.CENTER);

        return item;
    }

    private JPanel createTargetItem(String period, String target, Color color) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(Color.WHITE);

        JLabel lblPeriod = new JLabel(period);
        lblPeriod.setFont(new Font("Arial", Font.BOLD, 13));
        lblPeriod.setForeground(new Color(44, 62, 80));

        JLabel lblTarget = new JLabel(target);
        lblTarget.setFont(new Font("Arial", Font.BOLD, 13));
        lblTarget.setForeground(color);

        // Progress bar
        JProgressBar progressBar = new JProgressBar(0, 100);
        int progress = Integer.parseInt(target.replace("%", ""));
        progressBar.setValue(progress);
        progressBar.setForeground(color);
        progressBar.setBackground(new Color(240, 240, 240));
        progressBar.setPreferredSize(new Dimension(100, 6));

        JPanel progressPanel = new JPanel(new BorderLayout());
        progressPanel.setBackground(Color.WHITE);
        progressPanel.add(progressBar, BorderLayout.CENTER);

        JPanel targetPanel = new JPanel(new BorderLayout());
        targetPanel.setBackground(Color.WHITE);
        targetPanel.add(lblPeriod, BorderLayout.WEST);
        targetPanel.add(lblTarget, BorderLayout.EAST);

        item.add(targetPanel, BorderLayout.NORTH);
        item.add(progressPanel, BorderLayout.SOUTH);

        return item;
    }

    private JPanel createActionItem(String action, String description, Color color) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(Color.WHITE);
        item.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel lblAction = new JLabel(action);
        lblAction.setFont(new Font("Arial", Font.BOLD, 13));
        lblAction.setForeground(color);

        JLabel lblDesc = new JLabel(description);
        lblDesc.setFont(new Font("Arial", Font.PLAIN, 11));
        lblDesc.setForeground(new Color(127, 140, 141));

        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setBackground(Color.WHITE);
        textPanel.add(lblAction, BorderLayout.NORTH);
        textPanel.add(lblDesc, BorderLayout.SOUTH);

        // Hover effect
        item.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                item.setBackground(new Color(245, 245, 245));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                item.setBackground(Color.WHITE);
            }
        });

        item.add(textPanel, BorderLayout.CENTER);

        return item;
    }

    private ImageIcon createIcon(String iconType, int size) {
        switch (iconType) {
            case "booking":
                return IconFactory.createCalendarIcon(size);
            case "staff":
                return IconFactory.createStaffIcon(size);
            case "customers":
                return IconFactory.createCustomersIcon(size);
            case "services":
                return IconFactory.createServicesIcon(size);
            case "stats":
                return IconFactory.createStatsIcon(size);
            case "settings":
                return IconFactory.createSettingsIcon(size);
            case "exit":
                return IconFactory.createExitIcon(size);
            case "revenue":
                // Custom icon for revenue
                return IconFactory.createRevenueIcon(size);
            default:
                return null;
        }
    }

    // Getter methods cho các nút menu mới
    public JButton getBtnDatDichVu() {
        return btnDatDichVu;
    }

    public JButton getBtnQuanLyNhanVien() {
        return btnQuanLyNhanVien;
    }

    public JButton getBtnQuanLyKhachHang() {
        return btnQuanLyKhachHang;
    }

    public JButton getBtnQuanLyDichVu() {
        return btnQuanLyDichVu;
    }

    public JButton getBtnThongKe() {
        return btnThongKe;
    }

    public JButton getBtnCaiDat() {
        return btnCaiDat;
    }

    public JButton getBtnThoat() {
        return btnThoat;
    }

    public JDesktopPane getDesktopPane() {
        return desktopPane;
    }

    public void showInternalFrame(JInternalFrame internalFrame) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Kiểm tra desktopPane không null
                if (desktopPane == null) {
                    System.err.println("DesktopPane is null - recreating...");
                    createMainContent(); // Tạo lại desktopPane nếu null
                }

                // Đóng tất cả internal frame hiện có
                JInternalFrame[] frames = desktopPane.getAllFrames();
                for (JInternalFrame frame : frames) {
                    try {
                        frame.dispose();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                // Đảm bảo internal frame có kích thước hợp lý
                Dimension desktopSize = desktopPane.getSize();
                if (desktopSize.width <= 0 || desktopSize.height <= 0) {
                    desktopSize = new Dimension(800, 600); // Kích thước mặc định
                }

                internalFrame.setSize(desktopSize);
                internalFrame.setLocation(0, 0);

                desktopPane.add(internalFrame);
                internalFrame.setVisible(true);

                // Đảm bảo internal frame được focus
                internalFrame.toFront();
                try {
                    internalFrame.setSelected(true);
                    internalFrame.setMaximum(true);
                } catch (java.beans.PropertyVetoException e) {
                    e.printStackTrace();
                }

                // Refresh desktop pane
                desktopPane.revalidate();
                desktopPane.repaint();

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi hiển thị cửa sổ: " + e.getMessage());
            }
        });
    }
}
