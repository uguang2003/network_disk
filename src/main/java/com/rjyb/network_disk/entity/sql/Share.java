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
 * (Share)表实体类
 *
 * @author UG666
 * @since 2023-06-01 23:31:57
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Share extends Model<Share> implements Serializable {
    @TableId(type = IdType.AUTO)
    //共享文件id
    private Integer shareId;
    //共享状态(0：共享中1：已失效2：已撤销)
    private Integer status;
    //共享验证码
    private String shareCode;
    //共享结束时间
    private String endTime;
    //共享开始时间
    private String shareTime;
    //共享批次号
    private String shareBatchNum;
    //共享文件的用户id
    private Integer userId;

}

