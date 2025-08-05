package com.rjyb.network_disk.service.impl;

import com.github.yulichang.base.MPJBaseServiceImpl;
import com.rjyb.network_disk.dao.FileTypeDao;
import com.rjyb.network_disk.entity.sql.FileType;
import com.rjyb.network_disk.service.FileTypeService;
import org.springframework.stereotype.Service;

/**
 * (FileType)表服务实现类
 *
 * @author UG666
 * @since 2023-06-03 15:56:53
 */
@Service("fileTypeService")
public class FileTypeServiceImpl extends MPJBaseServiceImpl<FileTypeDao, FileType> implements FileTypeService {

}

