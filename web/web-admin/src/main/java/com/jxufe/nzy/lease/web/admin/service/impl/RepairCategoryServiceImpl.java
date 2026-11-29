package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jxufe.nzy.lease.common.constant.RedisConstant;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.RepairCategory;
import com.jxufe.nzy.lease.web.admin.mapper.RepairCategoryMapper;
import com.jxufe.nzy.lease.web.admin.mapper.RepairOrderMapper;
import com.jxufe.nzy.lease.web.admin.dto.repair.RepairCategorySaveOrUpdateDto;
import com.jxufe.nzy.lease.web.admin.service.RepairCategoryService;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairCategoryManageTreeVo;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairCategoryTreeVo;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairCategoryCandidateVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 报修类别服务实现（管理端）。
 */
@Service
@Slf4j
public class RepairCategoryServiceImpl extends ServiceImpl<RepairCategoryMapper, RepairCategory>
        implements RepairCategoryService {

    private final RepairCategoryMapper repairCategoryMapper;
    private final RepairOrderMapper repairOrderMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    public RepairCategoryServiceImpl(RepairCategoryMapper repairCategoryMapper,
                                     RepairOrderMapper repairOrderMapper,
                                     StringRedisTemplate stringRedisTemplate,
                                     ObjectMapper objectMapper) {
        this.repairCategoryMapper = repairCategoryMapper;
        this.repairOrderMapper = repairOrderMapper;
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<RepairCategoryTreeVo> listCategoryTree() {
        // 先尝试从 Redis 读取（JSON 缓存），避免频繁访问数据库
        String cacheKey = RedisConstant.ADMIN_REPAIR_CATEGORY_TREE_KEY;
        String cacheJson = null;
        try {
            cacheJson = stringRedisTemplate.opsForValue().get(cacheKey);
        } catch (Exception e) {
            // Redis 不可用时直接回源 DB
            log.warn("读取 ADMIN RepairCategoryTree 缓存失败，将回源 DB。key={}", cacheKey, e);
        }
        if (StringUtils.hasText(cacheJson)) {
            try {
                return objectMapper.readValue(cacheJson,
                        objectMapper.getTypeFactory()
                                .constructCollectionType(List.class, RepairCategoryTreeVo.class));
            } catch (Exception e) {
                // 缓存 JSON 异常时兜底：删除缓存并走 DB 重建
                log.warn("ADMIN RepairCategoryTree 缓存反序列化失败，将删除缓存并回源 DB。key={}", cacheKey, e);
                try {
                    stringRedisTemplate.delete(cacheKey);
                } catch (Exception ignored) {
                    // 删除失败不影响回源逻辑
                }
            }
        }

        // 1) 查询启用类别列表
        List<RepairCategory> categories = repairCategoryMapper.listEnabledCategories();
        List<RepairCategoryTreeVo> rootList = buildEnabledTree(categories);

        // 2) 回写 Redis（JSON），后续请求直接命中缓存
        try {
            String json = objectMapper.writeValueAsString(rootList);
            stringRedisTemplate.opsForValue().set(cacheKey, json);
        } catch (Exception e) {
            log.warn("ADMIN RepairCategoryTree 缓存序列化失败，将跳过写入。key={}", cacheKey, e);
        }

        return rootList;
    }

    @Override
    public List<RepairCategoryManageTreeVo> listManageTree() {
        // 先尝试从 Redis 读取（JSON 缓存）
        String cacheKey = RedisConstant.ADMIN_REPAIR_CATEGORY_MANAGE_TREE_KEY;
        String cacheJson = null;
        try {
            cacheJson = stringRedisTemplate.opsForValue().get(cacheKey);
        } catch (Exception e) {
            log.warn("读取 ADMIN RepairCategoryManageTree 缓存失败，将回源 DB。key={}", cacheKey, e);
        }
        if (StringUtils.hasText(cacheJson)) {
            try {
                return objectMapper.readValue(cacheJson,
                        objectMapper.getTypeFactory()
                                .constructCollectionType(List.class, RepairCategoryManageTreeVo.class));
            } catch (Exception e) {
                log.warn("ADMIN RepairCategoryManageTree 缓存反序列化失败，将删除缓存并回源 DB。key={}", cacheKey, e);
                try {
                    stringRedisTemplate.delete(cacheKey);
                } catch (Exception ignored) {
                    // 删除失败不影响回源逻辑
                }
            }
        }

        // 查询全部类别（包含禁用）
        List<RepairCategory> categories = repairCategoryMapper.listAllCategories();
        List<RepairCategoryManageTreeVo> rootList = buildManageTree(categories);

        // 回写 Redis（JSON）
        try {
            stringRedisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(rootList));
        } catch (Exception e) {
            log.warn("ADMIN RepairCategoryManageTree 缓存序列化失败，将跳过写入。key={}", cacheKey, e);
        }

        return rootList;
    }

    @Override
    public void saveOrUpdateCategory(RepairCategorySaveOrUpdateDto dto) {
        // 基础参数校验
        if (dto == null || !StringUtils.hasText(dto.getName())) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "类别名称不能为空");
        }

        Long parentId = dto.getParentId() == null ? 0L : dto.getParentId();

        // 父级校验：父级不存在则拒绝
        RepairCategory parentCategory = null;
        if (parentId > 0) {
            parentCategory = this.getById(parentId);
            if (parentCategory == null) {
                throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "父级类别不存在");
            }
        }

        // 防止父级选择自身或子孙（避免形成循环）
        if (dto.getId() != null && dto.getId().equals(parentId)) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "父级不能选择自身");
        }
        if (dto.getId() != null && parentId > 0) {
            List<RepairCategory> allCategories = repairCategoryMapper.listAllCategories();
            Set<Long> descendantIds = collectDescendantIds(allCategories, dto.getId());
            if (descendantIds.contains(parentId)) {
                throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "父级不能选择子类别");
            }
        }

        // 启用校验：启用子类前需先启用父级
        if (dto.getIsEnabled() != null && dto.getIsEnabled() == 1 && parentId > 0) {
            if (parentCategory == null) {
                parentCategory = this.getById(parentId);
            }
            if (parentCategory != null && parentCategory.getIsEnabled() == 0) {
                throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "请先启用父级类别");
            }
        }

        // 组装实体并保存
        RepairCategory category = new RepairCategory();
        category.setId(dto.getId());
        category.setParentId(parentId);
        category.setName(dto.getName().trim());
        category.setSort(dto.getSort() == null ? 0 : dto.getSort());
        category.setIsEnabled(dto.getIsEnabled() == null ? 1 : dto.getIsEnabled());
        this.saveOrUpdate(category);

        // 处理禁用级联：当当前类别被禁用时，级联禁用所有子孙类别
        if (category.getId() != null && category.getIsEnabled() != null
                && category.getIsEnabled() == 0) {
            List<RepairCategory> allCategories = repairCategoryMapper.listAllCategories();
            Set<Long> descendantIds = collectDescendantIds(allCategories, category.getId());
            if (!descendantIds.isEmpty()) {
                this.lambdaUpdate()
                        .in(RepairCategory::getId, descendantIds)
                        .set(RepairCategory::getIsEnabled, (byte) 0)
                        .update();
            }
        }

        // 变更后刷新缓存（JSON），确保 APP/管理端读取到最新类别数据
        refreshRepairCategoryCache();
    }

    @Override
    public void removeCategoryById(Long id) {
        if (id == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "类别id不能为空");
        }

        // 1) 子类校验：有子类禁止删除
        long childCount = this.lambdaQuery()
                .eq(RepairCategory::getParentId, id)
                .count();
        if (childCount > 0) {
            throw new LeaseException(ResultCodeEnum.DELETE_ERROR);
        }

        // 2) 引用校验：被工单引用禁止删除
        Long orderCount = repairOrderMapper.countByCategoryId(id);
        if (orderCount != null && orderCount > 0) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "类别已被报修工单引用，无法删除");
        }

        // 3) 执行删除
        boolean removed = this.removeById(id);
        if (!removed) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "删除失败");
        }

        // 删除后刷新缓存（JSON）
        refreshRepairCategoryCache();
    }

    /**
     * 刷新「RepairCategory 相关」Redis 缓存（JSON）。
     * 说明：
     *     1. 管理端：启用类别树、管理树（含禁用）
     *     2. APP 端：启用类别树、AI 二级类别候选集
     * 当管理端对类别做新增/修改/删除后，必须主动刷新缓存，保证两端数据一致。
     */
    private void refreshRepairCategoryCache() {
        refreshEnabledTreeCache();
        refreshManageTreeCache();
        refreshAiCandidateCache();
    }

    /**
     * 刷新启用类别树缓存（同时写入 APP/ADMIN 的 key）。
     */
    private void refreshEnabledTreeCache() {
        List<RepairCategory> enabledCategories = repairCategoryMapper.listEnabledCategories();
        List<RepairCategoryTreeVo> enabledTree = buildEnabledTree(enabledCategories);
        try {
            String json = objectMapper.writeValueAsString(enabledTree);
            // 管理端缓存
            stringRedisTemplate.opsForValue().set(RedisConstant.ADMIN_REPAIR_CATEGORY_TREE_KEY, json);
            // APP 端缓存（JSON 结构与管理端一致：id/name/children）
            stringRedisTemplate.opsForValue().set(RedisConstant.APP_REPAIR_CATEGORY_TREE_KEY, json);
        } catch (Exception e) {
            // 刷新失败时删除旧缓存，避免误用旧数据（若 Redis 不可用则删除也可能失败）
            log.warn("刷新启用类别树缓存失败，将尝试删除旧缓存。", e);
            try {
                stringRedisTemplate.delete(RedisConstant.ADMIN_REPAIR_CATEGORY_TREE_KEY);
                stringRedisTemplate.delete(RedisConstant.APP_REPAIR_CATEGORY_TREE_KEY);
            } catch (Exception ignored) {
                // ignore
            }
        }
    }

    /**
     * 刷新管理树缓存（含禁用项）。
     */
    private void refreshManageTreeCache() {
        List<RepairCategory> allCategories = repairCategoryMapper.listAllCategories();
        List<RepairCategoryManageTreeVo> manageTree = buildManageTree(allCategories);
        try {
            stringRedisTemplate.opsForValue()
                    .set(RedisConstant.ADMIN_REPAIR_CATEGORY_MANAGE_TREE_KEY,
                            objectMapper.writeValueAsString(manageTree));
        } catch (Exception e) {
            log.warn("刷新管理端类别管理树缓存失败，将尝试删除旧缓存。", e);
            try {
                stringRedisTemplate.delete(RedisConstant.ADMIN_REPAIR_CATEGORY_MANAGE_TREE_KEY);
            } catch (Exception ignored) {
                // ignore
            }
        }
    }

    /**
     * 刷新 APP 端 AI 二级类别候选集缓存（用于图像识别的候选输入）。
     */
    private void refreshAiCandidateCache() {
        List<RepairCategoryCandidateVo> candidates = repairCategoryMapper.listEnabledSecondLevelWithParent();
        if (candidates == null) {
            candidates = List.of();
        }
        try {
            stringRedisTemplate.opsForValue()
                    .set(RedisConstant.APP_REPAIR_AI_CATEGORIES_KEY,
                            objectMapper.writeValueAsString(candidates));
        } catch (Exception e) {
            log.warn("刷新 APP 端 AI 报修类别候选缓存失败，将尝试删除旧缓存。", e);
            try {
                stringRedisTemplate.delete(RedisConstant.APP_REPAIR_AI_CATEGORIES_KEY);
            } catch (Exception ignored) {
                // ignore
            }
        }
    }

    /**
     * 构建「启用类别树」结构（仅包含 id/name/children）。
     * @param categories 启用的类别列表（可为空）
     */
    private List<RepairCategoryTreeVo> buildEnabledTree(List<RepairCategory> categories) {
        if (categories == null || categories.isEmpty()) {
            return new ArrayList<>();
        }

        // 1) 构建节点 Map（O(1) 定位父节点）
        Map<Long, RepairCategoryTreeVo> nodeMap = new LinkedHashMap<>();
        for (RepairCategory category : categories) {
            RepairCategoryTreeVo node = new RepairCategoryTreeVo();
            BeanUtils.copyProperties(category, node);
            nodeMap.put(category.getId(), node);
        }

        // 2) 组装树
        List<RepairCategoryTreeVo> rootList = new ArrayList<>();
        for (RepairCategory category : categories) {
            Long parentId = category.getParentId();
            RepairCategoryTreeVo current = nodeMap.get(category.getId());
            if (parentId == null || parentId == 0L) {
                rootList.add(current);
                continue;
            }
            RepairCategoryTreeVo parent = nodeMap.get(parentId);
            if (parent != null) {
                parent.getChildren().add(current);
            } else {
                // 异常数据兜底：父节点不存在时，仍挂到根节点，避免丢数据
                rootList.add(current);
            }
        }

        return rootList;
    }

    /**
     * 构建「管理树」结构（包含 parentId/sort/isEnabled）。
     * @param categories 全量类别列表（可为空）
     */
    private List<RepairCategoryManageTreeVo> buildManageTree(List<RepairCategory> categories) {
        if (categories == null || categories.isEmpty()) {
            return new ArrayList<>();
        }

        // 1) 构建节点 Map
        Map<Long, RepairCategoryManageTreeVo> nodeMap = new LinkedHashMap<>();
        for (RepairCategory category : categories) {
            RepairCategoryManageTreeVo node = new RepairCategoryManageTreeVo();
            BeanUtils.copyProperties(category, node);
            nodeMap.put(category.getId(), node);
        }

        // 2) 组装树
        List<RepairCategoryManageTreeVo> rootList = new ArrayList<>();
        for (RepairCategory category : categories) {
            Long parentId = category.getParentId();
            RepairCategoryManageTreeVo current = nodeMap.get(category.getId());
            if (parentId == null || parentId == 0L) {
                rootList.add(current);
                continue;
            }
            RepairCategoryManageTreeVo parent = nodeMap.get(parentId);
            if (parent != null) {
                parent.getChildren().add(current);
            } else {
                rootList.add(current);
            }
        }

        return rootList;
    }

    /**
     * 递归收集某个节点的所有子孙 id（用于父级选择校验与禁用级联）。
     */
    private Set<Long> collectDescendantIds(List<RepairCategory> allCategories, Long categoryId) {
        Map<Long, List<Long>> childrenMap = new HashMap<>();
        for (RepairCategory category : allCategories) {
            Long parentId = category.getParentId() == null ? 0L : category.getParentId();
            childrenMap.computeIfAbsent(parentId, key -> new ArrayList<>()).add(category.getId());
        }

        Set<Long> result = new HashSet<>();
        dfsCollect(childrenMap, categoryId, result);
        return result;
    }

    /**
     * 深度优先收集子孙节点。
     */
    private void dfsCollect(Map<Long, List<Long>> childrenMap, Long currentId, Set<Long> result) {
        List<Long> children = childrenMap.get(currentId);
        if (children == null || children.isEmpty()) {
            return;
        }
        for (Long childId : children) {
            result.add(childId);
            dfsCollect(childrenMap, childId, result);
        }
    }
}
