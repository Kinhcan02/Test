package Repository;

import Data.DataConnection;
import Model.NhanVien;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NhanVienRepository {

    public List<NhanVien> getAllFull() {
        List<NhanVien> list = new ArrayList<>();
        String sql = "SELECT * FROM NhanVien WHERE TrangThai = 1 ORDER BY TenNV";
        try (Connection conn = DataConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                NhanVien nv = new NhanVien();
                nv.setMaNV(rs.getInt("MaNV"));
                nv.setTenNV(rs.getString("TenNV"));
                nv.setTenDangNhap(rs.getString("TenDangNhap"));
                nv.setMatKhau(rs.getString("MatKhau"));
                nv.setVaiTro(rs.getString("VaiTro"));
                nv.setChuyenMon(rs.getString("ChuyenMon"));
                nv.setNgaySinh(rs.getDate("NgaySinh"));
                nv.setGioiTinh(rs.getString("GioiTinh"));
                nv.setSdt(rs.getString("SDT"));
                nv.setEmail(rs.getString("Email"));
                nv.setDiaChi(rs.getString("DiaChi"));
                nv.setNgayVaoLam(rs.getDate("NgayVaoLam"));
                nv.setLuongCoBan(rs.getDouble("LuongCoBan"));
                nv.setHinhAnh(rs.getString("HinhAnh")); // Thêm dòng này
                list.add(nv);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int insert(NhanVien nv) {
        String sql = "INSERT INTO NhanVien (TenNV, TenDangNhap, MatKhau, VaiTro, ChuyenMon, NgaySinh, GioiTinh, SDT, Email, DiaChi, NgayVaoLam, LuongCoBan, HinhAnh) OUTPUT INSERTED.MaNV VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nv.getTenNV());
            stmt.setString(2, nv.getTenDangNhap());
            stmt.setString(3, nv.getMatKhau());
            stmt.setString(4, nv.getVaiTro());
            stmt.setString(5, nv.getChuyenMon());
            stmt.setDate(6, nv.getNgaySinh() != null ? new java.sql.Date(nv.getNgaySinh().getTime()) : null);
            stmt.setString(7, nv.getGioiTinh());
            stmt.setString(8, nv.getSdt());
            stmt.setString(9, nv.getEmail());
            stmt.setString(10, nv.getDiaChi());
            stmt.setDate(11, nv.getNgayVaoLam() != null ? new java.sql.Date(nv.getNgayVaoLam().getTime()) : null);
            stmt.setDouble(12, nv.getLuongCoBan());
            stmt.setString(13, nv.getHinhAnh()); // Thêm dòng này

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean update(NhanVien nv) {
        String sql = "UPDATE NhanVien SET TenNV=?, TenDangNhap=?, MatKhau=?, VaiTro=?, ChuyenMon=?, NgaySinh=?, GioiTinh=?, SDT=?, Email=?, DiaChi=?, NgayVaoLam=?, LuongCoBan=?, HinhAnh=? WHERE MaNV=?";
        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nv.getTenNV());
            stmt.setString(2, nv.getTenDangNhap());
            stmt.setString(3, nv.getMatKhau());
            stmt.setString(4, nv.getVaiTro());
            stmt.setString(5, nv.getChuyenMon());
            stmt.setDate(6, nv.getNgaySinh() != null ? new java.sql.Date(nv.getNgaySinh().getTime()) : null);
            stmt.setString(7, nv.getGioiTinh());
            stmt.setString(8, nv.getSdt());
            stmt.setString(9, nv.getEmail());
            stmt.setString(10, nv.getDiaChi());
            stmt.setDate(11, nv.getNgayVaoLam() != null ? new java.sql.Date(nv.getNgayVaoLam().getTime()) : null);
            stmt.setDouble(12, nv.getLuongCoBan());
            stmt.setString(13, nv.getHinhAnh()); // Thêm dòng này
            stmt.setInt(14, nv.getMaNV());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int maNV) {
        String sql = "UPDATE NhanVien SET TrangThai=0 WHERE MaNV=?";
        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, maNV);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<NhanVien> search(String keyword) {
        List<NhanVien> list = new ArrayList<>();
        String sql = "SELECT * FROM NhanVien WHERE TrangThai=1 AND (TenNV LIKE ? OR SDT LIKE ? OR Email LIKE ? OR ChuyenMon LIKE ?) ORDER BY TenNV";

        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + keyword + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            stmt.setString(4, searchPattern);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                NhanVien nv = new NhanVien();
                nv.setMaNV(rs.getInt("MaNV"));
                nv.setTenNV(rs.getString("TenNV"));
                nv.setTenDangNhap(rs.getString("TenDangNhap"));
                nv.setMatKhau(rs.getString("MatKhau"));
                nv.setVaiTro(rs.getString("VaiTro"));
                nv.setChuyenMon(rs.getString("ChuyenMon"));
                nv.setNgaySinh(rs.getDate("NgaySinh"));
                nv.setGioiTinh(rs.getString("GioiTinh"));
                nv.setSdt(rs.getString("SDT"));
                nv.setEmail(rs.getString("Email"));
                nv.setDiaChi(rs.getString("DiaChi"));
                nv.setNgayVaoLam(rs.getDate("NgayVaoLam"));
                nv.setLuongCoBan(rs.getDouble("LuongCoBan"));
                nv.setHinhAnh(rs.getString("HinhAnh")); // Thêm dòng này
                list.add(nv);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public NhanVien getById(int maNV) {
        String sql = "SELECT * FROM NhanVien WHERE MaNV = ? AND TrangThai = 1";
        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, maNV);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                NhanVien nv = new NhanVien();
                nv.setMaNV(rs.getInt("MaNV"));
                nv.setTenNV(rs.getString("TenNV"));
                nv.setTenDangNhap(rs.getString("TenDangNhap"));
                nv.setMatKhau(rs.getString("MatKhau"));
                nv.setVaiTro(rs.getString("VaiTro"));
                nv.setChuyenMon(rs.getString("ChuyenMon"));
                nv.setNgaySinh(rs.getDate("NgaySinh"));
                nv.setGioiTinh(rs.getString("GioiTinh"));
                nv.setSdt(rs.getString("SDT"));
                nv.setEmail(rs.getString("Email"));
                nv.setDiaChi(rs.getString("DiaChi"));
                nv.setNgayVaoLam(rs.getDate("NgayVaoLam"));
                nv.setLuongCoBan(rs.getDouble("LuongCoBan"));
                nv.setHinhAnh(rs.getString("HinhAnh")); // Thêm dòng này
                return nv;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<NhanVien> getNhanVienTheoChuyenMon(String chuyenMon) {
        List<NhanVien> list = new ArrayList<>();
        String sql;

        if (chuyenMon == null || chuyenMon.isEmpty()) {
            sql = "SELECT * FROM NhanVien WHERE TrangThai = 1";
        } else {
            sql = "SELECT * FROM NhanVien WHERE ChuyenMon LIKE ? AND TrangThai = 1";
        }

        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (chuyenMon != null && !chuyenMon.isEmpty()) {
                stmt.setString(1, "%" + chuyenMon + "%");
            }

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                NhanVien nv = new NhanVien();
                nv.setMaNV(rs.getInt("MaNV"));
                nv.setTenNV(rs.getString("TenNV"));
                nv.setTenDangNhap(rs.getString("TenDangNhap"));
                nv.setMatKhau(rs.getString("MatKhau"));
                nv.setVaiTro(rs.getString("VaiTro"));
                nv.setChuyenMon(rs.getString("ChuyenMon"));
                nv.setNgaySinh(rs.getDate("NgaySinh"));
                nv.setGioiTinh(rs.getString("GioiTinh"));
                nv.setSdt(rs.getString("SDT"));
                nv.setEmail(rs.getString("Email"));
                nv.setDiaChi(rs.getString("DiaChi"));
                nv.setNgayVaoLam(rs.getDate("NgayVaoLam"));
                nv.setLuongCoBan(rs.getDouble("LuongCoBan"));
                nv.setHinhAnh(rs.getString("HinhAnh")); // Thêm dòng này
                list.add(nv);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}