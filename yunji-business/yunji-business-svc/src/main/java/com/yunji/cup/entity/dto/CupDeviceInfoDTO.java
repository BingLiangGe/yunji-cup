package com.yunji.cup.entity.dto;

import com.yunji.cabinet.cache.CabinetCache;
import com.yunji.cabinet.context.calculate.CabinetCalculate;
import com.yunji.cabinet.domain.ContainerCell;
import com.yunji.common.model.cache.CabinetCacheDTO;
import lombok.Data;
import org.apache.commons.compress.utils.Lists;

import java.io.Serializable;
import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2025/1/24 15:24
 * @description : TODO
 **/
@Data
//@JsonTypeInfo(
//        use = JsonTypeInfo.Id.NAME,   // 让 `DeviceInfoDTO` 只使用 `@type`
//        include = JsonTypeInfo.As.PROPERTY,
//        property = "@type"
//)
public class CupDeviceInfoDTO extends DeviceInfoDTO implements ICommonDeviceInfo, Serializable {
    private static final long serialVersionUID = 1L;
    //  是否开关 1-关 2-开 3-异常
    private Integer topInfraredStatus;       // 补货仓顶部红外状态
    private Integer bottomInfraredStatus;    // 补货仓底部红外状态

    @Override
    public List<ICommonDeviceDetail> getDetailList() {
        List<ICommonDeviceDetail> a = Lists.newArrayList();
        a.add(new ICommonDeviceDetail() {
            @Override
            public Integer getOrdinal() {
                return 1;
            }

            @Override
            public boolean isAvailable() {
                return CupDeviceInfoDTO.this.bottomInfraredStatus == 2;
            }

            @Override
            public boolean isFillStock() {
                return CupDeviceInfoDTO.this.topInfraredStatus == 2;
            }

            @Override
            public DeviceCellDetailDTO getCellDetail() {
                CabinetCacheDTO cabinet = CabinetCache.getCabinet(CupDeviceInfoDTO.this.getImei());
                ContainerCell cell = CabinetCache.getCellList(cabinet.getContainerId()).get(0);
                return CabinetCalculate.getEventQuantity(cell);
            }
        });
        return a;
    }
}
