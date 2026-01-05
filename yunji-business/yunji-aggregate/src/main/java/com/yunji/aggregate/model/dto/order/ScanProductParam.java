package com.yunji.aggregate.model.dto.order;

import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : peter-zhu
 * @date : 2025/6/23 15:05
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class ScanProductParam extends PageDTO {
    @ApiModelProperty("扫码时间戳码")
    private String scanCode;

    @ApiModelProperty("货柜id")
    private Long containerId;
}
