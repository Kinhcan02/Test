package Repository;

import Data.DataConnection;
import Model.ChiTietHoaDon;
import java.sql.*;
import java.util.List;

public class ChiTietHoaDonRepository {
    public void insertMany(List<ChiTietHoaDon> list) {
        String sql = "INSERT INTO ChiTietHoaDon (MaHD, MaDV, MaNVThucHien, SoLuong, DonGia, ThanhTien, GhiChu) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DataConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (ChiTietHoaDon ct : list) {
                ps.setInt(1, ct.getMaHD());
                ps.setInt(2, ct.getMaDV());
                ps.setInt(3, ct.getMaNVThucHien());
                ps.setInt(4, ct.getSoLuong());
                ps.setDouble(5, ct.getDonGia());
                ps.setDouble(6, ct.getThanhTien());
                ps.setString(7, ct.getGhiChu());
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}