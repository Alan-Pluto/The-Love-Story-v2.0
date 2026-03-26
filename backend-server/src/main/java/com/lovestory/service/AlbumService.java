package com.lovestory.service;

import com.lovestory.common.response.PageResult;
import com.lovestory.dto.AdminAlbumSaveRequest;
import com.lovestory.vo.AlbumVO;

public interface AlbumService {

    PageResult<AlbumVO> pageSiteAlbum(long page, long pageSize);

    PageResult<AlbumVO> pageAdminAlbum(long page, long pageSize, String keyword);

    void createAlbum(AdminAlbumSaveRequest request);

    void updateAlbum(Long id, AdminAlbumSaveRequest request);

    void deleteAlbum(Long id);
}
