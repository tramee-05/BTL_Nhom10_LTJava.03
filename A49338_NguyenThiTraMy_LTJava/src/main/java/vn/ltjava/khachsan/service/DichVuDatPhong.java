package vn.ltjava.khachsan.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ltjava.khachsan.dto.BieuMauDatPhong;
import vn.ltjava.khachsan.entity.DatPhong;
import vn.ltjava.khachsan.entity.NguoiDung;
import vn.ltjava.khachsan.entity.Phong;
import vn.ltjava.khachsan.exception.NgoaiLeCamTruyCap;
import vn.ltjava.khachsan.exception.NgoaiLeXungDot;
import vn.ltjava.khachsan.repository.KhoDatPhong;
import vn.ltjava.khachsan.repository.KhoNguoiDung;
import vn.ltjava.khachsan.repository.KhoPhong;
import vn.ltjava.khachsan.security.ThongTinNguoiDung;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Lớp nghiệp vụ — đặt phòng, tìm kiếm, phân quyền theo USER/ADMIN.
 */
@Service
public class DichVuDatPhong {

    private final KhoDatPhong khoDatPhong;
    private final KhoNguoiDung khoNguoiDung;
    private final KhoPhong khoPhong;

    public DichVuDatPhong(KhoDatPhong khoDatPhong, KhoNguoiDung khoNguoiDung, KhoPhong khoPhong) {
        this.khoDatPhong = khoDatPhong;
        this.khoNguoiDung = khoNguoiDung;
        this.khoPhong = khoPhong;
    }

    /**
     * Liệt kê đơn đặt: USER chỉ thấy của mình, ADMIN thấy tất cả.
     */
    @Transactional(readOnly = true)
    public List<DatPhong> layTatCaCoTheXem(ThongTinNguoiDung dangNhap) {
        if (dangNhap.laQuanTri()) {
            return khoDatPhong.timTatCaSapXepTheoNgayNhan();
        }
        return khoDatPhong.timTheoNguoiDat(layNguoiDungHienTai(dangNhap));
    }

    /** Đơn đặt có hiệu lực trong một ngày (xem theo ngày). */
    @Transactional(readOnly = true)
    public List<DatPhong> layTheoNgay(ThongTinNguoiDung dangNhap, LocalDate ngay) {
        if (dangNhap.laQuanTri()) {
            return locTheoNgay(khoDatPhong.timTatCaSapXepTheoNgayNhan(), ngay);
        }
        return khoDatPhong.timTheoNguoiDatVaNgay(layNguoiDungHienTai(dangNhap), ngay);
    }

    /**
     * Tìm kiếm nâng cao: khoảng ngày nhận phòng + từ khóa (tên khách, số phòng, loại phòng).
     */
    @Transactional(readOnly = true)
    public List<DatPhong> timKiem(ThongTinNguoiDung dangNhap, LocalDate tu, LocalDate den, String tuKhoa) {
        String tuKhoaDaCat = tuKhoa == null ? "" : tuKhoa.trim();
        if (tu == null || den == null || !den.isAfter(tu)) {
            throw new IllegalArgumentException("Khoảng ngày không hợp lệ (đến phải sau từ).");
        }
        if (tuKhoaDaCat.isEmpty()) {
            List<DatPhong> nguon = dangNhap.laQuanTri()
                    ? khoDatPhong.timTatCaSapXepTheoNgayNhan()
                    : khoDatPhong.timTheoNguoiDat(layNguoiDungHienTai(dangNhap));
            return locTheoKhoangNgay(nguon, tu, den);
        }
        if (dangNhap.laQuanTri()) {
            return khoDatPhong.timKiemTatCa(tu, den, tuKhoaDaCat);
        }
        return khoDatPhong.timKiemChoNguoiDung(layNguoiDungHienTai(dangNhap), tu, den, tuKhoaDaCat);
    }

    /** Lấy đơn đặt để hiển thị form sửa. */
    @Transactional(readOnly = true)
    public DatPhong layDeSua(ThongTinNguoiDung dangNhap, Long ma) {
        DatPhong datPhong = khoDatPhong.timTheoMaDayDu(ma)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn đặt phòng"));
        kiemTraQuyenSua(dangNhap, datPhong);
        return datPhong;
    }

    /** Lấy đơn đặt cho REST API (có kiểm tra quyền đọc). */
    @Transactional(readOnly = true)
    public Optional<DatPhong> layDeDoc(ThongTinNguoiDung dangNhap, Long ma) {
        return khoDatPhong.timTheoMaDayDu(ma).filter(d -> coTheDoc(dangNhap, d));
    }

