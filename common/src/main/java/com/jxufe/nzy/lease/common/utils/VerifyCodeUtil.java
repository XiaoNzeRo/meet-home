package com.jxufe.nzy.lease.common.utils;

import java.util.Random;

public class VerifyCodeUtil {

    public static String getVerifyCode(Integer length) {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < length; i++) {
            code.append(random.nextInt(10));
        }

        return code.toString();
    }
}
