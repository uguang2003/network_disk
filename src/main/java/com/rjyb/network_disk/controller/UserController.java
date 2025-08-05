package com.rjyb.network_disk.controller;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.rjyb.network_disk.aspect.RequestLimit;
import com.rjyb.network_disk.config.hander.NonStaticResourceHttpRequestHandler;
import com.rjyb.network_disk.config.interceptor.CurrentUser;
import com.rjyb.network_disk.entity.dto.user.*;
import com.rjyb.network_disk.entity.result.ApiController;
import com.rjyb.network_disk.entity.result.Result;
import com.rjyb.network_disk.entity.sql.User;
import com.rjyb.network_disk.entity.vo.user.UserInfoVO;
import com.rjyb.network_disk.entity.vo.user.UserTokenVO;
import com.rjyb.network_disk.service.FileService;
import com.rjyb.network_disk.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * (User)表控制层
 *
 * @author UG666
 * @since 2023-05-29 20:27:45
 */
@RestController
@RequestMapping("user")
@Validated
@Valid
public class UserController extends ApiController {
    /**
     * 服务对象
     */
    @Resource
    private UserService userService;
    @Resource
    private FileService fileService;
    // 引入邮件接口
    @Resource
    private JavaMailSender mailSender;
    // 引入redis模板
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    //	获得发件人信息
    @Value("${spring.mail.username}")
    private String from;

    @Value("${file.upload.avatar}")
    private String fileUploadAvatarPath;
    public static final String fileAvatarPath = "/user/previewAvatar";
    @Resource
    private NonStaticResourceHttpRequestHandler nonStaticResourceHttpRequestHandler;
    /**
     * 登录时验证码
     * @return 结果对象
     */
    @GetMapping("/getLoginCode")
    public Result<Map<String, Object>> getCode(HttpServletRequest request) {
        //使用hutool插件定义图形验证码的长和宽,验证码个数，干扰线条数
        LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(75, 35,4,50);
        String imageBase64 = lineCaptcha.getImageBase64();
        //把验证码存到redis
        stringRedisTemplate.opsForValue().set(getCaptchaKey(request), lineCaptcha.getCode(), 5, TimeUnit.MINUTES);
        System.out.println("验证码：" + lineCaptcha.getCode());

        Map<String, Object> data = new HashMap<>();
        data.put("imageBase64", "data:image/jpg;base64," + imageBase64);
        return Result.success(data);
    }

    /**
     * 登录
     * @param userLoginDTO 登录信息
     * @return 结果对象
     */
    @PostMapping("login")
    public Result<UserTokenVO> login(@RequestBody @Validated UserLoginDTO userLoginDTO, HttpServletRequest request) {
        //获取redis中的验证码
        String code = stringRedisTemplate.opsForValue().get(getCaptchaKey(request));
        //判断验证码是否正确
        if(code == null){
            return Result.error(4199, "验证码已过期");
        }
        if (!code.equals(userLoginDTO.getCode())) {
            return Result.error(4011, "验证码不正确");
        }
        //调用登录业务
        UserTokenVO login = this.userService.login(userLoginDTO);
        if(login != null){
            return Result.success(login);
        }
        return Result.error(4002, "账号或密码错误");
    }

    /**
     * 获取修改密码验证码
     * @return 结果对象
     */
    @GetMapping("/getPasswordCode")
    @RequestLimit
    public Result<String> getPasswordCode(@CurrentUser User user) {
        //生成6位随机数
        String passwordCode = RandomUtil.randomNumbers(6);
        SimpleMailMessage message = new SimpleMailMessage();
        //邮件发送人
        message.setFrom(from);
        //邮件接收者
        message.setTo(user.getEmail());
        //邮件主题
        message.setSubject("您本次的验证码是" + passwordCode);
        //邮件内容
        message.setText("尊敬的" + user.getEmail() + ",您好:\n"
                + "\n本次请求的邮件验证码为:" + passwordCode + ",本验证码 5 分钟内效，请及时输入。（请勿泄露此验证码）\n"
                + "\n本验证码仅用于修改密码"
                + "\n如非本人操作，请忽略该邮件。"
                + "\n(这是一封通过自动发送的邮件，请不要直接回复)");
        mailSender.send(message);

        //把验证码存到redis
        stringRedisTemplate.opsForValue().set("passwordCode:" + user.getId(), passwordCode, 5, TimeUnit.MINUTES);
        return Result.success("发送验证码给邮箱成功");
    }

