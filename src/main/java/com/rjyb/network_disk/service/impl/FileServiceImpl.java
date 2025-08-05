package com.rjyb.network_disk.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.rjyb.network_disk.config.ServiceException;
import com.rjyb.network_disk.dao.FileDao;
import com.rjyb.network_disk.entity.sql.FileBean;
import com.rjyb.network_disk.service.FileService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static com.rjyb.network_disk.utils.UG666FileUtils.*;

/**
 * (File)表服务实现类
 *
 * @author UG666
 * @since 2023-05-29 17:08:33
 */
@Service("fileService")
public class FileServiceImpl extends MPJBaseServiceImpl<FileDao, FileBean> implements FileService {

    @Resource
    private FileDao fileDao;

    @Value("${file.upload.path}")
    private String fileUploadPath;

    private static final String fileDownloadPath = "/file/download";

    @Override
    public boolean upload(MultipartFile file, String targetFilePath, Integer userId) throws IOException {

        String fileName = FileUtil.mainName(file.getOriginalFilename());
        String fileSuffix = FileUtil.extName(file.getOriginalFilename());
        long size = file.getSize();
        String identifier = SecureUtil.md5(file.getInputStream());

        String date = DateUtil.today().replace("-", "") + "/";

        File uploadFile = new File(fileUploadPath + StrUtil.SLASH + date + identifier + StrUtil.DOT + fileSuffix);
        File parentFile = uploadFile.getParentFile();
        if(!parentFile.exists()) {
            boolean mkdirs = parentFile.mkdirs();
            if(!mkdirs){
                throw new ServiceException(5000, "项目创建目录失败");
            }
        }
        boolean flag = true;
        List<FileBean> fileBeans = this.list(new LambdaQueryWrapper<FileBean>().eq(FileBean::getIdentifier, identifier));
        if(fileBeans.size() > 0){
            flag = false;
        }else {
            file.transferTo(uploadFile);
        }

        FileBean fileBean = new FileBean();
        fileBean.setIdentifier(identifier);
        fileBean.setFileName(fileName);
        fileBean.setFileSuffix(fileSuffix);
        fileBean.setFileSize(size / 1024);
        if(flag){
            fileBean.setFileUrl(fileDownloadPath + StrUtil.SLASH + date + identifier + StrUtil.DOT + fileSuffix);
        }else {
            fileBean.setFileUrl(fileBeans.get(0).getFileUrl());
        }
        fileBean.setFilePath(targetFilePath);
        fileBean.setIsDir(0);
        fileBean.setUploadTime(DateUtil.now());
        fileBean.setUserId(userId);

        fileBean.insert();
        return true;
    }

    @Override
    public List<FileBean> selectUserFileByLikeRightFilePath(String filePath, Integer userId) {
        return fileDao.selectUserFileByLikeRightFilePath(filePath, userId);
    }

    @Override
    public void deleteFile(String fileId, Integer userId) {
        FileBean userFile = this.getById(fileId);
        //删除最外层文件
        updateDeleteFile(userFile, userId, userFile);
        //如果是目录，删除目录下所有文件
        if (userFile.getIsDir() == 1) {
            String filePath = (userFile.getFilePath().equals("/") ? "" : userFile.getFilePath()) + StrUtil.SLASH + userFile.getFileName();
            List<FileBean> fileList = this.selectUserFileByLikeRightFilePath(filePath, userId);
            for (FileBean userFileTemp : fileList) {
                //标记删除标志
                updateDeleteFile(userFileTemp, userId, userFile);
            }
        }
    }

    //假删除文件方法
    public void updateDeleteFile(FileBean userFile, Integer userId, FileBean userFileTemp){
        LambdaUpdateWrapper<FileBean> LambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        LambdaUpdateWrapper.set(FileBean::getIsDelete, 1)
                .set(FileBean::getDeleteTime, DateUtil.now())
                .eq(FileBean::getFileId, userFile.getFileId())
                .eq(FileBean::getUserId, userId)
                .set(FileBean::getDeleteFilePath,  (userFile.getFilePath().replaceFirst(userFileTemp.getFilePath(), "")).equals("") ? "/" : userFile.getFilePath().replaceFirst(userFileTemp.getFilePath(), ""));
        this.update(LambdaUpdateWrapper);
    }

