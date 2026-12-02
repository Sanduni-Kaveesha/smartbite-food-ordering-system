package com.smartbite.admin.service;

import com.smartbite.admin.entity.SystemSetting;
import com.smartbite.admin.repository.SystemSettingRepository;
import com.smartbite.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminSettingsService {

    private final SystemSettingRepository settingRepository;

    public AdminSettingsService(SystemSettingRepository settingRepository) {
        this.settingRepository = settingRepository;
    }

    public List<SystemSetting> getAllSettings() {
        return settingRepository.findAll();
    }

    public String getSettingValue(String key, String defaultValue) {
        return settingRepository.findBySettingKey(key)
                .map(SystemSetting::getSettingValue)
                .orElse(defaultValue);
    }

    @Transactional
    public SystemSetting updateSetting(String key, String value) {
        SystemSetting setting = settingRepository.findBySettingKey(key)
                .orElse(new SystemSetting(key, value, null));
        setting.setSettingValue(value);
        setting.setUpdatedAt(LocalDateTime.now());
        return settingRepository.save(setting);
    }
}
