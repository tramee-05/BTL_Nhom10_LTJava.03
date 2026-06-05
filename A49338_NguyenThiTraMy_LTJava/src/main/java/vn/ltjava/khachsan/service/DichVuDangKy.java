package vn.ltjava.khachsan.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import vn.ltjava.khachsan.dto.BieuMauDangKy;
import vn.ltjava.khachsan.entity.NguoiDung;
import vn.ltjava.khachsan.entity.VaiTro;
import vn.ltjava.khachsan.repository.KhoNguoiDung;

@Service
public class DichVuDangKy {

    private final KhoNguoiDung khoNguoiDung;
    private final PasswordEncoder boMaHoaMatKhau;

    public DichVuDangKy(
            KhoNguoiDung khoNguoiDung,
            PasswordEncoder boMaHoaMatKhau) {

        this.khoNguoiDung = khoNguoiDung;
        this.boMaHoaMatKhau = boMaHoaMatKhau;
    }

    public void dangKy(BieuMauDangKy bieuMau) {

        if (!bieuMau.getMatKhau()
                .equals(bieuMau.getXacNhanMatKhau())) {

            throw new IllegalArgumentException(
                    "Mật khẩu xác nhận không khớp");
        }

        if (khoNguoiDung
                .timTheoTenDangNhap(
                        bieuMau.getTenDangNhap())
                .isPresent()) {

            throw new IllegalArgumentException(
                    "Tên đăng nhập đã tồn tại");
        }

        NguoiDung nguoiDung = new NguoiDung();

        nguoiDung.setTenDangNhap(
                bieuMau.getTenDangNhap());

        nguoiDung.setMatKhau(
                boMaHoaMatKhau.encode(
                        bieuMau.getMatKhau()));

        nguoiDung.setVaiTro(VaiTro.USER);

        khoNguoiDung.save(nguoiDung);
    }
}