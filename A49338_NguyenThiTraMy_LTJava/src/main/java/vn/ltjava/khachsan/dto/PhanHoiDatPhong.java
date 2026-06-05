package vn.ltjava.khachsan.dto;

import vn.ltjava.khachsan.entity.DatPhong;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Dữ liệu trả về REST API cho một đơn đặt phòng.
 */
public record PhanHoiDatPhong(
        Long ma,
        String tenNguoiDat,
        String soPhong,
        String loaiPhong,
        BigDecimal giaMoiDem,
        LocalDate ngayNhan,
        LocalDate ngayTra,
        String tenKhach,
        String soDienThoai,
        String ghiChu) {

    /** Chuyển entity DatPhong sang record JSON. */
    public static PhanHoiDatPhong tu(DatPhong datPhong) {
        return new PhanHoiDatPhong(
                datPhong.getMa(),
                datPhong.getNguoiDat().getTenDangNhap(),
                datPhong.getPhong().getSoPhong(),
                datPhong.getPhong().getLoaiPhong(),
                datPhong.getPhong().getGiaMoiDem(),
                datPhong.getNgayNhan(),
                datPhong.getNgayTra(),
                datPhong.getTenKhach(),
                datPhong.getSoDienThoai(),
                datPhong.getGhiChu());
    }
}
