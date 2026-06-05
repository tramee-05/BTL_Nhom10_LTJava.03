package vn.ltjava.khachsan.dto;

import vn.ltjava.khachsan.entity.Phong;

import java.math.BigDecimal;

/**
 * Dữ liệu JSON trả về khi gọi REST API phòng.
 */
public record PhanHoiPhong(
        Long ma,
        String soPhong,
        String loaiPhong,
        BigDecimal giaMoiDem,
        String moTa,
        String duongDanAnh) {

    /** Chuyển entity Phong sang JSON. */
    public static PhanHoiPhong tu(Phong phong) {
        return new PhanHoiPhong(
                phong.getMa(),
                phong.getSoPhong(),
                phong.getLoaiPhong(),
                phong.getGiaMoiDem(),
                phong.getMoTa(),
                phong.getDuongDanAnh());
    }
}
