package com.animal.service.impl;

import com.animal.common.PageResult;
import com.animal.entity.HelpPost;
import com.animal.mapper.HelpPostMapper;
import com.animal.service.HelpPostService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 求助帖子服务实现类
 */
@Service
public class HelpPostServiceImpl implements HelpPostService {

    @Autowired
    private HelpPostMapper helpPostMapper;

    /**
     * 分页查询求助帖子列表
     */
    @Override
    public PageResult<HelpPost> findPage(Integer pageNum, Integer pageSize, String title, Integer status, Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<HelpPost> list = helpPostMapper.selectPage(title, status, userId);
        PageInfo<HelpPost> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal());
    }

    /**
     * 根据ID查询求助帖子
     */
    @Override
    public HelpPost findById(Long id) {
        return helpPostMapper.selectById(id);
    }

    /**
     * 新增或更新求助帖子
     */
    @Override
    public void save(HelpPost post) {
        if (post.getId() == null || post.getId() == 0) {
            if (post.getStatus() == null) {
                post.setStatus(1);
            }
            helpPostMapper.insert(post);
        } else {
            helpPostMapper.update(post);
        }
    }

    /**
     * 根据ID删除求助帖子
     */
    @Override
    public void deleteById(Long id) {
        helpPostMapper.deleteById(id);
    }
}
