package com.rjyb.network_disk.entity.sql;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import com.baomidou.mybatisplus.extension.activerecord.Model;

/**
 * (Friend)表实体类
 *
 * @author UG666
 * @since 2023-06-07 15:15:51
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Friend extends Model<Friend> {
    @TableId(type = IdType.AUTO)
    private Integer id;
    //主用户id
    private Integer userId;
    //聊天人id
    private Integer toUserId;
    //好友状态:0表示未确认，1表示已确认，2表示已拒绝
    private Integer status;

}

