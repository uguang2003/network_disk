package com.rjyb.network_disk.utils;

import cn.hutool.core.util.StrUtil;

/**
 * @author UG666
 * @date 2023/6/2 16:27
 * @description UG666的文件工具类
 */
public class UG666FileUtils {


    //如果是/则返回/，否则返回上一级路径
    public static String getNotLastFilePath(String filePath){
        return filePath.substring(0, filePath.lastIndexOf("/")).equals("") ? "/" : filePath.substring(0, filePath.lastIndexOf("/"));
    }
    //获取路径中，最后一个/后面的文件名
    public static String getFilePathLastName(String filePath){
        if(!filePath.equals("/")) {
            return filePath.split("/")[filePath.split("/").length - 1];
        }
        return "/";
    }
    //规范路径,如果是/则返回空，否则返回路径
    public static String getFilePath(String filePath){
        return filePath.equals("/") ? "" : filePath;
    }
    //格式化路径，防止sql注入
    public static String formatLikePath(String filePath) {
        String newFilePath = filePath.replace("'", "\\'");
        newFilePath = newFilePath.replace("%", "\\%");
        newFilePath = newFilePath.replace("_", "\\_");
        return newFilePath;
    }
    //将路径中的\替换为/
    public static String changeSlash(String filePath){
        if(filePath.contains(StrUtil.BACKSLASH)){
            filePath = filePath.replace(StrUtil.BACKSLASH, "/");
        }
        return filePath;
    }
}
