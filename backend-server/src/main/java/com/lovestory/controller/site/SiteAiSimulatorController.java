package com.lovestory.controller.site;

import com.lovestory.common.response.ApiResponse;
import com.lovestory.dto.SimulatorStartRequest;
import com.lovestory.dto.SimulatorTurnRequest;
import com.lovestory.service.SimulatorPersonalityService;
import com.lovestory.service.SimulatorSessionService;
import com.lovestory.vo.SimulatorPersonalityOptionVO;
import com.lovestory.vo.SimulatorSessionVO;
import com.lovestory.vo.SimulatorTurnVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/site/ai/simulator/session")
/**
 * 文件总结：
 * 哄对象模拟器接口，提供开局、对话轮次与会话查询能力。
 */
public class SiteAiSimulatorController {

    private final SimulatorSessionService simulatorSessionService;
    private final SimulatorPersonalityService simulatorPersonalityService;

    public SiteAiSimulatorController(SimulatorSessionService simulatorSessionService,
                                     SimulatorPersonalityService simulatorPersonalityService) {
        this.simulatorSessionService = simulatorSessionService;
        this.simulatorPersonalityService = simulatorPersonalityService;
    }

    @GetMapping("/personalities")
    public ApiResponse<java.util.List<SimulatorPersonalityOptionVO>> listPersonalities(@RequestParam(required = false) String gender) {
        return ApiResponse.success(simulatorPersonalityService.listEnabledOptions(gender));
    }

    @PostMapping("/start")
    public ApiResponse<SimulatorSessionVO> start(@Valid @RequestBody SimulatorStartRequest request) {
        return ApiResponse.success(simulatorSessionService.start(request));
    }

    @PostMapping("/turn")
    public ApiResponse<SimulatorTurnVO> turn(@Valid @RequestBody SimulatorTurnRequest request,
                                             HttpServletRequest httpServletRequest) {
        return ApiResponse.success(simulatorSessionService.turn(request, resolveClientIp(httpServletRequest)));
    }

    @GetMapping("/{sessionId}")
    public ApiResponse<SimulatorSessionVO> getSession(@PathVariable String sessionId) {
        return ApiResponse.success(simulatorSessionService.getSession(sessionId));
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwardedFor)) {
            return forwardedFor.split(",")[0].trim();
        }

        String realIp = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(realIp)) {
            return realIp.trim();
        }

        return request.getRemoteAddr();
    }
}
