package com.yunji.cup.entity.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public abstract class DeviceInfoDTO implements Serializable, ICommonDeviceInfo {
    private static final long serialVersionUID = 1L;
    private String imei;
    private Long eventId;
    private Integer sleepStatus;
    private Integer lockStatus;
    private Integer battleLevel;
    private Integer readSwitchStatus;        // 落杯口状态
    private Integer dustProofDoorStatus;      // 防尘门状态
    private Integer shoppingDoorStatus;       // 购物门状态
    private Integer trayInfraredStatus;         // 托盘红外状态
    private Integer antiPinchInfraredStatus;    // 防夹手红外状态
    private Integer cargoDoorStatus;         // 补货门状态
    private Integer rssi; //信号强度
    private Date lastTime;
    private boolean error;
    private String errorMsg;
}
