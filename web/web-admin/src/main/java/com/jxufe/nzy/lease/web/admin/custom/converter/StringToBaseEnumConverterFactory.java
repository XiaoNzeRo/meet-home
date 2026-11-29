package com.jxufe.nzy.lease.web.admin.custom.converter;

import com.jxufe.nzy.lease.model.enums.BaseEnum;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.converter.ConverterFactory;
import org.springframework.stereotype.Component;

@Component
public class StringToBaseEnumConverterFactory implements ConverterFactory<String, BaseEnum> {
    @Override
    public <T extends BaseEnum> Converter<String, T> getConverter(Class<T> targetType) {
        return new Converter<String, T>() {
            @Override
            public T convert(String code) {
                for (T type : targetType.getEnumConstants()) {
                    if (type.getCode().equals(Integer.valueOf(code))) {
                        return type;
                    }
                }

                throw new IllegalArgumentException("code：" + code + " 不合法！");
            }
        };
    }
}
