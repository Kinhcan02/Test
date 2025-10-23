package Controller;

import Repository.ThongKeRepository;
import View.ThongKeView;
import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class ThongKeController {

    private final ThongKeView view;
    private final ThongKeRepository thongKeRepo;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    private Map<String, Object> currentTongQuan;
    private List<Map<String, Object>> currentDoanhThuThang;
    private List<Map<String, Object>> currentTopDichVu;
    private List<Map<String, Object>> currentTopNhanVien;
    private Date currentFromDate;
    private Date currentToDate;
    private int currentYear;
    private List<Map<String, Object>> currentHoaDonNhanVien;
    private List<Map<String, Object>> danhSachNhanVien;
    private String currentMaNV = null;
    private String currentTenNV = null;

    public ThongKeController(ThongKeView view) {
        this.view = view;
        this.thongKeRepo = new ThongKeRepository();
        initController();
    }

    private void initController() {
        view.getBtnThongKe().addActionListener(e -> thongKe());
        view.getBtnXuatBaoCao().addActionListener(e -> xuatBaoCaoExcel());
        view.getBtnXemHoaDon().addActionListener(e -> xemHoaDonNhanVien());
        view.getBtnChonLaiNhanVien().addActionListener(e -> chonLaiNhanVien());
        // Thực hiện thống kê tự động khi mở form
        thongKe();
        loadDanhSachNhanVien();
    }

    private void loadDanhSachNhanVien() {
        try {
            danhSachNhanVien = thongKeRepo.getDanhSachNhanVien();
            view.getCboNhanVien().removeAllItems();
            view.getCboNhanVien().addItem("-- Chọn nhân viên --");

            for (Map<String, Object> nv : danhSachNhanVien) {
                String tenNV = (String) nv.get("TenNV");
                view.getCboNhanVien().addItem(tenNV);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void xemHoaDonNhanVien() {
        try {
            int selectedIndex = view.getCboNhanVien().getSelectedIndex();
            if (selectedIndex <= 0) {
                JOptionPane.showMessageDialog(view, "Vui lòng chọn nhân viên!");
                return;
            }

            String fromDateStr = view.getTxtDateFrom().getText().trim();
            String toDateStr = view.getTxtDateTo().getText().trim();

            if (fromDateStr.isEmpty() || toDateStr.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Vui lòng nhập đầy đủ ngày bắt đầu và kết thúc!");
                return;
            }

            Date fromDate = dateFormat.parse(fromDateStr);
            Date toDate = dateFormat.parse(toDateStr);

            if (fromDate.after(toDate)) {
                JOptionPane.showMessageDialog(view, "Ngày bắt đầu phải trước ngày kết thúc!");
                return;
            }

            // Lấy mã nhân viên từ tên đã chọn
            Map<String, Object> nvSelected = danhSachNhanVien.get(selectedIndex - 1);
            currentMaNV = (String) nvSelected.get("MaNV");
            currentTenNV = (String) nvSelected.get("TenNV");
            String chuyenMon = (String) nvSelected.get("ChuyenMon");

            // Cập nhật thông tin nhân viên đang xem
            view.getLblThongTinNhanVien().setText(currentTenNV + " (" + chuyenMon + ")");

            // Vô hiệu hóa combobox và nút xem, kích hoạt nút chọn lại
            view.getCboNhanVien().setEnabled(false);
            view.getBtnXemHoaDon().setEnabled(false);
            view.getBtnChonLaiNhanVien().setEnabled(true);

            // Lấy danh sách hóa đơn
            currentHoaDonNhanVien = thongKeRepo.getHoaDonTheoNhanVien(fromDate, toDate, currentMaNV);

            hienThiHoaDonNhanVien(currentHoaDonNhanVien, currentTenNV, fromDate, toDate);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(view, "Lỗi khi xem hóa đơn: " + ex.getMessage());
        }
    }

    private void chonLaiNhanVien() {
        // Reset về trạng thái ban đầu
        view.getCboNhanVien().setSelectedIndex(0);
        view.getCboNhanVien().setEnabled(true);
        view.getBtnXemHoaDon().setEnabled(true);
        view.getBtnChonLaiNhanVien().setEnabled(false);
        view.getLblThongTinNhanVien().setText("Chưa chọn nhân viên");

        // Clear dữ liệu cũ
        currentMaNV = null;
        currentTenNV = null;
        currentHoaDonNhanVien = null;

        // Hiển thị lại hướng dẫn
        JTextArea textArea = new JTextArea("Chọn nhân viên và nhấn 'Xem hóa đơn' để xem chi tiết");
        textArea.setEditable(false);
        view.getPnHoaDonNhanVien().removeAll();

        // Tạo lại panel điều khiển
        JPanel pnControlNhanVien = new JPanel(new BorderLayout());

        // Panel trên cùng: chọn nhân viên
        JPanel pnChonNhanVien = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnChonNhanVien.add(new JLabel("Nhân viên:"));
        pnChonNhanVien.add(view.getCboNhanVien());
        pnChonNhanVien.add(view.getBtnXemHoaDon());
        pnChonNhanVien.add(view.getBtnChonLaiNhanVien());

        pnControlNhanVien.add(pnChonNhanVien, BorderLayout.NORTH);

        // Panel thông tin nhân viên
        JPanel pnThongTinNhanVien = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnThongTinNhanVien.add(new JLabel("Đang xem:"));
        pnThongTinNhanVien.add(view.getLblThongTinNhanVien());

        pnControlNhanVien.add(pnThongTinNhanVien, BorderLayout.CENTER);

        view.getPnHoaDonNhanVien().add(pnControlNhanVien, BorderLayout.NORTH);
        view.getPnHoaDonNhanVien().add(new JScrollPane(textArea), BorderLayout.CENTER);
        view.getPnHoaDonNhanVien().revalidate();
        view.getPnHoaDonNhanVien().repaint();

        JOptionPane.showMessageDialog(view, "Đã reset chọn nhân viên. Bạn có thể chọn nhân viên khác.");
    }

    private void hienThiHoaDonNhanVien(List<Map<String, Object>> hoaDonList, String tenNV, Date fromDate, Date toDate) {
        try {
            JTextArea textArea = new JTextArea();
            textArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 11));

            textArea.append("DANH SÁCH HÓA ĐƠN CỦA NHÂN VIÊN: " + tenNV.toUpperCase() + "\n");
            textArea.append("Thời gian: " + dateFormat.format(fromDate) + " - " + dateFormat.format(toDate) + "\n\n");

            if (hoaDonList.isEmpty()) {
                textArea.append("Không có hóa đơn nào trong khoảng thời gian này.\n");
            } else {
                textArea.append("┌────┬────────────┬──────────────────────┬──────────────────┬──────────────────┬────────────┐\n");
                textArea.append("│ STT│ Mã HĐ      │ Ngày lập            │ Khách hàng       │ Tổng tiền (VND)  │ Trạng thái │\n");
                textArea.append("├────┼────────────┼──────────────────────┼──────────────────┼──────────────────┼────────────┤\n");

                int stt = 1;
                double tongTatCa = 0;

                for (Map<String, Object> hd : hoaDonList) {
                    String maHD = (String) hd.get("MaHD");
                    Date ngayLap = (Date) hd.get("NgayLap");
                    double tongTien = ((Number) hd.get("TongTien")).doubleValue();
                    String trangThai = (String) hd.get("TrangThai");
                    String tenKhachHang = (String) hd.get("TenKhachHang");

                    if (tenKhachHang == null) {
                        tenKhachHang = "Khách lẻ";
                    }

                    // Format dữ liệu
                    String ngayLapStr = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(ngayLap);

                    // Cắt tên nếu quá dài
                    if (tenKhachHang.length() > 16) {
                        tenKhachHang = tenKhachHang.substring(0, 14) + "...";
                    }
                    if (trangThai.length() > 10) {
                        trangThai = trangThai.substring(0, 10);
                    }

                    textArea.append(String.format("│%3d │ %-10s │ %-20s │ %-16s │ %,15.0f │ %-10s │\n",
                            stt++, maHD, ngayLapStr, tenKhachHang, tongTien, trangThai));

                    tongTatCa += tongTien;
                }

                textArea.append("├────┼────────────┼──────────────────────┼──────────────────┼──────────────────┼────────────┤\n");
                textArea.append(String.format("│ %-53s │ %,15.0f │ %10s │\n",
                        "TỔNG CỘNG", tongTatCa, ""));
                textArea.append("└────┴────────────┴──────────────────────┴──────────────────┴──────────────────┴────────────┘\n");

                textArea.append("\nThống kê:\n");
                textArea.append(String.format("- Tổng số hóa đơn: %d\n", hoaDonList.size()));
                textArea.append(String.format("- Tổng doanh thu: %,d VND\n", (long) tongTatCa));
                textArea.append(String.format("- Doanh thu trung bình: %,d VND/hóa đơn\n",
                        (long) (tongTatCa / hoaDonList.size())));
            }

            textArea.setEditable(false);

            // Giữ nguyên panel điều khiển, chỉ thay đổi nội dung
            Component[] components = view.getPnHoaDonNhanVien().getComponents();
            if (components.length > 1) {
                view.getPnHoaDonNhanVien().remove(1); // Xóa component thứ 2 (JScrollPane)
            }
            view.getPnHoaDonNhanVien().add(new JScrollPane(textArea), BorderLayout.CENTER);
            view.getPnHoaDonNhanVien().revalidate();
            view.getPnHoaDonNhanVien().repaint();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void thongKe() {
        try {
            String fromDateStr = view.getTxtDateFrom().getText().trim();
            String toDateStr = view.getTxtDateTo().getText().trim();

            if (fromDateStr.isEmpty() || toDateStr.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Vui lòng nhập đầy đủ ngày bắt đầu và kết thúc!");
                return;
            }

            // Parse date từ string
            currentFromDate = dateFormat.parse(fromDateStr);
            currentToDate = dateFormat.parse(toDateStr);
            currentYear = (Integer) view.getCboNam().getSelectedItem();

            if (currentFromDate.after(currentToDate)) {
                JOptionPane.showMessageDialog(view, "Ngày bắt đầu phải trước ngày kết thúc!");
                return;
            }

            // Thực hiện các thống kê
            thucHienThongKe(currentFromDate, currentToDate, currentYear);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(view, "Lỗi định dạng ngày! Vui lòng nhập đúng định dạng dd/MM/yyyy\n" + ex.getMessage());
        }
    }

    private void thucHienThongKe(Date fromDate, Date toDate, int year) {
        try {
            // Thống kê tổng quan
            currentTongQuan = thongKeRepo.getThongKeTongQuan(fromDate, toDate);
            hienThiTongQuan(currentTongQuan, fromDate, toDate);

            // Thống kê doanh thu theo tháng
            currentDoanhThuThang = thongKeRepo.getDoanhThuTheoThang(year);
            hienThiDoanhThuTheoThang(currentDoanhThuThang, year);

            // Top dịch vụ
            currentTopDichVu = thongKeRepo.getTopDichVu(fromDate, toDate, 10);
            hienThiTopDichVu(currentTopDichVu);

            // Top nhân viên
            currentTopNhanVien = thongKeRepo.getTopNhanVien(fromDate, toDate, 10);
            hienThiTopNhanVien(currentTopNhanVien);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(view, "Lỗi khi thực hiện thống kê: " + ex.getMessage());
        }
    }

    private void hienThiTongQuan(Map<String, Object> tongQuan, Date fromDate, Date toDate) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("THỐNG KÊ TỔNG QUAN\n");
            sb.append("Khoảng thời gian: ").append(dateFormat.format(fromDate))
                    .append(" - ").append(dateFormat.format(toDate)).append("\n\n");

            // Sử dụng getOrDefault để tránh lỗi null
            int tongHoaDon = ((Number) tongQuan.getOrDefault("TongHoaDon", 0)).intValue();
            double tongDoanhThu = ((Number) tongQuan.getOrDefault("TongDoanhThu", 0.0)).doubleValue();
            int tongKhachHang = ((Number) tongQuan.getOrDefault("TongKhachHang", 0)).intValue();
            double donGiaTrungBinh = ((Number) tongQuan.getOrDefault("DonGiaTrungBinh", 0.0)).doubleValue();

            sb.append("┌────────────────────────────────────────┐\n");
            sb.append(String.format("│ %-30s %10s │\n", "Tổng số hóa đơn:", String.format("%,d", tongHoaDon)));
            sb.append(String.format("│ %-30s %10s │\n", "Tổng doanh thu:", String.format("%,.0f VND", tongDoanhThu)));
            sb.append(String.format("│ %-30s %10s │\n", "Tổng khách hàng:", String.format("%,d", tongKhachHang)));
            sb.append(String.format("│ %-30s %10s │\n", "Đơn giá trung bình:", String.format("%,.0f VND", donGiaTrungBinh)));
            sb.append("└────────────────────────────────────────┘\n");

            view.getTxtKetQua().setText(sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
            view.getTxtKetQua().setText("Lỗi khi hiển thị thống kê tổng quan");
        }
    }

    private void hienThiDoanhThuTheoThang(List<Map<String, Object>> doanhThuThang, int year) {
        try {
            JTextArea textArea = new JTextArea();
            // Sử dụng font đơn giản, tránh xung đột
            textArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
            textArea.append("DOANH THU THEO THÁNG NĂM " + year + "\n\n");
            textArea.append("┌───────┬──────────────────┐\n");
            textArea.append("│ Tháng │    Doanh thu     │\n");
            textArea.append("├───────┼──────────────────┤\n");

            double tongNam = 0;
            for (Map<String, Object> item : doanhThuThang) {
                int thang = ((Number) item.get("Thang")).intValue();
                double doanhThu = ((Number) item.get("DoanhThu")).doubleValue();
                tongNam += doanhThu;
                textArea.append(String.format("│ %5d │ %,15.0f VND │\n", thang, doanhThu));
            }

            textArea.append("├───────┼──────────────────┤\n");
            textArea.append(String.format("│ %5s │ %,15.0f VND │\n", "Tổng", tongNam));
            textArea.append("└───────┴──────────────────┘\n");

            textArea.setEditable(false);
            view.getPnDoanhThu().removeAll();
            view.getPnDoanhThu().add(new JScrollPane(textArea), BorderLayout.CENTER);
            view.getPnDoanhThu().revalidate();
            view.getPnDoanhThu().repaint();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void hienThiTopDichVu(List<Map<String, Object>> topDichVu) {
        try {
            JTextArea textArea = new JTextArea();
            // Sử dụng font đơn giản, tránh xung đột
            textArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 11));
            textArea.append("TOP DỊCH VỤ BÁN CHẠY\n\n");
            textArea.append("┌──┬──────────────────────────────┬────────────┬──────┬──────────────────┐\n");
            textArea.append("│ST│ Tên dịch vụ                  │ Loại       │  SL  │    Doanh thu     │\n");
            textArea.append("├──┼──────────────────────────────┼────────────┼──────┼──────────────────┤\n");

            int stt = 1;
            double tongDoanhThu = 0;
            for (Map<String, Object> item : topDichVu) {
                String tenDV = (String) item.get("TenDV");
                String loaiDV = (String) item.get("LoaiDV");
                int soLuong = ((Number) item.get("SoLuong")).intValue();
                double doanhThu = ((Number) item.get("DoanhThu")).doubleValue();
                tongDoanhThu += doanhThu;

                // Cắt tên dịch vụ nếu quá dài
                if (tenDV.length() > 28) {
                    tenDV = tenDV.substring(0, 25) + "...";
                }
                if (loaiDV.length() > 10) {
                    loaiDV = loaiDV.substring(0, 10);
                }

                textArea.append(String.format("│%2d│ %-28s │ %-10s │ %4d │ %,15.0f │\n",
                        stt++, tenDV, loaiDV, soLuong, doanhThu));
            }

            textArea.append("├──┼──────────────────────────────┼────────────┼──────┼──────────────────┤\n");
            textArea.append(String.format("│  │ %28s │ %10s │ %4s │ %,15.0f │\n",
                    "TỔNG CỘNG", "", "", tongDoanhThu));
            textArea.append("└──┴──────────────────────────────┴────────────┴──────┴──────────────────┘\n");

            textArea.setEditable(false);
            view.getPnDichVu().removeAll();
            view.getPnDichVu().add(new JScrollPane(textArea), BorderLayout.CENTER);
            view.getPnDichVu().revalidate();
            view.getPnDichVu().repaint();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void hienThiTopNhanVien(List<Map<String, Object>> topNhanVien) {
        try {
            JTextArea textArea = new JTextArea();
            // Sử dụng font đơn giản, tránh xung đột
            textArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 11));
            textArea.append("TOP NHÂN VIÊN XUẤT SẮC\n\n");
            textArea.append("┌──┬──────────────────────┬────────────┬───────┬──────────────────┐\n");
            textArea.append("│ST│ Tên nhân viên        │ Chuyên môn │ Số HD │    Doanh thu     │\n");
            textArea.append("├──┼──────────────────────┼────────────┼───────┼──────────────────┤\n");

            int stt = 1;
            double tongDoanhThu = 0;
            for (Map<String, Object> item : topNhanVien) {
                String tenNV = (String) item.get("TenNV");
                String chuyenMon = (String) item.get("ChuyenMon");
                int soHoaDon = ((Number) item.get("SoHoaDon")).intValue();
                double doanhThu = ((Number) item.get("DoanhThu")).doubleValue();
                tongDoanhThu += doanhThu;

                // Cắt tên nếu quá dài
                if (tenNV.length() > 20) {
                    tenNV = tenNV.substring(0, 18) + "...";
                }
                if (chuyenMon.length() > 10) {
                    chuyenMon = chuyenMon.substring(0, 10);
                }

                textArea.append(String.format("│%2d│ %-20s │ %-10s │ %5d │ %,15.0f │\n",
                        stt++, tenNV, chuyenMon, soHoaDon, doanhThu));
            }

            textArea.append("├──┼──────────────────────┼────────────┼───────┼──────────────────┤\n");
            textArea.append(String.format("│  │ %20s │ %10s │ %5s │ %,15.0f │\n",
                    "TỔNG CỘNG", "", "", tongDoanhThu));
            textArea.append("└──┴──────────────────────┴────────────┴───────┴──────────────────┘\n");

            textArea.setEditable(false);
            view.getPnNhanVien().removeAll();
            view.getPnNhanVien().add(new JScrollPane(textArea), BorderLayout.CENTER);
            view.getPnNhanVien().revalidate();
            view.getPnNhanVien().repaint();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void xuatBaoCaoExcel() {
        Workbook workbook = null;
        FileOutputStream outputStream = null;
        
        try {
            // Hiển thị dialog chọn nơi lưu
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Lưu báo cáo Excel");
            fileChooser.setSelectedFile(new File("BaoCaoThongKe_" + 
                new SimpleDateFormat("ddMMyyyy_HHmmss").format(new Date()) + ".xlsx"));

            // Chỉ hiển thị file Excel
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "Excel Files (*.xlsx)", "xlsx"));

            if (fileChooser.showSaveDialog(view) == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();

                // Đảm bảo có phần mở rộng .xlsx
                if (!file.getName().toLowerCase().endsWith(".xlsx")) {
                    file = new File(file.getAbsolutePath() + ".xlsx");
                }

                // Tạo workbook và các sheet
                workbook = new XSSFWorkbook();

                // Tạo các style
                CellStyle headerStyle = createHeaderStyle(workbook);
                CellStyle titleStyle = createTitleStyle(workbook);
                CellStyle currencyStyle = createCurrencyStyle(workbook);
                CellStyle normalStyle = createNormalStyle(workbook);

                // Sheet tổng quan
                createTongQuanSheet(workbook, headerStyle, titleStyle, currencyStyle, normalStyle);

                // Sheet doanh thu theo tháng
                createDoanhThuSheet(workbook, headerStyle, titleStyle, currencyStyle, normalStyle);

                // Sheet top dịch vụ
                createTopDichVuSheet(workbook, headerStyle, titleStyle, currencyStyle, normalStyle);

                // Sheet top nhân viên
                createTopNhanVienSheet(workbook, headerStyle, titleStyle, currencyStyle, normalStyle);

                // Sheet hóa đơn nhân viên (nếu có dữ liệu)
                if (currentHoaDonNhanVien != null && !currentHoaDonNhanVien.isEmpty()) {
                    createHoaDonNhanVienSheet(workbook, headerStyle, titleStyle, currencyStyle, normalStyle);
                }

                // Ghi file
                outputStream = new FileOutputStream(file);
                workbook.write(outputStream);
                outputStream.close();

                // Mở file Excel sau khi xuất thành công
                moFileExcel(file);

                JOptionPane.showMessageDialog(view,
                        "Đã xuất báo cáo Excel thành công!\n" +
                        "File: " + file.getName() + "\n" +
                        "Đường dẫn: " + file.getAbsolutePath());

            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(view,
                    "Lỗi khi xuất báo cáo Excel: " + ex.getMessage());
        } finally {
            // Đảm bảo đóng các resource
            try {
                if (workbook != null) {
                    workbook.close();
                }
                if (outputStream != null) {
                    outputStream.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void moFileExcel(File file) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop desktop = Desktop.getDesktop();
                if (desktop.isSupported(Desktop.Action.OPEN)) {
                    desktop.open(file);
                } else {
                    JOptionPane.showMessageDialog(view,
                            "Không thể tự động mở file Excel.\n" +
                            "Vui lòng mở thủ công file: " + file.getAbsolutePath());
                }
            } else {
                JOptionPane.showMessageDialog(view,
                        "Không hỗ trợ mở file tự động trên hệ thống này.\n" +
                        "Vui lòng mở thủ công file: " + file.getAbsolutePath());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(view,
                    "Lỗi khi mở file Excel: " + ex.getMessage() + "\n" +
                    "Vui lòng mở thủ công file: " + file.getAbsolutePath());
        }
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private CellStyle createCurrencyStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle createNormalStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private void createHoaDonNhanVienSheet(Workbook workbook, CellStyle headerStyle, CellStyle titleStyle,
            CellStyle currencyStyle, CellStyle normalStyle) {
        Sheet sheet = workbook.createSheet("Hóa đơn nhân viên");

        // Tiêu đề
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("DANH SÁCH HÓA ĐƠN THEO NHÂN VIÊN - " + currentTenNV.toUpperCase());
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 5));

        // Thông tin thời gian
        Row timeRow = sheet.createRow(1);
        timeRow.createCell(0).setCellValue("Thời gian: " + 
            dateFormat.format(currentFromDate) + " - " + dateFormat.format(currentToDate));
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(1, 1, 0, 5));

        // Header
        Row headerRow = sheet.createRow(3);
        String[] headers = {"STT", "Mã HĐ", "Ngày lập", "Khách hàng", "Tổng tiền (VND)", "Trạng thái"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Dữ liệu
        int rowNum = 4;
        double tongTatCa = 0;
        int stt = 1;

        for (Map<String, Object> hd : currentHoaDonNhanVien) {
            Row row = sheet.createRow(rowNum++);
            String maHD = (String) hd.get("MaHD");
            Date ngayLap = (Date) hd.get("NgayLap");
            double tongTien = ((Number) hd.get("TongTien")).doubleValue();
            String trangThai = (String) hd.get("TrangThai");
            String tenKhachHang = (String) hd.get("TenKhachHang");

            if (tenKhachHang == null) {
                tenKhachHang = "Khách lẻ";
            }

            row.createCell(0).setCellValue(stt++);
            row.createCell(1).setCellValue(maHD);
            row.createCell(2).setCellValue(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(ngayLap));
            row.createCell(3).setCellValue(tenKhachHang);

            Cell tongTienCell = row.createCell(4);
            tongTienCell.setCellValue(tongTien);
            tongTienCell.setCellStyle(currencyStyle);

            row.createCell(5).setCellValue(trangThai);

            tongTatCa += tongTien;
        }

        // Dòng tổng
        Row totalRow = sheet.createRow(rowNum);
        totalRow.createCell(3).setCellValue("TỔNG CỘNG");
        Cell totalCell = totalRow.createCell(4);
        totalCell.setCellValue(tongTatCa);
        totalCell.setCellStyle(currencyStyle);

        // Thống kê
        Row statRow1 = sheet.createRow(rowNum + 2);
        statRow1.createCell(0).setCellValue("THỐNG KÊ:");
        statRow1.createCell(1).setCellValue("Tổng số hóa đơn: " + currentHoaDonNhanVien.size());
        
        Row statRow2 = sheet.createRow(rowNum + 3);
        statRow2.createCell(1).setCellValue("Tổng doanh thu: " + String.format("%,d", (long) tongTatCa) + " VND");
        
        Row statRow3 = sheet.createRow(rowNum + 4);
        statRow3.createCell(1).setCellValue("Doanh thu trung bình: " + 
            String.format("%,d", (long) (tongTatCa / currentHoaDonNhanVien.size())) + " VND/hóa đơn");

        // Tự động điều chỉnh độ rộng cột
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    // Các phương thức createSheet khác giữ nguyên...
    private void createTongQuanSheet(Workbook workbook, CellStyle headerStyle, CellStyle titleStyle,
            CellStyle currencyStyle, CellStyle normalStyle) {
        Sheet sheet = workbook.createSheet("Tổng quan");

        // Tiêu đề
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("BÁO CÁO THỐNG KÊ TỔNG QUAN");
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 2));

        // Thời gian
        Row timeRow = sheet.createRow(1);
        timeRow.createCell(0).setCellValue("Thời gian:");
        timeRow.createCell(1).setCellValue(dateFormat.format(currentFromDate) + " - " + dateFormat.format(currentToDate));
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(1, 1, 1, 2));

        // Header
        Row headerRow = sheet.createRow(3);
        String[] headers = {"Chỉ tiêu", "Giá trị", "Đơn vị"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Dữ liệu
        int rowNum = 4;
        String[][] data = {
            {"Tổng số hóa đơn", String.valueOf(currentTongQuan.get("TongHoaDon")), "hóa đơn"},
            {"Tổng doanh thu", String.format("%,.0f", currentTongQuan.get("TongDoanhThu")), "VND"},
            {"Tổng khách hàng", String.valueOf(currentTongQuan.get("TongKhachHang")), "khách hàng"},
            {"Đơn giá trung bình", String.format("%,.0f", currentTongQuan.get("DonGiaTrungBinh")), "VND"}
        };

        for (String[] rowData : data) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(rowData[0]);
            row.createCell(1).setCellValue(rowData[1]);
            row.createCell(2).setCellValue(rowData[2]);
        }

        // Tự động điều chỉnh độ rộng cột
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private void createDoanhThuSheet(Workbook workbook, CellStyle headerStyle, CellStyle titleStyle,
            CellStyle currencyStyle, CellStyle normalStyle) {
        Sheet sheet = workbook.createSheet("Doanh thu theo tháng");

        // Tiêu đề
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("DOANH THU THEO THÁNG NĂM " + currentYear);
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 1));

        // Header
        Row headerRow = sheet.createRow(2);
        String[] headers = {"Tháng", "Doanh thu (VND)"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Dữ liệu
        int rowNum = 3;
        double tongDoanhThu = 0;

        for (Map<String, Object> item : currentDoanhThuThang) {
            Row row = sheet.createRow(rowNum++);
            int thang = ((Number) item.get("Thang")).intValue();
            double doanhThu = ((Number) item.get("DoanhThu")).doubleValue();
            tongDoanhThu += doanhThu;

            row.createCell(0).setCellValue("Tháng " + thang);
            Cell doanhThuCell = row.createCell(1);
            doanhThuCell.setCellValue(doanhThu);
            doanhThuCell.setCellStyle(currencyStyle);
        }

        // Dòng tổng
        Row totalRow = sheet.createRow(rowNum);
        totalRow.createCell(0).setCellValue("TỔNG CỘNG");
        Cell totalCell = totalRow.createCell(1);
        totalCell.setCellValue(tongDoanhThu);
        totalCell.setCellStyle(currencyStyle);

        // Tự động điều chỉnh độ rộng cột
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private void createTopDichVuSheet(Workbook workbook, CellStyle headerStyle, CellStyle titleStyle,
            CellStyle currencyStyle, CellStyle normalStyle) {
        Sheet sheet = workbook.createSheet("Top dịch vụ");

        // Tiêu đề
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("TOP DỊCH VỤ BÁN CHẠY");
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 4));

        // Header
        Row headerRow = sheet.createRow(2);
        String[] headers = {"STT", "Tên dịch vụ", "Loại dịch vụ", "Số lượng", "Doanh thu (VND)"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Dữ liệu
        int rowNum = 3;
        double tongDoanhThu = 0;
        int stt = 1;

        for (Map<String, Object> item : currentTopDichVu) {
            Row row = sheet.createRow(rowNum++);
            String tenDV = (String) item.get("TenDV");
            String loaiDV = (String) item.get("LoaiDV");
            int soLuong = ((Number) item.get("SoLuong")).intValue();
            double doanhThu = ((Number) item.get("DoanhThu")).doubleValue();
            tongDoanhThu += doanhThu;

            row.createCell(0).setCellValue(stt++);
            row.createCell(1).setCellValue(tenDV);
            row.createCell(2).setCellValue(loaiDV);
            row.createCell(3).setCellValue(soLuong);

            Cell doanhThuCell = row.createCell(4);
            doanhThuCell.setCellValue(doanhThu);
            doanhThuCell.setCellStyle(currencyStyle);
        }

        // Dòng tổng
        Row totalRow = sheet.createRow(rowNum);
        totalRow.createCell(3).setCellValue("TỔNG CỘNG");
        Cell totalCell = totalRow.createCell(4);
        totalCell.setCellValue(tongDoanhThu);
        totalCell.setCellStyle(currencyStyle);

        // Tự động điều chỉnh độ rộng cột
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private void createTopNhanVienSheet(Workbook workbook, CellStyle headerStyle, CellStyle titleStyle,
            CellStyle currencyStyle, CellStyle normalStyle) {
        Sheet sheet = workbook.createSheet("Top nhân viên");

        // Tiêu đề
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("TOP NHÂN VIÊN XUẤT SẮC");
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 4));

        // Header
        Row headerRow = sheet.createRow(2);
        String[] headers = {"STT", "Tên nhân viên", "Chuyên môn", "Số hóa đơn", "Doanh thu (VND)"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Dữ liệu
        int rowNum = 3;
        double tongDoanhThu = 0;
        int stt = 1;

        for (Map<String, Object> item : currentTopNhanVien) {
            Row row = sheet.createRow(rowNum++);
            String tenNV = (String) item.get("TenNV");
            String chuyenMon = (String) item.get("ChuyenMon");
            int soHoaDon = ((Number) item.get("SoHoaDon")).intValue();
            double doanhThu = ((Number) item.get("DoanhThu")).doubleValue();
            tongDoanhThu += doanhThu;

            row.createCell(0).setCellValue(stt++);
            row.createCell(1).setCellValue(tenNV);
            row.createCell(2).setCellValue(chuyenMon);
            row.createCell(3).setCellValue(soHoaDon);

            Cell doanhThuCell = row.createCell(4);
            doanhThuCell.setCellValue(doanhThu);
            doanhThuCell.setCellStyle(currencyStyle);
        }

        // Dòng tổng
        Row totalRow = sheet.createRow(rowNum);
        totalRow.createCell(3).setCellValue("TỔNG CỘNG");
        Cell totalCell = totalRow.createCell(4);
        totalCell.setCellValue(tongDoanhThu);
        totalCell.setCellStyle(currencyStyle);

        // Tự động điều chỉnh độ rộng cột
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
    
}