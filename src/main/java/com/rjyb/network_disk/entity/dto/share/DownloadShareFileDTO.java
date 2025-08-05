package com.rjyb.network_disk.entity.dto.share;

import lombok.Data;

/**
 * @author UG666
 * @date 2023/6/3 11:32
 * @description 打包下载分享文件DTO
 */
@Data
public class DownloadShareFileDTO {
    //文件id集合
    private String fileIds;
    //批次号
    private String shareBatchNum;
    //验证码
    private String shareCode;
}
