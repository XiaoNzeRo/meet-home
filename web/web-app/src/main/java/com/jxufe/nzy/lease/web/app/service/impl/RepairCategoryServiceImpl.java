package com.jxufe.nzy.lease.web.app.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.common.constant.RedisConstant;
import com.jxufe.nzy.lease.model.entity.RepairCategory;
import com.jxufe.nzy.lease.web.app.mapper.RepairCategoryMapper;
import com.jxufe.nzy.lease.web.app.service.RepairCategoryService;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairCategoryTreeVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 报修类别服务实现。
 */
@Service
@Slf4j
public class RepairCategoryServiceImpl extends ServiceImpl<RepairCategoryMapper, RepairCategory>
        implements RepairCategoryService {

    private final RepairCategoryMapper repairCategoryMapper;

    /**
     * Redis（String）模板：用于存储 JSON 字符串，确保缓存内容可读可跨语言使用。
     */
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * Jackson：用于 JSON 序列化/反序列化。
     */
    private final ObjectMapper objectMapper;

    public RepairCategoryServiceImpl(RepairCategoryMapper repairCategoryMapper,
                                     StringRedisTemplate stringRedisTemplate,
                                     ObjectMapper objectMapper) {
        this.repairCategoryMapper = repairCategoryMapper;
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<RepairCategoryTreeVo> listCategoryTree() {
        // 先尝试从 Redis 读取（JSON 缓存），避免频繁访问数据库
        String cacheKey = RedisConstant.APP_REPAIR_CATEGORY_TREE_KEY;
        String cacheJson = null;
        try {
            cacheJson = stringRedisTemplate.opsForValue().get(cacheKey);
        } catch (Exception e) {
            // Redis 不可用时直接回源 DB
            log.warn("读取 APP RepairCategoryTree 缓存失败，将回源 DB。key={}", cacheKey, e);
        }
        if (StringUtils.hasText(cacheJson)) {
            try {
                return objectMapper.readValue(cacheJson,
                        objectMapper.getTypeFactory()
                                .constructCollectionType(List.class, RepairCategoryTreeVo.class));
            } catch (Exception e) {
                // 缓存 JSON 异常（脏数据/版本不兼容）时兜底：删除缓存并走 DB 重建
                log.warn("APP RepairCategoryTree 缓存反序列化失败，将删除缓存并回源 DB。key={}", cacheKey, e);
                try {
                    stringRedisTemplate.delete(cacheKey);
                } catch (Exception ignored) {
                    // 删除失败不影响回源逻辑
                }
            }
        }

        // 1. 读取启用的类别列表（已按父级 + 排序排序）
        List<RepairCategory> categories = repairCategoryMapper.listEnabledCategories();
        if (categories == null || categories.isEmpty()) {
            return new ArrayList<>();
        }

        // 2. 先构建所有节点的 Map，便于 O(1) 查找父节点
        Map<Long, RepairCategoryTreeVo> nodeMap = new LinkedHashMap<>();
        for (RepairCategory category : categories) {
            RepairCategoryTreeVo node = new RepairCategoryTreeVo();
            BeanUtils.copyProperties(category, node);
            nodeMap.put(category.getId(), node);
        }

        // 3. 挂载父子关系
        List<RepairCategoryTreeVo> rootList = new ArrayList<>();
        for (RepairCategory category : categories) {
            Long parentId = category.getParentId();
            RepairCategoryTreeVo current = nodeMap.get(category.getId());

            // parent_id 为空或为 0 视为一级节点
            if (parentId == null || parentId == 0L) {
                rootList.add(current);
                continue;
            }

            RepairCategoryTreeVo parent = nodeMap.get(parentId);
            if (parent != null) {
                parent.getChildren().add(current);
            } else {
                // 异常数据兜底：找不到父节点时，直接放到根节点
                rootList.add(current);
            }
        }

        // 4) 回写 Redis（JSON），后续请求直接命中缓存
        try {
            stringRedisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(rootList));
        } catch (Exception e) {
            // 序列化失败不影响主流程（仍返回 DB 结果），只记录日志即可
            log.warn("APP RepairCategoryTree 缓存序列化失败，将跳过写入。key={}", cacheKey, e);
        }

        return rootList;
    }
}
