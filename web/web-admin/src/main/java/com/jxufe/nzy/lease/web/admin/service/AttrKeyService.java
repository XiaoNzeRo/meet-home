package com.jxufe.nzy.lease.web.admin.service;

import com.jxufe.nzy.lease.model.entity.AttrKey;
import com.jxufe.nzy.lease.web.admin.vo.attr.AttrKeyVo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

// 针对表【attr_key(房间基本属性表)】的数据库操作Service
public interface AttrKeyService extends IService<AttrKey> {

    /**
     * 查询全部属性名称和属性值列表
     * @return 全部属性名称和属性值的列表
     */
    List<AttrKeyVo> listAttrInfo();
}
