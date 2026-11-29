package com.jxufe.nzy.lease.web.app.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.model.entity.UserNotice;
import com.jxufe.nzy.lease.web.app.vo.notice.UserNoticeVo;

public interface UserNoticeService extends IService<UserNotice> {
    IPage<UserNoticeVo> pageNotice(long current, long size);
    
    /**
     * 保存通知
     * @param notice 通知实体
     */
    void saveNotice(UserNotice notice);

    /**
     * 标记指定通知为已读（仅允许操作本人通知）。
     * @param noticeId 通知 ID
     */
    void markReadById(Long noticeId);
}

