package com.rjyb.network_disk.service.impl;

import com.github.yulichang.base.MPJBaseServiceImpl;
import com.rjyb.network_disk.dao.ShareDao;
import com.rjyb.network_disk.entity.sql.Share;
import com.rjyb.network_disk.service.ShareService;
import org.springframework.stereotype.Service;

/**
 * (Share)表服务实现类
 *
 * @author UG666
 * @since 2023-06-01 23:31:57
 */
@Service("shareService")
public class ShareServiceImpl extends MPJBaseServiceImpl<ShareDao, Share> implements ShareService {

}

