package com.lovestory.service;

import com.lovestory.dto.SimulatorStartRequest;
import com.lovestory.dto.SimulatorTurnRequest;
import com.lovestory.vo.SimulatorSessionVO;
import com.lovestory.vo.SimulatorTurnVO;

public interface SimulatorSessionService {

    SimulatorSessionVO start(SimulatorStartRequest request);

    SimulatorTurnVO turn(SimulatorTurnRequest request, String clientIp);

    SimulatorSessionVO getSession(String sessionId);
}
