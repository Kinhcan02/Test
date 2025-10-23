package Repository;

import Data.DataConnection;
import Model.DichVu;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DichVuRepository {

    public List<DichVu> getAll1() {
        List<DichVu> list = new ArrayList<>();
        String sql = "SELECT * FROM DichVu WHERE TrangThai = 1 ORDER BY TenDV";

        try (Connection conn = DataConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                DichVu dv = new DichVu();
                dv.setMaDV(rs.getInt("MaDV"));
                dv.setTenDV(rs.getString("TenDV"));
                dv.setDonGia(rs.getDouble("DonGia"));
                dv.setThoiGianThucHien(rs.getInt("ThoiGianThucHien"));
                dv.setMoTa(rs.getString("MoTa"));
                dv.setLoaiDV(rs.getString("LoaiDV"));
                list.add(dv);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<String> getAllTenDichVu() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT TenDV FROM DichVu WHERE TrangThai = 1 ORDER BY TenDV";

        try (Connection conn = DataConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(rs.getString("TenDV"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<DichVu> getAll() {
        List<DichVu> list = new ArrayList<>();
        String sql = "SELECT * FROM DichVu WHERE TrangThai = 1 ORDER BY TenDV";
        try (Connection conn = DataConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                DichVu dv = mapResultSetToDichVu(rs);
                list.add(dv);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public DichVu getById(int maDV) {
        String sql = "SELECT * FROM DichVu WHERE MaDV = ? AND TrangThai = 1";
        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, maDV);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToDichVu(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public int insert(DichVu dv) {
        String sql = "INSERT INTO DichVu (TenDV, DonGia, ThoiGianThucHien, MoTa, LoaiDV) OUTPUT INSERTED.MaDV VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, dv.getTenDV());
            stmt.setDouble(2, dv.getDonGia());
            stmt.setInt(3, dv.getThoiGianThucHien());
            stmt.setString(4, dv.getMoTa());
            stmt.setString(5, dv.getLoaiDV());

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean update(DichVu dv) {
        String sql = "UPDATE DichVu SET TenDV=?, DonGia=?, ThoiGianThucHien=?, MoTa=?, LoaiDV=? WHERE MaDV=?";
        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, dv.getTenDV());
            stmt.setDouble(2, dv.getDonGia());
            stmt.setInt(3, dv.getThoiGianThucHien());
            stmt.setString(4, dv.getMoTa());
            stmt.setString(5, dv.getLoaiDV());
            stmt.setInt(6, dv.getMaDV());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int maDV) {
        String sql = "UPDATE DichVu SET TrangThai=0 WHERE MaDV=?";
        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, maDV);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<DichVu> search(String keyword) {
        List<DichVu> list = new ArrayList<>();
        String sql = "SELECT * FROM DichVu WHERE TrangThai=1 AND (TenDV LIKE ? OR MoTa LIKE ? OR LoaiDV LIKE ?) ORDER BY TenDV";

        try (Connection conn = DataConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + keyword + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                DichVu dv = mapResultSetToDichVu(rs);
                list.add(dv);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private DichVu mapResultSetToDichVu(ResultSet rs) throws SQLException {
        DichVu dv = new DichVu();
        dv.setMaDV(rs.getInt("MaDV"));
        dv.setTenDV(rs.getString("TenDV"));
        dv.setDonGia(rs.getDouble("DonGia"));
        dv.setThoiGianThucHien(rs.getInt("ThoiGianThucHien"));
        dv.setMoTa(rs.getString("MoTa"));
        dv.setLoaiDV(rs.getString("LoaiDV"));
        return dv;
    }
}
