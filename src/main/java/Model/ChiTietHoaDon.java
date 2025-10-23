package Model;

public class ChiTietHoaDon {
    private int maCT;
    private int maHD;
    private int maDV;
    private int maNVThucHien;
    private int soLuong;
    private double donGia;
    private double thanhTien;
    private String ghiChu;

    public ChiTietHoaDon() {}

    public ChiTietHoaDon(int maCT, int maHD, int maDV, int maNVThucHien, int soLuong, double donGia, double thanhTien, String ghiChu) {
        this.maCT = maCT;
        this.maHD = maHD;
        this.maDV = maDV;
        this.maNVThucHien = maNVThucHien;
        this.soLuong = soLuong;
        this.donGia = donGia;
        this.thanhTien = thanhTien;
        this.ghiChu = ghiChu;
    }

    // Getter và Setter
    public int getMaCT() { return maCT; }
    public void setMaCT(int maCT) { this.maCT = maCT; }
    public int getMaHD() { return maHD; }
    public void setMaHD(int maHD) { this.maHD = maHD; }
    public int getMaDV() { return maDV; }
    public void setMaDV(int maDV) { this.maDV = maDV; }
    public int getMaNVThucHien() { return maNVThucHien; }
    public void setMaNVThucHien(int maNVThucHien) { this.maNVThucHien = maNVThucHien; }
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
    public double getDonGia() { return donGia; }
    public void setDonGia(double donGia) { this.donGia = donGia; }
    public double getThanhTien() { return thanhTien; }
    public void setThanhTien(double thanhTien) { this.thanhTien = thanhTien; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
}