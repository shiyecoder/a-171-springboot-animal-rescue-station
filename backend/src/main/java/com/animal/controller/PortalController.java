package com.animal.controller;

import com.animal.common.PageResult;
import com.animal.common.Result;
import com.animal.entity.AnimalInfo;
import com.animal.entity.DonationRecord;
import com.animal.entity.HelpPost;
import com.animal.entity.Notice;
import com.animal.mapper.VolunteerApplyMapper;
import com.animal.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 门户控制器
 * 提供前台门户页面所需的公开接口，无需登录即可访问
 */
@RestController
@RequestMapping("/api/portal")
public class PortalController {

    @Autowired
    private AnimalInfoService animalInfoService;

    @Autowired
    private AnimalCategoryService animalCategoryService;

    @Autowired
    private NoticeService noticeService;

    @Autowired
    private HelpPostService helpPostService;

    @Autowired
    private DonationRecordService donationRecordService;

    @Autowired
    private RescueRecordService rescueRecordService;

    @Autowired
    private AdoptionRecordService adoptionRecordService;

    @Autowired
    private VolunteerApplyMapper volunteerApplyMapper;

    /**
     * 查询动物信息列表（门户）
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param categoryId 分类ID
     * @param status 状态
     * @return 分页结果
     */
    @GetMapping("/animals")
    public Result<PageResult<AnimalInfo>> getAnimals(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status) {
        try {
            PageResult<AnimalInfo> pageResult = animalInfoService.findPage(pageNum, pageSize, null, categoryId, status);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询动物详情（门户）
     * @param id 动物ID
     * @return 动物信息
     */
    @GetMapping("/animals/{id}")
    public Result<AnimalInfo> getAnimalDetail(@PathVariable Long id) {
        try {
            AnimalInfo animalInfo = animalInfoService.findById(id);
            return Result.success(animalInfo);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询公告列表（门户，仅已发布）
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    @GetMapping("/notices")
    public Result<PageResult<Notice>> getNotices(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            PageResult<Notice> pageResult = noticeService.findPage(pageNum, pageSize, null, 1);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询求助帖子列表（门户）
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    @GetMapping("/helpPosts")
    public Result<PageResult<HelpPost>> getHelpPosts(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            PageResult<HelpPost> pageResult = helpPostService.findPage(pageNum, pageSize, null, null, null);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询捐赠记录列表（门户）
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    @GetMapping("/donations")
    public Result<PageResult<DonationRecord>> getDonations(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            PageResult<DonationRecord> pageResult = donationRecordService.findPage(pageNum, pageSize, null, null);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询门户统计数据
     * @return 包含各项统计数据的Map
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("animalTotal", animalInfoService.countTotal());
            stats.put("rescueTotal", rescueRecordService.countTotal());
            stats.put("adoptionTotal", adoptionRecordService.countTotal());
            stats.put("donationTotal", donationRecordService.sumTotal());

            List<Map<String, Object>> volunteerStats = volunteerApplyMapper.countByStatus();
            int volunteerTotal = 0;
            for (Map<String, Object> item : volunteerStats) {
                Object statusObj = item.get("status");
                if (statusObj != null && Integer.valueOf(1).equals(Integer.valueOf(statusObj.toString()))) {
                    Object countObj = item.get("count");
                    if (countObj != null) {
                        volunteerTotal = Integer.parseInt(countObj.toString());
                    }
                    break;
                }
            }
            stats.put("volunteerTotal", volunteerTotal);
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询动物分类列表（门户）
     * @return 分类列表
     */
    @GetMapping("/categories")
    public Result<?> getCategories() {
        try {
            return Result.success(animalCategoryService.findAll());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
