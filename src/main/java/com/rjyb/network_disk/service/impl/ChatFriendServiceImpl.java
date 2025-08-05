package com.rjyb.network_disk.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rjyb.network_disk.dao.ChatFriendDao;
import com.rjyb.network_disk.entity.sql.ChatFriend;
import com.rjyb.network_disk.service.ChatFriendService;
import org.springframework.stereotype.Service;

/**
 * (ChatFriend)表服务实现类
 *
 * @author UG666
 * @since 2023-06-08 20:11:55
 */
@Service("chatFriendService")
public class ChatFriendServiceImpl extends ServiceImpl<ChatFriendDao, ChatFriend> implements ChatFriendService {

}

