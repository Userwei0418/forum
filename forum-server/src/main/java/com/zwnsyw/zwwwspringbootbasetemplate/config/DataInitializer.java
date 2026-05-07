package com.zwnsyw.zwwwspringbootbasetemplate.config;

import com.zwnsyw.zwwwspringbootbasetemplate.mapper.UserMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.User;
import com.zwnsyw.zwwwspringbootbasetemplate.utils.PasswordUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final UserMapper userMapper;
    private final PasswordUtils passwordUtils;

    @EventListener(ApplicationReadyEvent.class)
    public void init() {
        initAdminUser();
    }

    private void initAdminUser() {
        // 查询或创建 admin 用户，密码重置为 12345678
        User admin = userMapper.selectByUserAccount("admin").orElse(null);
        if (admin == null) {
            admin = new User();
            admin.setUserAccount("admin");
            admin.setUserName("admin");
            admin.setUserGender("MALE");
            admin.setUserStatus("active");
        }
        String salt = passwordUtils.generateSalt();
        admin.setSalt(salt);
        admin.setUserPassword(passwordUtils.encrypt("12345678", salt));
        if (admin.getId() == null) {
            userMapper.insert(admin);
        } else {
            userMapper.updateById(admin);
        }
        log.info("Admin user ready: account=admin, password=12345678");
    }
}
