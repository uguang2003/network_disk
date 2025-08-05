package com.rjyb.network_disk.entity.dto.file;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
//解压缩文件DTO
public class UnzipFileDTO {
    //文件id
    @NotNull(message = "文件id不能为空")
    private String fileId;
    //解压目的文件目录
    @NotBlank(message = "目标目录路径不能为空")
    private String targetFilePath;
}