    @Override
    public void updateFilePathByFileId(String fileId, String newFilePath, Integer userId) {
        FileBean userFile = this.getById(fileId);
        String oldFilePath = userFile.getFilePath();
        String fileName = userFile.getFileName();
        //如果是文件，移动文件到新目录下
        userFile.setFilePath(newFilePath);
        if (userFile.getIsDir() == 0) {
            String repeatFileName = getRepeatFileName(userFile, userFile.getFilePath());
            userFile.setFileName(repeatFileName);
        }else {
            //将路径拼接上目录名
            oldFilePath = (oldFilePath.equals("/") ? "" : oldFilePath) + StrUtil.SLASH + fileName;
            //如果是目录，则需要移动子目录，获取所有子目录及文件
            List<FileBean> list = this.selectUserFileByLikeRightFilePath(oldFilePath, userId);
            //循环修改子目录及文件路径
            for (FileBean newUserFile : list) {
                newUserFile.setFilePath(newUserFile.getFilePath().replaceFirst(oldFilePath, newFilePath));
                if (newUserFile.getIsDir() == 0) {
                    String repeatFileName = getRepeatFileName(newUserFile, newUserFile.getFilePath());
                    newUserFile.setFileName(repeatFileName);
                }
                this.updateById(newUserFile);
            }
        }
        this.updateById(userFile);
    }

    @Override
    public void userFileCopy(String userFileId, String targetFilePath, Integer userId) {
        FileBean userFile = this.getById(userFileId);
        String oldFilePath = userFile.getFilePath();
        String fileName = userFile.getFileName();
        userFile.setFilePath(targetFilePath);
        if (userFile.getIsDir() == 0) {
            String repeatFileName = getRepeatFileName(userFile, userFile.getFilePath());
            userFile.setFileName(repeatFileName);
        }else {
            //将路径拼接上目录名
            oldFilePath = (oldFilePath.equals("/") ? "" : oldFilePath) + StrUtil.SLASH + fileName;
            //如果是目录，则需要复制子目录，获取所有子目录及文件
            List<FileBean> subUserFileList = this.selectUserFileByLikeRightFilePath(oldFilePath, userId);
            for (FileBean newUserFile : subUserFileList) {
                newUserFile.setFilePath(newUserFile.getFilePath().replaceFirst(oldFilePath, targetFilePath));
                if (newUserFile.getIsDir() == 0) {
                    String repeatFileName = getRepeatFileName(newUserFile, newUserFile.getFilePath());
                    newUserFile.setFileName(repeatFileName);
                }
                newUserFile.setCreateTime(DateUtil.date());
                newUserFile.setUpdateTime(DateUtil.date());
                newUserFile.setFileId(null);
                this.save(newUserFile);
            }
        }
        userFile.setCreateTime(DateUtil.date());
        userFile.setUpdateTime(DateUtil.date());
        userFile.setFileId(null);
        this.save(userFile);
    }

    @Override
    public boolean unzipFile(String userFileId, String targetFilePath, Integer userId) {
        FileBean userFile = this.getById(userFileId);
        if(userFile.getFileSuffix().equals("zip")){
            String date = DateUtil.today().replace("-", "") + "/";
            File unzip = ZipUtil.unzip(fileUploadPath + userFile.getFileUrl().replaceFirst(fileDownloadPath, ""), fileUploadPath + StrUtil.SLASH + date + userFile.getIdentifier(), CharsetUtil.CHARSET_UTF_8);
            File[] files = unzip.listFiles();
            forUnzipFile(files, targetFilePath, userId, userFile.getIdentifier());
            return true;
        }
        return false;
    }

