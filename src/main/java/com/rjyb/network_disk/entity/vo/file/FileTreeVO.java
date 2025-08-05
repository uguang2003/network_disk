package com.rjyb.network_disk.entity.vo.file;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author UG666
 * @date 2023/6/3 9:29
 * @description 文件树VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileTreeVO {
    private Integer fileId;
    private String fileName;
    private Integer isDir;
    private String filePath;
    private List<FileTreeVO> filelist;
}
