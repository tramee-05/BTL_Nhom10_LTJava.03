package vn.ltjava.khachsan.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.ltjava.khachsan.entity.DatPhong;
import vn.ltjava.khachsan.entity.NguoiDung;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Kho dữ liệu — thao tác bảng Đặt phòng.
 */
public interface KhoDatPhong extends JpaRepository<DatPhong, Long> {

    /** Lấy đơn đặt kèm người đặt và phòng (tránh lỗi lazy khi hiển thị). */
    @Query("SELECT d FROM DatPhong d JOIN FETCH d.nguoiDat JOIN FETCH d.phong WHERE d.ma = :ma")
    Optional<DatPhong> timTheoMaDayDu(@Param("ma") Long ma);

    @Query("SELECT d FROM DatPhong d JOIN FETCH d.nguoiDat JOIN FETCH d.phong ORDER BY d.ngayNhan ASC")
    List<DatPhong> timTatCaSapXepTheoNgayNhan();

    @Query("SELECT d FROM DatPhong d JOIN FETCH d.nguoiDat JOIN FETCH d.phong "
            + "WHERE d.nguoiDat = :nguoiDat ORDER BY d.ngayNhan ASC")
    List<DatPhong> timTheoNguoiDat(@Param("nguoiDat") NguoiDung nguoiDat);

    /** Đơn đặt có ngày nhận phòng nằm trong một ngày cụ thể. */
    @Query("SELECT d FROM DatPhong d JOIN FETCH d.nguoiDat JOIN FETCH d.phong "
            + "WHERE d.nguoiDat = :nguoiDat AND d.ngayNhan <= :ngay AND d.ngayTra > :ngay ORDER BY d.ngayNhan ASC")
    List<DatPhong> timTheoNguoiDatVaNgay(
            @Param("nguoiDat") NguoiDung nguoiDat,
            @Param("ngay") LocalDate ngay);

    /**
     * Đếm số đơn trùng lịch trên cùng một phòng
     * (ngày nhận/trả giao nhau → phòng đã có người đặt).
     */
    @Query("SELECT COUNT(d) FROM DatPhong d WHERE d.phong.ma = :maPhong "
            + "AND d.ngayNhan < :ngayTra AND d.ngayTra > :ngayNhan "
            + "AND (:maBoQua IS NULL OR d.ma <> :maBoQua)")
    long demTrungLichPhong(
            @Param("maPhong") Long maPhong,
            @Param("ngayNhan") LocalDate ngayNhan,
            @Param("ngayTra") LocalDate ngayTra,
            @Param("maBoQua") Long maBoQua);

    @Query("SELECT d FROM DatPhong d JOIN FETCH d.nguoiDat JOIN FETCH d.phong "
            + "WHERE d.nguoiDat = :nguoiDat AND d.ngayNhan >= :tu AND d.ngayNhan < :den AND "
            + "(LOWER(d.tenKhach) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) "
            + "OR LOWER(d.phong.soPhong) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) "
            + "OR LOWER(d.phong.loaiPhong) LIKE LOWER(CONCAT('%', :tuKhoa, '%'))) "
            + "ORDER BY d.ngayNhan ASC")
    List<DatPhong> timKiemChoNguoiDung(
            @Param("nguoiDat") NguoiDung nguoiDat,
            @Param("tu") LocalDate tu,
            @Param("den") LocalDate den,
            @Param("tuKhoa") String tuKhoa);

    @Query("SELECT d FROM DatPhong d JOIN FETCH d.nguoiDat JOIN FETCH d.phong "
            + "WHERE d.ngayNhan >= :tu AND d.ngayNhan < :den AND "
            + "(LOWER(d.tenKhach) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) "
            + "OR LOWER(d.phong.soPhong) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) "
            + "OR LOWER(d.phong.loaiPhong) LIKE LOWER(CONCAT('%', :tuKhoa, '%'))) "
            + "ORDER BY d.ngayNhan ASC")
    List<DatPhong> timKiemTatCa(
            @Param("tu") LocalDate tu,
            @Param("den") LocalDate den,
            @Param("tuKhoa") String tuKhoa);
}
