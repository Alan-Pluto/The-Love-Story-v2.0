package com.lovestory.service.impl;

import com.lovestory.service.simulator.SimulatorScoreFactors;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * 文件总结：
 * AffinityScoreService 判分边界与降级策略测试。
 */
class AffinityScoreServiceImplTest {

    private final AffinityScoreServiceImpl service = new AffinityScoreServiceImpl();

    @Test
    void shouldClampDeltaWithinRange() {
        SimulatorScoreFactors factors = new SimulatorScoreFactors();
        factors.setEmpathy(10D);
        factors.setAccountability(10D);
        factors.setActionability(10D);
        factors.setTone(10D);
        factors.setOffense(0D);

        int delta = service.calculateDelta(factors);
        Assertions.assertTrue(delta <= 20);
        Assertions.assertTrue(delta >= -20);
    }

    @Test
    void shouldReturnNegativeWhenOffenseVeryHigh() {
        SimulatorScoreFactors factors = new SimulatorScoreFactors();
        factors.setEmpathy(0D);
        factors.setAccountability(0D);
        factors.setActionability(0D);
        factors.setTone(0D);
        factors.setOffense(20D);

        int delta = service.calculateDelta(factors);
        Assertions.assertTrue(delta < 0);
    }

    @Test
    void fallbackHeuristicShouldStayInSafeRange() {
        int good = service.fallbackHeuristicDelta("对不起，我理解你的感受，我会改");
        int bad = service.fallbackHeuristicDelta("滚，烦死了，不关我事");

        Assertions.assertTrue(good <= 12 && good >= -12);
        Assertions.assertTrue(bad <= 12 && bad >= -12);
    }
}
