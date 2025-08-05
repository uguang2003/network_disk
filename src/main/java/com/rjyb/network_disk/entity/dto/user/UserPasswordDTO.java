package com.rjyb.network_disk.entity.dto.user;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author UG666
 * @date 2023/5/29 22:30
 * @description 用户修改密码DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserPasswordDTO {
    private Integer id;
    private String email;
    //旧密码
    @Size(min = 3,max = 16,message = "密码长度必须为3到16")
    @NotEmpty
    private String oldPassword;
    //新密码
    @Size(min = 3,max = 16,message = "密码长度必须为3到16")
    @NotEmpty
    private String newPassword;
    @NotEmpty
    private String passwordCode;
}
