package com.rjyb.network_disk.entity.dto.onlyoffice;

import lombok.Data;

/**
 * @author UG666
 * @date 2023/6/5 11:15
 * @description previewOnlyOffice的DTO
 */
@Data
public class PreviewOnlyOfficeDTO {
    //文件id
    public Integer fileId;
    //是否可编辑
    public Boolean isEdit;
    //批次号
    public String shareBatchNum;
    //验证码
    public String shareCode;
}
