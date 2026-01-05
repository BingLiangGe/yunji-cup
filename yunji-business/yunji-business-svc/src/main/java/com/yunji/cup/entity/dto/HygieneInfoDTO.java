package com.yunji.cup.entity.dto;

import com.yunji.cabinet.context.calculate.CabinetCalculate;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class HygieneInfoDTO extends DeviceInfoDTO implements ICommonDeviceInfo{
    private static final long serialVersionUID = 1L;

    private List<HygieneDetailInfoDTO> infoList;

    @Override
    public List<ICommonDeviceDetail> getDetailList() {
        List<ICommonDeviceDetail> detailList = new ArrayList<>();
        for (HygieneDetailInfoDTO infoDTO : infoList) {
            ICommonDeviceDetail deviceDetail = new ICommonDeviceDetail() {
                @Override
                public Integer getOrdinal() {
                    return infoDTO.getOrdinal();
                }

                @Override
                public boolean isAvailable() {
                    return true;
                }

                @Override
                public boolean isFillStock() {
                    return true;
                }

                @Override
                public DeviceCellDetailDTO getCellDetail() {
//                    return CabinetCalculate.getEventQuantity(HygieneInfoDTO.this.getImei(),infoDTO.getDistance(),infoDTO.getOrdinal());
                      return new DeviceCellDetailDTO();
                }
            };
            detailList.add(deviceDetail);
        }
        return  detailList;
    }
}
