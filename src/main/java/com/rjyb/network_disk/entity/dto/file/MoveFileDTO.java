package com.rjyb.network_disk.entity.dto.file;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
//移动文件DTO
public class MoveFileDTO {
    //文件集合ids
    @NotBlank(message = "文件集合ids不能为空")
    private String fileIds;
    //目标目录路径
    @NotBlank(message = "目标目录路径不能为空")
    private String targetFilePath;

}
