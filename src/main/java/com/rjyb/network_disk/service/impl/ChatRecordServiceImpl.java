package com.rjyb.network_disk.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rjyb.network_disk.dao.ChatRecordDao;
import com.rjyb.network_disk.entity.sql.ChatRecord;
import com.rjyb.network_disk.service.ChatRecordService;
import org.springframework.stereotype.Service;

/**
 * (ChatRecord)表服务实现类
 *
 * @author UG666
 * @since 2023-06-08 16:42:55
 */
@Service("chatRecordService")
public class ChatRecordServiceImpl extends ServiceImpl<ChatRecordDao, ChatRecord> implements ChatRecordService {

}

