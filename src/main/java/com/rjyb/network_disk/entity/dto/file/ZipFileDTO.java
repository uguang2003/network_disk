package com.rjyb.network_disk.entity.dto.file;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
//解压缩文件DTO
public class ZipFileDTO {
    //文件id集合
    @NotBlank(message = "文件集合ids不能为空")
    private String fileIds;
    //解压目的文件目录
    @NotBlank(message = "目标目录路径不能为空")
    private String targetFilePath;
    //压缩文件名
    @NotBlank(message = "压缩文件名不能为空")
    private String zipFileName;
}
