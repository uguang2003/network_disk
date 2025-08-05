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
 * (ChatRoom)表实体类
 *
 * @author UG666
 * @since 2023-06-08 16:42:43
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatRoom extends Model<ChatRoom> {
    @TableId(type = IdType.AUTO)
    //聊天室id
    private Integer roomId;
    //聊天室名字
    private String roomName;
    //创建时间
    private Date createTime;
    //聊天室创建者
    private Integer creatorId;

}

