package com.lovestory.service.impl;

import com.lovestory.service.AffinityScoreService;
import com.lovestory.service.simulator.SimulatorScoreFactors;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

@Service
/**
 * 文件总结：
 * 模拟器判分服务，负责评分因子计算与保守降级评分。
 */
public class AffinityScoreServiceImpl implements AffinityScoreService {

    private static final int MIN_DELTA = -20;
    private static final int MAX_DELTA = 20;

    @Override
    public int calculateDelta(SimulatorScoreFactors factors) {
        double empathy = normalizeFactor(factors == null ? null : factors.getEmpathy());
        double accountability = normalizeFactor(factors == null ? null : factors.getAccountability());
        double actionability = normalizeFactor(factors == null ? null : factors.getActionability());
        double tone = normalizeFactor(factors == null ? null : factors.getTone());
        double offense = normalizeFactor(factors == null ? null : factors.getOffense());

        // 评分因子按 0~20 采样，基于偏移量生成更具波动性的单轮分值。
        double raw = empathy * 0.5 + accountability * 0.45 + actionability * 0.35 + tone * 0.25 - offense * 0.65 - 10;
        return clamp((int) Math.round(raw), MIN_DELTA, MAX_DELTA);
    }

    @Override
    public int fallbackHeuristicDelta(String userMessage) {
        String msg = userMessage == null ? "" : userMessage.toLowerCase(Locale.ROOT);

        int score = 0;
        List<String> positive = List.of("对不起", "抱歉", "理解", "我会", "下次", "改", "谢谢", "辛苦", "在乎", "尊重");
        List<String> negative = List.of("随便", "烦", "闭嘴", "无理取闹", "滚", "怪你", "你有病", "矫情", "不关我事");

        for (String item : positive) {
            if (msg.contains(item)) {
                score += 4;
            }
        }
        for (String item : negative) {
            if (msg.contains(item)) {
                score -= 5;
            }
        }

        if (score == 0) {
            score = ThreadLocalRandom.current().nextInt(-6, 7);
        }
        return clamp(score, -12, 12);
    }

    private double normalizeFactor(Double value) {
        if (value == null) {
            return 0D;
        }
        return Math.max(0D, Math.min(20D, value));
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
