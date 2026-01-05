package com.yunji.cup.entity.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Date;
import java.util.List;


public interface ICommonDeviceInfo {

     String getImei();
     Long getEventId();
     Integer getSleepStatus();
     Integer getLockStatus();
     Integer getBattleLevel();
     Integer getRssi(); //信号强度
     Integer getReadSwitchStatus(); // 落杯口状态
     Integer getDustProofDoorStatus(); // 防尘门状态
     Integer getShoppingDoorStatus(); // 购物门状态
     Integer getTrayInfraredStatus(); // 托盘红外状态
     Integer getAntiPinchInfraredStatus(); // 防夹手红外状态
     Integer getCargoDoorStatus(); // 补货门状态
     @JsonIgnore
     List<ICommonDeviceDetail> getDetailList();
     Date getLastTime();
}
