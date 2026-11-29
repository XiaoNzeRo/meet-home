package com.jxufe.nzy.lease.web.admin.service.impl;

import com.jxufe.nzy.lease.model.entity.AttrKey;
import com.jxufe.nzy.lease.web.admin.mapper.AttrKeyMapper;
import com.jxufe.nzy.lease.web.admin.service.AttrKeyService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.web.admin.vo.attr.AttrKeyVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

// 针对表【attr_key(房间基本属性表)】的数据库操作Service实现
@Service
public class AttrKeyServiceImpl extends ServiceImpl<AttrKeyMapper, AttrKey>
    implements AttrKeyService{

    private AttrKeyMapper attrKeyMapper;

    @Autowired
    public void setAttrKeyMapper(AttrKeyMapper attrKeyMapper) {     // 该警告不影响程序运行
        this.attrKeyMapper = attrKeyMapper;
    }

    @Override
    public List<AttrKeyVo> listAttrInfo() {
        return attrKeyMapper.listAttrInfo();
    }
}




