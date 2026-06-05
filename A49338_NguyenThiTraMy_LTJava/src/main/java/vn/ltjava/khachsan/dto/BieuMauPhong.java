package vn.ltjava.khachsan.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Biểu mẫu nhập liệu phòng (form web / REST).
 */
public class BieuMauPhong {

    private Long ma;

    @NotBlank(message = "Số phòng không được để trống")
    @Size(max = 20)
    private String soPhong;

    @NotBlank(message = "Loại phòng không được để trống")
    @Size(max = 64)
    private String loaiPhong;

    @NotNull(message = "Giá mỗi đêm là bắt buộc")
    @DecimalMin(value = "0.01", message = "Giá phải lớn hơn 0")
    private BigDecimal giaMoiDem;

    @Size(max = 500)
    private String moTa;

    @Size(max = 120)
    private String duongDanAnh;

    public Long getMa() {
        return ma;
    }

    public void setMa(Long ma) {
        this.ma = ma;
    }

    public String getSoPhong() {
        return soPhong;
    }

    public void setSoPhong(String soPhong) {
        this.soPhong = soPhong;
    }

    public String getLoaiPhong() {
        return loaiPhong;
    }

    public void setLoaiPhong(String loaiPhong) {
        this.loaiPhong = loaiPhong;
    }

    public BigDecimal getGiaMoiDem() {
        return giaMoiDem;
    }

    public void setGiaMoiDem(BigDecimal giaMoiDem) {
        this.giaMoiDem = giaMoiDem;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public String getDuongDanAnh() {
        return duongDanAnh;
    }

    public void setDuongDanAnh(String duongDanAnh) {
        this.duongDanAnh = duongDanAnh;
    }
}
