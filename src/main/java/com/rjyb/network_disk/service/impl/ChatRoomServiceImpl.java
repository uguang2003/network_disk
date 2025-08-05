package com.rjyb.network_disk.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rjyb.network_disk.dao.ChatRoomDao;
import com.rjyb.network_disk.entity.sql.ChatRoom;
import com.rjyb.network_disk.service.ChatRoomService;
import org.springframework.stereotype.Service;

/**
 * (ChatRoom)表服务实现类
 *
 * @author UG666
 * @since 2023-06-08 16:42:43
 */
@Service("chatRoomService")
public class ChatRoomServiceImpl extends ServiceImpl<ChatRoomDao, ChatRoom> implements ChatRoomService {

}

