package vn.ltjava.khachsan.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import vn.ltjava.khachsan.exception.NgoaiLeCamTruyCap;
import vn.ltjava.khachsan.exception.NgoaiLeXungDot;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Bắt lỗi cho REST API và trả JSON thay vì trang Whitelabel.
 */
@RestControllerAdvice(annotations = RestController.class)
public class XuLyLoiRest {

    @ExceptionHandler(NgoaiLeXungDot.class)
    public ResponseEntity<Map<String, String>> xuLyXungDot(NgoaiLeXungDot ngoaiLe) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", ngoaiLe.getMessage()));
    }

    @ExceptionHandler(NgoaiLeCamTruyCap.class)
    public ResponseEntity<Map<String, String>> xuLyCamTruyCap(NgoaiLeCamTruyCap ngoaiLe) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", ngoaiLe.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> xuLyYeuCauKhongHopLe(IllegalArgumentException ngoaiLe) {
        return ResponseEntity.badRequest().body(Map.of("message", ngoaiLe.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> xuLyXacThuc(MethodArgumentNotValidException ngoaiLe) {
        String thongBao = ngoaiLe.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return ResponseEntity.badRequest().body(Map.of("message", thongBao));
    }
}
