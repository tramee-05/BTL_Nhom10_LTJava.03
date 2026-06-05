package vn.ltjava.khachsan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Biểu mẫu đặt phòng (chọn phòng, ngày nhận/trả, thông tin khách).
 */
public class BieuMauDatPhong {

    private Long ma;

    @NotNull(message = "Vui lòng chọn phòng")
    private Long maPhong;

    @NotNull(message = "Ngày nhận phòng là bắt buộc")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngayNhan;

    @NotNull(message = "Ngày trả phòng là bắt buộc")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngayTra;

    @NotBlank(message = "Tên khách không được để trống")
    @Size(max = 120)
    private String tenKhach;

    @Size(max = 20)
    private String soDienThoai;

    @Size(max = 500)
    private String ghiChu;

    public Long getMa() {
        return ma;
    }

    public void setMa(Long ma) {
        this.ma = ma;
    }

    public Long getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(Long maPhong) {
        this.maPhong = maPhong;
    }

    public LocalDate getNgayNhan() {
        return ngayNhan;
    }

    public void setNgayNhan(LocalDate ngayNhan) {
        this.ngayNhan = ngayNhan;
    }

    public LocalDate getNgayTra() {
        return ngayTra;
    }

    public void setNgayTra(LocalDate ngayTra) {
        this.ngayTra = ngayTra;
    }

    public String getTenKhach() {
        return tenKhach;
    }

    public void setTenKhach(String tenKhach) {
        this.tenKhach = tenKhach;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}
