package com.yunji.cabinet.device;

import cn.hutool.core.util.BooleanUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSONObject;
import com.yunji.cabinet.domain.DeviceEventDO;
import com.yunji.cabinet.dto.device.DeviceCommandDTO;
import com.yunji.cabinet.dto.device.DeviceEventDTO;
import com.yunji.cabinet.dto.device.UpgradeCommandDTO;
import com.yunji.cabinet.service.impl.DeviceService;
import com.yunji.common.base.response.Response;
import com.yunji.common.cache.LockUtil;
import com.yunji.common.exception.device.DeviceErrorEnum;
import com.yunji.common.exception.device.DeviceException;
import com.yunji.common.utils.JsonUtil;
import com.yunji.common.utils.spring.SpringUtils;
import com.yunji.cup.entity.bo.CommonDeviceInfoBO;
import com.yunji.cup.entity.dto.CupDeviceInfoDTO;
import com.yunji.system.context.SystemUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.Assert;

import java.util.Date;


/**
 * @author : peter-zhu
 * @date : 2025/1/14 17:13
 * @description : TODO
 **/
public abstract class DeviceCommandEngine {

    private static final Logger log = LoggerFactory.getLogger(DeviceCommandEngine.class);
    private static String DEVICE_URI;

    @Value("${device.url:''}")
    public void setCommandUrl(String deviceUri) {
        DEVICE_URI = deviceUri;
    }

    public abstract String getTypeCode();

    public abstract Integer getRssi(String imei);

    public abstract CommonDeviceInfoBO getDeviceInfo(DeviceEventDO data);

    public abstract Boolean restockInfraredCheck(String imei);

    public abstract boolean isLock(String imei);

    public abstract boolean validateDustProofStatus(String imei);

    public abstract boolean validateRestockDoorStatus(String imei);

    public abstract boolean validateOpenShopDoorStatus(String imei);

    public abstract boolean validateCloseShopDoorStatus(String imei);

    public static CommonDeviceInfoBO getDeviceInfo(DeviceEventDO data, String valueType) {
        return new CommonDeviceInfoBO(JsonUtil.readValue(data.getBeforeCmd(), ContainerTypeEnum.getClass(valueType)),
                JsonUtil.readValue(data.getAfterCmd(), ContainerTypeEnum.getClass(valueType)));
    }

    public static boolean executeCommand(DeviceCommandDTO commandDTO) {
        boolean lock = LockUtil.tryLock(commandDTO.getImei(), 30, 60);
        try {
            if (lock) {
                String jsonString = JsonUtil.toJsonString(commandDTO);
                String result = HttpUtil.post(DEVICE_URI + "/command", jsonString);
                Response<?> response = JSONObject.parseObject(result, Response.class);
                boolean ack = response.isSuccess();
                if (!ack)
                    log.error("response.getMsg:{},cmd:{}", response.getMsg(), JsonUtil.toJsonString(commandDTO));
                return ack;
            }
        } finally {
            LockUtil.unlock(commandDTO.getImei());
        }
        return true;
    }

    public static int addEvent(DeviceEventDTO eventDTO) {
        int eventId = 0;
        try {
            DeviceService deviceService = SpringUtils.getBean(DeviceService.class);
            DeviceEventDO deviceEventDO = DeviceConvert.initDeviceEvent(eventDTO);
            Object info = DeviceInfoCache.getInfoByType(eventDTO.getCommandDTO().getImei(), deviceEventDO.getContainerType());
            if (info != null)
                deviceEventDO.setBeforeCmd(JsonUtil.toJsonString(info));
            deviceService.createEvent(deviceEventDO);
            eventId = deviceEventDO.getEventId().intValue();
        } catch (Exception e) {
            log.error("DeviceCommandEngine executeEvent errorData:{}", JsonUtil.toJsonString(eventDTO), e);
        }
        return eventId;
    }

    public static boolean executeEvent(DeviceEventDTO eventDTO) {
        DeviceCommandDTO commandDTO = eventDTO.getCommandDTO();
        commandDTO.setEventId(addEvent(eventDTO));
        return executeCommand(commandDTO);
    }

    public static boolean online(String imei) {
        boolean lock = LockUtil.tryLock(imei, 30, 60);
        try {
            if (lock) {
                return BooleanUtil.toBoolean(HttpUtil.get(DEVICE_URI + "/status/" + imei));
            }
        } finally {
            LockUtil.unlock(imei);
        }
        return false;
    }

    public static void validateOnline(String imei) {
        if (!online(imei)) throw new DeviceException(DeviceErrorEnum.CHECKED_202504, imei);
    }

    // 是否正在升级
    public static boolean isUpGrading(String imei) {
        return SystemUtil.redisCache().hasKey(DeviceCacheCode.DEVICE_UPGRADE + imei);
    }

    // 电压是否足够
    public static boolean isVolt(String imei) {
        CupDeviceInfoDTO info = (CupDeviceInfoDTO) DeviceInfoCache.getInfo(imei);
        return info != null && info.getBattleLevel() > 30;
    }

    //升级
    public static boolean upgrade(UpgradeCommandDTO upgrade) {
        Assert.isTrue(!isUpGrading(upgrade.getImei()), "正在升级中");
        SystemUtil.redisCache().set(DeviceCacheCode.DEVICE_UPGRADE + upgrade.getImei(), new Date());
        upgrade.setEventId(-1);
        upgrade.setEvent(DeviceEventEnum.DEVICE_GRADE.name());
        upgrade.setCmd(DeviceCommandEnum.DEVICE_GRADE.name());
        String req = JsonUtil.toJsonString(upgrade);
        String result = HttpUtil.post(DEVICE_URI + "/upgrade", req);
        Response<?> response = JSONObject.parseObject(result, Response.class);
        return response.isSuccess();
    }

    public static Object cabinetStatusList() {
        return HttpUtil.get(DEVICE_URI + "/statusList");
    }

}
