package com.rjyb.network_disk.entity.dto.file;

import lombok.Data;

/**
 * @author UG666
 * @date 2023/6/2 20:27
 * @description 获取回收站文件列表DTO
 */
@Data
public class GetRecycleBinFileDTO {
    //文件路径
    private String targetPath;
    //搜索内容
    private String search;
}
