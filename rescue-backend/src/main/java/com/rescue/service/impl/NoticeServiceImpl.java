package com.rescue.service.impl;

import com.rescue.common.PageResult;
import com.rescue.entity.Notice;
import com.rescue.mapper.NoticeMapper;
import com.rescue.service.NoticeService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 公告通知服务实现类
 * 实现公告通知的增删改查及前台展示业务逻辑
 *
 * @author rescue
 */
@Service
public class NoticeServiceImpl implements NoticeService {

    @Resource
    private NoticeMapper noticeMapper;

    /**
     * 分页查询公告列表
     */
    @Override
    public PageResult<Notice> findList(String title, Integer type, Integer status, int pageNum, int pageSize) {
        // 计算分页偏移量
        int offset = (pageNum - 1) * pageSize;
        // 查询数据列表
        List<Notice> list = noticeMapper.findList(title, type, status, offset, pageSize);
        // 查询总记录数
        long total = noticeMapper.countList(title, type, status);
        return PageResult.of(list, total, pageNum, pageSize);
    }

    /**
     * 根据ID查询公告
     */
    @Override
    public Notice findById(Long id) {
        return noticeMapper.findById(id);
    }

    /**
     * 保存公告（新增或更新）
     * 如果ID为空则新增，否则更新
     */
    @Override
    public void save(Notice notice) {
        if (notice.getId() == null) {
            if (notice.getType() == null) {
                notice.setType(0);
            }
            if (notice.getIsTop() == null) {
                notice.setIsTop(0);
            }
            if (notice.getStatus() == null) {
                notice.setStatus(1);
            }
            notice.setCreateTime(new Date());
            notice.setUpdateTime(new Date());
            noticeMapper.insert(notice);
        } else {
            // 更新公告
            notice.setUpdateTime(new Date());
            noticeMapper.update(notice);
        }
    }

    /**
     * 删除公告
     */
    @Override
    public void delete(Long id) {
        noticeMapper.deleteById(id);
    }

    /**
     * 查询已发布的公告（前台首页展示）
     */
    @Override
    public List<Notice> findPublished(int limit) {
        return noticeMapper.findPublished(limit);
    }
}
