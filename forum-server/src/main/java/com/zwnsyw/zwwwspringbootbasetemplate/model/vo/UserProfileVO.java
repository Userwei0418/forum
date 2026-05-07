package com.zwnsyw.zwwwspringbootbasetemplate.model.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class UserProfileVO {
    private Long id;
    private String userName;
    private String userAvatar;
    private String userProfile;
    private String userGender;
    private List<String> roles;
    private Integer postCount;
    private Integer commentCount;
    private Integer likeReceivedCount;
    private LocalDateTime createTime;
}