    /** Tạo đơn đặt phòng mới. */
    @Transactional
    public DatPhong tao(ThongTinNguoiDung dangNhap, BieuMauDatPhong bieuMau) {
        kiemTraNgay(bieuMau);
        Phong phong = khoPhong.findById(bieuMau.getMaPhong())
                .orElseThrow(() -> new IllegalArgumentException("Phòng không tồn tại"));
        if (khoDatPhong.demTrungLichPhong(phong.getMa(), bieuMau.getNgayNhan(), bieuMau.getNgayTra(), null) > 0) {
            throw new NgoaiLeXungDot("Phòng đã có người đặt trong khoảng ngày này.");
        }
        DatPhong datPhong = new DatPhong();
        datPhong.setNguoiDat(layNguoiDungHienTai(dangNhap));
        datPhong.setPhong(phong);
        ganTuBieuMau(bieuMau, datPhong);
        DatPhong daLuu = khoDatPhong.save(datPhong);
        return khoDatPhong.timTheoMaDayDu(daLuu.getMa()).orElse(daLuu);
    }

    /** Cập nhật đơn đặt phòng. */
    @Transactional
    public DatPhong capNhat(ThongTinNguoiDung dangNhap, Long ma, BieuMauDatPhong bieuMau) {
        kiemTraNgay(bieuMau);
        DatPhong datPhong = khoDatPhong.timTheoMaDayDu(ma)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn đặt phòng"));
        kiemTraQuyenSua(dangNhap, datPhong);
        Phong phong = khoPhong.findById(bieuMau.getMaPhong())
                .orElseThrow(() -> new IllegalArgumentException("Phòng không tồn tại"));
        if (khoDatPhong.demTrungLichPhong(phong.getMa(), bieuMau.getNgayNhan(), bieuMau.getNgayTra(), ma) > 0) {
            throw new NgoaiLeXungDot("Phòng đã có người đặt trong khoảng ngày này.");
        }
        datPhong.setPhong(phong);
        ganTuBieuMau(bieuMau, datPhong);
        DatPhong daLuu = khoDatPhong.save(datPhong);
        return khoDatPhong.timTheoMaDayDu(daLuu.getMa()).orElse(daLuu);
    }

    /** Xóa đơn đặt phòng. */
    @Transactional
    public void xoa(ThongTinNguoiDung dangNhap, Long ma) {
        DatPhong datPhong = khoDatPhong.timTheoMaDayDu(ma)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn đặt phòng"));
        kiemTraQuyenSua(dangNhap, datPhong);
        khoDatPhong.delete(datPhong);
    }

    /** Trả về ngày hiện tại (tiện cho form). */
    public static LocalDate homNay() {
        return LocalDate.now();
    }

    private static List<DatPhong> locTheoKhoangNgay(List<DatPhong> danhSach, LocalDate tu, LocalDate den) {
        return danhSach.stream()
                .filter(d -> !d.getNgayNhan().isBefore(tu) && d.getNgayNhan().isBefore(den))
                .toList();
    }

    private static List<DatPhong> locTheoNgay(List<DatPhong> danhSach, LocalDate ngay) {
        return danhSach.stream()
                .filter(d -> !d.getNgayNhan().isAfter(ngay) && d.getNgayTra().isAfter(ngay))
                .toList();
    }

    private boolean coTheDoc(ThongTinNguoiDung dangNhap, DatPhong datPhong) {
        if (dangNhap.laQuanTri()) {
            return true;
        }
        return datPhong.getNguoiDat().getMa().equals(layNguoiDungHienTai(dangNhap).getMa());
    }

    /** USER chỉ sửa/xóa đơn của mình; ADMIN được sửa mọi đơn. */
    private void kiemTraQuyenSua(ThongTinNguoiDung dangNhap, DatPhong datPhong) {
        if (dangNhap.laQuanTri()) {
            return;
        }
        if (!datPhong.getNguoiDat().getMa().equals(layNguoiDungHienTai(dangNhap).getMa())) {
            throw new NgoaiLeCamTruyCap("Bạn không có quyền thao tác trên đơn đặt này.");
        }
    }

    private static void kiemTraNgay(BieuMauDatPhong bieuMau) {
        if (bieuMau.getNgayNhan() == null || bieuMau.getNgayTra() == null) {
            throw new IllegalArgumentException("Ngày nhận và ngày trả phòng là bắt buộc.");
        }
        if (!bieuMau.getNgayTra().isAfter(bieuMau.getNgayNhan())) {
            throw new IllegalArgumentException("Ngày trả phòng phải sau ngày nhận phòng.");
        }
    }

    private static void ganTuBieuMau(BieuMauDatPhong bieuMau, DatPhong datPhong) {
        datPhong.setNgayNhan(bieuMau.getNgayNhan());
        datPhong.setNgayTra(bieuMau.getNgayTra());
        datPhong.setTenKhach(bieuMau.getTenKhach().trim());
        datPhong.setSoDienThoai(bieuMau.getSoDienThoai() != null ? bieuMau.getSoDienThoai().trim() : null);
        datPhong.setGhiChu(bieuMau.getGhiChu() != null ? bieuMau.getGhiChu().trim() : null);
    }

    private NguoiDung layNguoiDungHienTai(ThongTinNguoiDung dangNhap) {
        return khoNguoiDung.timTheoTenDangNhap(dangNhap.getUsername()).orElseThrow();
    }
}
