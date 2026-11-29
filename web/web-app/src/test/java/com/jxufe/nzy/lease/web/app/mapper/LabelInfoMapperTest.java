package com.jxufe.nzy.lease.web.app.mapper;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
@SpringBootTest
class LabelInfoMapperTest {

    @Autowired
    private LabelInfoMapper labelInfoMapper;

    @Test
    void selectRagListByRoomId() {
//        log.info(labelInfoMapper.selectRagListByRoomId(2L).toString());
    }
}