package vn.ltjava.khachsan.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Hiển thị trang đăng nhập (chức năng Login).
 */
@Controller
public class DieuKhienDangNhap {

    @GetMapping("/login")
    public String trangDangNhap() {
        return "login";
    }
}
