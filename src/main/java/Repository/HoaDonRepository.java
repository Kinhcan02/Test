package Repository;

import Data.DataConnection;
import Model.HoaDon;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HoaDonRepository {
    public int insert(HoaDon hd) {
        String sql = "INSERT INTO HoaDon (NgayLap, MaNV, MaKH, TongTien, GhiChu, TrangThai) OUTPUT INSERTED.MaHD VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DataConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, new Timestamp(hd.getNgayLap().getTime()));
            stmt.setInt(2, hd.getMaNV());
            stmt.setInt(3, hd.getMaKH());
            stmt.setDouble(4, hd.getTongTien());
            stmt.setString(5, hd.getGhiChu());
            stmt.setString(6, hd.getTrangThai());

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
        public List<HoaDon> getByMaNV(int maNV) {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT * FROM HoaDon WHERE MaNV = ? ORDER BY NgayLap DESC";
        
        try (Connection conn = DataConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, maNV);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                HoaDon hd = new HoaDon();
                hd.setMaHD(rs.getInt("MaHD"));
                hd.setNgayLap(rs.getTimestamp("NgayLap"));
                hd.setMaNV(rs.getInt("MaNV"));
                hd.setMaKH(rs.getInt("MaKH"));
                hd.setTongTien(rs.getDouble("TongTien"));
                hd.setGhiChu(rs.getString("GhiChu"));
                hd.setTrangThai(rs.getString("TrangThai"));
                list.add(hd);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public List<HoaDon> getAll() {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT * FROM HoaDon ORDER BY NgayLap DESC";
        
        try (Connection conn = DataConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                HoaDon hd = new HoaDon();
                hd.setMaHD(rs.getInt("MaHD"));
                hd.setNgayLap(rs.getTimestamp("NgayLap"));
                hd.setMaNV(rs.getInt("MaNV"));
                hd.setMaKH(rs.getInt("MaKH"));
                hd.setTongTien(rs.getDouble("TongTien"));
                hd.setGhiChu(rs.getString("GhiChu"));
                hd.setTrangThai(rs.getString("TrangThai"));
                list.add(hd);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}