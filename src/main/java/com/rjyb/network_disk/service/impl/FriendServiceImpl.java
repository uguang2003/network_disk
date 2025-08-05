package com.rjyb.network_disk.service.impl;

import com.github.yulichang.base.MPJBaseServiceImpl;
import com.rjyb.network_disk.dao.FriendDao;
import com.rjyb.network_disk.entity.sql.Friend;
import com.rjyb.network_disk.service.FriendService;
import org.springframework.stereotype.Service;

/**
 * (Friend)表服务实现类
 *
 * @author UG666
 * @since 2023-06-07 15:15:51
 */
@Service("friendService")
public class FriendServiceImpl extends MPJBaseServiceImpl<FriendDao, Friend> implements FriendService {

}