    /**
     * 修改密码
     * @param userPasswordDTO 密码信息
     * @return 结果对象
     */
    @PostMapping("changePassword")
    public Result<String> changePassword(@RequestBody @Validated UserPasswordDTO userPasswordDTO, @CurrentUser User user) {
        //获取redis中的验证码
        String passwordCode = stringRedisTemplate.opsForValue().get("passwordCode:" + user.getId());
        if(passwordCode == null){
            return Result.error(4199, "验证码已过期");
        }
        if (!passwordCode.equals(userPasswordDTO.getPasswordCode())){
            return Result.error(4011, "验证码不正确");
        }
        //调用修改密码业务
        userPasswordDTO.setId(user.getId());
        boolean b = userService.changePassword(userPasswordDTO);
        if(b){
            return Result.success("密码修改成功");
        }
        return Result.error(4010, "密码修改失败");
    }

    /**
     * 获取注册验证码
     * @param email 邮箱
     * @return 结果对象
     */
    @GetMapping("/getRegisterCode")
    @RequestLimit
    public Result<String> getRegisterCode(@RequestParam @NotBlank(message = "邮箱不能为空") String email) {
        //判断邮箱是否被注册
        if(userService.checkEmail(email)){
            return Result.error(4012, "该邮箱已注册");
        }
        //生成6位随机数
        String registerCode = RandomUtil.randomNumbers(6);
        SimpleMailMessage message = new SimpleMailMessage();
        //邮件发送人
        message.setFrom(from);
        //邮件接收者
        message.setTo(email);
        //邮件主题
        message.setSubject("您本次的验证码是" + registerCode);
        //邮件内容
        message.setText("尊敬的" + email + ",您好:\n"
                + "\n本次请求的邮件验证码为:" + registerCode + ",本验证码 5 分钟内效，请及时输入。（请勿泄露此验证码）\n"
                + "\n本验证码仅用于注册"
                + "\n如非本人操作，请忽略该邮件。\n(这是一封通过自动发送的邮件，请不要直接回复)");
        mailSender.send(message);

        //把验证码存到redis
        stringRedisTemplate.opsForValue().set("registerCode:" + email, registerCode, 5, TimeUnit.MINUTES);
        System.out.println("注册验证码：" + registerCode);
        return Result.success("发送验证码给邮箱成功");
    }

    /**
     * 注册
     * @param userRegisterDTO 注册信息
     * @return 结果对象
     */
    @PostMapping("register")
    public Result<String> register(@RequestBody @Validated UserRegisterDTO userRegisterDTO) {
        //获取redis中的验证码
        String registerCode = stringRedisTemplate.opsForValue().get("registerCode:" + userRegisterDTO.getEmail());
        if(registerCode == null){
            return Result.error(4199, "验证码已过期");
        }
        if (!registerCode.equals(userRegisterDTO.getRegisterCode())){
            return Result.error(4011, "验证码不正确");
        }
        //判断邮箱是否存在
        if(userService.checkEmail(userRegisterDTO.getEmail())){
            return Result.error(4012, "账号已存在");
        }
        //调用注册业务
        boolean b = userService.register(userRegisterDTO);
        if(b){
            return Result.success("注册成功");
        }
        return Result.error(4001, "注册失败");
    }

    /**
     * 注销
     * @return 结果对象
     */
    @GetMapping("logout")
    public Result<String> logout(@RequestHeader @NotNull(message = "授权token不能为空") String authorization) {
        //获取redis中的验证码
        Boolean delete = stringRedisTemplate.delete("token:" + authorization);
        if(Boolean.TRUE.equals(delete)){
            return Result.success("注销成功");
        }
        return Result.error(4020, "注销失败");
    }

    /**
     * 获取用户信息
     */
    @GetMapping("getUserInfo")
    public Result<UserInfoVO> getCapacity(@CurrentUser User user) {
        UserInfoVO UserInfoVO = new UserInfoVO();
        BeanUtil.copyProperties(user, UserInfoVO);
        Long userAllFileSize = fileService.getUserAllFileSize(user.getId());
        UserInfoVO.setUsedVolume(userAllFileSize);
        return success(UserInfoVO);
    }

