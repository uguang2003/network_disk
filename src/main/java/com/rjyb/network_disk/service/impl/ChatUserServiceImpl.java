package com.rjyb.network_disk.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rjyb.network_disk.dao.ChatUserDao;
import com.rjyb.network_disk.entity.sql.ChatUser;
import com.rjyb.network_disk.service.ChatUserService;
import org.springframework.stereotype.Service;

/**
 * (ChatUser)表服务实现类
 *
 * @author UG666
 * @since 2023-06-08 16:42:29
 */
@Service("chatUserService")
public class ChatUserServiceImpl extends ServiceImpl<ChatUserDao, ChatUser> implements ChatUserService {

}

