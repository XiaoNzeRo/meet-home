package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.model.entity.GraphInfo;
import com.jxufe.nzy.lease.model.enums.ItemType;
import com.jxufe.nzy.lease.web.admin.service.GraphInfoService;
import com.jxufe.nzy.lease.web.admin.mapper.GraphInfoMapper;
import com.jxufe.nzy.lease.web.admin.vo.graph.GraphVo;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

// 针对表【graph_info(图片信息表)】的数据库操作Service实现
@Service
public class GraphInfoServiceImpl extends ServiceImpl<GraphInfoMapper, GraphInfo>
    implements GraphInfoService{

    @Override
    public void removeByItemIdAndItemType(Long id, ItemType itemType) {
        LambdaQueryWrapper<GraphInfo> graphInfoWrapper = new LambdaQueryWrapper<>();
        graphInfoWrapper.eq(GraphInfo::getItemId, id)
                .and(wrapper -> wrapper.eq(GraphInfo::getItemType, itemType));
        this.remove(graphInfoWrapper);
    }

    @Override
    public void saveBatchByGraphVoListAndItemType(List<GraphVo> graphVoList, Long id, ItemType itemType) {
        if (!CollectionUtils.isEmpty(graphVoList)) {
            ArrayList<GraphInfo> graphInfos = new ArrayList<>();
            for (GraphVo graphVo : graphVoList) {
                GraphInfo graphInfo = new GraphInfo();
                graphInfo.setName(graphVo.getName());
                graphInfo.setUrl(graphVo.getUrl());
                graphInfo.setItemType(itemType);
                graphInfo.setItemId(id);

                graphInfos.add(graphInfo);
            }

            this.saveBatch(graphInfos);
        }
    }
}