    /**
     * 预览用户头像
     */
    @GetMapping("previewAvatar/{url}")
    public void previewAvatar(@PathVariable String url, HttpServletRequest request, HttpServletResponse response) {
        //创建文件对象
        File file = new File(fileUploadAvatarPath + StrUtil.SLASH + url);
        try{
            if(file.exists()){
                request.setAttribute(NonStaticResourceHttpRequestHandler.ATTR_FILE, file.getPath());
                nonStaticResourceHttpRequestHandler.handleRequest(request, response);
            }else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.setCharacterEncoding(StandardCharsets.UTF_8.toString());
            }
        } catch (ServletException | IOException ignored) {
        }
    }

    /**
     * 修改用户头像
     */
    @PostMapping("updateUserAvatar")
    public Result<String> updateUserAvatar(@NotNull(message = "上传文件不能为空") MultipartFile file, @CurrentUser User user) {
        if(Objects.equals(FileUtil.extName(file.getOriginalFilename()), "jpg") || Objects.equals(FileUtil.extName(file.getOriginalFilename()), "png") || Objects.equals(FileUtil.extName(file.getOriginalFilename()), "jpeg")) {
            if (file.getSize() > 1024 * 1024 * 2) return error(8875, "上传文件不能大于2M");
            String uuid = UUID.randomUUID().toString().replace("-", "");
            File fileAvatar = new File(fileUploadAvatarPath + StrUtil.SLASH + uuid + StrUtil.DOT + FileUtil.getSuffix(file.getOriginalFilename()));
            try {
                file.transferTo(fileAvatar);
            } catch (IOException e) {
                return error(8876, "上传失败");
            }
            //修改用户头像
            LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.set(User::getAvatar, fileAvatarPath + StrUtil.SLASH + uuid + StrUtil.DOT + FileUtil.getSuffix(file.getOriginalFilename()));
            updateWrapper.eq(User::getId, user.getId());
            userService.update(updateWrapper);
            return success("修改成功");
        }
        return error(8877, "头像文件格式只能为jpg、png、jpeg");
    }

    /**
     * 修改用户信息
     */
    @PostMapping("updateUserInfo")
    public Result<String> updateUserInfo(@RequestBody @Validated UserUpdateDTO userUpdateDTO, @CurrentUser User user) {
        //修改用户信息
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(User::getNickname, userUpdateDTO.getNickname());
        updateWrapper.eq(User::getId, user.getId());
        boolean update = userService.update(updateWrapper);
        if(!update) return error(8878, "修改失败");
        return success("修改成功");
    }

    /**
     * 获取用户邮箱修改验证码
     */
    @GetMapping("getUpdateEmailCode")
    public Result<String> getUpdateEmailCode(@NotNull(message = "邮箱不能为空") String email) {
        //生成验证码
        String updateEmailCode = RandomUtil.randomNumbers(6);
        //发送邮件
        SimpleMailMessage message = new SimpleMailMessage();
        message.setSubject("修改邮箱验证码" + updateEmailCode);
        message.setText("尊敬的" + email + ",您好:\n"
                + "\n本次请求的邮件验证码为:" + updateEmailCode + ",本验证码 5 分钟内效，请及时输入。（请勿泄露此验证码）\n"
                + "\n本验证码仅用于修改邮箱"
                + "\n如非本人操作，请忽略该邮件。\n(这是一封通过自动发送的邮件，请不要直接回复)");
        message.setTo(email);
        message.setFrom(from);
        mailSender.send(message);

        //把验证码存到redis
        stringRedisTemplate.opsForValue().set("updateEmailCode:" + email, updateEmailCode, 5, TimeUnit.MINUTES);
        System.out.println("修改邮箱验证码：" + updateEmailCode);
        return Result.success("发送验证码给邮箱成功");
    }

    /**
     * 修改用户邮箱
     */
    @PostMapping("updateUserEmail")
    public Result<String> updateUserEmail(@RequestBody @Validated UserUpdateEmailDTO userUpdateEmailDTO, @CurrentUser User user) {
        //获取redis中的验证码
        String registerCode = stringRedisTemplate.opsForValue().get("updateEmailCode:" + userUpdateEmailDTO.getEmail());
        if(registerCode == null){
            return Result.error(4199, "验证码已过期");
        }
        if (!registerCode.equals(userUpdateEmailDTO.getUpdateEmailCode())){
            return Result.error(4011, "验证码不正确");
        }
        //判断邮箱是否存在
        if(userService.checkEmail(userUpdateEmailDTO.getEmail())){
            return Result.error(4012, "要修改的邮箱已存在");
        }
        //修改用户邮箱
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(User::getEmail, userUpdateEmailDTO.getEmail());
        updateWrapper.eq(User::getId, user.getId());
        boolean update = userService.update(updateWrapper);
        if(!update) return error(8878, "邮箱修改失败");
        return success("邮箱修改成功");
    }


    /**
     * 获取缓存的key
     * @param request 请求对象
     * @return key
     */
    private String getCaptchaKey(HttpServletRequest request){
        // 获取用户ip地址
        String ip = request.getRemoteAddr();
        // 获取浏览器请求头
        String userAgent = request.getHeader("User-Agent");
        return "user-service:captcha:" + SecureUtil.md5(ip + userAgent);
    }

}

