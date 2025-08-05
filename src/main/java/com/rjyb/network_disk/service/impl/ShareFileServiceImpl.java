package com.rjyb.network_disk.service.impl;

import com.github.yulichang.base.MPJBaseServiceImpl;
import com.rjyb.network_disk.dao.ShareFileDao;
import com.rjyb.network_disk.entity.sql.ShareFile;
import com.rjyb.network_disk.service.ShareFileService;
import org.springframework.stereotype.Service;

/**
 * (ShareFile)表服务实现类
 *
 * @author UG666
 * @since 2023-06-01 23:32:12
 */
@Service("shareFileService")
public class ShareFileServiceImpl extends MPJBaseServiceImpl<ShareFileDao, ShareFile> implements ShareFileService {

}

