package com.rjyb.network_disk.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.github.yulichang.base.MPJBaseMapper;
import com.rjyb.network_disk.entity.sql.FileType;
import org.springframework.stereotype.Repository;

/**
 * (FileType)表数据库访问层
 *
 * @author UG666
 * @since 2023-06-03 15:56:53
 */
@Repository
public interface FileTypeDao extends MPJBaseMapper<FileType> {


}

