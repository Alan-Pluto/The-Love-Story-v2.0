package com.lovestory.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
/**
 * 文件总结：
 * 模拟器会话中的消息结构，用于前端恢复历史记录。
 */
public class SimulatorMessageVO {
    private String role;
    private String content;
}
