package com.yunji.app.cabinet;

import com.google.common.collect.Lists;
import com.yunji.cabinet.business.DeviceBusiness;
import com.yunji.cabinet.cache.CabinetCache;
import com.yunji.cabinet.device.*;
import com.yunji.cabinet.device.factory.DeviceStrategyFactory;
import com.yunji.cabinet.dto.CabinetActivateDTO;
import com.yunji.cabinet.dto.DeviceBindDTO;
import com.yunji.cabinet.dto.device.DeviceCommandDTO;
import com.yunji.cabinet.dto.device.DeviceShoppingDTO;
import com.yunji.cabinet.params.DeviceEventParam;
import com.yunji.cabinet.service.ICabinetService;
import com.yunji.cabinet.vo.CodeUrlVO;
import com.yunji.cabinet.vo.DeviceEventVO;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.utils.ExcelUtil;
import com.yunji.common.utils.JsonUtil;
import com.yunji.common.utils.Pair;
import com.yunji.cup.entity.dto.ICommonDeviceInfo;
import com.yunji.cup.entity.dto.CupDeviceInfoDTO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Objects;

/**
 * @author : peter-zhu
 * @date : 2025/1/25 10:19
 * @description : TODO
 */
@RestController
@Api(tags = "设备")
@RequestMapping("/gateway/device")
@Slf4j
public class DeviceController {
    private static final String SHEET_NAME = "二维码地址";

    @Resource
    private DeviceBusiness deviceBusiness;

    @Resource
    private ICabinetService cabinetService;

    @GetMapping("/test")
    @ApiOperation("test")
    public void test() {
        String imei = "862733074389118";
        String typeCode = "cup-010-oa";
        getRssi(imei, typeCode);
        Response<?> response = restockDoorCheck(imei, typeCode);
        if (response.isSuccess()) {
            if (restockInfraredCheck(imei, typeCode).isSuccess())
                if (dustProofCheck(imei, typeCode).isSuccess())
                    if (shoppingCheck(imei, typeCode).isSuccess())
                        System.out.println("hhhhhh ");
        }
    }

    @GetMapping("/randomUrl")
    @ApiOperation("导出随机生成二维码链接")
    public void generateQRCode(@RequestParam("number") int nums, HttpServletResponse response) {
        List<CodeUrlVO> codeUrlVOS = deviceBusiness.generateQRCode(nums);
        ExcelUtil<CodeUrlVO> util = new ExcelUtil<>(CodeUrlVO.class);
        util.exportExcel(response, codeUrlVOS, SHEET_NAME);
    }

    @PostMapping("/bindCode")
    @ApiOperation("绑定二维码和芯片信息")
    public Response<?> bindQRCodeChip(@RequestBody @Valid DeviceBindDTO dto) {
        deviceBusiness.bindQRCodeChip(dto);
        return ResponseHelper.success("绑定成功");
    }

    @ApiOperation("激活并创建货柜")
    @PostMapping("/createCabinet")
    public Response<?> createCabinet(@RequestBody CabinetActivateDTO dto) {
        boolean b = deviceBusiness.createCabinet(dto);
        try {
            String imeiByQrcode = cabinetService.getImeiByQrcode(dto.getQrCode());
            DeviceCommandEngine.online(imeiByQrcode);
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            log.error("createCabinet ping失败 qrcode{}", dto.getQrCode());
        }
        return ResponseHelper.handle(b, "智能柜添加失败");
    }


    @ApiOperation("获取信号")
    @GetMapping("/getRssi")
    public Response<Integer> getRssi(@RequestParam("imei") String imei, @RequestParam("typeCode") String typeCode) {
        return ResponseHelper.success(DeviceStrategyFactory.getStrategy(typeCode).getRssi(imei));
    }

    @ApiOperation("补货门检测")
    @GetMapping("/restockDoorCheck")
    public Response<?> restockDoorCheck(@RequestParam("imei") String imei, @RequestParam("typeCode") String typeCode) {
        log.info("DeviceController Test {}进入补货门检测", imei);
        boolean b = DeviceCommandEngine.executeCommand(new DeviceCommandDTO(DeviceEventEnum.FACTORY_TEST.name(),
                DeviceCommandEnum.OPEN_RESTOCK_DOOR.name(), imei));
        if (b) {
            b = DeviceStrategyFactory.getStrategy(typeCode).validateRestockDoorStatus(imei);
            log.info("DeviceController Test {}补货门检测状态,状态:{}", imei, b);
        }
        return ResponseHelper.handle(b, "检测补货门失败");
    }

