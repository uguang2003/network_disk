package com.rjyb.network_disk.entity.dto.user;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author UG666
 * @date 2023/5/30 13:11
 * @description 用户注册DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRegisterDTO {
    //用户id
    private Integer id;
    //电子邮箱
    @NotEmpty
    private String email;
    //密码
    @Size(min = 3,max = 16,message = "密码长度必须为3到16")
    @NotEmpty
    private String password;
    //注册验证码
    @NotEmpty
    private String registerCode;
}
