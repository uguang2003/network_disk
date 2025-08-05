package com.rjyb.network_disk.entity.dto.user;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



/**
 * @author UG666
 * @date 2023/5/29 22:56
 * @description 用户登录DTO对象
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserLoginDTO {

    private Integer id;
    //邮箱
    @NotEmpty
    private String email;
    //密码
    @Size(min = 3,max = 16,message = "密码长度必须为3到16")
    @NotEmpty
    private String password;

    @NotEmpty
    private String code;

    private String token;
}
