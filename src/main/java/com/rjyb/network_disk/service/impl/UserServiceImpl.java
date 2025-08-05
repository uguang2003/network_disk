package com.rjyb.network_disk.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.rjyb.network_disk.dao.UserDao;
import com.rjyb.network_disk.entity.dto.user.UserLoginDTO;
import com.rjyb.network_disk.entity.dto.user.UserPasswordDTO;
import com.rjyb.network_disk.entity.dto.user.UserRegisterDTO;
import com.rjyb.network_disk.entity.sql.User;
import com.rjyb.network_disk.entity.vo.user.UserTokenVO;
import com.rjyb.network_disk.service.FileService;
import com.rjyb.network_disk.service.UserService;
import com.rjyb.network_disk.utils.Ug666TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * (User)表服务实现类
 *
 * @author UG666
 * @since 2023-05-29 20:27:45
 */
@Service("userService")
public class UserServiceImpl extends MPJBaseServiceImpl<UserDao, User> implements UserService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private FileService fileService;
    public static final String fileAvatarPath = "/user/previewAvatar";

    @Override
    public boolean changePassword(UserPasswordDTO userPasswordDTO) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getId, userPasswordDTO.getId());
        wrapper.eq(User::getPassword, userPasswordDTO.getOldPassword());
        User user = this.getOne(wrapper);
        if(user != null){
            User newUser = new User();
            newUser.setId(user.getId());
            newUser.setPassword(userPasswordDTO.getNewPassword());
            return this.updateById(newUser);
        }
        return false;
    }

    @Override
    public UserTokenVO login(UserLoginDTO userLoginDTO) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, userLoginDTO.getEmail());
        wrapper.eq(User::getPassword, userLoginDTO.getPassword());
        User one = this.getOne(wrapper);
        if(one != null){
            String token = Ug666TokenUtils.createToken(one.getId(), one.getEmail());
            // 将token存入redis, 有效期为7天
            stringRedisTemplate.opsForValue().set("token:" + token, one.getId().toString(), 24 * 7, TimeUnit.HOURS);
            UserTokenVO userTokenVO = BeanUtil.copyProperties(one, UserTokenVO.class);
            Long userAllFileSize = fileService.getUserAllFileSize(one.getId());
            userTokenVO.setUsedVolume(userAllFileSize);
            userTokenVO.setToken(token);
            return userTokenVO;
        }

        return null;
    }

    @Override
    public boolean register(UserRegisterDTO userRegisterDTO) {
        User user = BeanUtil.copyProperties(userRegisterDTO, User.class);
        user.setNickname(userRegisterDTO.getEmail());
        user.setAvatar(fileAvatarPath + "/avatar.jpg");
        user.setVolume(1024 * 1024 * 2L);
        return this.save(user);
    }

    @Override
    public boolean checkEmail(String email) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        User one = this.getOne(wrapper);
        return one != null;
    }

}

