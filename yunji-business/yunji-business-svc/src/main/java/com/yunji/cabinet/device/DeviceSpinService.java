package com.yunji.cabinet.device;

import com.yunji.common.exception.device.DeviceErrorEnum;
import com.yunji.common.exception.device.DeviceException;
import com.yunji.common.utils.JsonUtil;
import com.yunji.cup.entity.dto.DeviceInfoDTO;
import com.yunji.cup.entity.dto.HygieneInfoDTO;
import com.yunji.cup.entity.dto.CupDeviceInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;

import java.util.Objects;
import java.util.function.Function;

/**
 * @author : peter-zhu
 * @date : 2025/2/8 15:18
 * @description : 自旋获取设备最新状态
 **/
@Slf4j
public class DeviceSpinService {

    private static final int SPIN_TIMES = 25;
    private static final int SPIN_INTERVAL = 500;


    public static <T> void validateCargoStatus(String imei, String typeCode) {
        T status = getStatus(imei, typeCode);
        if (status == null)
            throw new DeviceException(DeviceErrorEnum.CHECKED_202507, imei);

        if (status instanceof CupDeviceInfoDTO) {
            CupDeviceInfoDTO b = (CupDeviceInfoDTO) status;
            if ( b.getLockStatus().equals(0))
                throw new DeviceException(DeviceErrorEnum.CHECKED_202507, imei);
        } else if (status instanceof HygieneInfoDTO) {
            HygieneInfoDTO b = (HygieneInfoDTO) status;
            if (b.getLockStatus().equals(0)) {
                throw new DeviceException(DeviceErrorEnum.CHECKED_202507, imei);
            }
        }
        log.info("DeviceSpinService validateCargoStatus getStatus={}", JsonUtil.toJsonString(status));
    }

    public static <T> T getStatus(String imei, String typeCode) {
        return spinGet(imei, a -> {
            if (a == null)
                return false;
            if (a instanceof CupDeviceInfoDTO) {
                CupDeviceInfoDTO b = (CupDeviceInfoDTO) a;
                return b.getLockStatus().equals(1);
            } else if (a instanceof HygieneInfoDTO) {
                HygieneInfoDTO b = (HygieneInfoDTO) a;
                return b.getLockStatus().equals(1);
            }
            return true;
        }, ContainerTypeEnum.getClass(typeCode));
    }

    public static <T> T getNewest(String imei, String typeCode) {
        return spinGet(imei, Objects::nonNull, ContainerTypeEnum.getClass(typeCode),true);
    }

    public static <T> T getNewest(String imei, String typeCode,boolean ping) {
        return spinGet(imei, Objects::nonNull, ContainerTypeEnum.getClass(typeCode),ping);
    }

    public static <T> T spinGet(String imei, Function<T, Boolean> compile, Class<T> clazz) {
        return spinGet(imei, compile, clazz, false);
    }

    public static <T> T spinGet(String imei, Function<T, Boolean> compile, Class<T> clazz,boolean ping) {
        DeviceInfoCache.removeInfo(imei);
        if (ping) {
            boolean p = DeviceCommandEngine.online(imei);
            if (!p)
                return null;
        }
        T info;
        for (int i = 0; i < SPIN_TIMES; i++) {
            try {
                Thread.sleep(SPIN_INTERVAL);// 等待 500ms
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            info = clazz.cast(DeviceInfoCache.getInfo(imei));
            if (info == null) continue;
            Boolean rs = compile.apply(info);
            if (rs)
                return info;
        }
        return null;
    }

}
