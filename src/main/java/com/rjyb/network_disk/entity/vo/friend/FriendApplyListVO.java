package com.rjyb.network_disk.entity.vo.friend;

import lombok.Data;

/**
 * @author UG666
 * @date 2023/6/12 15:47
 * @description 好友申请列表VO
 */
@Data
public class FriendApplyListVO {
    // 申请人id
    private Integer userId;
    // 申请人昵称
    private String nickname;
    // 是否同意
    private Integer status;
}
