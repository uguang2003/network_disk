package com.rjyb.network_disk.entity.vo.share;

import lombok.Data;

/**
 * @author UG666
 * @date 2023/6/14 21:07
 * @description 自己的共享文件VO
 */
@Data
public class ShareFileMyListVO {
    //批次号
    private String shareBatchNum;
    //验证码
    private String shareCode;
}
