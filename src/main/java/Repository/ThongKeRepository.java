package Repository;

import Data.DataConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ThongKeRepository {

    public List<Map<String, Object>> getHoaDonTheoNhanVien(java.util.Date fromDate, java.util.Date toDate, String maNhanVien) {
        List<Map<String, Object>> result = new ArrayList<>();

        // THÊM LOG ĐỂ DEBUG
        System.out.println("DEBUG - ThongKeRepository.getHoaDonTheoNhanVien:");
        System.out.println("FromDate: " + fromDate);
        System.out.println("ToDate: " + toDate);
        System.out.println("MaNV: " + maNhanVien);

        String sql = "SELECT hd.MaHD, hd.NgayLap, hd.TongTien, hd.TrangThai, "
                + "nv.TenNV as TenNhanVien, kh.TenKH as TenKhachHang "
                + "FROM HoaDon hd "
                + "INNER JOIN NhanVien nv ON hd.MaNV = nv.MaNV "
                + "LEFT JOIN KhachHang kh ON hd.MaKH = kh.MaKH "
                + "WHERE hd.NgayLap BETWEEN ? AND ? "
                + "AND hd.MaNV = ? "
                + "ORDER BY hd.NgayLap DESC, hd.MaHD DESC";

        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            // SỬA LẠI: Chuyển String sang int
            stmt.setDate(1, new java.sql.Date(fromDate.getTime()));
            stmt.setDate(2, new java.sql.Date(toDate.getTime()));
            stmt.setInt(3, Integer.parseInt(maNhanVien)); // SỬA Ở ĐÂY

            ResultSet rs = stmt.executeQuery();

            int count = 0;
            while (rs.next()) {
                count++;
                Map<String, Object> item = new HashMap<>();
                item.put("MaHD", rs.getString("MaHD"));
                item.put("NgayLap", rs.getDate("NgayLap"));
                item.put("TongTien", rs.getDouble("TongTien"));
                item.put("TrangThai", rs.getString("TrangThai"));
                item.put("TenNhanVien", rs.getString("TenNhanVien"));
                item.put("TenKhachHang", rs.getString("TenKhachHang"));
                result.add(item);
            }

            // LOG SỐ LƯỢNG KẾT QUẢ
            System.out.println("DEBUG - Số hóa đơn tìm thấy: " + count);

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Lỗi SQL: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Lỗi chuyển đổi MaNV: " + maNhanVien);
            e.printStackTrace();
        }
        return result;
    }

    public List<Map<String, Object>> getDanhSachNhanVien() {
        List<Map<String, Object>> result = new ArrayList<>();
        String sql = "SELECT MaNV, TenNV, ChuyenMon FROM NhanVien WHERE TrangThai = 1 ORDER BY TenNV";

        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> item = new HashMap<>();
                // ĐẢM BẢO MaNV LÀ String
                item.put("MaNV", String.valueOf(rs.getInt("MaNV"))); // CHUYỂN SANG String
                item.put("TenNV", rs.getString("TenNV"));
                item.put("ChuyenMon", rs.getString("ChuyenMon"));
                result.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public Map<String, Object> getThongKeTongQuan(java.util.Date fromDate, java.util.Date toDate) {
        Map<String, Object> result = new HashMap<>();
        String sql = "SELECT "
                + "COUNT(DISTINCT MaHD) as TongHoaDon, "
                + "ISNULL(SUM(TongTien), 0) as TongDoanhThu, "
                + "COUNT(DISTINCT MaKH) as TongKhachHang, "
                + "CASE WHEN COUNT(DISTINCT MaHD) > 0 THEN ISNULL(SUM(TongTien), 0) / COUNT(DISTINCT MaHD) ELSE 0 END as DonGiaTrungBinh "
                + "FROM HoaDon "
                + "WHERE NgayLap BETWEEN ? AND ? AND TrangThai = N'Đã thanh toán'";

        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, new java.sql.Date(fromDate.getTime()));
            stmt.setDate(2, new java.sql.Date(toDate.getTime()));

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                result.put("TongHoaDon", rs.getInt("TongHoaDon"));
                result.put("TongDoanhThu", rs.getDouble("TongDoanhThu"));
                result.put("TongKhachHang", rs.getInt("TongKhachHang"));
                result.put("DonGiaTrungBinh", rs.getDouble("DonGiaTrungBinh"));
            } else {
                // Trả về giá trị mặc định nếu không có dữ liệu
                result.put("TongHoaDon", 0);
                result.put("TongDoanhThu", 0.0);
                result.put("TongKhachHang", 0);
                result.put("DonGiaTrungBinh", 0.0);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            // Trả về giá trị mặc định nếu có lỗi
            result.put("TongHoaDon", 0);
            result.put("TongDoanhThu", 0.0);
            result.put("TongKhachHang", 0);
            result.put("DonGiaTrungBinh", 0.0);
        }
        return result;
    }

    public List<Map<String, Object>> getDoanhThuTheoThang(int year) {
        List<Map<String, Object>> result = new ArrayList<>();
        String sql = "SELECT MONTH(NgayLap) as Thang, ISNULL(SUM(TongTien), 0) as DoanhThu "
                + "FROM HoaDon "
                + "WHERE YEAR(NgayLap) = ? AND TrangThai = N'Đã thanh toán' "
                + "GROUP BY MONTH(NgayLap) "
                + "ORDER BY Thang";

        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, year);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> item = new HashMap<>();
                item.put("Thang", rs.getInt("Thang"));
                item.put("DoanhThu", rs.getDouble("DoanhThu"));
                result.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public List<Map<String, Object>> getTopDichVu(java.util.Date fromDate, java.util.Date toDate, int limit) {
        List<Map<String, Object>> result = new ArrayList<>();
        String sql = "SELECT TOP (?) dv.TenDV, dv.LoaiDV, ISNULL(SUM(ct.SoLuong), 0) as SoLuong, ISNULL(SUM(ct.ThanhTien), 0) as DoanhThu "
                + "FROM ChiTietHoaDon ct "
                + "INNER JOIN DichVu dv ON ct.MaDV = dv.MaDV "
                + "INNER JOIN HoaDon hd ON ct.MaHD = hd.MaHD "
                + "WHERE hd.NgayLap BETWEEN ? AND ? AND hd.TrangThai = N'Đã thanh toán' "
                + "GROUP BY dv.TenDV, dv.LoaiDV "
                + "ORDER BY DoanhThu DESC";

        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limit);
            stmt.setDate(2, new java.sql.Date(fromDate.getTime()));
            stmt.setDate(3, new java.sql.Date(toDate.getTime()));

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> item = new HashMap<>();
                item.put("TenDV", rs.getString("TenDV"));
                item.put("LoaiDV", rs.getString("LoaiDV"));
                item.put("SoLuong", rs.getInt("SoLuong"));
                item.put("DoanhThu", rs.getDouble("DoanhThu"));
                result.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public List<Map<String, Object>> getTopNhanVien(java.util.Date fromDate, java.util.Date toDate, int limit) {
        List<Map<String, Object>> result = new ArrayList<>();
        String sql = "SELECT TOP (?) nv.TenNV, nv.ChuyenMon, COUNT(DISTINCT ct.MaHD) as SoHoaDon, ISNULL(SUM(ct.ThanhTien), 0) as DoanhThu "
                + "FROM ChiTietHoaDon ct "
                + "INNER JOIN NhanVien nv ON ct.MaNVThucHien = nv.MaNV "
                + "INNER JOIN HoaDon hd ON ct.MaHD = hd.MaHD "
                + "WHERE hd.NgayLap BETWEEN ? AND ? AND hd.TrangThai = N'Đã thanh toán' "
                + "GROUP BY nv.TenNV, nv.ChuyenMon "
                + "ORDER BY DoanhThu DESC";

        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limit);
            stmt.setDate(2, new java.sql.Date(fromDate.getTime()));
            stmt.setDate(3, new java.sql.Date(toDate.getTime()));

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> item = new HashMap<>();
                item.put("TenNV", rs.getString("TenNV"));
                item.put("ChuyenMon", rs.getString("ChuyenMon"));
                item.put("SoHoaDon", rs.getInt("SoHoaDon"));
                item.put("DoanhThu", rs.getDouble("DoanhThu"));
                result.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public List<Map<String, Object>> getDoanhThuTheoNgay(java.util.Date fromDate, java.util.Date toDate) {
        List<Map<String, Object>> result = new ArrayList<>();
        String sql = "SELECT CONVERT(DATE, NgayLap) as Ngay, ISNULL(SUM(TongTien), 0) as DoanhThu, COUNT(MaHD) as SoHoaDon "
                + "FROM HoaDon "
                + "WHERE NgayLap BETWEEN ? AND ? AND TrangThai = N'Đã thanh toán' "
                + "GROUP BY CONVERT(DATE, NgayLap) "
                + "ORDER BY Ngay";

        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, new java.sql.Date(fromDate.getTime()));
            stmt.setDate(2, new java.sql.Date(toDate.getTime()));

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> item = new HashMap<>();
                item.put("Ngay", rs.getDate("Ngay"));
                item.put("DoanhThu", rs.getDouble("DoanhThu"));
                item.put("SoHoaDon", rs.getInt("SoHoaDon"));
                result.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }
}
