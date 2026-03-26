package com.lovestory.service;

import com.lovestory.service.simulator.SimulatorAiRoundResult;
import com.lovestory.service.simulator.SimulatorSessionState;

public interface SimulatorChatService {

    SimulatorAiRoundResult chatRound(SimulatorSessionState state, String userMessage);
}
