package vn.ltjava.khachsan.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import vn.ltjava.khachsan.repository.KhoNguoiDung;

/**
 * Nạp thông tin đăng nhập từ CSDL khi user submit form login.
 */
@Service
public class DichVuThongTinNguoiDung implements UserDetailsService {

    private final KhoNguoiDung khoNguoiDung;

    public DichVuThongTinNguoiDung(KhoNguoiDung khoNguoiDung) {
        this.khoNguoiDung = khoNguoiDung;
    }

    /**
     * Spring Security gọi hàm này để xác thực username/password.
     */
    @Override
    public UserDetails loadUserByUsername(String tenDangNhap) throws UsernameNotFoundException {
        return khoNguoiDung
                .timTheoTenDangNhap(tenDangNhap)
                .map(ThongTinNguoiDung::new)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy người dùng: " + tenDangNhap));
    }
}
