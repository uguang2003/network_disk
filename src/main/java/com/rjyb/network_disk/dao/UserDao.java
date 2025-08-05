package com.rjyb.network_disk.dao;

import com.github.yulichang.base.MPJBaseMapper;
import com.rjyb.network_disk.entity.sql.User;
import org.springframework.stereotype.Repository;

/**
 * (User)表数据库访问层
 *
 * @author UG666
 * @since 2023-05-29 20:27:45
 */
@Repository
public interface UserDao extends MPJBaseMapper<User> {


}

