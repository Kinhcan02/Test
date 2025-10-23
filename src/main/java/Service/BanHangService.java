package Service;

import Data.DataConnection;
import Model.*;
import Repository.*;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.File;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BanHangService {

    private static final Logger logger = Logger.getLogger(BanHangService.class.getName());
    private final DichVuRepository dichVuRepo = new DichVuRepository();
    private final String qrRelativeFolder = "images" + File.separator + "qr";

    public int taoHoaDon(int maNV, int maKH, List<ChiTietHoaDon> chiTietList, String ghiChu) {
        logger.info("Bắt đầu tạo hóa đơn - MaNV: " + maNV + ", MaKH: " + maKH + ", Số dịch vụ: " + chiTietList.size());

        if (chiTietList == null || chiTietList.isEmpty()) {
            logger.warning("Danh sách chi tiết hóa đơn rỗng");
            return -1;
        }

        Connection conn = null;
        try {
            conn = DataConnection.getConnection();
            if (conn == null) {
                logger.severe("Không thể kết nối database");
                return -1;
            }

            conn.setAutoCommit(false);
            logger.info("Đã kết nối database và tắt auto-commit");

            // 1. Tính toán tổng tiền và cập nhật đơn giá
            double tongTien = 0.0;
            for (ChiTietHoaDon ct : chiTietList) {
                DichVu dv = dichVuRepo.getById(ct.getMaDV());
                if (dv == null) {
                    logger.severe("Không tìm thấy dịch vụ với MaDV: " + ct.getMaDV());
                    throw new SQLException("Không tìm thấy dịch vụ maDV=" + ct.getMaDV());
                }
                double thanhTien = dv.getDonGia() * ct.getSoLuong();
                ct.setDonGia(dv.getDonGia());
                ct.setThanhTien(thanhTien);
                tongTien += thanhTien;

                logger.info("Dịch vụ MaDV: " + ct.getMaDV() + ", Số lượng: " + ct.getSoLuong()
                        + ", Đơn giá: " + dv.getDonGia() + ", Thành tiền: " + thanhTien);
            }

            logger.info("Tổng tiền hóa đơn: " + tongTien);

            // 2. Tạo hóa đơn mới - SỬA LẠI PHẦN NÀY
            int maHD = insertHoaDon(conn, maNV, maKH, tongTien, ghiChu);
            if (maHD == -1) {
                throw new SQLException("Không thể tạo hóa đơn");
            }
            logger.info("Đã tạo hóa đơn với MaHD: " + maHD);

            // 3. Tạo QR Code
            String qrFileName = generateQRCode(conn, maHD, maNV, maKH, tongTien);
            logger.info("Đã tạo QR code: " + qrFileName);

            // 4. Thêm chi tiết hóa đơn
            insertChiTietHoaDon(conn, maHD, chiTietList);
            logger.info("Đã thêm " + chiTietList.size() + " chi tiết hóa đơn");

            // 5. Commit transaction
            conn.commit();
            logger.info("Đã commit transaction thành công");

            return maHD;

        } catch (Exception ex) {
            logger.log(Level.SEVERE, "Lỗi khi tạo hóa đơn: " + ex.getMessage(), ex);
            if (conn != null) {
                try {
                    conn.rollback();
                    logger.info("Đã rollback transaction");
                } catch (SQLException e) {
                    logger.log(Level.SEVERE, "Lỗi khi rollback: " + e.getMessage(), e);
                }
            }
            return -1;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                    logger.info("Đã đóng kết nối database");
                } catch (SQLException e) {
                    logger.log(Level.SEVERE, "Lỗi khi đóng kết nối: " + e.getMessage(), e);
                }
            }
        }
    }

    public List<DichVu> layTatCaDichVu() {
        List<DichVu> list = new ArrayList<>();
        try {
            Connection conn = DataConnection.getConnection();
            String sql = "SELECT * FROM DichVu";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                DichVu dv = new DichVu();
                dv.setMaDV(rs.getInt("maDV"));
                dv.setTenDV(rs.getString("tenDV"));
                dv.setThoiGianThucHien(rs.getInt("thoiGianThucHien"));
                list.add(dv);
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    private int insertHoaDon(Connection conn, int maNV, int maKH, double tongTien, String ghiChu) throws SQLException {
        // SỬA LẠI: Sử dụng RETURN_GENERATED_KEYS thay vì OUTPUT
        String sql = "INSERT INTO HoaDon (NgayLap, MaNV, MaKH, TongTien, GhiChu, TrangThai) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setTimestamp(1, new Timestamp(new Date().getTime()));
            ps.setInt(2, maNV);
            ps.setInt(3, maKH);
            ps.setDouble(4, tongTien);
            ps.setString(5, ghiChu);
            ps.setString(6, "Đã thanh toán");

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Tạo hóa đơn thất bại, không có bản ghi nào được thêm");
            }

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException("Tạo hóa đơn thất bại, không lấy được ID");
                }
            }
        }
    }

    private String generateQRCode(Connection conn, int maHD, int maNV, int maKH, double tongTien) throws Exception {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String qrText = "SpaInvoice:" + maHD + ";Date:" + sdf.format(new Date())
                + ";Total:" + tongTien + ";Staff:" + maNV + ";Customer:" + maKH;

        String projectDir = System.getProperty("user.dir");
        File qrDir = new File(projectDir + File.separator + qrRelativeFolder);
        if (!qrDir.exists()) {
            boolean created = qrDir.mkdirs();
            if (!created) {
                logger.warning("Không thể tạo thư mục QR: " + qrDir.getAbsolutePath());
            }
        }

        String qrFileName = "HD_" + maHD + ".png";
        String qrFilePath = qrDir.getAbsolutePath() + File.separator + qrFileName;

        generateQRCodeImage(qrText, 300, 300, qrFilePath);
        logger.info("Đã tạo file QR: " + qrFilePath);

        // Cập nhật QR code vào database
        String updateQrSql = "UPDATE HoaDon SET QRCode = ? WHERE MaHD = ?";
        try (PreparedStatement psu = conn.prepareStatement(updateQrSql)) {
            psu.setString(1, qrFileName);
            psu.setInt(2, maHD);
            psu.executeUpdate();
        }

        return qrFileName;
    }

    private void insertChiTietHoaDon(Connection conn, int maHD, List<ChiTietHoaDon> chiTietList) throws SQLException {
        String sql = "INSERT INTO ChiTietHoaDon (MaHD, MaDV, MaNVThucHien, SoLuong, DonGia, ThanhTien, GhiChu) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (ChiTietHoaDon ct : chiTietList) {
                ps.setInt(1, maHD);
                ps.setInt(2, ct.getMaDV());
                ps.setInt(3, ct.getMaNVThucHien());
                ps.setInt(4, ct.getSoLuong());
                ps.setDouble(5, ct.getDonGia());
                ps.setDouble(6, ct.getThanhTien());
                ps.setString(7, ct.getGhiChu());
                ps.addBatch();

                logger.fine("Thêm chi tiết - MaDV: " + ct.getMaDV() + ", SL: " + ct.getSoLuong());
            }

            int[] results = ps.executeBatch();
            logger.info("Đã thêm " + results.length + " chi tiết hóa đơn");

            // Kiểm tra kết quả batch
            for (int i = 0; i < results.length; i++) {
                if (results[i] == PreparedStatement.EXECUTE_FAILED) {
                    logger.warning("Chi tiết thứ " + i + " thêm thất bại");
                }
            }
        }
    }

    private void generateQRCodeImage(String text, int width, int height, String filePath) throws Exception {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);
        Path path = FileSystems.getDefault().getPath(filePath);
        MatrixToImageWriter.writeToPath(bitMatrix, "PNG", path);
    }
}
