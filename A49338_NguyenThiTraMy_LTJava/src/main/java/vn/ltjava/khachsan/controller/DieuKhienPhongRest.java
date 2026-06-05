package vn.ltjava.khachsan.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.ltjava.khachsan.dto.BieuMauPhong;
import vn.ltjava.khachsan.dto.PhanHoiPhong;
import vn.ltjava.khachsan.entity.Phong;
import vn.ltjava.khachsan.service.DichVuPhong;

import java.util.List;
import java.util.Map;

/**
 * REST API danh mục phòng — truy cập bằng HTTP + JSON (không qua giao diện web).
 * Đọc: mọi user đã đăng nhập; Thêm/Sửa/Xóa: chỉ ADMIN.
 */
@RestController
@RequestMapping("/api/phong")
public class DieuKhienPhongRest {

    private final DichVuPhong dichVuPhong;

    public DieuKhienPhongRest(DichVuPhong dichVuPhong) {
        this.dichVuPhong = dichVuPhong;
    }

    /** GET /api/phong — Liệt kê hoặc tìm (?tuKhoa=). */
    @GetMapping
    public List<PhanHoiPhong> danhSach(@RequestParam(required = false) String tuKhoa) {
        return dichVuPhong.timKiem(tuKhoa).stream().map(PhanHoiPhong::tu).toList();
    }

    /** GET /api/phong/{ma} — Chi tiết một phòng. */
    @GetMapping("/{ma}")
    public PhanHoiPhong chiTiet(@PathVariable Long ma) {
        return PhanHoiPhong.tu(dichVuPhong.layTheoMa(ma));
    }

    /** POST /api/phong — Thêm phòng (ADMIN). */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<PhanHoiPhong> tao(@Valid @RequestBody BieuMauPhong bieuMau) {
        Phong phong = dichVuPhong.tao(bieuMau);
        return ResponseEntity.status(HttpStatus.CREATED).body(PhanHoiPhong.tu(phong));
    }

    /** PUT /api/phong/{ma} — Cập nhật phòng (ADMIN). */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{ma}")
    public PhanHoiPhong capNhat(@PathVariable Long ma, @Valid @RequestBody BieuMauPhong bieuMau) {
        return PhanHoiPhong.tu(dichVuPhong.capNhat(ma, bieuMau));
    }

    /** DELETE /api/phong/{ma} — Xóa phòng (ADMIN). */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{ma}")
    public ResponseEntity<Map<String, Boolean>> xoa(@PathVariable Long ma) {
        dichVuPhong.xoa(ma);
        return ResponseEntity.ok(Map.of("daXoa", true));
    }
}
