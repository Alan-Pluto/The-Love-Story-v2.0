package com.lovestory.service;

import com.lovestory.entity.AiPersonalityProfile;
import com.lovestory.vo.SimulatorPersonalityOptionVO;

import java.util.List;

public interface SimulatorPersonalityService {

    AiPersonalityProfile getEnabledProfile(String gender, Long personalityId);

    List<SimulatorPersonalityOptionVO> listEnabledOptions(String gender);
}
