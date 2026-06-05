package vn.ltjava.khachsan.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.ltjava.khachsan.entity.NguoiDung;

import java.util.Optional;

/**
 * Kho dữ liệu (Repository) — thao tác bảng User.
 */
public interface KhoNguoiDung extends JpaRepository<NguoiDung, Long> {

    /** Tìm người dùng theo tên đăng nhập (phục vụ đăng nhập). */
    @Query("SELECT n FROM NguoiDung n WHERE n.tenDangNhap = :tenDangNhap")
    Optional<NguoiDung> timTheoTenDangNhap(@Param("tenDangNhap") String tenDangNhap);
}