    @ApiOperation("补货仓红外检测")
    @GetMapping("/restockInfraredCheck")
    public Response<?> restockInfraredCheck(@RequestParam("imei") String imei, @RequestParam("typeCode") String typeCode) {
        log.info("DeviceController Test {}补货仓红外检测", imei);
        return ResponseHelper.success(DeviceStrategyFactory.getStrategy(typeCode).restockInfraredCheck(imei));
    }

    @ApiOperation("防尘门检测")
    @GetMapping("/dustProofCheck")
    public Response<?> dustProofCheck(@RequestParam("imei") String imei, @RequestParam("typeCode") String typeCode) {
        log.info("DeviceController Test {}进入防尘门检测", imei);
        boolean b = DeviceCommandEngine.executeCommand(new DeviceCommandDTO(DeviceEventEnum.FACTORY_TEST.name(),
                DeviceCommandEnum.OPEN_DUSTPROOF_DOOR.name(), imei));
        if (b) {
            // 防尘门关闭 并且检测有落杯
            b = DeviceStrategyFactory.getStrategy(typeCode).validateDustProofStatus(imei);
            log.info("DeviceController Test {}防尘门检测,状态{}", imei, b);
        }
        return ResponseHelper.handle(b, "检测防尘门失败");
    }

    @ApiOperation("购物门检测")
    @GetMapping("/shoppingCheck")
    public Response<?> shoppingCheck(@RequestParam("imei") String imei, @RequestParam("typeCode") String typeCode) {
        log.info("DeviceController Test {}进入购物门检测", imei);
        DeviceCommandDTO dto = new DeviceCommandDTO(DeviceEventEnum.FACTORY_TEST.name(),
                DeviceCommandEnum.OPEN_SHOPPING_DOOR.name(), imei);
        boolean b = DeviceCommandEngine.executeCommand(dto);
        if (b) {
            b = DeviceStrategyFactory.getStrategy(typeCode).validateCloseShopDoorStatus(imei);
            log.info("DeviceController Test {}购物门检测,状态{}", imei, b);
        }
        return ResponseHelper.handle(b, "检测购物门失败");
    }

    @ApiOperation("根据二维码开出货仓")
    @GetMapping("/shoppingOpen/{qrCode}")
    public Response<?> shippingOpen(@PathVariable("qrCode") String qrCode) {
        String imei = deviceBusiness.getImeiByQrCode(qrCode);
        return ResponseHelper.handle(DeviceCommandEngine.executeCommand(new DeviceCommandDTO(DeviceEventEnum.TEMPLATE_MODIFY.name(),
                DeviceCommandEnum.OPEN_SHOPPING_DOOR.name(), imei)), "根据二维码开出货仓失败");
    }

    @ApiOperation("分页查询设备日志")
    @PostMapping("/list")
    public Response<List<DeviceEventVO>> list(@Valid @RequestBody DeviceEventParam records) {
        List<DeviceEventVO> list = deviceBusiness.list(records);
        return ResponseHelper.successWithPage(list, records.getTotal());
    }

    @ApiOperation("导出设备日志")
    @PostMapping("/export")
    public void export(@RequestBody DeviceEventParam records, HttpServletResponse response) {
        List<DeviceEventVO> list = deviceBusiness.list(records);
        ExcelUtil<DeviceEventVO> util = new ExcelUtil<>(DeviceEventVO.class);
        util.exportExcel(response, list, "设备日志");
    }

    @ApiOperation("根据IMEI码查看设备最后一次上报状态")
    @GetMapping("/getDeviceInfo/{imei}")
    public Response<ICommonDeviceInfo> getDeviceInfo(@PathVariable("imei") String imei) {
        return ResponseHelper.success(DeviceInfoCache.getInfo(imei, Objects.requireNonNull(
                ContainerTypeEnum.getClass(CabinetCache.getTypeCode(imei)), "根据imei查询为null")));
    }
}
