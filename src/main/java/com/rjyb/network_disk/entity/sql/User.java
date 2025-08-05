package com.rjyb.network_disk.entity.sql;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import com.baomidou.mybatisplus.extension.activerecord.Model;

import java.io.Serializable;
import java.util.Date;

/**
 * (User)表实体类
 *
 * @author UG666
 * @since 2023-05-29 20:27:45
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class User extends Model<User> implements Serializable {
    @TableId(type = IdType.AUTO)
    //用户id
    private Integer id;
    //昵称
    private String nickname;
    //密码
    @Size(min = 3,max = 16,message = "密码长度必须为3到16")
    @NotEmpty
    private String password;
    //电子邮箱
    @NotEmpty
    private String email;
    //用户头像
    private String avatar;
    //创建时间
    private Date createTime;
    //更新时间
    private Date updateTime;
    //用户存储总空间
    private Long volume;

}

