package com.rjyb.network_disk.entity.dto.share;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * @author UG666
 * @date 2023/6/1 23:38
 * @description 共享文件DTO
 */
@Data
public class ShareFileDTO {
    //文件ids
    private String fileIds;
    //分享结束时间
    @NotEmpty(message = "分享结束时间不能为空")
    private String endTime;
}
