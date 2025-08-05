package com.rjyb.network_disk.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.rjyb.network_disk.config.interceptor.CurrentUser;
import com.rjyb.network_disk.entity.dto.friend.AgreeFriendDTO;
import com.rjyb.network_disk.entity.dto.friend.SendFriendDTO;
import com.rjyb.network_disk.entity.dto.friend.WSUserFriendDTO;
import com.rjyb.network_disk.entity.result.ApiController;
import com.rjyb.network_disk.entity.result.Result;
import com.rjyb.network_disk.entity.sql.ChatFriend;
import com.rjyb.network_disk.entity.sql.ChatRecord;
import com.rjyb.network_disk.entity.sql.Friend;
import com.rjyb.network_disk.entity.sql.User;
import com.rjyb.network_disk.entity.vo.friend.FriendApplyListVO;
import com.rjyb.network_disk.entity.vo.friend.WSUserFriendVo;
import com.rjyb.network_disk.entity.vo.user.UserInfoVO;
import com.rjyb.network_disk.service.ChatFriendService;
import com.rjyb.network_disk.service.ChatRecordService;
import com.rjyb.network_disk.service.FriendService;
import com.rjyb.network_disk.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * (Friend)表控制层
 *
 * @author UG666
 * @since 2023-06-07 15:15:51
 */
@RestController
@RequestMapping("friend")
public class FriendController extends ApiController {
    /**
     * 服务对象
     */
    @Resource
    private FriendService friendService;
    @Resource
    private UserService userService;
    @Resource
    private ChatRecordService chatRecordService;
    @Resource
    private ChatFriendService chatFriendService;

    /**
     * 根据邮箱搜索用户
     * @return 结果对象
     */
    @GetMapping("searchUser")
    public Result<UserInfoVO> searchUser(String email) {
        LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(User::getEmail, email);
        User user = userService.getOne(lambdaQueryWrapper);
        if (user == null) {
            return error(4004, "用户不存在");
        }
        UserInfoVO userInfoVO = BeanUtil.copyProperties(user, UserInfoVO.class);
        return success(userInfoVO);
    }

    /**
     * 发送好友申请
     * @return 结果对象
     */
    @PostMapping("addFriend")
    public Result<String> addFriend(@CurrentUser User user, @RequestBody SendFriendDTO sendFriendDTO) {
        if (sendFriendDTO.getFriendId().equals(user.getId())) {
            return error("不能添加自己为好友");
        }
        LambdaQueryWrapper<Friend> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Friend::getUserId, user.getId())
                .eq(Friend::getToUserId, sendFriendDTO.getFriendId());
        Friend friend = friendService.getOne(lambdaQueryWrapper);
        Friend friend1 = new Friend();
        friend1.setStatus(0);
        if (friend != null) {
            if (friend.getStatus() == 0) {
                return error("请不要重复提交好友申请");
            } else if (friend.getStatus() == 1) {
                return error("已经是好友了");
            } else if (friend.getStatus() == 2) {
                friend.setStatus(0);
                friendService.updateById(friend);
                return success("发送好友申请成功");
            }
        }else {
            friend1.setUserId(user.getId());
            friend1.setToUserId(sendFriendDTO.getFriendId());
            friendService.save(friend1);
        }

