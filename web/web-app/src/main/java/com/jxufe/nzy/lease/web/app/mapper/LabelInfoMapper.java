package com.jxufe.nzy.lease.web.app.mapper;

import com.jxufe.nzy.lease.model.entity.LabelInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jxufe.nzy.lease.model.ai.RagRoomLabelVo;

import java.util.List;

// 针对表【label_info(标签信息表)】的数据库操作Mapper
public interface LabelInfoMapper extends BaseMapper<LabelInfo> {

    /**
     * 根据房间 id 查询标签信息
     * @param id 房间 id
     * @return 标签信息
     */
    List<LabelInfo> selectListByRoomId(Long id);

    /**
     * 根据公寓 id 查询标签信息
     * @param apartmentId 公寓 id
     * @return 标签信息
     */
    List<LabelInfo> selectListByApartmentId(Long apartmentId);

    /**
     * 根据房间 id 查询标签信息（RAG）
     * @param id 房间 id
     * @return 标签信息（RAG）
     */
    List<RagRoomLabelVo> selectRagListByRoomId(Long id);
}




