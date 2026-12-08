package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.dto.ChangePasswordRequest;
import com.utc.smartapartment.entity.Resident;
import com.utc.smartapartment.exception.ResourceNotFoundException;
import com.utc.smartapartment.dto.UserDTO;
import com.utc.smartapartment.entity.Roles;
import com.utc.smartapartment.entity.Users;
import com.utc.smartapartment.mapper.UserMapper;
import com.utc.smartapartment.repository.ResidentRepository;
import com.utc.smartapartment.repository.RoleRepository;
import com.utc.smartapartment.repository.UserRepository;
import com.utc.smartapartment.service.iUserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.coyote.BadRequestException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class UserServiceImpl implements iUserService {

    UserRepository userRepository;
    ResidentRepository residentRepository;
    RoleRepository roleRepository;
    PasswordEncoder passwordEncoder;
    UserMapper userMapper;
    EmailService emailService;


    @Override
    public Users save(Users user) {
        return userRepository.save(user);
    }

    @Override
    public Optional<Users> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public List<UserDTO> findAll() {
        List<Users> users = userRepository.findAll();

        return users.stream()
                .map(userMapper::toDto)
                .toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public UserDTO add(UserDTO dto) throws BadRequestException {

        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new BadRequestException(
                    "Username đã tồn tại: " + dto.getUsername()
            );
        }

//        if (userRepository.existsByEmail(dto.getEmail())) {
//            throw new BadRequestException(
//                    "Email đã tồn tại: " + dto.getEmail()
//            );
//        }

        Roles role = roleRepository.findById(dto.getRoleId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy role: " + dto.getRoleId()
                        )
                );

        try {

            Users user = userMapper.toEntity(dto);
            if (user == null) {
                throw new BadRequestException(
                        "Không thể tạo user"
                );
            }
            String rawPwd = dto.getPassword();
            user.setRole(role);
            user.setPassword(
                    passwordEncoder.encode(dto.getPassword())
            );

            Users savedUser = userRepository.save(user);

            emailService.sendAccountCreatedEmail(dto.getEmail(), dto.getUsername(),rawPwd,dto.getFullName());

            return userMapper.toDto(savedUser);

        } catch (DataIntegrityViolationException e) {

            throw new BadRequestException(
                    "Dữ liệu user không hợp lệ hoặc đã tồn tại"
            );

        } catch (Exception e) {
            throw new RuntimeException(
                    "Tạo user thất bại"
            );
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public UserDTO findById(Long id) {
        return userMapper.toDto(userRepository.findById(id).orElseThrow(
                ()-> new ResourceNotFoundException("Not Found User Id : " + id))
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public Boolean deleteById(Long id) {

        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Không tìm thấy tài khoản có ID: " + id
            );
        }

        if (residentRepository.existsByUserId(id)) {
            throw new IllegalStateException(
                    "Không thể xóa tài khoản vì đang liên kết với hồ sơ cư dân!"
            );
        }

        userRepository.deleteById(id);
        return true;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public UserDTO update(Long id, UserDTO userUpdate) {

        Users users = userRepository.findById(id).orElseThrow(
                ()-> new ResourceNotFoundException("Not Found User Id : " + id));

        if (userUpdate.getPassword() != null
                && !userUpdate.getPassword().isBlank()) {

            users.setPassword(
                    passwordEncoder.encode(
                            userUpdate.getPassword()
                    )
            );
        }
        if (userUpdate.getRoleId() != null) {
            Roles role = roleRepository.findById(userUpdate.getRoleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy role: " + userUpdate.getRoleId()));
            users.setRole(role);
        }

        userMapper.updateToUserEntity(users,userUpdate);
        return userMapper.toDto(userRepository.save(users));

    }

    @Override
    public void updatePwd(String username, ChangePasswordRequest pwd) {
        Users user = userRepository.findByUsername(username).orElseThrow(
                () -> new ResourceNotFoundException("Không tìm thấy tài khoản: " + username));

        if (pwd == null || pwd.getOldPassword() == null || pwd.getOldPassword().isBlank()
                || pwd.getNewPassword() == null || pwd.getNewPassword().isBlank()) {
            throw new com.utc.smartapartment.exception.BadRequestException(
                    "Mật khẩu cũ và mật khẩu mới không được để trống"
            );
        }

        if (pwd.getNewPassword().trim().length() < 6) {
            throw new com.utc.smartapartment.exception.BadRequestException(
                    "Mật khẩu mới phải có ít nhất 6 ký tự"
            );
        }

        boolean matches = passwordEncoder.matches(pwd.getOldPassword(), user.getPassword());
        if (!matches) {
            throw new com.utc.smartapartment.exception.BadRequestException(
                    "Mật khẩu hiện tại không chính xác"
            );
        }

        if (pwd.getOldPassword().equals(pwd.getNewPassword())) {
            throw new com.utc.smartapartment.exception.BadRequestException(
                    "Mật khẩu mới phải khác mật khẩu hiện tại"
            );
        }

        user.setPassword(passwordEncoder.encode(pwd.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    public UserDTO getMyProfile() {
        Users currentUser = getCurrentUser();
        UserDTO dto = userMapper.toDto(currentUser);
        dto.setPassword(null);
        return dto;
    }

    @Override
    public String findRole(UserDTO user) {
        roleRepository.findById(user.getRoleId());
        Optional<Roles> roles = roleRepository.findById(user.getRoleId());
        String name = roles
                .map(Roles::getName)
                .orElse(null);
        return name;
    }

    @Override
    public Users getCurrentUser() {
        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {

            throw new com.utc.smartapartment.exception.BadRequestException(
                    "Người dùng chưa đăng nhập"
            );
        }

        Jwt jwt = (Jwt) authentication.getPrincipal();

        Long userId = jwt.getClaim("userId");

        if (userId == null) {
            throw new com.utc.smartapartment.exception.BadRequestException(
                    "JWT không chứa userId"
            );
        }

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new com.utc.smartapartment.exception.BadRequestException(
                                "Không tìm thấy người dùng"
                        )
                );
    }
}
