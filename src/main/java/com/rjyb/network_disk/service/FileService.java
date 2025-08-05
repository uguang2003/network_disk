package com.rjyb.network_disk.service;

import com.github.yulichang.base.MPJBaseService;
import com.rjyb.network_disk.entity.sql.FileBean;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * (File)表服务接口
 *
 * @author UG666
 * @since 2023-05-29 17:08:33
 */
public interface FileService extends MPJBaseService<FileBean> {
    //上传文件
    boolean upload(MultipartFile file, String targetFilePath, Integer userId) throws IOException;
    //根据文件路径与用户id查询目录下的所有文件与目录
    List<FileBean> selectUserFileByLikeRightFilePath(@Param("filePath") String filePath, @Param("userId") Integer userId);
    //根据文件id删除文件
    void deleteFile(String fileId, Integer userId);
    //根据文件id与文件路径移动文件
    void updateFilePathByFileId(String fileId, String newFilePath, Integer userId);

    void userFileCopy(String userFileId, String targetFilePath, Integer userId);

    boolean unzipFile(String userFileId, String targetFilePath, Integer userId);

    boolean zipFile(String fileIds, String targetFilePath, String zipFileName, Integer userId);
    //获取该用户所有文件的大小
    Long getUserAllFileSize(Integer userId);
}

