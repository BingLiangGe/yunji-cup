package com.yunji.cabinet.dto;

import com.yunji.cabinet.domain.ContainerCell;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CabinetChangeDTO {

    @NotNull
    @ApiModelProperty("新网点ID")
    private Long newSiteId;
    @NotNull
    @ApiModelProperty("货柜Ids")
    private List<Long> containerIds;
    @NotNull
    @ApiModelProperty("模板ID")
    private Long templateId;
    @ApiModelProperty("格子信息")
    private List<ContainerCell> cells;

}
