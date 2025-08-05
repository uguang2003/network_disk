package com.rjyb.network_disk.entity.sql;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import com.baomidou.mybatisplus.extension.activerecord.Model;

import java.io.Serializable;
import java.util.Date;

/**
 * (File)表实体类
 *
 * @author UG666
 * @since 2023-05-29 17:08:33
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("file")
public class FileBean extends Model<FileBean> implements Serializable {
    @TableId(type = IdType.AUTO)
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
    //是否已删除（0是未删除，1是已删除）
    private Integer isDelete;
    //文件删除时间
    private String deleteTime;
    //文件删除后路径
    private String deleteFilePath;
    //用户id,外键关联文件所属用户
    private Integer userId;

}

