package vn.ltjava.khachsan.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
import vn.ltjava.khachsan.dto.BieuMauDatPhong;
import vn.ltjava.khachsan.entity.DatPhong;
import vn.ltjava.khachsan.exception.NgoaiLeCamTruyCap;
import vn.ltjava.khachsan.exception.NgoaiLeXungDot;
import vn.ltjava.khachsan.security.ThongTinNguoiDung;
import vn.ltjava.khachsan.service.DichVuDatPhong;
import vn.ltjava.khachsan.service.DichVuPhong;

import java.time.LocalDate;

/**
 * Controller web — đặt phòng (CRUD đơn booking + tìm kiếm nâng cao).
 */
@Controller
@RequestMapping("/dat-phong")
public class DieuKhienDatPhongMvc {

    private final DichVuDatPhong dichVuDatPhong;
    private final DichVuPhong dichVuPhong;

    public DieuKhienDatPhongMvc(DichVuDatPhong dichVuDatPhong, DichVuPhong dichVuPhong) {
        this.dichVuDatPhong = dichVuDatPhong;
        this.dichVuPhong = dichVuPhong;
    }

    /** Danh sách đơn đặt phòng (theo quyền USER/ADMIN). */
    @GetMapping
    public String danhSach(@AuthenticationPrincipal ThongTinNguoiDung dangNhap, Model model) {
        model.addAttribute("danhSachDatPhong", dichVuDatPhong.layTatCaCoTheXem(dangNhap));
        model.addAttribute("laQuanTri", dangNhap.laQuanTri());
        return "dat-phong/list";
    }

    /** Xem đơn đặt theo một ngày. */
    @GetMapping("/ngay")
    public String theoNgay(
            @AuthenticationPrincipal ThongTinNguoiDung dangNhap,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngay,
            Model model) {
        LocalDate ngayChon = ngay != null ? ngay : DichVuDatPhong.homNay();
        model.addAttribute("ngayChon", ngayChon);
        model.addAttribute("danhSachDatPhong", dichVuDatPhong.layTheoNgay(dangNhap, ngayChon));
        model.addAttribute("laQuanTri", dangNhap.laQuanTri());
        return "dat-phong/by-day";
    }

    /** Form tìm kiếm nâng cao. */
    @GetMapping("/tim-kiem")
    public String formTimKiem(Model model) {
        model.addAttribute("tu", DichVuDatPhong.homNay());
        model.addAttribute("den", DichVuDatPhong.homNay().plusMonths(1));
        model.addAttribute("tuKhoa", "");
        return "dat-phong/search";
    }

    /** Kết quả tìm kiếm nâng cao. */
    @GetMapping("/tim-kiem/ket-qua")
    public String ketQuaTimKiem(
            @AuthenticationPrincipal ThongTinNguoiDung dangNhap,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tu,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate den,
            @RequestParam(required = false) String tuKhoa,
            Model model,
            RedirectAttributes chuyenHuong) {
        try {
            model.addAttribute("danhSachDatPhong", dichVuDatPhong.timKiem(dangNhap, tu, den, tuKhoa));
            model.addAttribute("tu", tu);
            model.addAttribute("den", den);
            model.addAttribute("tuKhoa", tuKhoa != null ? tuKhoa : "");
            model.addAttribute("laQuanTri", dangNhap.laQuanTri());
            return "dat-phong/search-results";
        } catch (IllegalArgumentException ngoaiLe) {
            chuyenHuong.addFlashAttribute("errorMessage", ngoaiLe.getMessage());
            return "redirect:/dat-phong/tim-kiem";
        }
    }

    /** Form đặt phòng mới (yêu cầu đăng nhập — khách vãng lai sẽ chuyển sang /login). */
    @GetMapping("/new")
    public String formTao(@RequestParam(required = false) Long maPhong, Model model) {
        napDanhSachPhong(model);
        BieuMauDatPhong bieuMau = new BieuMauDatPhong();
        if (maPhong != null) {
            bieuMau.setMaPhong(maPhong);
        }
        model.addAttribute("bieuMau", bieuMau);
        model.addAttribute("cheDo", "tao");
        return "dat-phong/form";
    }

