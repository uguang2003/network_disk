package com.rjyb.network_disk.entity.vo.onlyolffice;

import lombok.Data;

/**
 * @author UG666
 * @date 2023/6/5 11:12
 * @description onlyOffice携带的参数VO
 */
@Data
public class OnlyOfficeVo {
    //文件id
    public Integer fileId;
    //文件名
    public String fileName;
    //文件类型
    public String fileType;
    //判断文件的Key
    public String key;
    //文件的类型
    public String documentType;
    //获取文件地址，由后端生成
    public String url;
    //文件保存回调地址
    public String callbackUrl;
    //文件模式两种,编辑（edit）和查看（view）
    public String mode;
    //用户id
    public Integer userId;
    //用户名
    public String name;

    //onlyOffice部署地址
    public String documentServerUrl;
}
