package com.lovestory.service;

import com.lovestory.common.response.PageResult;
import com.lovestory.dto.SiteMessageCreateRequest;
import com.lovestory.vo.MessageVO;

public interface MessageService {

    PageResult<MessageVO> pageSiteMessages(long page, long pageSize);

    void createMessage(SiteMessageCreateRequest request, String clientIp);

    PageResult<MessageVO> pageAdminMessages(long page, long pageSize, String keyword);

    void deleteMessage(Long id);
}
