package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.Size;

/**
 * 用户分页查询 DTO（管理员）
 *
 * @author Zwww
 */
@Data
@Schema(description = "用户分页查询请求")
public class UserPageQueryDTO {

    @Schema(description = "当前页码", example = "1")
    @Min(value = 1, message = "页码最小为1")
    private Integer pageNum = 1;

    @Schema(description = "每页数量", example = "10")
    @Min(value = 1, message = "每页数量最小为1")
    private Integer pageSize = 10;

    @Schema(description = "用户账号（模糊搜索）")
    @Size(max = 32, message = "账号长度不能超过32")
    private String userAccount;

    @Schema(description = "用户名（模糊搜索）")
    @Size(max = 32, message = "用户名长度不能超过32")
    private String userName;

    @Schema(description = "用户状态：active-正常, disabled-禁用, locked-锁定")
    private String userStatus;

    @Schema(description = "手机号（模糊搜索）")
    private String userPhone;

    @Schema(description = "邮箱（模糊搜索）")
    private String userEmail;
}