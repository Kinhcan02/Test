package Model;

import java.util.Date;

public class KhachHang {
    private int maKH;
    private String tenKH;
    private String sdt;
    private String email;
    private String gioiTinh;
    private Date ngaySinh;
    private String diaChi;
    private String ghiChu;
    private Date ngayDangKy;

    public KhachHang() {}

    public KhachHang(int maKH, String tenKH, String sdt, String email, String gioiTinh, Date ngaySinh, String diaChi, String ghiChu, Date ngayDangKy) {
        this.maKH = maKH;
        this.tenKH = tenKH;
        this.sdt = sdt;
        this.email = email;
        this.gioiTinh = gioiTinh;
        this.ngaySinh = ngaySinh;
        this.diaChi = diaChi;
        this.ghiChu = ghiChu;
        this.ngayDangKy = ngayDangKy;
    }

    // Getter và Setter
    public int getMaKH() { return maKH; }
    public void setMaKH(int maKH) { this.maKH = maKH; }
    public String getTenKH() { return tenKH; }
    public void setTenKH(String tenKH) { this.tenKH = tenKH; }
    public String getSdt() { return sdt; }
    public void setSdt(String sdt) { this.sdt = sdt; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }
    public Date getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(Date ngaySinh) { this.ngaySinh = ngaySinh; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
    public Date getNgayDangKy() { return ngayDangKy; }
    public void setNgayDangKy(Date ngayDangKy) { this.ngayDangKy = ngayDangKy; }

    @Override
    public String toString() {
        return tenKH + " - " + sdt;
    }
}