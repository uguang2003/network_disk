package com.rjyb.network_disk.service;

import com.github.yulichang.base.MPJBaseService;
import com.rjyb.network_disk.entity.dto.user.UserLoginDTO;
import com.rjyb.network_disk.entity.dto.user.UserPasswordDTO;
import com.rjyb.network_disk.entity.dto.user.UserRegisterDTO;
import com.rjyb.network_disk.entity.sql.User;
import com.rjyb.network_disk.entity.vo.user.UserTokenVO;

/**
 * (User)表服务接口
 *
 * @author UG666
 * @since 2023-05-29 20:27:45
 */
public interface UserService extends MPJBaseService<User> {

    boolean changePassword(UserPasswordDTO userPasswordDTO);

    UserTokenVO login(UserLoginDTO userLoginDTO);

    boolean register(UserRegisterDTO userRegisterDTO);

    boolean checkEmail(String email);

}

