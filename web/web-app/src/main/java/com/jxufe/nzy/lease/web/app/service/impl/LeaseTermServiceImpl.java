package com.jxufe.nzy.lease.web.app.service.impl;

import com.jxufe.nzy.lease.model.entity.LeaseTerm;
import com.jxufe.nzy.lease.web.app.mapper.LeaseTermMapper;
import com.jxufe.nzy.lease.web.app.service.LeaseTermService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class LeaseTermServiceImpl extends ServiceImpl<LeaseTermMapper, LeaseTerm>
        implements LeaseTermService {

    private LeaseTermMapper leaseTermMapper;

    @Autowired
    public void setLeaseTermMapper(LeaseTermMapper leaseTermMapper) {
        this.leaseTermMapper = leaseTermMapper;
    }

    @Override
    public List<LeaseTerm> getListByRoomId(Long id) {
        return leaseTermMapper.selectListByRoomId(id);
    }
}




