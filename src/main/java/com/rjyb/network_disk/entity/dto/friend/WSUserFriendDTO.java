package com.rjyb.network_disk.entity.dto.friend;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Date;

/**
 * @author UG666
 * @date 2023/6/7 15:40
 * @description 聊天室DTO
 */
@Data
public class WSUserFriendDTO {
    //用户id
    private Integer id;
    //昵称
    private String nickname;
    //密码
    @Size(min = 3,max = 16,message = "密码长度必须为3到16")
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
    //主用户id
    private String userId;
    //聊天人id
    private Integer toUserId;
    //好友状态
    private Integer status;
}
