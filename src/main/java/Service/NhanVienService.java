package Service;

import Model.NhanVien;
import Repository.NhanVienRepository;
import java.util.List;

public class NhanVienService {
    private final NhanVienRepository nhanVienRepo;

    public NhanVienService() {
        this.nhanVienRepo = new NhanVienRepository();
    }

    public List<NhanVien> getAllNhanVien() {
        return nhanVienRepo.getAllFull();
    }

    public NhanVien getNhanVienById(int maNV) {
        return nhanVienRepo.getById(maNV);
    }

    public int addNhanVien(NhanVien nv) {
        return nhanVienRepo.insert(nv);
    }

    public boolean updateNhanVien(NhanVien nv) {
        return nhanVienRepo.update(nv);
    }

    public boolean deleteNhanVien(int maNV) {
        return nhanVienRepo.delete(maNV);
    }

    public List<NhanVien> searchNhanVien(String keyword) {
        return nhanVienRepo.search(keyword);
    }
    
        public List<NhanVien> getNhanVienTheoChuyenMon(String chuyenMon) {
            return nhanVienRepo.getNhanVienTheoChuyenMon(chuyenMon);
        }
}