package Repository;

import Data.DataConnection;
import Model.KhachHang;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KhachHangRepository {

    public List<KhachHang> getAll() {
        List<KhachHang> list = new ArrayList<>();
        String sql = "SELECT * FROM KhachHang WHERE TrangThai = 1 ORDER BY TenKH";
        try (Connection conn = DataConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                KhachHang kh = mapResultSetToKhachHang(rs);
                list.add(kh);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int insert(KhachHang kh) {
        String sql = "INSERT INTO KhachHang (TenKH, SDT, Email, GioiTinh, NgaySinh, DiaChi, GhiChu) OUTPUT INSERTED.MaKH VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DataConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, kh.getTenKH());
            stmt.setString(2, kh.getSdt());
            stmt.setString(3, kh.getEmail());
            stmt.setString(4, kh.getGioiTinh());
            
            if (kh.getNgaySinh() != null) {
                stmt.setDate(5, new java.sql.Date(kh.getNgaySinh().getTime()));
            } else {
                stmt.setNull(5, java.sql.Types.DATE);
            }
            
            stmt.setString(6, kh.getDiaChi());
            stmt.setString(7, kh.getGhiChu());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean update(KhachHang kh) {
        String sql = "UPDATE KhachHang SET TenKH=?, SDT=?, Email=?, GioiTinh=?, NgaySinh=?, DiaChi=?, GhiChu=? WHERE MaKH=?";
        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, kh.getTenKH());
            stmt.setString(2, kh.getSdt());
            stmt.setString(3, kh.getEmail());
            stmt.setString(4, kh.getGioiTinh());
            stmt.setDate(5, kh.getNgaySinh() != null ? new java.sql.Date(kh.getNgaySinh().getTime()) : null);
            stmt.setString(6, kh.getDiaChi());
            stmt.setString(7, kh.getGhiChu());
            stmt.setInt(8, kh.getMaKH());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int maKH) {
        String sql = "UPDATE KhachHang SET TrangThai=0 WHERE MaKH=?";
        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, maKH);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<KhachHang> search(String keyword) {
        List<KhachHang> list = new ArrayList<>();
        String sql = "SELECT * FROM KhachHang WHERE TrangThai=1 AND (TenKH LIKE ? OR SDT LIKE ? OR Email LIKE ?) ORDER BY TenKH";

        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + keyword + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                KhachHang kh = new KhachHang();
                kh.setMaKH(rs.getInt("MaKH"));
                kh.setTenKH(rs.getString("TenKH"));
                kh.setSdt(rs.getString("SDT"));
                kh.setEmail(rs.getString("Email"));
                kh.setGioiTinh(rs.getString("GioiTinh"));
                kh.setNgaySinh(rs.getDate("NgaySinh"));
                kh.setDiaChi(rs.getString("DiaChi"));
                kh.setGhiChu(rs.getString("GhiChu"));
                kh.setNgayDangKy(rs.getDate("NgayDangKy"));
                list.add(kh);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private KhachHang mapResultSetToKhachHang(ResultSet rs) throws SQLException {
        KhachHang kh = new KhachHang();
        kh.setMaKH(rs.getInt("MaKH"));
        kh.setTenKH(rs.getString("TenKH"));
        kh.setSdt(rs.getString("SDT"));
        kh.setEmail(rs.getString("Email"));
        kh.setGioiTinh(rs.getString("GioiTinh"));
        kh.setNgaySinh(rs.getDate("NgaySinh"));
        kh.setDiaChi(rs.getString("DiaChi"));
        kh.setGhiChu(rs.getString("GhiChu"));
        kh.setNgayDangKy(rs.getDate("NgayDangKy"));
        return kh;
    }
}
