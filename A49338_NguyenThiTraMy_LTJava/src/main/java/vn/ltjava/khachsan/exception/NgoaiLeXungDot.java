package vn.ltjava.khachsan.exception;

/**
 * Ngoại lệ khi đặt phòng trùng lịch hoặc số phòng đã tồn tại.
 */
public class NgoaiLeXungDot extends RuntimeException {

    public NgoaiLeXungDot(String thongBao) {
        super(thongBao);
    }
}
