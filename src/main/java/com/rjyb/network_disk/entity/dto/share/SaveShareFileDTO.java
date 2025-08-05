package com.rjyb.network_disk.entity.dto.share;

import lombok.Data;

/**
 * @author UG666
 * @date 2023/6/2 23:24
 * @description 保存网盘文件DTO
 */
@Data
public class SaveShareFileDTO {
    //文件id集合
    private String fileIds;
    //批次号
    private String shareBatchNum;
    //验证码
    private String shareCode;
    //保存路径
    private String savePath;

}
