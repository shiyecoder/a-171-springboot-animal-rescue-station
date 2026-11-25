package com.animal.service.impl;

import com.animal.common.PageResult;
import com.animal.entity.Notice;
import com.animal.mapper.NoticeMapper;
import com.animal.service.NoticeService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 公告通知服务实现类
 */
@Service
public class NoticeServiceImpl implements NoticeService {

    @Autowired
    private NoticeMapper noticeMapper;

    /**
     * 分页查询公告列表
     */
    @Override
    public PageResult<Notice> findPage(Integer pageNum, Integer pageSize, String title, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Notice> list = noticeMapper.selectPage(title, status);
        PageInfo<Notice> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal());
    }

    /**
     * 根据ID查询公告
     */
    @Override
    public Notice findById(Long id) {
        return noticeMapper.selectById(id);
    }

    /**
     * 新增或更新公告
     */
    @Override
    public void save(Notice notice) {
        if (notice.getId() == null || notice.getId() == 0) {
            noticeMapper.insert(notice);
        } else {
            noticeMapper.update(notice);
        }
    }

    /**
     * 根据ID删除公告
     */
    @Override
    public void deleteById(Long id) {
        noticeMapper.deleteById(id);
    }
}
