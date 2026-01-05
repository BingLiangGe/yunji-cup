package com.yunji.cabinet.device.impl;

import com.yunji.cabinet.device.*;
import com.yunji.cabinet.device.factory.DeviceStrategyFactory;
import com.yunji.cabinet.domain.DeviceEventDO;
import com.yunji.common.exception.device.DeviceErrorEnum;
import com.yunji.common.exception.device.DeviceException;
import com.yunji.common.utils.JsonUtil;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.cup.entity.bo.CommonDeviceInfoBO;
import com.yunji.cup.entity.dto.CupDeviceInfoDTO;
import org.springframework.stereotype.Component;

import static com.yunji.common.exception.device.DeviceErrorEnum.CHECKED_212510;

@Component(DeviceStrategyFactory.cup)
public class CupDeviceCommandEngine extends DeviceCommandEngine {

    @Override
    public String getTypeCode() {
        return ContainerTypeEnum.CUP.getTypeCode();
    }

    @Override
    public Integer getRssi(String imei) {
        CupDeviceInfoDTO newest = DeviceSpinService.getNewest(imei, getTypeCode());
        if (newest != null && newest.getRssi() > 2)
            return newest.getRssi();
        else
            throw new DeviceException(DeviceErrorEnum.CHECKED_202509, imei);
    }

    @Override
    public CommonDeviceInfoBO getDeviceInfo(DeviceEventDO data) {
        return new CommonDeviceInfoBO(JsonUtil.readValue(data.getBeforeCmd(), CupDeviceInfoDTO.class),
                JsonUtil.readValue(data.getAfterCmd(), CupDeviceInfoDTO.class));
    }

    @Override
    public Boolean restockInfraredCheck(String imei) {
        CupDeviceInfoDTO newest =DeviceSpinService.getNewest(imei,getTypeCode());
        if (BeanUtils.equals(DeviceStatusEnum.ERROR.getCode(),newest.getBottomInfraredStatus(),newest.getTopInfraredStatus())) {
            throw  new DeviceException(CHECKED_212510,imei);
        }
        return true;
    }

    @Override
    public boolean isLock(String imei) {
        CupDeviceInfoDTO info = (CupDeviceInfoDTO) DeviceInfoCache.getInfo(imei);
        return info != null && info.getCargoDoorStatus() == 1 ;
    }

    @Override
    public boolean validateDustProofStatus(String imei) {
        CupDeviceInfoDTO infoDTO = DeviceSpinService.spinGet(imei, a -> {
            if (a == null)
                return false;
            return a.getDustProofDoorStatus().equals(DeviceStatusEnum.ONE.getCode())
                    && a.getTrayInfraredStatus().equals(DeviceStatusEnum.TWO.getCode());
        }, ContainerTypeEnum.getClass(getTypeCode()));
        return infoDTO.getDustProofDoorStatus().equals(DeviceStatusEnum.ONE.getCode())
                && infoDTO.getTrayInfraredStatus().equals(DeviceStatusEnum.TWO.getCode());
    }

    @Override
    public boolean validateRestockDoorStatus(String imei) {
        CupDeviceInfoDTO infoDTO = DeviceSpinService.spinGet(imei, a -> {
            if (a == null)
                return false;
            return a.getCargoDoorStatus().equals(DeviceStatusEnum.ONE.getCode())
                    && a.getBottomInfraredStatus().equals(DeviceStatusEnum.TWO.getCode());
        }, ContainerTypeEnum.getClass(getTypeCode()));
        System.out.println(JsonUtil.toJsonString(infoDTO));
        return infoDTO.getCargoDoorStatus().equals(DeviceStatusEnum.ONE.getCode())
                && infoDTO.getBottomInfraredStatus().equals(DeviceStatusEnum.TWO.getCode());
    }

    @Override
    public boolean validateOpenShopDoorStatus(String imei) {
        CupDeviceInfoDTO infoDTO = DeviceSpinService.spinGet(imei, a -> {
            if (a == null)
                return false;
            return a.getShoppingDoorStatus().equals(DeviceStatusEnum.TWO.getCode())
                    && a.getTrayInfraredStatus().equals(DeviceStatusEnum.ONE.getCode());
        }, ContainerTypeEnum.getClass(getTypeCode()));
        return infoDTO.getShoppingDoorStatus().equals(DeviceStatusEnum.TWO.getCode())
                && infoDTO.getTrayInfraredStatus().equals(DeviceStatusEnum.ONE.getCode());
    }

    @Override
    public boolean validateCloseShopDoorStatus(String imei) {
        CupDeviceInfoDTO infoDTO = DeviceSpinService.spinGet(imei, a -> {
            if (a == null)
                return false;
            return a.getShoppingDoorStatus().equals(DeviceStatusEnum.ONE.getCode());
        }, ContainerTypeEnum.getClass(getTypeCode()));
        return infoDTO.getShoppingDoorStatus().equals(DeviceStatusEnum.ONE.getCode());
    }

}
