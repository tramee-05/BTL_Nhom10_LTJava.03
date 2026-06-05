package vn.ltjava.khachsan.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * Cấu hình bảo mật: khách vãng lai xem trang chủ + danh sách phòng;
 * đặt phòng và quản lý đơn yêu cầu đăng nhập.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class CauHinhBaoMat {

    @Bean
    public PasswordEncoder boMaHoaMatKhau() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain chuoiLocBaoMat(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**", "/api/**"))
                .authorizeHttpRequests(quyen -> quyen
                        .requestMatchers(
                                "/",
                                "/login",
                                "/error",
                                "/register",
                                "/css/**",
                                "/js/**",
                                "/img/**")
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/phong").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/phong", "/api/phong/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().authenticated())
                .formLogin(dangNhap -> dangNhap
                        .loginPage("/login")
                        // false = sau đăng nhập quay lại trang khách đang mở (vd. form đặt phòng)
                        .defaultSuccessUrl("/", false)
                        .permitAll())
                .logout(dangXuat -> dangXuat
                        .logoutRequestMatcher(new AntPathRequestMatcher("/logout", "POST"))
                        .logoutSuccessUrl("/")
                        .permitAll())
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        return http.build();
    }
}
