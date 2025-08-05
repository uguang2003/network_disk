package com.rjyb.network_disk.entity.sql;


import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import com.baomidou.mybatisplus.extension.activerecord.Model;

import java.util.Date;

/**
 * (ChatFriend)表实体类
 *
 * @author UG666
 * @since 2023-06-08 20:11:55
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatFriend extends Model<ChatFriend> {
    @TableId(type = IdType.AUTO)
    //聊天记录id
    private Integer id;
    //发送者id
    private Integer senderId;
    //接收者id
    private Integer receiverId;
    //聊天内容
    private String content;
    //聊天时间
    private String createTime;

    public ChatFriend(Integer senderId, Integer receiverId, String content) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.content = content;
        this.createTime = DateUtil.now();
    }
}

