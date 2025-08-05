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
 * (FileType)表实体类
 *
 * @author UG666
 * @since 2023-06-03 15:56:53
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileType extends Model<FileType> implements Serializable {
    @TableId(type = IdType.AUTO)
    private Integer fileTypeId;
    //文件扩展名
    private String fileExtendName;
    //文件类型id
    private Integer fileType;

}

