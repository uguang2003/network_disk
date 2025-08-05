package com.rjyb.network_disk.entity.dto.friend;

import lombok.Data;

/**
 * @author UG666
 * @date 2023/6/9 15:47
 * @description 同意好友申请DTO
 */
@Data
public class AgreeFriendDTO {
    private Integer friendId;
    // 1:同意,2:拒绝
    private Integer status ;
}
