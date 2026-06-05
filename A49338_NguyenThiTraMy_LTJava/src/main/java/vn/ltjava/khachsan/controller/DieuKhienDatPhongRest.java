package vn.ltjava.khachsan.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.ltjava.khachsan.dto.BieuMauDatPhong;
import vn.ltjava.khachsan.dto.PhanHoiDatPhong;
import vn.ltjava.khachsan.entity.DatPhong;
import vn.ltjava.khachsan.security.ThongTinNguoiDung;
import vn.ltjava.khachsan.service.DichVuDatPhong;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * REST API đặt phòng (công nghệ REST + Spring Boot).
 */
@RestController
@RequestMapping("/api/dat-phong")
public class DieuKhienDatPhongRest {

    private final DichVuDatPhong dichVuDatPhong;

    public DieuKhienDatPhongRest(DichVuDatPhong dichVuDatPhong) {
        this.dichVuDatPhong = dichVuDatPhong;
    }

    @GetMapping
    public List<PhanHoiDatPhong> danhSach(@AuthenticationPrincipal ThongTinNguoiDung dangNhap) {
        return dichVuDatPhong.layTatCaCoTheXem(dangNhap).stream().map(PhanHoiDatPhong::tu).toList();
    }

    @GetMapping("/{ma}")
    public ResponseEntity<PhanHoiDatPhong> chiTiet(
            @AuthenticationPrincipal ThongTinNguoiDung dangNhap,
            @PathVariable Long ma) {
        return dichVuDatPhong.layDeDoc(dangNhap, ma)
                .map(PhanHoiDatPhong::tu)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<PhanHoiDatPhong> tao(
            @AuthenticationPrincipal ThongTinNguoiDung dangNhap,
            @Valid @RequestBody BieuMauDatPhong bieuMau) {
        DatPhong datPhong = dichVuDatPhong.tao(dangNhap, bieuMau);
        return ResponseEntity.status(HttpStatus.CREATED).body(PhanHoiDatPhong.tu(datPhong));
    }

    @PutMapping("/{ma}")
    public ResponseEntity<PhanHoiDatPhong> capNhat(
            @AuthenticationPrincipal ThongTinNguoiDung dangNhap,
            @PathVariable Long ma,
            @Valid @RequestBody BieuMauDatPhong bieuMau) {
        DatPhong datPhong = dichVuDatPhong.capNhat(dangNhap, ma, bieuMau);
        return ResponseEntity.ok(PhanHoiDatPhong.tu(datPhong));
    }

    @DeleteMapping("/{ma}")
    public ResponseEntity<Map<String, Boolean>> xoa(
            @AuthenticationPrincipal ThongTinNguoiDung dangNhap,
            @PathVariable Long ma) {
        dichVuDatPhong.xoa(dangNhap, ma);
        return ResponseEntity.ok(Map.of("daXoa", true));
    }

    @GetMapping("/tim-kiem")
    public List<PhanHoiDatPhong> timKiem(
            @AuthenticationPrincipal ThongTinNguoiDung dangNhap,
            @RequestParam LocalDate tu,
            @RequestParam LocalDate den,
            @RequestParam(required = false) String tuKhoa) {
        return dichVuDatPhong.timKiem(dangNhap, tu, den, tuKhoa).stream()
                .map(PhanHoiDatPhong::tu)
                .toList();
    }
}
