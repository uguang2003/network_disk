package com.rjyb.network_disk.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rjyb.network_disk.entity.sql.ChatUser;
import org.springframework.stereotype.Repository;

/**
 * (ChatUser)表数据库访问层
 *
 * @author UG666
 * @since 2023-06-08 16:42:29
 */
@Repository
public interface ChatUserDao extends BaseMapper<ChatUser> {


}

