package com.rjyb.network_disk.entity.vo.share;

import lombok.Data;

import java.util.Date;

/**
 * @author UG666
 * @date 2023/6/2 15:35
 * @description 共享文件列表VO
 */
@Data
public class ShareFileListVO {
    //会议材料id，自增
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

    //批次号
    private String shareBatchNum;
    //文件共享路径
    private String shareFilePath;
    //文件id
    private Integer shareFileId;
}
