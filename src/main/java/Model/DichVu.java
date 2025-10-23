package Model;

public class DichVu {
    private int maDV;
    private String tenDV;
    private double donGia;
    private int thoiGianThucHien; // phút
    private String moTa;
    private String loaiDV; // Massage, Chăm sóc da, Làm đẹp...

    public DichVu() {}

    public DichVu(int maDV, String tenDV, double donGia, int thoiGianThucHien, String moTa, String loaiDV) {
        this.maDV = maDV;
        this.tenDV = tenDV;
        this.donGia = donGia;
        this.thoiGianThucHien = thoiGianThucHien;
        this.moTa = moTa;
        this.loaiDV = loaiDV;
    }

    // Getter và Setter
    public int getMaDV() { return maDV; }
    public void setMaDV(int maDV) { this.maDV = maDV; }
    public String getTenDV() { return tenDV; }
    public void setTenDV(String tenDV) { this.tenDV = tenDV; }
    public double getDonGia() { return donGia; }
    public void setDonGia(double donGia) { this.donGia = donGia; }
    public int getThoiGianThucHien() { return thoiGianThucHien; }
    public void setThoiGianThucHien(int thoiGianThucHien) { this.thoiGianThucHien = thoiGianThucHien; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
    public String getLoaiDV() { return loaiDV; }
    public void setLoaiDV(String loaiDV) { this.loaiDV = loaiDV; }

    @Override
    public String toString() {
        return tenDV + " - " + String.format("%,.0f", donGia) + " VND - " + thoiGianThucHien + " phút";
    }
}