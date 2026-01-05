package com.yunji.cabinet.device;

import lombok.Getter;

@Getter
public enum DeviceStatusEnum {

    ONE(1,"状态1"),
    TWO(2,"状态2"),
    ERROR(3,"异常");

    private final Integer code;
    private final String text;

    DeviceStatusEnum(Integer code, String text) {
        this.code = code;
        this.text = text;
    }

}
