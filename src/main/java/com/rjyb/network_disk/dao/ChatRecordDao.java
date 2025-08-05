package com.rjyb.network_disk.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rjyb.network_disk.entity.sql.ChatRecord;
import org.springframework.stereotype.Repository;

/**
 * (ChatRecord)表数据库访问层
 *
 * @author UG666
 * @since 2023-06-08 16:42:55
 */
@Repository
public interface ChatRecordDao extends BaseMapper<ChatRecord> {


}

