package com.rjyb.network_disk.entity.sql;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import com.baomidou.mybatisplus.extension.activerecord.Model;

/**
 * (ChatUser)表实体类
 *
 * @author UG666
 * @since 2023-06-08 16:42:29
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatUser extends Model<ChatUser> {
    @TableId(type = IdType.AUTO)
    //聊天室人员们id
    private Integer chatRoomUserId;
    //聊天室id
    private Integer roomId;
    //在聊天室的人的id
    private Integer userId;

}

