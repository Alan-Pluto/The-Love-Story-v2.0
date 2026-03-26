package com.lovestory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lovestory.entity.AiSimulatorScene;
import com.lovestory.mapper.AiSimulatorSceneMapper;
import com.lovestory.service.ConflictSceneService;
import com.lovestory.service.simulator.SimulatorScene;
import org.springframework.util.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
/**
 * 文件总结：
 * 模拟器冲突场景服务，按对象设定筛选并随机返回数据库场景模板。
 */
public class ConflictSceneServiceImpl implements ConflictSceneService {

    private final AiSimulatorSceneMapper aiSimulatorSceneMapper;

    public ConflictSceneServiceImpl(AiSimulatorSceneMapper aiSimulatorSceneMapper) {
        this.aiSimulatorSceneMapper = aiSimulatorSceneMapper;
    }

    @Override
    public SimulatorScene pickScene(String targetGender, Long targetPersonalityId) {
        List<AiSimulatorScene> available = aiSimulatorSceneMapper.selectList(new LambdaQueryWrapper<AiSimulatorScene>()
                .eq(AiSimulatorScene::getEnabled, 1)
                .orderByAsc(AiSimulatorScene::getId));

        if (available == null || available.isEmpty()) {
            return null;
        }

        String gender = normalize(targetGender);
    String personalityId = normalizeId(targetPersonalityId);

        List<AiSimulatorScene> matched = available.stream()
                .filter(scene -> containsTag(scene.getGenders(), gender))
            .filter(scene -> containsTag(scene.getPersonalities(), personalityId))
                .toList();

        List<AiSimulatorScene> source = matched.isEmpty() ? available : matched;
        int idx = ThreadLocalRandom.current().nextInt(source.size());
        return toSimulatorScene(source.get(idx));
    }

    private SimulatorScene toSimulatorScene(AiSimulatorScene scene) {
        return new SimulatorScene(
                String.valueOf(scene.getId()),
                scene.getCategory(),
                scene.getTitle(),
            scene.getUserViewPrompt(),
            scene.getAiSystemPrompt(),
                scene.getOpeningLine(),
                splitTags(scene.getGenders()),
                splitTags(scene.getPersonalities())
        );
    }

    private boolean containsTag(String csv, String tag) {
        List<String> tags = splitTags(csv);
        if (tags.isEmpty()) {
            return true;
        }
        return tags.contains(tag);
    }

    private List<String> splitTags(String csv) {
        if (!StringUtils.hasText(csv)) {
            return Collections.emptyList();
        }
        return Arrays.stream(csv.split(","))
                .map(this::normalize)
                .filter(StringUtils::hasText)
                .collect(Collectors.toList());
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeId(Long value) {
        if (value == null || value <= 0) {
            return "";
        }
        return String.valueOf(value);
    }
}