    @Override
    public boolean zipFile(String fileIds, String targetFilePath, String zipFileName, Integer userId) {
        String date = DateUtil.today().replace("-", "") + "/";
        List<File> files = new ArrayList<>();
        String[] fileIdArr = fileIds.split(",");
        for (String s : fileIdArr) {
            FileBean userFile = this.getById(s);
            File file2;
            File temp;
            if (userFile.getIsDir() == 0) {
                File file = new File(fileUploadPath + userFile.getFileUrl().replaceFirst(fileDownloadPath, ""));
                temp = new File(fileUploadPath + StrUtil.SLASH + date + zipFileName + StrUtil.SLASH + userFile.getFileName() + StrUtil.DOT + userFile.getFileSuffix());
                if (!temp.exists()) {
                    file2 = FileUtil.copyFile(file, temp);
                    files.add(file2);
                } else {
                    files.add(temp);
                }
            } else {
                //将该目录下的所有文件及目录添加到files中
                forZipFile(userFile, files, zipFileName);
            }
        }
        //压缩文件
        File zip = ZipUtil.zip(fileUploadPath + StrUtil.SLASH + date + zipFileName, fileUploadPath + StrUtil.SLASH + date + zipFileName + StrUtil.DOT + "zip", false);
        try{
            FileInputStream fileInputStream = new FileInputStream(zip.getPath());
            String md5 = SecureUtil.md5(fileInputStream);
            fileInputStream.close();
            File rename = FileUtil.rename(zip, fileUploadPath + StrUtil.SLASH + date + StrUtil.SLASH + md5 + StrUtil.DOT + "zip", true);
            FileUtil.rename(new File(fileUploadPath + StrUtil.SLASH + date + zipFileName), fileUploadPath + StrUtil.SLASH + date + StrUtil.SLASH + md5, true);
            return saveZipFile(rename, targetFilePath, userId, zipFileName, null);
        }catch (FileNotFoundException e){
            throw new ServiceException(9099, "MD5文件未找到");
        } catch (IOException e) {
            throw new ServiceException(9098, "MD5文件流关闭失败");
        }
    }

    @Override
    public Long getUserAllFileSize(Integer userId) {
        LambdaQueryWrapper<FileBean> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(FileBean::getUserId, userId)
                .eq(FileBean::getIsDelete, 0).or().eq(FileBean::getIsDelete, 1);
        List<FileBean> fileBeans = this.list(lambdaQueryWrapper);
        long size = 0;
        for (FileBean fileBean : fileBeans) {
            if(fileBean.getIsDir() == 0) {
                size += fileBean.getFileSize();
            }
        }
        return size;
    }





