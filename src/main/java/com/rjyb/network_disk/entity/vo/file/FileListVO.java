package com.rjyb.network_disk.entity.vo.file;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author UG666
 * @date 2023/5/30 15:06
 * @description 文件列表的信息VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileListVO {
    //文件id，自增
    private Integer fileId;
    //md5唯一标识
    private String identifier;
    //后缀名
    private String fileSuffix;
    //文件原始名称
    private String fileName;
    //文件大小(KB)
    private Long fileSize;
    //文件对外访问地址
    private String fileUrl;
    //文件路径
    private String filePath;
    //是否为目录（0：不是，1：是）
    private Integer isDir;
    //创建时间，自动获取
    private Date createTime;
    //更新时间，自动更新
    private Date updateTime;
    //文件上传时间
    private String uploadTime;
    //用户id,外键关联文件所属用户
    private Integer userId;
}
