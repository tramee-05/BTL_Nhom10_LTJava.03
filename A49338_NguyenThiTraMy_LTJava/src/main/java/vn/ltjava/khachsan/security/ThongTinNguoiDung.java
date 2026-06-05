package vn.ltjava.khachsan.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import vn.ltjava.khachsan.entity.NguoiDung;
import vn.ltjava.khachsan.entity.VaiTro;

import java.util.Collection;
import java.util.List;

/**
 * Đóng gói thông tin người dùng cho Spring Security sau khi đăng nhập.
 */
public class ThongTinNguoiDung implements UserDetails {

    private final NguoiDung nguoiDung;

    public ThongTinNguoiDung(NguoiDung nguoiDung) {
        this.nguoiDung = nguoiDung;
    }

    /** Lấy entity người dùng gốc. */
    public NguoiDung layNguoiDung() {
        return nguoiDung;
    }

    /** Kiểm tra có phải quản trị viên không. */
    public boolean laQuanTri() {
        return nguoiDung.getVaiTro() == VaiTro.ADMIN;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + nguoiDung.getVaiTro().name()));
    }

    @Override
    public String getPassword() {
        return nguoiDung.getMatKhau();
    }

    @Override
    public String getUsername() {
        return nguoiDung.getTenDangNhap();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
