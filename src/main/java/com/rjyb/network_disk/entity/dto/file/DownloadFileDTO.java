package com.rjyb.network_disk.entity.dto.file;

import lombok.Data;

/**
 * @author UG666
 * @date 2023/6/3 1:35
 * @description 文件下载DTO
 */
@Data
public class DownloadFileDTO {
    // 文件id集合
    private String fileIds;
}
