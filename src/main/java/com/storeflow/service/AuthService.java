package com.storeflow.service;

import com.storeflow.domain.Actor;
import com.storeflow.domain.entity.Account;
import com.storeflow.domain.enums.Role;
import com.storeflow.repository.AccountRepository;
import com.storeflow.security.StorePrincipal;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AccountRepository accountRepository;
    private final PasswordHasher passwordHasher;

    public AuthService(AccountRepository accountRepository,
                       PasswordHasher passwordHasher) {
        this.accountRepository = accountRepository;
        this.passwordHasher = passwordHasher;
    }

    // Xác thực đăng nhập
    public StorePrincipal authenticate(String username,
                                       String rawPassword) {

        Account account = accountRepository.findByUsername(username);

        if (account == null || !account.isActive()) {
            throw new BadCredentialsException(
                    "Sai tài khoản hoặc mật khẩu"
            );
        }

        if (rawPassword == null ||
                !passwordHasher.matches(
                        rawPassword,
                        account.getPasswordHash()
                )) {

            throw new BadCredentialsException(
                    "Sai tài khoản hoặc mật khẩu"
            );
        }

        return new StorePrincipal(
                account.getUsername(),
                account.getEmployeeId(),
                account.getRole()
        );
    }

    // Lấy thông tin tài khoản đang đăng nhập
    public StorePrincipal me(StorePrincipal principal) {

        Account account = accountRepository.findByUsername(
                principal.username()
        );

        if (account == null || !account.isActive()) {
            throw new BadCredentialsException(
                    "Tài khoản không còn hoạt động"
            );
        }

        return new StorePrincipal(
                account.getUsername(),
                account.getEmployeeId(),
                account.getRole()
        );
    }

    // Tạo tài khoản cho nhân viên mới
    public boolean createAccount(Actor actor, String username,
                                 String rawPassword, String employeeId) {

        // Kiểm tra quyền chủ cửa hàng
        if (actor == null || !actor.isOwner()) {
            throw new AccessDeniedException("Không có quyền tạo tài khoản");
        }

        // Kiểm tra mật khẩu
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Mật khẩu không được để trống");
        }

        // Kiểm tra mã nhân viên
        if (employeeId == null || employeeId.isBlank()) {
            throw new IllegalArgumentException("Mã nhân viên không được để trống");
        }

        // Băm mật khẩu
        String passwordHash = passwordHasher.encode(rawPassword);

        // Tạo đối tượng tài khoản
        Account account = new Account(
                username,
                passwordHash,
                employeeId,
                Role.EMPLOYEE,
                true
        );

        // Thêm vào bảng băm thông qua Repository
        return accountRepository.add(account);
    }

    // Khóa tài khoản nhân viên
    public boolean deactivateAccount(Actor actor, String username) {

        // Kiểm tra quyền chủ cửa hàng
        if (actor == null || !actor.isOwner()) {
            throw new AccessDeniedException("Không có quyền khóa tài khoản");
        }

        // Tìm tài khoản trong bảng băm
        Account account = accountRepository.findByUsername(username);

        // Tài khoản không tồn tại hoặc đã bị khóa
        if (account == null || !account.isActive()) {
            return false;
        }

        // Chỉ cho phép khóa tài khoản nhân viên
        if (account.getRole() != Role.EMPLOYEE) {
            return false;
        }

        // Khóa tài khoản
        account.setActive(false);

        return true;
    }
}