package com.yunji.cabinet.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class CabinetBindDetailDTO {

    @ApiModelProperty("格子号")
    @NotNull(message = "格子号不能为空")
    private Integer ordinal;

    @ApiModelProperty("商品ID")
    @NotNull(message = "商品ID不能为空")
    private Long productId;

    @ApiModelProperty("商品上限")
    @NotNull(message = "商品上限不能为空")
    private Integer ceilingQuantity;

}
