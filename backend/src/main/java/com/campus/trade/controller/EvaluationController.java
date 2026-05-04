package com.campus.trade.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.campus.trade.entity.Evaluation;
import com.campus.trade.mapper.EvaluationMapper;
import com.campus.trade.util.JwtUtil;
import com.campus.trade.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/evaluation")
public class EvaluationController {
    @Autowired
    private EvaluationMapper evaluationMapper;
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/create")
    public Result<Void> createEvaluation(@RequestHeader("Authorization") String token, @RequestBody Evaluation evaluation) {
        try {
            String jwt = token.replace("Bearer ", "");
            Long evaluatorId = jwtUtil.getUserIdFromToken(jwt);
            evaluation.setEvaluatorId(evaluatorId);
            evaluationMapper.insert(evaluation);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/order/{orderId}")
    public Result<Evaluation> getByOrderId(@PathVariable Long orderId) {
        QueryWrapper<Evaluation> wrapper = new QueryWrapper<>();
        wrapper.eq("order_id", orderId);
        Evaluation evaluation = evaluationMapper.selectOne(wrapper);
        return Result.success(evaluation);
    }

    @GetMapping("/user/{userId}")
    public Result<List<Evaluation>> getUserEvaluations(@PathVariable Long userId) {
        QueryWrapper<Evaluation> wrapper = new QueryWrapper<>();
        wrapper.eq("evaluated_id", userId);
        wrapper.orderByDesc("create_time");
        List<Evaluation> evaluations = evaluationMapper.selectList(wrapper);
        return Result.success(evaluations);
    }
}
