package com.campus.trade.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.campus.trade.entity.ChatMessage;
import com.campus.trade.entity.User;
import com.campus.trade.mapper.ChatMessageMapper;
import com.campus.trade.mapper.UserMapper;
import com.campus.trade.util.JwtUtil;
import com.campus.trade.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    @Autowired
    private ChatMessageMapper chatMessageMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/sessions")
    public Result<List<Map<String, Object>>> getChatSessions(@RequestHeader("Authorization") String token) {
        try {
            System.out.println("[ChatController] 开始获取聊天会话列表");
            String jwt = token.replace("Bearer ", "");
            Long currentUserId = jwtUtil.getUserIdFromToken(jwt);
            System.out.println("[ChatController] 当前用户ID: " + currentUserId);

            // 获取所有与当前用户相关的消息
            QueryWrapper<ChatMessage> wrapper = new QueryWrapper<>();
            wrapper.and(w -> w.eq("sender_id", currentUserId).or().eq("receiver_id", currentUserId));
            wrapper.orderByDesc("create_time");
            List<ChatMessage> messages = chatMessageMapper.selectList(wrapper);
            System.out.println("[ChatController] 查询到消息数量: " + messages.size());

            // 按对话对象分组
            Map<Long, List<ChatMessage>> groupedMessages = new HashMap<>();
            for (ChatMessage msg : messages) {
                Long otherUserId = msg.getSenderId().equals(currentUserId) ? msg.getReceiverId() : msg.getSenderId();
                groupedMessages.computeIfAbsent(otherUserId, k -> new ArrayList<>()).add(msg);
            }
            System.out.println("[ChatController] 分组后会话数量: " + groupedMessages.size());

            // 构建会话列表
            List<Map<String, Object>> sessions = new ArrayList<>();
            for (Map.Entry<Long, List<ChatMessage>> entry : groupedMessages.entrySet()) {
                Long otherUserId = entry.getKey();
                List<ChatMessage> msgs = entry.getValue();
                ChatMessage lastMsg = msgs.get(0);

                User otherUser = userMapper.selectById(otherUserId);
                if (otherUser == null) {
                    System.out.println("[ChatController] 用户不存在: " + otherUserId);
                    continue;
                }

                // 计算未读数
                long unreadCount = msgs.stream()
                        .filter(m -> m.getReceiverId().equals(currentUserId) && !m.getIsRead())
                        .count();

                Map<String, Object> session = new HashMap<>();
                session.put("id", otherUserId);
                session.put("otherUserId", otherUserId);
                session.put("otherUserName", otherUser.getNickname());
                session.put("otherUserAvatar", otherUser.getAvatar());
                session.put("lastMessage", lastMsg.getContent());
                session.put("lastTime", lastMsg.getCreateTime().toString()); // 转换为字符串
                session.put("unreadCount", unreadCount);

                sessions.add(session);
                System.out.println("[ChatController] 添加会话: " + otherUser.getNickname());
            }

            // 按最后消息时间排序
            sessions.sort((a, b) -> {
                String timeA = (String) a.get("lastTime");
                String timeB = (String) b.get("lastTime");
                return timeB.compareTo(timeA);
            });

            System.out.println("[ChatController] 返回会话列表，数量: " + sessions.size());
            return Result.success(sessions);
        } catch (Exception e) {
            System.err.println("[ChatController] 获取会话列表失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/history/{otherUserId}")
    public Result<List<ChatMessage>> getChatHistory(
            @RequestHeader("Authorization") String token,
            @PathVariable Long otherUserId) {
        try {
            String jwt = token.replace("Bearer ", "");
            Long currentUserId = jwtUtil.getUserIdFromToken(jwt);

            QueryWrapper<ChatMessage> wrapper = new QueryWrapper<>();
            wrapper.and(w -> w.and(w1 -> w1.eq("sender_id", currentUserId).eq("receiver_id", otherUserId))
                    .or(w2 -> w2.eq("sender_id", otherUserId).eq("receiver_id", currentUserId)));
            wrapper.orderByAsc("create_time");

            List<ChatMessage> messages = chatMessageMapper.selectList(wrapper);

            // 标记为已读
            for (ChatMessage msg : messages) {
                if (msg.getReceiverId().equals(currentUserId) && !msg.getIsRead()) {
                    msg.setIsRead(true);
                    chatMessageMapper.updateById(msg);
                }
            }

            return Result.success(messages);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
