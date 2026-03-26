package com.lovestory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lovestory.auth.AuthContext;
import com.lovestory.common.exception.BusinessException;
import com.lovestory.dto.AdminSecurityAlertConfigUpdateRequest;
import com.lovestory.entity.AdminSecurityAlertConfig;
import com.lovestory.entity.AdminUser;
import com.lovestory.mapper.AdminSecurityAlertConfigMapper;
import com.lovestory.mapper.AdminUserMapper;
import com.lovestory.service.AdminSecurityConfigService;
import com.lovestory.vo.AdminSecurityAlertConfigVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Set;

@Service
public class AdminSecurityConfigServiceImpl implements AdminSecurityConfigService {

    private static final String DEFAULT_MIN_RISK_LEVEL = "HIGH";
    private static final Set<String> VALID_RISK_LEVELS = Set.of("MEDIUM", "HIGH", "CRITICAL");

    private final AdminSecurityAlertConfigMapper adminSecurityAlertConfigMapper;
    private final AdminUserMapper adminUserMapper;

    public AdminSecurityConfigServiceImpl(AdminSecurityAlertConfigMapper adminSecurityAlertConfigMapper,
                                          AdminUserMapper adminUserMapper) {
        this.adminSecurityAlertConfigMapper = adminSecurityAlertConfigMapper;
        this.adminUserMapper = adminUserMapper;
    }

    @Override
    public AdminSecurityAlertConfigVO getSecurityAlertConfig() {
        AdminUser adminUser = loadCurrentAdmin();
        AdminSecurityAlertConfig config = adminSecurityAlertConfigMapper.selectOne(new LambdaQueryWrapper<AdminSecurityAlertConfig>()
                .eq(AdminSecurityAlertConfig::getAdminUserId, adminUser.getId())
                .last("limit 1"));
        if (config == null) {
            return new AdminSecurityAlertConfigVO(
                false,
                DEFAULT_MIN_RISK_LEVEL,
                false
            );
        }
        boolean alertEnabled = Boolean.TRUE.equals(config.getAlertEnabled());
        String minRiskLevel = normalizeRiskLevel(config.getMinRiskLevel());
        return new AdminSecurityAlertConfigVO(
            alertEnabled,
            minRiskLevel,
            true
        );
    }

    @Override
    public AdminSecurityAlertConfigVO updateSecurityAlertConfig(AdminSecurityAlertConfigUpdateRequest request) {
        AdminUser adminUser = loadCurrentAdmin();
        LocalDateTime now = LocalDateTime.now();
        String minRiskLevel = normalizeRiskLevel(request.getMinRiskLevel());

        AdminSecurityAlertConfig config = adminSecurityAlertConfigMapper.selectOne(new LambdaQueryWrapper<AdminSecurityAlertConfig>()
                .eq(AdminSecurityAlertConfig::getAdminUserId, adminUser.getId())
                .last("limit 1"));
        if (config == null) {
            config = new AdminSecurityAlertConfig();
            config.setAdminUserId(adminUser.getId());
            config.setCreatedAt(now);
        }

        config.setAlertEnabled(Boolean.TRUE.equals(request.getAlertEnabled()));
        config.setMinRiskLevel(minRiskLevel);
        config.setUpdatedAt(now);

        if (config.getId() == null) {
            adminSecurityAlertConfigMapper.insert(config);
        } else {
            adminSecurityAlertConfigMapper.updateById(config);
        }

        return new AdminSecurityAlertConfigVO(
                Boolean.TRUE.equals(config.getAlertEnabled()),
                config.getMinRiskLevel(),
            true
        );
    }

    private String normalizeRiskLevel(String riskLevel) {
        if (!StringUtils.hasText(riskLevel)) {
            return DEFAULT_MIN_RISK_LEVEL;
        }
        String normalized = riskLevel.trim().toUpperCase();
        if (!VALID_RISK_LEVELS.contains(normalized)) {
            throw new BusinessException(4036, "最低阈值级别仅支持 MEDIUM/HIGH/CRITICAL");
        }
        return normalized;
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
}
