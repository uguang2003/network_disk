package com.rjyb.network_disk.entity.dto.file;

import jakarta.validation.constraints.NotNull;
import lombok.Data;



@Data
//重命名文件DTO
public class RenameFileDTO {
    //文件id
    @NotNull(message = "文件id不能为空")
    private String fileId;

    //重命名文件名
    @NotNull(message = "重命名的文件名不能为空")
    private String newFileName;
}
