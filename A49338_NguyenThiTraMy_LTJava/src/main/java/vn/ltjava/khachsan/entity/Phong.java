package vn.ltjava.khachsan.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Bảng Phòng — danh mục phòng khách sạn (tương đương Book/Product trong đề bài).
 */
@Entity
@Table(name = "rooms")
public class Phong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long ma;

    @Column(name = "room_number", nullable = false, unique = true, length = 20)
    private String soPhong;

    @Column(name = "room_type", nullable = false, length = 64)
    private String loaiPhong;

    @Column(name = "price_per_night", nullable = false)
    private BigDecimal giaMoiDem;

    @Column(name = "description", length = 500)
    private String moTa;

    /** Đường dẫn ảnh hiển thị (vd: /img/img5.jpg). */
    @Column(name = "image_path", length = 120)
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
