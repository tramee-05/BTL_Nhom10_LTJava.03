package vn.ltjava.khachsan.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ltjava.khachsan.dto.BieuMauPhong;
import vn.ltjava.khachsan.entity.Phong;
import vn.ltjava.khachsan.exception.NgoaiLeXungDot;
import vn.ltjava.khachsan.repository.KhoPhong;

import java.util.List;

/**
 * Lớp nghiệp vụ — quản lý phòng (CRUD + tìm kiếm).
 */
@Service
public class DichVuPhong {

    private final KhoPhong khoPhong;

    public DichVuPhong(KhoPhong khoPhong) {
        this.khoPhong = khoPhong;
    }

    /** Liệt kê tất cả phòng. */
    @Transactional(readOnly = true)
    public List<Phong> layTatCa() {
        return khoPhong.timTatCaSapXepTheoSoPhong();
    }

    /** Tìm kiếm phòng theo từ khóa (chức năng tìm kiếm cơ bản). */
    @Transactional(readOnly = true)
    public List<Phong> timKiem(String tuKhoa) {
        String tuKhoaDaCat = tuKhoa == null ? "" : tuKhoa.trim();
        if (tuKhoaDaCat.isEmpty()) {
            return layTatCa();
        }
        return khoPhong.timKiem(tuKhoaDaCat);
    }

    /** Lấy một phòng theo mã (dùng khi sửa). */
    @Transactional(readOnly = true)
    public Phong layTheoMa(Long ma) {
        return khoPhong.findById(ma)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phòng"));
    }

    /** Thêm phòng mới — chỉ ADMIN (kiểm tra ở controller). */
    @Transactional
    public Phong tao(BieuMauPhong bieuMau) {
        if (khoPhong.findBySoPhong(bieuMau.getSoPhong().trim()).isPresent()) {
            throw new NgoaiLeXungDot("Số phòng đã tồn tại.");
        }
        Phong phong = new Phong();
        ganTuBieuMau(bieuMau, phong);
        return khoPhong.save(phong);
    }

    /** Cập nhật thông tin phòng. */
    @Transactional
    public Phong capNhat(Long ma, BieuMauPhong bieuMau) {
        Phong phong = layTheoMa(ma);
        khoPhong.findBySoPhong(bieuMau.getSoPhong().trim())
                .filter(p -> !p.getMa().equals(ma))
                .ifPresent(p -> {
                    throw new NgoaiLeXungDot("Số phòng đã được phòng khác sử dụng.");
                });
        ganTuBieuMau(bieuMau, phong);
        return khoPhong.save(phong);
    }

    /** Xóa phòng khỏi danh mục. */
    @Transactional
    public void xoa(Long ma) {
        Phong phong = layTheoMa(ma);
        khoPhong.delete(phong);
    }

    private static void ganTuBieuMau(BieuMauPhong bieuMau, Phong phong) {
        phong.setSoPhong(bieuMau.getSoPhong().trim());
        phong.setLoaiPhong(bieuMau.getLoaiPhong().trim());
        phong.setGiaMoiDem(bieuMau.getGiaMoiDem());
        phong.setMoTa(bieuMau.getMoTa() != null ? bieuMau.getMoTa().trim() : null);
        if (bieuMau.getDuongDanAnh() != null && !bieuMau.getDuongDanAnh().isBlank()) {
            phong.setDuongDanAnh(bieuMau.getDuongDanAnh().trim());
        }
    }
}
