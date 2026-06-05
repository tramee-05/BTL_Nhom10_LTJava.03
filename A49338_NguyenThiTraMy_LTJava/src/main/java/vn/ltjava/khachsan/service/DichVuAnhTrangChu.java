package vn.ltjava.khachsan.service;

import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Đọc danh sách ảnh trong thư mục static/img để hiển thị slider trang chủ.
 */
@Service
public class DichVuAnhTrangChu {

    private static final List<String> DUOI_ANH = List.of(".jpg", ".jpeg", ".png", ".webp", ".gif");

    /**
     * Trả về đường dẫn URL ảnh (/img/ten-file.jpg), sắp xếp theo tên file.
     */
    public List<String> layDanhSachAnhSlider() {
        List<String> ketQua = new ArrayList<>();
        try {
            Resource[] taiNguyen = new PathMatchingResourcePatternResolver()
                    .getResources("classpath:/static/img/*");
            Arrays.stream(taiNguyen)
                    .map(Resource::getFilename)
                    .filter(ten -> ten != null && laAnhSlider(ten))
                    .sorted(Comparator.naturalOrder())
                    .map(ten -> "/img/" + ten)
                    .forEach(ketQua::add);
        } catch (IOException ignored) {
            // Không có thư mục ảnh
        }
        return ketQua;
    }

    /** Slider trang chủ dùng img1–img4; img5–img8 dành cho ảnh hạng phòng. */
    private static boolean laAnhSlider(String tenFile) {
        String ten = tenFile.toLowerCase(Locale.ROOT);
        if (!DUOI_ANH.stream().anyMatch(ten::endsWith)) {
            return false;
        }
        return ten.matches("img[1-4]\\.(jpg|jpeg|png|webp|gif)");
    }
}
