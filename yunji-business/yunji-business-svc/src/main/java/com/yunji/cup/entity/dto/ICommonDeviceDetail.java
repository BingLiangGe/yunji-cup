package com.yunji.cup.entity.dto;


public interface ICommonDeviceDetail {

    Integer getOrdinal();  // 格子号

    //    Integer getDistance();  // 距离
    boolean isAvailable(); // 是否有货 // 是否有货

    boolean isFillStock(); // 是否满货 1-未满 2-满货

    DeviceCellDetailDTO getCellDetail();
}
