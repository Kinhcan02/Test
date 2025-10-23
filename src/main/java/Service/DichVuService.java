package Service;

import Model.DichVu;
import Repository.DichVuRepository;
import java.util.List;

public class DichVuService {

    private final DichVuRepository dichVuRepo;

    public DichVuService() {
        this.dichVuRepo = new DichVuRepository();
    }

    public List<DichVu> getAllDichVu() {
        return dichVuRepo.getAll();
    }

    public List<DichVu> getAllDichVu1() {
        return dichVuRepo.getAll1();
    }

    public List<String> getAllTenDichVu() {
        return dichVuRepo.getAllTenDichVu();
    }

    public DichVu getDichVuById(int maDV) {
        return dichVuRepo.getById(maDV);
    }

    public int addDichVu(DichVu dv) {
        return dichVuRepo.insert(dv);
    }

    public boolean updateDichVu(DichVu dv) {
        return dichVuRepo.update(dv);
    }

    public boolean deleteDichVu(int maDV) {
        return dichVuRepo.delete(maDV);
    }

    public List<DichVu> searchDichVu(String keyword) {
        return dichVuRepo.search(keyword);
    }
}
