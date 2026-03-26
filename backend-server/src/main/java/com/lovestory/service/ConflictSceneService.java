package com.lovestory.service;

import com.lovestory.service.simulator.SimulatorScene;

public interface ConflictSceneService {

    SimulatorScene pickScene(String targetGender, Long targetPersonalityId);
}
