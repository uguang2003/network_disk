package com.rjyb.network_disk.entity.sql;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import com.baomidou.mybatisplus.extension.activerecord.Model;

import java.io.Serializable;

/**
 * (ShareFile)表实体类
 *
 * @author UG666
 * @since 2023-06-01 23:32:12
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShareFile extends Model<ShareFile> implements Serializable {
    @TableId(type = IdType.AUTO)
    private Integer shareFileId;
    //批次号
    private String shareBatchNum;
    //文件共享路径
    private String shareFilePath;
    //文件id
    private Integer fileId;

}

