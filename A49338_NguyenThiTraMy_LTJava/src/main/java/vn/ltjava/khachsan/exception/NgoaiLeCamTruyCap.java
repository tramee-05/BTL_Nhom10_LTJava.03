package vn.ltjava.khachsan.exception;

/**
 * Ngoại lệ khi người dùng không có quyền thao tác dữ liệu.
 */
public class NgoaiLeCamTruyCap extends RuntimeException {

    public NgoaiLeCamTruyCap(String thongBao) {
        super(thongBao);
    }
}
