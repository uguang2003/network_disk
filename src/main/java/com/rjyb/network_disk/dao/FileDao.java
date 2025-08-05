package com.rjyb.network_disk.dao;

import com.github.yulichang.base.MPJBaseMapper;
import com.rjyb.network_disk.entity.sql.FileBean;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * (File)表数据库访问层
 *
 * @author UG666
 * @since 2023-05-29 17:08:33
 */
@Repository
public interface FileDao extends MPJBaseMapper<FileBean> {
    List<FileBean> selectUserFileByLikeRightFilePath(@Param("filePath") String filePath, @Param("userId") Integer userId);

}

