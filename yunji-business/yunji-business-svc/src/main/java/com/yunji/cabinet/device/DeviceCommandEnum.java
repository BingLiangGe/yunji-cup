package com.yunji.cabinet.device;

import lombok.Getter;

/**
 * @author : peter-zhu
 * @date : 2025/1/14 14:27
 * @description : TODO
 **/
@Getter
public enum DeviceCommandEnum {
    PING("ping机器"),//ping机器
    GET_DEVICE_INFO("查看上报状态"),//查看上报状态
    GET_VERSION("获取版本号"),//获取版本号
    DEVICE_GRADE("设备升级"),//设备升级
    OPEN_RESTOCK_DOOR("打开补货门"), //打开补货门
    OPEN_SHOPPING_DOOR("打开购物们"), //打开购物门
    CLOSE_SHOPPING_DOOR("关闭购物们"),
    OPEN_DUSTPROOF_DOOR("打开防尘门"),
    CLOSE_DUSTPROOF_DOOR("关闭防尘门"),//关闭防尘门
    SHOPPING("购物"),//购物
    ;
    private final String desc;
    DeviceCommandEnum(String desc) {
        this.desc = desc;
    }

    public static String getDesc(String name) {
        for (DeviceCommandEnum e : DeviceCommandEnum.values()) {
            if (e.name().equals(name)) {
                return e.desc;
            }
        }
        return null;
    }
}
