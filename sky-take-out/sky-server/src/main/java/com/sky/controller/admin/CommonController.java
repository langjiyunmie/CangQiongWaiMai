package com.sky.controller.admin;


import com.sky.constant.MessageConstant;
import com.sky.dto.DishDTO;
import com.sky.result.Result;
import com.sky.service.CommonService;
import com.sky.utils.AliOssUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;



@Slf4j
@RestController
@RequestMapping("/admin/common")
@Api(tags = "通用接口")
public class CommonController {

    @Autowired
    private CommonService commonService;


    @PostMapping("/upload")
    @ApiOperation("文件上传")
    // 在接口设计里面,参数名与body参数一致
    public Result<String> upload(MultipartFile file) {
        log.info("文件上传：{}",file);
        String filePath;
        try{
            filePath = commonService.upload(file);
        }catch (Exception e){
            return  Result.error(MessageConstant.UPLOAD_FAILED);
        }
        return Result.success(filePath);
    }


}
