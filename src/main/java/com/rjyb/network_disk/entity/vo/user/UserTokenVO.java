package com.rjyb.network_disk.entity.vo.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.Date;

/**
 * @author UG666
 * @date 2023/5/30 9:11
 * @description 用户带token信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserTokenVO {

    //用户id
    private Integer id;
    //昵称
    private String nickname;
    //电子邮箱
    private String email;
    //用户头像
    private String avatar;
    //创建时间
    private Date createTime;
    //更新时间
    private Date updateTime;
    //用户容量
    private Integer volume;
    //用户已使用容量
    private long usedVolume;

    private String token;
}
