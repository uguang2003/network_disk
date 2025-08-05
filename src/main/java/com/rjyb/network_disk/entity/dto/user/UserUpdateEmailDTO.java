package com.rjyb.network_disk.entity.dto.user;

import lombok.Data;

/**
 * @author UG666
 * @date 2023/6/3 15:19
 * @description 修改邮箱DTO
 */
@Data
public class UserUpdateEmailDTO {
    private String email;
    private String updateEmailCode;
}
