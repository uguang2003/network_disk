package com.rjyb.network_disk.entity.dto.file;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
//删除文件DTO
public class DeleteFileDTO {
    //文件id
    @NotBlank(message = "文件集合ids不能为空")
    private String fileIds;

}
