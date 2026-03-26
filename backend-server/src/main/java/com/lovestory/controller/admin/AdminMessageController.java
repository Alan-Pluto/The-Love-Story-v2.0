package com.lovestory.controller.admin;

import com.lovestory.common.response.ApiResponse;
import com.lovestory.common.response.PageResult;
import com.lovestory.service.MessageService;
import com.lovestory.vo.MessageVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/messages")
/**
 * 文件总结：
 * 后台留言管理控制器，提供留言分页查询与删除。
 */
public class AdminMessageController {

    private final MessageService messageService;

    /**
     * 构造留言管理控制器并注入留言服务。
     */
    public AdminMessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    /**
     * 分页查询后台留言列表，可按关键词过滤。
     */
    @GetMapping
    public ApiResponse<PageResult<MessageVO>> page(@RequestParam(defaultValue = "1") long page,
                                                    @RequestParam(defaultValue = "10") long pageSize,
                                                    @RequestParam(required = false) String keyword) {
        return ApiResponse.success(messageService.pageAdminMessages(page, pageSize, keyword));
    }

    /**
     * 删除指定留言记录。
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        messageService.deleteMessage(id);
        return ApiResponse.success();
    }
}
