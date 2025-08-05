package com.rjyb.network_disk.entity.sql;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import com.baomidou.mybatisplus.extension.activerecord.Model;

import java.util.Date;

/**
 * (ChatRecord)表实体类
 *
 * @author UG666
 * @since 2023-06-08 16:42:55
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatRecord extends Model<ChatRecord> {
    @TableId(type = IdType.AUTO)
    //记录id
    private Integer recordId;
    //聊天室id
    private Integer roomId;
    //用户id
    private Integer userId;
    //聊天时间
    private Date chatTime;
    //聊天内容
    private String chatContent;

}

