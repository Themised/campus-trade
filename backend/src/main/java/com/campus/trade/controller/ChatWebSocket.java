package com.campus.trade.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.campus.trade.entity.ChatMessage;
import com.campus.trade.mapper.ChatMessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/ws/chat/{userId}")
@Component
public class ChatWebSocket {

    private static ChatMessageMapper chatMessageMapper;
    private static final ConcurrentHashMap<Long, Session> sessions = new ConcurrentHashMap<>();

    @Autowired
    public void setChatMessageMapper(ChatMessageMapper mapper) {
        ChatWebSocket.chatMessageMapper = mapper;
    }

    @OnOpen
    public void onOpen(Session session, @PathParam("userId") Long userId) {
        sessions.put(userId, session);
        System.out.println("用户 " + userId + " 连接成功");
    }

    @OnClose
    public void onClose(@PathParam("userId") Long userId) {
        sessions.remove(userId);
        System.out.println("用户 " + userId + " 断开连接");
    }

    @OnMessage
    public void onMessage(String message, @PathParam("userId") Long userId) {
        try {
            JSONObject json = JSON.parseObject(message);
            String type = json.getString("type");

            // 处理心跳消息
            if ("HEARTBEAT".equals(type)) {
                return;
            }

            // 处理在线状态检查
            if ("CHECK_ONLINE".equals(type)) {
                Long targetUserId = json.getLong("userId");
                boolean online = isUserOnline(targetUserId);

                Session senderSession = sessions.get(userId);
                if (senderSession != null && senderSession.isOpen()) {
                    JSONObject response = new JSONObject();
                    response.put("type", "ONLINE_STATUS");
                    response.put("userId", targetUserId);
                    response.put("online", online);
                    senderSession.getBasicRemote().sendText(response.toJSONString());
                }
                return;
            }

            // 处理普通聊天消息
            Long receiverId = json.getLong("receiverId");
            String content = json.getString("content");
            String contentType = json.getString("contentType");

            if (receiverId == null || content == null || contentType == null) {
                System.err.println("消息格式错误: " + message);
                return;
            }

            ChatMessage chatMessage = new ChatMessage();
            chatMessage.setSenderId(userId);
            chatMessage.setReceiverId(receiverId);
            chatMessage.setContent(content);
            chatMessage.setContentType(contentType);
            chatMessage.setIsRead(false);
            chatMessageMapper.insert(chatMessage);

            // 发送给接收者
            Session receiverSession = sessions.get(receiverId);
            if (receiverSession != null && receiverSession.isOpen()) {
                JSONObject response = new JSONObject();
                response.put("id", chatMessage.getId());
                response.put("senderId", userId);
                response.put("receiverId", receiverId);
                response.put("content", content);
                response.put("contentType", contentType);
                response.put("createTime", chatMessage.getCreateTime());
                receiverSession.getBasicRemote().sendText(response.toJSONString());
            }

            // 同时回传给发送者确认
            Session senderSession = sessions.get(userId);
            if (senderSession != null && senderSession.isOpen()) {
                JSONObject response = new JSONObject();
                response.put("id", chatMessage.getId());
                response.put("senderId", userId);
                response.put("receiverId", receiverId);
                response.put("content", content);
                response.put("contentType", contentType);
                response.put("createTime", chatMessage.getCreateTime());
                senderSession.getBasicRemote().sendText(response.toJSONString());
            }
        } catch (Exception e) {
            System.err.println("处理消息失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @OnError
    public void onError(Session session, Throwable error) {
        error.printStackTrace();
    }

    public static boolean isUserOnline(Long userId) {
        return sessions.containsKey(userId) && sessions.get(userId).isOpen();
    }
}
