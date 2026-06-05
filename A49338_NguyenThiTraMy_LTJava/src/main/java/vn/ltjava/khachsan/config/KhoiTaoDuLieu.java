package vn.ltjava.khachsan.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.ltjava.khachsan.entity.NguoiDung;
import vn.ltjava.khachsan.entity.Phong;
import vn.ltjava.khachsan.entity.VaiTro;
import vn.ltjava.khachsan.repository.KhoNguoiDung;
import vn.ltjava.khachsan.repository.KhoPhong;

import java.math.BigDecimal;

/**
 * Khởi tạo dữ liệu mẫu khi chạy lần đầu (User + danh sách phòng có ảnh).
 */
@Configuration
public class KhoiTaoDuLieu {

    @Bean
    CommandLineRunner khoiTaoDuLieuMau(KhoNguoiDung khoNguoiDung, KhoPhong khoPhong, PasswordEncoder boMaHoaMatKhau) {
        return thamSo -> {
            if (khoNguoiDung.count() == 0) {
                NguoiDung quanTri = new NguoiDung();
                quanTri.setTenDangNhap("admin");
                quanTri.setMatKhau(boMaHoaMatKhau.encode("admin123"));
                quanTri.setVaiTro(VaiTro.ADMIN);
                khoNguoiDung.save(quanTri);

                NguoiDung khach = new NguoiDung();
                khach.setTenDangNhap("user");
                khach.setMatKhau(boMaHoaMatKhau.encode("user123"));
                khach.setVaiTro(VaiTro.USER);
                khoNguoiDung.save(khach);
            }
            if (khoPhong.count() == 0) {
                themPhong(khoPhong, "101", "Standard", "850000",
                        "Phòng tiêu chuẩn tầng 1 — giường đôi, view thành phố", "/img/img5.jpg");
                themPhong(khoPhong, "102", "Standard", "850000",
                        "Phòng tiêu chuẩn view sân vườn — yên tĩnh", "/img/img6.jpg");
                themPhong(khoPhong, "201", "Deluxe", "1200000",
                        "Phòng Deluxe giường king — minibar, bồn tắm", "/img/img7.jpg");
                themPhong(khoPhong, "301", "Suite", "2500000",
                        "Suite phòng khách riêng — view sông Hàn", "/img/img8.jpg");
            } else {
                ganAnhPhongNeuThieu(khoPhong);
            }
        };
    }

    /** Cập nhật ảnh cho phòng cũ (DB đã tồn tại trước khi thêm cột image_path). */
    private static void ganAnhPhongNeuThieu(KhoPhong khoPhong) {
        for (Phong phong : khoPhong.findAll()) {
            if (phong.getDuongDanAnh() != null && !phong.getDuongDanAnh().isBlank()) {
                continue;
            }
            String anh = switch (phong.getSoPhong()) {
                case "101" -> "/img/img5.jpg";
                case "102" -> "/img/img6.jpg";
                case "201" -> "/img/img7.jpg";
                case "301" -> "/img/img8.jpg";
                default -> "/img/img5.jpg";
            };
            phong.setDuongDanAnh(anh);
            khoPhong.save(phong);
        }
    }

    private static void themPhong(
            KhoPhong khoPhong,
            String soPhong,
            String loai,
            String gia,
            String moTa,
            String duongDanAnh) {
        Phong phong = new Phong();
        phong.setSoPhong(soPhong);
        phong.setLoaiPhong(loai);
        phong.setGiaMoiDem(new BigDecimal(gia));
        phong.setMoTa(moTa);
        phong.setDuongDanAnh(duongDanAnh);
        khoPhong.save(phong);
    }
}
