package com.lovestory.controller.site;

import com.lovestory.common.response.ApiResponse;
import com.lovestory.common.response.PageResult;
import com.lovestory.dto.SiteMessageCreateRequest;
import com.lovestory.service.MessageService;
import com.lovestory.vo.MessageVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/site/messages")
/**
 * 站点留言接口。
 *
 * 对外提供留言分页查询和新增留言能力。
 */
public class SiteMessageController {

    private final MessageService messageService;

    /**
     * 构造留言控制器。
     *
     * @param messageService 留言服务
     */
    public SiteMessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    /**
     * 分页查询站点留言列表。
     *
     * @param page 当前页码
     * @param pageSize 每页条数
     * @return 留言分页结果
     */
    @GetMapping
    public ApiResponse<PageResult<MessageVO>> page(@RequestParam(defaultValue = "1") long page,
                                                    @RequestParam(defaultValue = "10") long pageSize) {
        return ApiResponse.success(messageService.pageSiteMessages(page, pageSize));
    }

    /**
     * 新增一条站点留言。
     *
     * @param request 留言请求体
     * @param httpServletRequest HTTP 请求对象（用于提取来源 IP）
     * @return 空成功响应
     */
    @PostMapping
    public ApiResponse<Void> create(@Valid @RequestBody SiteMessageCreateRequest request,
                                    HttpServletRequest httpServletRequest) {
        messageService.createMessage(request, resolveClientIp(httpServletRequest));
        return ApiResponse.success();
    }

    /**
     * 解析客户端真实 IP。
     *
     * 优先读取反向代理头，再回退到 servlet 容器远端地址。
     *
     * @param request HTTP 请求
     * @return 客户端 IP
     */
    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp;
        }
        return request.getRemoteAddr();
    }
}
