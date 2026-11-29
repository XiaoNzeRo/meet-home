package com.jxufe.nzy.lease.web.app.service;

/**
 * 租金账单生成服务。
 */
public interface RentBillService {

    /**
     * 扫描租约并生成应付租金账单。
     */
    void generateRentBills();
}
