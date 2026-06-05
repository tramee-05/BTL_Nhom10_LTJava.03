package vn.ltjava.khachsan;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Lớp chính khởi chạy ứng dụng web đặt phòng khách sạn (Spring Boot).
 */
@SpringBootApplication
public class UngDungDatPhongKhachSan {

    /**
     * Hàm main — điểm vào của chương trình Java.
     */
    public static void main(String[] thamSo) {
        SpringApplication.run(UngDungDatPhongKhachSan.class, thamSo);
    }
}
