package com.rjyb.network_disk.config;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rjyb.network_disk.entity.result.Result;
import com.rjyb.network_disk.entity.sql.ChatFriend;
import com.rjyb.network_disk.entity.sql.Friend;
import com.rjyb.network_disk.entity.sql.User;
import com.rjyb.network_disk.service.ChatFriendService;
import com.rjyb.network_disk.service.FriendService;
import com.rjyb.network_disk.service.UserService;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @author UG666
 * @date 2023/6/6 14:10
 * @description WS在线聊天室的业务
 */
@ServerEndpoint(value = "/wsServer/{userId}")
@Component
@Slf4j
public class WebSocketServer {
    /**
     * 记录当前在线连接数
     */
    public static final Map<Integer, Session> sessionMap = new ConcurrentHashMap<>();
    //创建一个线程安全的List集合
    public static final Map<Integer, List<ChatFriend>> RecordMap = new ConcurrentHashMap<>();
    private static FriendService friendService;
    private static UserService userService;
    private static ChatFriendService chatFriendService;

    @Autowired
    public void setChatService(FriendService friendService, UserService userService, ChatFriendService chatFriendService) {
        WebSocketServer.friendService = friendService;
        WebSocketServer.userService = userService;
        WebSocketServer.chatFriendService = chatFriendService;
    }


    /**
     * 连接建立成功调用的方法
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("userId") String id) {
        Integer userId = Integer.valueOf(id);
        //获取当前用户
        User user = userService.getById(userId);
        LambdaQueryWrapper<Friend> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Friend::getUserId, user.getId());
        List<Friend> list = friendService.list(wrapper);
        //下面开始ws操作
        sessionMap.put(userId, session);
        log.info("有新用户加入，用户id={}, 当前在线人数为：{}", userId, sessionMap.size());
        List<Integer> userIds = new ArrayList<>();
        for (Friend key : list){
            if(sessionMap.containsKey(key.getToUserId())){
                userIds.add(key.getToUserId());
            }
        }
        userIds.add(userId);
        System.out.println("WS发送：" + JSONUtil.toJsonStr(userIds));
        sendAllMessage(JSONUtil.toJsonStr(Result.success(userIds)));  // 后台发送消息给所有的客户端
    }
    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose(Session session, @PathParam("userId") String id) {
        Integer userId = Integer.valueOf(id);
        System.out.println("当前聊天记录" + RecordMap.get(userId));
        if(RecordMap.containsKey(userId)) {
            for (Integer map : RecordMap.keySet()) {
//            chatFriendService.saveBatch(RecordMap.get(userId));
                chatFriendService.saveBatch(RecordMap.get(map));
            }
            RecordMap.remove(userId);
        }
        sessionMap.remove(userId);
        log.info("有一连接关闭，移除userId={}的用户session, 当前在线人数为：{}", userId, sessionMap.size());
        List<Integer> userIds = new ArrayList<>(sessionMap.keySet());
        System.out.println("关闭WS发送：" + JSONUtil.toJsonStr(userIds));
        sendAllMessage(JSONUtil.toJsonStr(Result.success(userIds)));
    }
    /**
     * 收到客户端消息后调用的方法
     * 后台收到客户端发送过来的消息
     * onMessage 是一个消息的中转站
     * 接受 浏览器端 socket.send 发送过来的 json数据
     * @param message 客户端发送过来的消息
     */
    @OnMessage
    public void onMessage(String message, Session session, @PathParam("userId") String id) {
        Integer userId = Integer.valueOf(id);
        log.info("服务端收到用户userId={}的消息:{}", userId, message);
        JSONObject obj = JSONUtil.parseObj(message);
        Integer toUserId = Integer.valueOf(obj.getStr("to")); // to表示发送给哪个用户，比如 admin
        String text = obj.getStr("text"); // 发送的消息文本  hello
        // {"to": "admin", "text": "聊天文本"}
        Session toSession = sessionMap.get(toUserId); // 根据 to用户名来获取 session，再通过session发送消息文本
        // 保存聊天记录
        if(!RecordMap.containsKey(userId)) {
            RecordMap.put(userId, new CopyOnWriteArrayList<>());
        }
        RecordMap.get(userId).add(new ChatFriend(userId, toUserId, text));
        if (toSession != null) {
            // 服务器端 再把消息组装一下，组装后的消息包含发送人和发送的文本内容
            // {"from": "zhang", "text": "hello"}
            JSONObject jsonObject = new JSONObject();
            jsonObject.set("from", userId);  // from 是 zhang
            jsonObject.set("text", text);  // text 同上面的text
            Result<JSONObject> result = Result.success(jsonObject);
            result.setCode(2001);
            this.sendMessage(JSONUtil.toJsonStr(result), toSession);
            log.info("发送给用户userId={}，消息：{}", toUserId, jsonObject);
        } else {
            log.info("发送失败，未找到用户userId={}的session", toUserId);
        }
    }
    @OnError
    public void onError(Session session, Throwable error) {
        throw new ServiceException(5555, "聊天异常" + error.getMessage());
    }
    /**
     * 服务端发送消息给客户端
     */
    private void sendMessage(String message, Session toSession) {
        try {
            log.info("服务端给客户端[{}]发送消息{}", toSession.getId(), message);
            toSession.getBasicRemote().sendText(message);
        } catch (Exception e) {
            log.error("服务端发送消息给客户端失败", e);
        }
    }
    /**
     * 服务端发送消息给所有客户端
     */
    private void sendAllMessage(String message) {
        try {
            for (Session session : sessionMap.values()) {
                log.info("服务端给客户端[{}]发送消息{}", session.getId(), message);
                session.getBasicRemote().sendText(message);
            }
        } catch (Exception e) {
            log.error("服务端发送消息给客户端失败", e);
        }
    }
}
