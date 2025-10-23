package Model;

import java.util.Date;

public class NhanVien {
    private int maNV;
    private String tenNV;
    private String tenDangNhap;
    private String matKhau;
    private String vaiTro;
    private String chuyenMon;
    private Date ngaySinh;
    private String gioiTinh;
    private String sdt;
    private String email;
    private String diaChi;
    private Date ngayVaoLam;
    private double luongCoBan;
    private String hinhAnh; // Thêm trường hình ảnh

    public NhanVien() {}

    public NhanVien(int maNV, String tenNV, String tenDangNhap, String matKhau, String vaiTro, String chuyenMon) {
        this.maNV = maNV;
        this.tenNV = tenNV;
        this.tenDangNhap = tenDangNhap;
        this.matKhau = matKhau;
        this.vaiTro = vaiTro;
        this.chuyenMon = chuyenMon;
    }

    // Getter và Setter
    public int getMaNV() { return maNV; }
    public void setMaNV(int maNV) { this.maNV = maNV; }
    public String getTenNV() { return tenNV; }
    public void setTenNV(String tenNV) { this.tenNV = tenNV; }
    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = tenDangNhap; }
    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }
    public String getVaiTro() { return vaiTro; }
    public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }
    public String getChuyenMon() { return chuyenMon; }
    public void setChuyenMon(String chuyenMon) { this.chuyenMon = chuyenMon; }
    public Date getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(Date ngaySinh) { this.ngaySinh = ngaySinh; }
    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }
    public String getSdt() { return sdt; }
    public void setSdt(String sdt) { this.sdt = sdt; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
    public Date getNgayVaoLam() { return ngayVaoLam; }
    public void setNgayVaoLam(Date ngayVaoLam) { this.ngayVaoLam = ngayVaoLam; }
    public double getLuongCoBan() { return luongCoBan; }
    public void setLuongCoBan(double luongCoBan) { this.luongCoBan = luongCoBan; }
    public String getHinhAnh() { return hinhAnh; } // Getter hình ảnh
    public void setHinhAnh(String hinhAnh) { this.hinhAnh = hinhAnh; } // Setter hình ảnh

    @Override
    public String toString() {
        return tenNV + " - " + chuyenMon;
    }
}