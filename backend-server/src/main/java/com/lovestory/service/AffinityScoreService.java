package com.lovestory.service;

import com.lovestory.service.simulator.SimulatorScoreFactors;

public interface AffinityScoreService {

    int calculateDelta(SimulatorScoreFactors factors);

    int fallbackHeuristicDelta(String userMessage);
}
