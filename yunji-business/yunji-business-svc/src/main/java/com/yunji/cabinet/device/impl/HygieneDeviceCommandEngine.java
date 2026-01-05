package com.yunji.cabinet.device.impl;

import com.yunji.cabinet.device.*;
import com.yunji.cabinet.device.factory.DeviceStrategyFactory;
import com.yunji.cabinet.domain.DeviceEventDO;
import com.yunji.common.exception.device.DeviceErrorEnum;
import com.yunji.common.exception.device.DeviceException;
import com.yunji.common.utils.JsonUtil;
import com.yunji.cup.entity.bo.CommonDeviceInfoBO;
import com.yunji.cup.entity.dto.HygieneInfoDTO;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component(DeviceStrategyFactory.WIPE)
public class HygieneDeviceCommandEngine extends DeviceCommandEngine {

    @Override
    public String getTypeCode() {
        return ContainerTypeEnum.WIPE.getTypeCode();
    }

    @Override
    public Integer getRssi(String imei) {
        HygieneInfoDTO newest = DeviceSpinService.getNewest(imei, getTypeCode());
        if (newest != null)
            return newest.getRssi();
        else
            throw new DeviceException(DeviceErrorEnum.CHECKED_202509, imei);
    }


    @Override
    public CommonDeviceInfoBO getDeviceInfo(DeviceEventDO deviceEventDO) {
        return new CommonDeviceInfoBO(JsonUtil.readValue(deviceEventDO.getBeforeCmd(), HygieneInfoDTO.class),
                JsonUtil.readValue(deviceEventDO.getAfterCmd(), HygieneInfoDTO.class));
    }

    @Override
    public Boolean restockInfraredCheck(String imei) {
        return false;
    }

    @Override
    public boolean isLock(String imei) {
        HygieneInfoDTO info = (HygieneInfoDTO) DeviceInfoCache.getInfo(imei);
        return info != null && info.getLockStatus() == 1;
    }

    @Override
    public boolean validateDustProofStatus(String imei) {
        return false;
    }

    @Override
    public boolean validateRestockDoorStatus(String imei) {
        return false;
    }

    @Override
    public boolean validateOpenShopDoorStatus(String imei) {
        return false;
    }

    @Override
    public boolean validateCloseShopDoorStatus(String imei) {
        return false;
    }

    private Map<Integer, Long> getCellMap(String imei) {
        return new HashMap<>();
    }
}