    /**
     * 获取重复文件名
     * <p>
     * 场景1: 文件还原时，在 saveFilePath 路径下，保存 测试.txt 文件重名，则会生成 测试(1).txt
     * 场景2： 上传文件时，在 saveFilePath 路径下，保存 测试.txt 文件重名，则会生成 测试(1).txt
     *
     * @param userFile 用户文件对象
     * @param saveFilePath 保存文件路径
     * @return 重复文件名
     */
    public String getRepeatFileName(FileBean userFile, String saveFilePath) {
        String fileName = userFile.getFileName();
        String extendName = userFile.getFileSuffix();

        int isDir = userFile.getIsDir();
        LambdaQueryWrapper<FileBean> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(FileBean::getFilePath, saveFilePath)
                .eq(FileBean::getIsDelete, 0)
                .eq(FileBean::getFileName, fileName)
                .eq(FileBean::getIsDir, isDir)
                .eq(FileBean::getUserId, userFile.getUserId());
        if (userFile.getIsDir() == 0) {
            lambdaQueryWrapper.eq(FileBean::getFileSuffix, extendName);
        }
        List<FileBean> list = this.list(lambdaQueryWrapper);
        if (CollectionUtils.isEmpty(list)) {
            return fileName;
        }

        int i = 0;

        while (!CollectionUtils.isEmpty(list)) {
            i++;
            LambdaQueryWrapper<FileBean> lambdaQueryWrapper1 = new LambdaQueryWrapper<>();
            lambdaQueryWrapper1.eq(FileBean::getFilePath, saveFilePath)
                    .eq(FileBean::getIsDelete, 0)
                    .eq(FileBean::getFileName, fileName + "(" + i + ")")
                    .eq(FileBean::getIsDir, isDir)
                    .eq(FileBean::getUserId, userFile.getUserId());
            if (userFile.getIsDir() == 0) {
                lambdaQueryWrapper1.eq(FileBean::getFileSuffix, extendName);
            }
            list = this.list(lambdaQueryWrapper1);

        }

        return fileName + "(" + i + ")";

    }
    //保存解压缩文件到数据库
    public boolean saveZipFile(File file, String targetFilePath, Integer userId, String zipFileName, String md5) {
        FileBean fileBean = new FileBean();
        if(file.isDirectory()){
            fileBean.setFilePath(getFilePath(targetFilePath) + getFilePathDir(file.getPath(), md5));
            fileBean.setFileName(FileUtil.mainName(file.getName()));
            fileBean.setIsDir(file.isDirectory() ? 1 : 0);
            fileBean.setUserId(userId);
        }else {
            try {
                fileBean.setIdentifier(DigestUtil.md5Hex(new FileInputStream(file.getPath())));
            } catch (FileNotFoundException e) {
                throw new ServiceException(9099, "MD5文件未找到");
            }
            if(zipFileName != null){
                fileBean.setFileName(zipFileName);
                fileBean.setFileUrl(fileDownloadPath + StrUtil.SLASH + DateUtil.today().replace("-", "") + getFilePath(getFilePathDir(file.getPath(), md5)) + StrUtil.SLASH + file.getName());
            }else {
                fileBean.setFileName(FileUtil.mainName(file.getName()));
                fileBean.setFileUrl(fileDownloadPath + StrUtil.SLASH + DateUtil.today().replace("-", "") + StrUtil.SLASH + md5 + getFilePath(getFilePathDir(file.getPath(), md5)) + StrUtil.SLASH + file.getName());
            }
            if(targetFilePath.equals(StrUtil.SLASH) && getFilePathDir(file.getPath(), md5).equals(StrUtil.SLASH)) {
                fileBean.setFilePath(StrUtil.SLASH);
            }else {
                fileBean.setFilePath(getFilePath(targetFilePath) + getFilePath(getFilePathDir(file.getPath(), md5)));
            }
            fileBean.setFileSuffix(FileUtil.extName(file.getName()));
            fileBean.setFileSize(FileUtil.size(file) / 1024);
            fileBean.setIsDir(file.isDirectory() ? 1 : 0);
            fileBean.setFileId(null);
            fileBean.setUserId(userId);
            //如果文件名重复，会在该文件后面加上(1)、(2)、(3)...
            String repeatFileName = getRepeatFileName(fileBean, targetFilePath);
            fileBean.setFileName(repeatFileName);
        }
        return this.save(fileBean);
    }
    //递归解压文件
    public void forUnzipFile(File[] files, String targetFilePath, Integer userId, String md5) {
        if (files != null) {
            for (File file : files) {
                if(file.isDirectory()){
                    forUnzipFile(file.listFiles(), targetFilePath, userId, md5);
                }
                saveZipFile(file, targetFilePath, userId, null, md5);
            }
        }
    }
    //递归压缩文件
    public void forZipFile(FileBean fileBean, List<File> files, String zipFileName) {
        if (fileBean.getIsDir() == 1) {
            LambdaQueryWrapper<FileBean> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(FileBean::getFilePath, getFilePath(fileBean.getFilePath()) + StrUtil.SLASH + fileBean.getFileName())
                    .eq(FileBean::getIsDelete, 0)
                    .eq(FileBean::getUserId, fileBean.getUserId());
            List<FileBean> list = this.list(lambdaQueryWrapper);
            if (!CollectionUtils.isEmpty(list)) {
                for (FileBean fileBean1 : list) {
                    forZipFile(fileBean1, files, zipFileName);
                }
            }
            File temp = new File(fileUploadPath + StrUtil.SLASH + DateUtil.today().replace("-", "") + StrUtil.SLASH + zipFileName + getFilePath(fileBean.getFilePath()) + StrUtil.SLASH + fileBean.getFileName());
            if (!temp.exists()) {
                File file2 = FileUtil.mkdir(temp);
                files.add(file2);
            } else {
                files.add(temp);
            }
        } else {
            File file = new File(fileUploadPath + fileBean.getFileUrl().replaceFirst(fileDownloadPath, ""));
            File temp = new File(fileUploadPath + StrUtil.SLASH + DateUtil.today().replace("-", "") + StrUtil.SLASH + zipFileName + getFilePath(fileBean.getFilePath()) + StrUtil.SLASH + fileBean.getFileName() + StrUtil.DOT + fileBean.getFileSuffix());
            if (!temp.exists()) {
                File file2 = FileUtil.copyFile(file, temp);
                files.add(file2);
            } else {
                files.add(temp);
            }
        }
    }
    //获取文件路径中的去掉日期和md5的路径
    public String getFilePathDir(String filePath, String md5){
        String s = changeSlash(filePath);
        String ss;
        if(md5 == null){
            ss = fileUploadPath + StrUtil.SLASH + DateUtil.today().replace("-", "");
        }else {
            ss = fileUploadPath + StrUtil.SLASH + DateUtil.today().replace("-", "") + StrUtil.SLASH + md5;
        }
        return getNotLastFilePath(s.replaceFirst(ss, ""));
    }

}

