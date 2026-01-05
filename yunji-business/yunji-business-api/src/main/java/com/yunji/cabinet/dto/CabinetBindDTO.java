package com.yunji.cabinet.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class CabinetBindDTO {

    @ApiModelProperty("二维码")
    @NotNull(message = "二维码不能为空")
    private String qrcode;

    @ApiModelProperty("模板ID")
    private Long templateId;

    @ApiModelProperty("货柜名称")
    @NotNull(message = "货柜名称不能为空")
    private String containerName;

    @ApiModelProperty("货柜类型")
    private String typeCode;

    @ApiModelProperty("片区ID")
    private Long locationId;

    @ApiModelProperty("格子参数")
    private List<CabinetBindDetailDTO> detailList;

}
