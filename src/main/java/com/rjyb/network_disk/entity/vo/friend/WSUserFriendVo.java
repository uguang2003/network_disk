package com.rjyb.network_disk.entity.vo.friend;

import lombok.Data;

/**
 * @author UG666
 * @date 2023/6/7 16:41
 * @description 聊天室VO
 */
@Data
public class WSUserFriendVo {
    //用户id
    private Integer id;
    //昵称
    private String nickname;
    //电子邮箱
    private String email;
    //用户头像
    private String avatar;
    //用户存储总空间
    private Long volume;
    //主用户id
    private String userId;
    //聊天人id
    private Integer toUserId;
}
