package com.rjyb.network_disk.entity.dto.file;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
//创建文件DTO
public class CreateFoldDTO {
    //文件名
    @NotBlank(message = "文件名不能为空")
    private String newFileName;
    //文件路径
    @NotBlank(message = "目标文件路径不能为空")
    private String targetFilePath;

}
