package com.yunji.aggregate.model.vo.analysis;

import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
/**
 * @author : peter-zhu
 * @date : 2024/12/24 09:40
 * @description : TODO
 **/
@Data
public class ScanStatisticsVO {
    @Excel(name = "扫码时间", width = 15)
    @ApiModelProperty(value = "扫码时间")
    private String createTime;

    @ApiModelProperty(value = "扫描唯一code")
    private String scanCode;

    @ApiModelProperty(value = "扫码用户id")
    private Long scanUserId;

    @Excel(name = "用户昵称", width = 15)
    @ApiModelProperty(value = "扫码用户名")
    private String scanUserName;

    @Excel(name = "手机号码", width = 15)
    @ApiModelProperty(value = "扫码用户手机号")
    private String scanPhone;

    @ApiModelProperty(value = "扫码容器id")
    private Long containerId;

    @Excel(name = "货柜名称", width = 15)
    @ApiModelProperty(value = "货柜名称")
    private String containerName;

    @Excel(name = "代理商名称", width = 15)
    @ApiModelProperty(value = "代理商名称")
    private String agentName;

    @Excel(name = "网点名称", width = 15)
    @ApiModelProperty(value = "网点名称")
    private String siteName;

    @Excel(name = "是否在线", width = 15)
    @ApiModelProperty(value = "是否在线")
    private int onlineStatus;

    @Excel(name = "下单次数", width = 15)
    @ApiModelProperty(value = "订单访问次数")
    private int orderTimes;

    @Excel(name = "查询商品次数", width = 15)
    @ApiModelProperty(value = "查询商品次数")
    private int queryProductTimes;
}
