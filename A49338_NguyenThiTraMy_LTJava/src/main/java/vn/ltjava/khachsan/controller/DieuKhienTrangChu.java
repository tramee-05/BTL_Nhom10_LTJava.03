package vn.ltjava.khachsan.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import vn.ltjava.khachsan.service.DichVuAnhTrangChu;

/**
 * Trang chủ giới thiệu khách sạn + slider ảnh.
 */
@Controller
public class DieuKhienTrangChu {

    private final DichVuAnhTrangChu dichVuAnhTrangChu;

    public DieuKhienTrangChu(DichVuAnhTrangChu dichVuAnhTrangChu) {
        this.dichVuAnhTrangChu = dichVuAnhTrangChu;
    }

    @GetMapping("/")
    public String trangChu(Model model) {
        model.addAttribute("danhSachAnh", dichVuAnhTrangChu.layDanhSachAnhSlider());
        return "trang-chu";
    }
}
