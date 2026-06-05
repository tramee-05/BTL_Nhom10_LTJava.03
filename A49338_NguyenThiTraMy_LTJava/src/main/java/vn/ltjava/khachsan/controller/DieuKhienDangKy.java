package vn.ltjava.khachsan.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import vn.ltjava.khachsan.dto.BieuMauDangKy;
import vn.ltjava.khachsan.service.DichVuDangKy;

@Controller
public class DieuKhienDangKy {

    private final DichVuDangKy dichVuDangKy;

    public DieuKhienDangKy(
            DichVuDangKy dichVuDangKy) {

        this.dichVuDangKy = dichVuDangKy;
    }

    @GetMapping("/register")
    public String formDangKy(Model model) {

        model.addAttribute(
                "bieuMau",
                new BieuMauDangKy());

        return "register";
    }

    @PostMapping("/register")
    public String dangKy(
            @Valid
            @ModelAttribute("bieuMau")
            BieuMauDangKy bieuMau,

            BindingResult ketQua,

            Model model) {

        if (ketQua.hasErrors()) {
            return "register";
        }

        try {

            dichVuDangKy.dangKy(bieuMau);

            return "redirect:/login";

        } catch (IllegalArgumentException ex) {

            model.addAttribute(
                    "errorMessage",
                    ex.getMessage());

            return "register";
        }
    }
}