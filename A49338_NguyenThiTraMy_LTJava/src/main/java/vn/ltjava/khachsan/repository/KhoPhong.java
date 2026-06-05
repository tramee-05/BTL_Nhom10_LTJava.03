package vn.ltjava.khachsan.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.ltjava.khachsan.entity.Phong;

import java.util.List;
import java.util.Optional;

/**
 * Kho dữ liệu — thao tác bảng Phòng.
 */
public interface KhoPhong extends JpaRepository<Phong, Long> {

    /** Liệt kê phòng, sắp theo số phòng. */
    @Query("SELECT p FROM Phong p ORDER BY p.soPhong ASC")
    List<Phong> timTatCaSapXepTheoSoPhong();

    /** Tìm phòng theo số phòng (không trùng khi thêm mới). */
    Optional<Phong> findBySoPhong(String soPhong);

    /** Tìm kiếm phòng theo từ khóa (số phòng, loại, mô tả). */
    @Query("SELECT p FROM Phong p WHERE "
            + "LOWER(p.soPhong) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) OR "
            + "LOWER(p.loaiPhong) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) OR "
            + "LOWER(COALESCE(p.moTa, '')) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) "
            + "ORDER BY p.soPhong ASC")
    List<Phong> timKiem(@Param("tuKhoa") String tuKhoa);
}