    /** Xử lý tạo đơn đặt. */
    @PostMapping
    public String tao(
            @AuthenticationPrincipal ThongTinNguoiDung dangNhap,
            @Valid @ModelAttribute("bieuMau") BieuMauDatPhong bieuMau,
            BindingResult ketQuaKiemTra,
            Model model,
            RedirectAttributes chuyenHuong) {
        if (ketQuaKiemTra.hasErrors()) {
            napDanhSachPhong(model);
            model.addAttribute("cheDo", "tao");
            return "dat-phong/form";
        }
        try {
            dichVuDatPhong.tao(dangNhap, bieuMau);
            chuyenHuong.addFlashAttribute("successMessage", "Đã đặt phòng thành công.");
            return "redirect:/dat-phong";
        } catch (NgoaiLeXungDot | IllegalArgumentException ngoaiLe) {
            napDanhSachPhong(model);
            model.addAttribute("cheDo", "tao");
            model.addAttribute("errorMessage", ngoaiLe.getMessage());
            return "dat-phong/form";
        }
    }

    /** Form sửa đơn đặt. */
    @GetMapping("/{ma}/edit")
    public String formSua(
            @AuthenticationPrincipal ThongTinNguoiDung dangNhap,
            @PathVariable Long ma,
            Model model,
            RedirectAttributes chuyenHuong) {
        try {
            DatPhong datPhong = dichVuDatPhong.layDeSua(dangNhap, ma);
            BieuMauDatPhong bieuMau = new BieuMauDatPhong();
            bieuMau.setMa(datPhong.getMa());
            bieuMau.setMaPhong(datPhong.getPhong().getMa());
            bieuMau.setNgayNhan(datPhong.getNgayNhan());
            bieuMau.setNgayTra(datPhong.getNgayTra());
            bieuMau.setTenKhach(datPhong.getTenKhach());
            bieuMau.setSoDienThoai(datPhong.getSoDienThoai());
            bieuMau.setGhiChu(datPhong.getGhiChu());
            napDanhSachPhong(model);
            model.addAttribute("bieuMau", bieuMau);
            model.addAttribute("cheDo", "sua");
            model.addAttribute("maDatPhong", ma);
            return "dat-phong/form";
        } catch (NgoaiLeCamTruyCap ngoaiLe) {
            model.addAttribute("errorMessage", ngoaiLe.getMessage());
            return "error/forbidden";
        } catch (IllegalArgumentException ngoaiLe) {
            chuyenHuong.addFlashAttribute("errorMessage", ngoaiLe.getMessage());
            return "redirect:/dat-phong";
        }
    }

    /** Xử lý cập nhật đơn đặt. */
    @PostMapping("/{ma}")
    public String capNhat(
            @AuthenticationPrincipal ThongTinNguoiDung dangNhap,
            @PathVariable Long ma,
            @Valid @ModelAttribute("bieuMau") BieuMauDatPhong bieuMau,
            BindingResult ketQuaKiemTra,
            Model model,
            RedirectAttributes chuyenHuong) {
        if (ketQuaKiemTra.hasErrors()) {
            napDanhSachPhong(model);
            model.addAttribute("cheDo", "sua");
            model.addAttribute("maDatPhong", ma);
            return "dat-phong/form";
        }
        try {
            dichVuDatPhong.capNhat(dangNhap, ma, bieuMau);
            chuyenHuong.addFlashAttribute("successMessage", "Đã cập nhật đơn đặt.");
            return "redirect:/dat-phong";
        } catch (NgoaiLeXungDot | IllegalArgumentException ngoaiLe) {
            napDanhSachPhong(model);
            model.addAttribute("cheDo", "sua");
            model.addAttribute("maDatPhong", ma);
            model.addAttribute("errorMessage", ngoaiLe.getMessage());
            return "dat-phong/form";
        } catch (NgoaiLeCamTruyCap ngoaiLe) {
            model.addAttribute("errorMessage", ngoaiLe.getMessage());
            return "error/forbidden";
        }
    }

    /** Xóa đơn đặt. */
    @PostMapping("/{ma}/delete")
    public String xoa(
            @AuthenticationPrincipal ThongTinNguoiDung dangNhap,
            @PathVariable Long ma,
            RedirectAttributes chuyenHuong,
            Model model) {
        try {
            dichVuDatPhong.xoa(dangNhap, ma);
            chuyenHuong.addFlashAttribute("successMessage", "Đã hủy đơn đặt.");
            return "redirect:/dat-phong";
        } catch (NgoaiLeCamTruyCap ngoaiLe) {
            model.addAttribute("errorMessage", ngoaiLe.getMessage());
            return "error/forbidden";
        } catch (IllegalArgumentException ngoaiLe) {
            chuyenHuong.addFlashAttribute("errorMessage", ngoaiLe.getMessage());
            return "redirect:/dat-phong";
        }
    }

    /** Đưa danh sách phòng vào model cho dropdown chọn phòng. */
    private void napDanhSachPhong(Model model) {
        model.addAttribute("danhSachPhong", dichVuPhong.layTatCa());
    }
}
