package com.storeflow.controller;

import com.storeflow.dto.LoginRequest;
import com.storeflow.security.StorePrincipal;
import com.storeflow.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final SecurityContextRepository contextRepository;

    public AuthController(
            AuthService authService,
            SecurityContextRepository contextRepository) {

        this.authService = authService;
        this.contextRepository = contextRepository;
    }

    // 1. Lấy CSRF token
    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) {
        return token;
    }

    // 2. Đăng nhập
    @PostMapping("/login")
    public StorePrincipal login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        // Bước 1: Kiểm tra tài khoản và mật khẩu
        StorePrincipal principal = authService.authenticate(
                request.username(),
                request.password()
        );

        // Bước 2: Tạo quyền cho người đăng nhập
        SimpleGrantedAuthority authority =
                new SimpleGrantedAuthority(
                        "ROLE_" + principal.role().name()
                );

        // Bước 3: Tạo thông tin xác thực
        var authentication =
                UsernamePasswordAuthenticationToken.authenticated(
                        principal,
                        null,
                        List.of(authority)
                );

        // Bước 4: Hủy phiên cũ sau khi xác thực thành công
        HttpSession oldSession = httpRequest.getSession(false);

        if (oldSession != null) {
            oldSession.invalidate();
        }

        // Bước 5: Lưu thông tin đăng nhập
        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);

        contextRepository.saveContext(
                context,
                httpRequest,
                httpResponse
        );

        // Bước 6: Trả thông tin người dùng
        return principal;
    }

    // 3. Xem thông tin người đang đăng nhập
    @GetMapping("/me")
    public StorePrincipal me(
            @AuthenticationPrincipal StorePrincipal principal) {

        return authService.me(principal);
    }

    // 4. Xử lý lỗi xác thực
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<String> handleAuthenticationError(
            AuthenticationException exception) {

        return ResponseEntity.status(401)
                .body("Xác thực thất bại");
    }
}