package vn.ltjava.khachsan.controller;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.ltjava.khachsan.dto.BieuMauPhong;
import vn.ltjava.khachsan.entity.Phong;
import vn.ltjava.khachsan.exception.NgoaiLeXungDot;
import vn.ltjava.khachsan.service.DichVuPhong;

/**
 * Controller web — CRUD phòng + tìm kiếm phòng (Frontend Thymeleaf).
 */
@Controller
@RequestMapping("/phong")
public class DieuKhienPhongMvc {

    private final DichVuPhong dichVuPhong;

    public DieuKhienPhongMvc(DichVuPhong dichVuPhong) {
        this.dichVuPhong = dichVuPhong;
    }

    /** Liệt kê phòng; có tham số ?tuKhoa= để tìm kiếm. */
    @GetMapping
    public String danhSach(@RequestParam(required = false) String tuKhoa, Model model) {
        model.addAttribute("danhSachPhong",
                tuKhoa != null && !tuKhoa.isBlank() ? dichVuPhong.timKiem(tuKhoa) : dichVuPhong.layTatCa());
        model.addAttribute("tuKhoa", tuKhoa != null ? tuKhoa : "");
        return "phong/list";
    }

    /** Form thêm phòng — chỉ ADMIN. */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/new")
    public String formTao(Model model) {
        model.addAttribute("bieuMau", new BieuMauPhong());
        model.addAttribute("cheDo", "tao");
        return "phong/form";
    }

    /** Xử lý thêm phòng. */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public String tao(
            @Valid @ModelAttribute("bieuMau") BieuMauPhong bieuMau,
            BindingResult ketQuaKiemTra,
            Model model,
            RedirectAttributes chuyenHuong) {
        if (ketQuaKiemTra.hasErrors()) {
            model.addAttribute("cheDo", "tao");
            return "phong/form";
        }
        try {
            dichVuPhong.tao(bieuMau);
            chuyenHuong.addFlashAttribute("successMessage", "Đã thêm phòng.");
            return "redirect:/phong";
        } catch (NgoaiLeXungDot ngoaiLe) {
            model.addAttribute("cheDo", "tao");
            model.addAttribute("errorMessage", ngoaiLe.getMessage());
            return "phong/form";
        }
    }

    /** Form sửa phòng. */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{ma}/edit")
    public String formSua(@PathVariable Long ma, Model model) {
        Phong phong = dichVuPhong.layTheoMa(ma);
        BieuMauPhong bieuMau = new BieuMauPhong();
        bieuMau.setMa(phong.getMa());
        bieuMau.setSoPhong(phong.getSoPhong());
        bieuMau.setLoaiPhong(phong.getLoaiPhong());
        bieuMau.setGiaMoiDem(phong.getGiaMoiDem());
        bieuMau.setMoTa(phong.getMoTa());
        bieuMau.setDuongDanAnh(phong.getDuongDanAnh());
        model.addAttribute("bieuMau", bieuMau);
        model.addAttribute("cheDo", "sua");
        model.addAttribute("maPhong", ma);
        return "phong/form";
    }

    /** Xử lý cập nhật phòng. */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{ma}")
    public String capNhat(
            @PathVariable Long ma,
            @Valid @ModelAttribute("bieuMau") BieuMauPhong bieuMau,
            BindingResult ketQuaKiemTra,
            Model model,
            RedirectAttributes chuyenHuong) {
        if (ketQuaKiemTra.hasErrors()) {
            model.addAttribute("cheDo", "sua");
            model.addAttribute("maPhong", ma);
            return "phong/form";
        }
        try {
            dichVuPhong.capNhat(ma, bieuMau);
            chuyenHuong.addFlashAttribute("successMessage", "Đã cập nhật phòng.");
            return "redirect:/phong";
        } catch (NgoaiLeXungDot ngoaiLe) {
            model.addAttribute("cheDo", "sua");
            model.addAttribute("maPhong", ma);
            model.addAttribute("errorMessage", ngoaiLe.getMessage());
            return "phong/form";
        }
    }

    /** Xóa phòng. */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{ma}/delete")
    public String xoa(@PathVariable Long ma, RedirectAttributes chuyenHuong) {
        try {
            dichVuPhong.xoa(ma);
            chuyenHuong.addFlashAttribute("successMessage", "Đã xóa phòng.");
        } catch (Exception ngoaiLe) {
            chuyenHuong.addFlashAttribute("errorMessage", "Không xóa được phòng (có thể đang có đơn đặt).");
        }
        return "redirect:/phong";
    }
}
