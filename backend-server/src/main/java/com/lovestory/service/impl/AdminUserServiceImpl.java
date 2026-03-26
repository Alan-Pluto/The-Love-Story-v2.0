package com.lovestory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lovestory.auth.AuthContext;
import com.lovestory.common.exception.BusinessException;
import com.lovestory.common.response.PageResult;
import com.lovestory.dto.AdminSmtpConfigUpdateRequest;
import com.lovestory.dto.AdminUserCreateRequest;
import com.lovestory.dto.AdminUserUpdateRequest;
import com.lovestory.entity.AdminSmtpConfig;
import com.lovestory.entity.AdminUser;
import com.lovestory.mail.MailSendRequest;
import com.lovestory.mapper.AdminSmtpConfigMapper;
import com.lovestory.mapper.AdminUserMapper;
import com.lovestory.service.AdminUserService;
import com.lovestory.service.MailSenderService;
import com.lovestory.vo.AdminSmtpConfigVO;
import com.lovestory.vo.AdminUserStatsVO;
import com.lovestory.vo.AdminUserVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class AdminUserServiceImpl implements AdminUserService {

    private static final Logger log = LoggerFactory.getLogger(AdminUserServiceImpl.class);

    private static final int MAX_TOTAL_USERS = 3;
    private static final int MAX_COUPLE_USERS = 2;
    private static final long EMAIL_CODE_TTL_MINUTES = 10L;
    private static final String EMAIL_CODE_KEY_PREFIX = "admin:user:create:email:code:";
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AdminUserMapper adminUserMapper;
    private final AdminSmtpConfigMapper adminSmtpConfigMapper;
    private final MailSenderService mailSenderService;
    private final StringRedisTemplate redisTemplate;

    public AdminUserServiceImpl(AdminUserMapper adminUserMapper,
                                AdminSmtpConfigMapper adminSmtpConfigMapper,
                                MailSenderService mailSenderService,
                                StringRedisTemplate redisTemplate) {
        this.adminUserMapper = adminUserMapper;
        this.adminSmtpConfigMapper = adminSmtpConfigMapper;
        this.mailSenderService = mailSenderService;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public PageResult<AdminUserVO> pageUsers(long page, long pageSize, String keyword) {
        LambdaQueryWrapper<AdminUser> wrapper = new LambdaQueryWrapper<AdminUser>()
                .orderByDesc(AdminUser::getIsAdmin)
                .orderByAsc(AdminUser::getId);

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(AdminUser::getUsername, keyword.trim())
                    .or().like(AdminUser::getEmail, keyword.trim()));
        }

        Page<AdminUser> userPage = adminUserMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<AdminUserVO> records = userPage.getRecords() == null
                ? Collections.emptyList()
                : userPage.getRecords().stream().map(this::toVO).collect(Collectors.toList());

        return new PageResult<>(userPage.getTotal(), userPage.getCurrent(), userPage.getSize(), records);
    }

    @Override
    public void createUser(AdminUserCreateRequest request) {
        String username = request.getUsername() == null ? "" : request.getUsername().trim();
        String password = request.getPassword() == null ? "" : request.getPassword().trim();

        if (!StringUtils.hasText(username)) {
            throw new BusinessException(4002, "用户名不能为空");
        }
        if (!StringUtils.hasText(password)) {
            throw new BusinessException(4004, "密码不能为空");
        }
        String email = request.getEmail() == null ? "" : request.getEmail().trim().toLowerCase();
        if (!StringUtils.hasText(email)) {
            throw new BusinessException(4016, "邮箱不能为空");
        }
        validateEmailCode(email, request.getVerifyCode());
        if (password.length() < 6) {
            throw new BusinessException(4005, "密码长度不能小于6位");
        }

        long totalUsers = adminUserMapper.selectCount(new LambdaQueryWrapper<AdminUser>());
        if (totalUsers >= MAX_TOTAL_USERS) {
            throw new BusinessException(4007, "最多仅可保留管理员+2个情侣账号");
        }

        ensureUsernameUnique(username, null);
        ensureEmailUnique(email, null);

        LocalDateTime now = LocalDateTime.now();
        AdminUser user = new AdminUser();
        user.setUsername(username);
        user.setPassword(md5(password));
        user.setEmail(email);
        user.setIsAdmin(false);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        adminUserMapper.insert(user);
        redisTemplate.delete(emailCodeKey(email));
    }

    @Override
    public void updateUser(Long id, AdminUserUpdateRequest request) {
        AdminUser existing = adminUserMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(4046, "用户不存在");
        }
        if (Boolean.TRUE.equals(existing.getIsAdmin())) {
            throw new BusinessException(4008, "管理员账号不可在用户管理中编辑");
        }

        String username = request.getUsername() == null ? "" : request.getUsername().trim();
        String password = request.getPassword() == null ? "" : request.getPassword().trim();
        String email = request.getEmail() == null ? "" : request.getEmail().trim().toLowerCase();

        if (!StringUtils.hasText(username)) {
            throw new BusinessException(4002, "用户名不能为空");
        }

        ensureUsernameUnique(username, id);
        if (StringUtils.hasText(email)) {
            ensureEmailUnique(email, id);
            existing.setEmail(email);
        }

        existing.setUsername(username);
        if (StringUtils.hasText(password)) {
            if (password.length() < 6) {
                throw new BusinessException(4005, "密码长度不能小于6位");
            }
            existing.setPassword(md5(password));
        }
        existing.setUpdatedAt(LocalDateTime.now());
        adminUserMapper.updateById(existing);
    }

    @Override
    public void deleteUser(Long id) {
        AdminUser existing = adminUserMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(4046, "用户不存在");
        }
        if (Boolean.TRUE.equals(existing.getIsAdmin())) {
            throw new BusinessException(4009, "管理员账号不可删除");
        }
        adminUserMapper.deleteById(id);
    }

    @Override
    public AdminUserStatsVO getUserStats() {
        long totalUsers = adminUserMapper.selectCount(new LambdaQueryWrapper<AdminUser>());
        long coupleUsers = adminUserMapper.selectCount(new LambdaQueryWrapper<AdminUser>()
                .eq(AdminUser::getIsAdmin, false));
        AdminUser adminUser = loadCurrentAdmin();
        boolean adminEmailConfigured = StringUtils.hasText(adminUser.getEmail());
        return new AdminUserStatsVO(totalUsers, coupleUsers, MAX_COUPLE_USERS, coupleUsers < MAX_COUPLE_USERS, adminEmailConfigured);
    }

    @Override
    public void sendCreateUserEmailCode(String targetEmail) {
        String email = targetEmail == null ? "" : targetEmail.trim().toLowerCase();
        if (!StringUtils.hasText(email)) {
            throw new BusinessException(4017, "目标邮箱不能为空");
        }

        AdminUser adminUser = loadCurrentAdmin();
        AdminSmtpConfig smtpConfig = loadAdminSmtpConfig(adminUser.getId());

        String code = randomCode();
        MailSendRequest mailRequest = new MailSendRequest();
        mailRequest.setSmtpHost(smtpConfig.getSmtpHost());
        mailRequest.setSmtpPort(smtpConfig.getSmtpPort());
        mailRequest.setSmtpUsername(smtpConfig.getSmtpUsername());
        mailRequest.setSmtpPassword(smtpConfig.getSmtpPassword());
        mailRequest.setSmtpSslEnable(Boolean.TRUE.equals(smtpConfig.getSmtpSslEnable()));
        mailRequest.setSmtpStarttlsEnable(Boolean.TRUE.equals(smtpConfig.getSmtpStarttlsEnable()));
        mailRequest.setFrom(resolveFromAddress(smtpConfig));
        mailRequest.setTo(new String[]{email});
        mailRequest.setSubject("Love Story 用户邮箱验证码");
        mailRequest.setText("您的邮箱验证码为: " + code + "，有效期" + EMAIL_CODE_TTL_MINUTES + "分钟。");

        try {
            log.info("send email verification code start: adminId={}, targetEmail={}, smtpHost={}, smtpPort={}, smtpUser={}, from={}, ssl={}, starttls={}",
                    adminUser.getId(),
                    maskEmail(email),
                    smtpConfig.getSmtpHost(),
                    smtpConfig.getSmtpPort(),
                    maskEmail(smtpConfig.getSmtpUsername()),
                    maskEmail(mailRequest.getFrom()),
                    mailRequest.getSmtpSslEnable(),
                    mailRequest.getSmtpStarttlsEnable());
            mailSenderService.sendPlain(mailRequest);
            redisTemplate.opsForValue().set(emailCodeKey(email), code, EMAIL_CODE_TTL_MINUTES, TimeUnit.MINUTES);
            log.info("send email verification code success: adminId={}, targetEmail={}", adminUser.getId(), maskEmail(email));
            } catch (BusinessException ex) {
                log.error("send email verification code failed: adminId={}, targetEmail={}, smtpHost={}, smtpPort={}, smtpUser={}, from={}, ssl={}, starttls={}, errorCode={}, errorMessage={}",
                    adminUser.getId(),
                    maskEmail(email),
                    smtpConfig.getSmtpHost(),
                    smtpConfig.getSmtpPort(),
                    maskEmail(smtpConfig.getSmtpUsername()),
                    maskEmail(mailRequest.getFrom()),
                    mailRequest.getSmtpSslEnable(),
                    mailRequest.getSmtpStarttlsEnable(),
                    ex.getCode(),
                    ex.getMessage(),
                    ex);
                throw ex;
        } catch (Exception ex) {
            log.error("send email verification code failed: adminId={}, targetEmail={}, smtpHost={}, smtpPort={}, smtpUser={}, from={}, ssl={}, starttls={}, errorClass={}, rootCause={}",
                    adminUser.getId(),
                    maskEmail(email),
                    smtpConfig.getSmtpHost(),
                    smtpConfig.getSmtpPort(),
                    maskEmail(smtpConfig.getSmtpUsername()),
                    maskEmail(mailRequest.getFrom()),
                    mailRequest.getSmtpSslEnable(),
                    mailRequest.getSmtpStarttlsEnable(),
                    ex.getClass().getName(),
                    resolveRootCauseMessage(ex),
                    ex);
            throw new BusinessException(4024, "邮箱验证码发送失败，请检查SMTP账号、授权码及加密配置");
        }
    }

    @Override
    public AdminSmtpConfigVO getAdminSmtpConfig() {
        AdminUser adminUser = loadCurrentAdmin();
        AdminSmtpConfig config = adminSmtpConfigMapper.selectOne(new LambdaQueryWrapper<AdminSmtpConfig>()
                .eq(AdminSmtpConfig::getAdminUserId, adminUser.getId())
                .last("limit 1"));

        if (config == null) {
            return new AdminSmtpConfigVO(
                    adminUser.getEmail(),
                    "",
                    465,
                    "",
                    "",
                    true,
                    false,
                    false
            );
        }

        return new AdminSmtpConfigVO(
                config.getAdminEmail(),
                config.getSmtpHost(),
                config.getSmtpPort(),
                config.getSmtpUsername(),
                "",
                Boolean.TRUE.equals(config.getSmtpSslEnable()),
                Boolean.TRUE.equals(config.getSmtpStarttlsEnable()),
                true
        );
    }

    @Override
    public AdminSmtpConfigVO updateAdminSmtpConfig(AdminSmtpConfigUpdateRequest request) {
        AdminUser adminUser = loadCurrentAdmin();
        LocalDateTime now = LocalDateTime.now();

        String adminEmail = request.getAdminEmail().trim().toLowerCase();
        ensureEmailUnique(adminEmail, adminUser.getId());

        adminUser.setEmail(adminEmail);
        adminUser.setUpdatedAt(now);
        adminUserMapper.updateById(adminUser);

        AdminSmtpConfig config = adminSmtpConfigMapper.selectOne(new LambdaQueryWrapper<AdminSmtpConfig>()
                .eq(AdminSmtpConfig::getAdminUserId, adminUser.getId())
                .last("limit 1"));
        if (config == null) {
            config = new AdminSmtpConfig();
            config.setAdminUserId(adminUser.getId());
            config.setCreatedAt(now);
        }

        config.setAdminEmail(adminEmail);
        config.setSmtpHost(request.getSmtpHost().trim());
        config.setSmtpPort(request.getSmtpPort());
        config.setSmtpUsername(request.getSmtpUsername().trim());
        config.setSmtpPassword(request.getSmtpPassword());
        config.setSmtpSslEnable(Boolean.TRUE.equals(request.getSmtpSslEnable()));
        config.setSmtpStarttlsEnable(Boolean.TRUE.equals(request.getSmtpStarttlsEnable()));
        config.setUpdatedAt(now);

        if (config.getId() == null) {
            adminSmtpConfigMapper.insert(config);
        } else {
            adminSmtpConfigMapper.updateById(config);
        }

        return new AdminSmtpConfigVO(
                config.getAdminEmail(),
                config.getSmtpHost(),
                config.getSmtpPort(),
                config.getSmtpUsername(),
                "",
                config.getSmtpSslEnable(),
                config.getSmtpStarttlsEnable(),
                true
        );
    }

    private void ensureUsernameUnique(String username, Long excludeId) {
        LambdaQueryWrapper<AdminUser> wrapper = new LambdaQueryWrapper<AdminUser>()
                .eq(AdminUser::getUsername, username)
                .last("limit 1");
        if (excludeId != null) {
            wrapper.ne(AdminUser::getId, excludeId);
        }
        AdminUser duplicated = adminUserMapper.selectOne(wrapper);
        if (duplicated != null) {
            throw new BusinessException(4003, "用户名已存在");
        }
    }

    private AdminUserVO toVO(AdminUser user) {
        return new AdminUserVO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                Boolean.TRUE.equals(user.getIsAdmin()),
                formatTime(user.getCreatedAt()),
                formatTime(user.getUpdatedAt())
        );
    }

    private String formatTime(LocalDateTime time) {
        return time == null ? "" : time.format(TIME_FORMATTER);
    }

    private String md5(String raw) {
        return DigestUtils.md5DigestAsHex(raw.getBytes());
    }

    private void ensureEmailUnique(String email, Long excludeId) {
        if (!StringUtils.hasText(email)) {
            return;
        }
        LambdaQueryWrapper<AdminUser> wrapper = new LambdaQueryWrapper<AdminUser>()
                .eq(AdminUser::getEmail, email)
                .last("limit 1");
        if (excludeId != null) {
            wrapper.ne(AdminUser::getId, excludeId);
        }
        AdminUser duplicated = adminUserMapper.selectOne(wrapper);
        if (duplicated != null) {
            throw new BusinessException(4018, "邮箱已被使用");
        }
    }

    private void validateEmailCode(String email, String code) {
        String verifyCode = code == null ? "" : code.trim();
        if (!StringUtils.hasText(verifyCode)) {
            throw new BusinessException(4019, "邮箱验证码不能为空");
        }
        String cachedCode = redisTemplate.opsForValue().get(emailCodeKey(email));
        if (!StringUtils.hasText(cachedCode) || !verifyCode.equals(cachedCode)) {
            throw new BusinessException(4020, "邮箱验证码错误或已过期");
        }
    }

    private String emailCodeKey(String email) {
        return EMAIL_CODE_KEY_PREFIX + email.trim().toLowerCase();
    }

    private String randomCode() {
        int value = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return String.valueOf(value);
    }

    private AdminUser loadCurrentAdmin() {
        Long userId = AuthContext.getUserId();
        if (userId == null) {
            throw new BusinessException(4010, "未登录或登录已失效");
        }
        AdminUser adminUser = adminUserMapper.selectById(userId);
        if (adminUser == null || !Boolean.TRUE.equals(adminUser.getIsAdmin())) {
            throw new BusinessException(4021, "仅管理员可执行该操作");
        }
        return adminUser;
    }

    private AdminSmtpConfig loadAdminSmtpConfig(Long adminUserId) {
        AdminSmtpConfig config = adminSmtpConfigMapper.selectOne(new LambdaQueryWrapper<AdminSmtpConfig>()
                .eq(AdminSmtpConfig::getAdminUserId, adminUserId)
                .last("limit 1"));
        if (config == null) {
            throw new BusinessException(4022, "请先在用户管理中完成管理员邮箱SMTP配置");
        }
        if (!StringUtils.hasText(config.getAdminEmail())
                || !StringUtils.hasText(config.getSmtpHost())
                || config.getSmtpPort() == null
                || !StringUtils.hasText(config.getSmtpUsername())
                || !StringUtils.hasText(config.getSmtpPassword())) {
            throw new BusinessException(4023, "管理员SMTP配置不完整");
        }
        return config;
    }

    private String resolveFromAddress(AdminSmtpConfig config) {
        if (StringUtils.hasText(config.getSmtpUsername()) && config.getSmtpUsername().contains("@")) {
            return config.getSmtpUsername().trim();
        }
        return config.getAdminEmail();
    }

    private String maskEmail(String email) {
        if (!StringUtils.hasText(email)) {
            return "";
        }
        String value = email.trim();
        int at = value.indexOf('@');
        if (at <= 1) {
            return "***";
        }
        return value.substring(0, 1) + "***" + value.substring(at - 1);
    }

    private String resolveRootCauseMessage(Throwable throwable) {
        Throwable root = throwable;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        return root.getClass().getName() + ": " + root.getMessage();
    }
}
