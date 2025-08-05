package com.rjyb.network_disk.entity.dto.file;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @author UG666
 * @date 2023/6/1 22:57
 * @description 获取文件列表DTO
 */
@Data
public class GetListFileDTO {
    //文件路径
    @NotBlank(message = "文件路径不能为空")
    private String filePath;
    //搜索内容
    private String search;
    //文件类型
    private Integer fileType;
    //第几页
    private Integer pageNum;
    //每页大小
    private Integer pageSize;
}
