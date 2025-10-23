package Repository;

import Data.DataConnection;
import Model.TaiKhoan;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaiKhoanRepository {
    
    public TaiKhoan dangNhap(String tenDangNhap, String matKhau) {
        String sql = "SELECT tk.*, nv.TenNV, nv.ChuyenMon FROM TaiKhoan tk " +
                    "INNER JOIN NhanVien nv ON tk.MaNV = nv.MaNV " +
                    "WHERE tk.TenDangNhap = ? AND tk.MatKhau = ? AND tk.TrangThai = 1";
        
        try (Connection conn = DataConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, tenDangNhap);
            stmt.setString(2, matKhau);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                TaiKhoan tk = new TaiKhoan();
                tk.setMaTK(rs.getInt("MaTK"));
                tk.setTenDangNhap(rs.getString("TenDangNhap"));
                tk.setMatKhau(rs.getString("MatKhau"));
                tk.setVaiTro(rs.getString("VaiTro"));
                tk.setMaNV(rs.getInt("MaNV"));
                tk.setTrangThai(rs.getBoolean("TrangThai"));
                return tk;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Thêm phương thức đổi mật khẩu
    public boolean doiMatKhau(int maTK, String matKhauCu, String matKhauMoi) {
        String sql = "UPDATE TaiKhoan SET MatKhau = ? WHERE MaTK = ? AND MatKhau = ?";
        
        try (Connection conn = DataConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, matKhauMoi);
            stmt.setInt(2, maTK);
            stmt.setString(3, matKhauCu);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Lấy danh sách tất cả tài khoản (cho admin) - chỉ lấy MaNV
    public List<TaiKhoan> layDanhSachTaiKhoan() {
        List<TaiKhoan> danhSach = new ArrayList<>();
        String sql = "SELECT MaTK, TenDangNhap, VaiTro, MaNV, TrangThai " +
                    "FROM TaiKhoan " +
                    "ORDER BY VaiTro, TenDangNhap";
        
        try (Connection conn = DataConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                TaiKhoan tk = new TaiKhoan();
                tk.setMaTK(rs.getInt("MaTK"));
                tk.setTenDangNhap(rs.getString("TenDangNhap"));
                tk.setVaiTro(rs.getString("VaiTro"));
                tk.setMaNV(rs.getInt("MaNV"));
                tk.setTrangThai(rs.getBoolean("TrangThai"));
                danhSach.add(tk);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return danhSach;
    }

    // Đổi mật khẩu cho bất kỳ tài khoản nào (admin)
    public boolean doiMatKhauAdmin(String tenDangNhap, String matKhauMoi) {
        String sql = "UPDATE TaiKhoan SET MatKhau = ? WHERE TenDangNhap = ?";
        
        try (Connection conn = DataConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, matKhauMoi);
            stmt.setString(2, tenDangNhap);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Lấy thông tin tài khoản theo tên đăng nhập - chỉ lấy MaNV
    public TaiKhoan layThongTinTaiKhoan(String tenDangNhap) {
        String sql = "SELECT MaTK, TenDangNhap, VaiTro, MaNV, TrangThai " +
                    "FROM TaiKhoan " +
                    "WHERE TenDangNhap = ?";
        
        try (Connection conn = DataConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, tenDangNhap);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                TaiKhoan tk = new TaiKhoan();
                tk.setMaTK(rs.getInt("MaTK"));
                tk.setTenDangNhap(rs.getString("TenDangNhap"));
                tk.setVaiTro(rs.getString("VaiTro"));
                tk.setMaNV(rs.getInt("MaNV"));
                tk.setTrangThai(rs.getBoolean("TrangThai"));
                return tk;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Lấy tên nhân viên từ mã nhân viên (nếu cần hiển thị tên)
    public String layTenNhanVien(int maNV) {
        String sql = "SELECT TenNV FROM NhanVien WHERE MaNV = ?";
        
        try (Connection conn = DataConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, maNV);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString("TenNV");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Không xác định";
    }
}