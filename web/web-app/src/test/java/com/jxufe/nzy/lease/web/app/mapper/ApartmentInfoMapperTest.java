package com.jxufe.nzy.lease.web.app.mapper;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
@SpringBootTest
class ApartmentInfoMapperTest {

    @Autowired
    private ApartmentInfoMapper apartmentInfoMapper;

    @Test
    void selectRagByRoomId() {
//        log.info(apartmentInfoMapper.selectRagByRoomId(2L).toString());
    }
}