        return success("发送好友申请成功");
    }

    /**
     * 获取好友申请列表
     * @return 结果对象
     */
    @GetMapping("getFriendApplyList")
    public Result<List<FriendApplyListVO>> getFriendApplyList(@CurrentUser User user) {
        MPJLambdaWrapper<Friend> lambdaQueryWrapper = new MPJLambdaWrapper<>();
        lambdaQueryWrapper.eq(Friend::getToUserId, user.getId())
                .eq(Friend::getStatus, 0)
                .selectAll(Friend.class)
                .selectAll(User.class)
                .leftJoin(User.class, User::getId, Friend::getUserId);
        List<WSUserFriendDTO> list = friendService.selectJoinList(WSUserFriendDTO.class, lambdaQueryWrapper);
        List<FriendApplyListVO> friendApplyListVO = BeanUtil.copyToList(list, FriendApplyListVO.class);
        return success(friendApplyListVO);
    }

    /**
     * 同意与拒绝好友申请
     * @return 结果对象
     */
    @PostMapping("agreeFriend")
    public Result<String> agreeFriend(@CurrentUser User user, @RequestBody AgreeFriendDTO agreeFriendDTO) {
        if (agreeFriendDTO.getFriendId().equals(user.getId())) return error("不能同意自己为好友");
        //修改好友对自己的好友状态
        LambdaQueryWrapper<Friend> lambdaQueryWrapper1 = new LambdaQueryWrapper<>();
        lambdaQueryWrapper1.eq(Friend::getUserId, agreeFriendDTO.getFriendId())
                .eq(Friend::getToUserId, user.getId());
        Friend friend2 = friendService.getOne(lambdaQueryWrapper1);
        if(friend2 == null) return error("好友申请不存在");
        if(friend2.getStatus() == 0 || friend2.getStatus() == 2) {
            friend2.setStatus(agreeFriendDTO.getStatus());
            friendService.updateById(friend2);
        }
        LambdaQueryWrapper<Friend> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Friend::getUserId, user.getId())
                .eq(Friend::getToUserId, agreeFriendDTO.getFriendId());
        Friend friend = friendService.getOne(lambdaQueryWrapper);
        if(friend == null) {
            Friend friend1 = new Friend();
            friend1.setUserId(user.getId());
            friend1.setToUserId(agreeFriendDTO.getFriendId());
            friend1.setStatus(agreeFriendDTO.getStatus());
            friendService.save(friend1);
            return success("好友同意成功");
        }
        if (friend.getStatus() == 1) return error("已经是好友了");
        if(friend.getStatus() == 0 || friend.getStatus() == 2) {
            friend.setStatus(agreeFriendDTO.getStatus());
            friendService.updateById(friend);
            if(agreeFriendDTO.getStatus() == 1){
                return success("好友同意成功");
            }else {
                return success("好友拒绝成功");
            }
        }
        return error("好友同意失败");
    }

    /**
     * 获取好友列表
     * @return 结果对象
     */
    @GetMapping("getFriendList")
    public Result<List<WSUserFriendVo>> getFriendList(@CurrentUser User user) {
        MPJLambdaWrapper<Friend> wrapper = new MPJLambdaWrapper<>();
        wrapper.eq(Friend::getUserId, user.getId())
                .eq(Friend::getStatus, 1)
                .selectAll(Friend.class)
                .selectAll(User.class)
                .leftJoin(User.class, User::getId, Friend::getToUserId);
        List<WSUserFriendDTO> list = friendService.selectJoinList(WSUserFriendDTO.class, wrapper);
        List<WSUserFriendVo> wsUserFriendVos = BeanUtil.copyToList(list, WSUserFriendVo.class);
        return success(wsUserFriendVos);
    }

    /**
     * 通过聊天室id查询聊天记录
     * @return 结果对象
     */
    @GetMapping("getRecordByRoomId")
    public Result<List<ChatRecord>> getRecordByRoomId(Integer roomId) {
        LambdaQueryWrapper<ChatRecord> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ChatRecord::getRoomId, roomId)
                .orderBy(true, true, ChatRecord::getChatTime);
        List<ChatRecord> list = chatRecordService.list(lambdaQueryWrapper);
        return success(list);
    }

    /**
     * 通过用户id与好友id查询聊天记录
     * @return 结果对象
     */
    @GetMapping("getRecordByFriendId")
    public Result<List<ChatFriend>> getRecordByFriendId(@CurrentUser User user, Integer friendId) {
        LambdaQueryWrapper<ChatFriend> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.or(chatFriendLambdaQueryWrapper -> chatFriendLambdaQueryWrapper
                        .eq(ChatFriend::getSenderId, user.getId())
                        .eq(ChatFriend::getReceiverId, friendId))
                .or(chatFriendLambdaQueryWrapper -> chatFriendLambdaQueryWrapper
                        .eq(ChatFriend::getSenderId, friendId)
                        .eq(ChatFriend::getReceiverId, user.getId()))
                .orderBy(true, true, ChatFriend::getCreateTime);
        List<ChatFriend> list = chatFriendService.list(lambdaQueryWrapper);
        return success(list);
    }
}


