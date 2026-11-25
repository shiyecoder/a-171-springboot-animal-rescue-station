package com.rescue.service.impl;

import com.rescue.common.PageResult;
import com.rescue.entity.HelpPost;
import com.rescue.mapper.HelpPostMapper;
import com.rescue.service.HelpPostService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 求助帖子服务实现类
 * 实现求助帖子的增删改查及前台展示业务逻辑
 *
 * @author rescue
 */
@Service
public class HelpPostServiceImpl implements HelpPostService {

    @Resource
    private HelpPostMapper helpPostMapper;

    /**
     * 分页查询求助帖子列表
     */
    @Override
    public PageResult<HelpPost> findList(String title, Integer status, Long userId, int pageNum, int pageSize) {
        // 计算分页偏移量
        int offset = (pageNum - 1) * pageSize;
        // 查询数据列表
        List<HelpPost> list = helpPostMapper.findList(title, status, userId, offset, pageSize);
        // 查询总记录数
        long total = helpPostMapper.countList(title, status, userId);
        return PageResult.of(list, total, pageNum, pageSize);
    }

    /**
     * 根据ID查询帖子详情
     */
    @Override
    public HelpPost findById(Long id) {
        return helpPostMapper.findById(id);
    }

    /**
     * 保存帖子（新增或更新）
     * 如果ID为空则新增，否则更新
     */
    @Override
    public void save(HelpPost post) {
        if (post.getId() == null) {
            if (post.getStatus() == null) {
                post.setStatus(0);
            }
            post.setCreateTime(new Date());
            post.setUpdateTime(new Date());
            helpPostMapper.insert(post);
        } else {
            // 更新帖子
            post.setUpdateTime(new Date());
            helpPostMapper.update(post);
        }
    }

    /**
     * 删除帖子
     */
    @Override
    public void delete(Long id) {
        helpPostMapper.deleteById(id);
    }

    /**
     * 查询最新求助帖子（前台首页展示）
     */
    @Override
    public List<HelpPost> findLatest(int limit) {
        return helpPostMapper.findLatest(limit);
    }
}
