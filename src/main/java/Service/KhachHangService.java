package Service;

import Model.KhachHang;
import Repository.KhachHangRepository;
import java.util.List;

public class KhachHangService {
    private final KhachHangRepository khachHangRepo;

    public KhachHangService() {
        this.khachHangRepo = new KhachHangRepository();
    }

    public List<KhachHang> getAllKhachHang() {
        return khachHangRepo.getAll();
    }

    public KhachHang getKhachHangById(int maKH) {
        // Implementation for getting customer by ID
        return khachHangRepo.getAll().stream()
                .filter(kh -> kh.getMaKH() == maKH)
                .findFirst()
                .orElse(null);
    }

    public int addKhachHang(KhachHang kh) {
        return khachHangRepo.insert(kh);
    }

    public boolean updateKhachHang(KhachHang kh) {
        return khachHangRepo.update(kh);
    }

    public boolean deleteKhachHang(int maKH) {
        return khachHangRepo.delete(maKH);
    }

    public List<KhachHang> searchKhachHang(String keyword) {
        return khachHangRepo.search(keyword);
    }
}