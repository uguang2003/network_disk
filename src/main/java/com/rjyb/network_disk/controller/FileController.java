package com.rjyb.network_disk.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.rjyb.network_disk.config.ServiceException;
import com.rjyb.network_disk.config.hander.NonStaticResourceHttpRequestHandler;
import com.rjyb.network_disk.config.interceptor.CurrentUser;
import com.rjyb.network_disk.entity.dto.file.*;
import com.rjyb.network_disk.entity.dto.onlyoffice.PreviewOnlyOfficeDTO;
import com.rjyb.network_disk.entity.sql.*;
import com.rjyb.network_disk.entity.result.ApiController;
import com.rjyb.network_disk.entity.result.Result;
import com.rjyb.network_disk.entity.vo.onlyolffice.OnlyOfficeVo;
import com.rjyb.network_disk.entity.vo.file.FileListVO;
import com.rjyb.network_disk.entity.vo.file.FileTreeVO;
import com.rjyb.network_disk.service.FileService;
import com.rjyb.network_disk.service.FileTypeService;
import com.rjyb.network_disk.utils.Ug666TokenUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StreamUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.rjyb.network_disk.utils.UG666FileUtils.*;

/**
 * (File)表控制层
 *
 * @author UG666
 * @since 2023-05-29 17:08:33
 */
@RestController
@RequestMapping("file")
@Slf4j
public class FileController extends ApiController {

    @Value("${file.upload.path}")
    private String fileUploadPath;

    @Value("${onlyOffice.host}")
    private String onlyOfficeHost;


    public static final String fileDownloadPath = "/file/download";
    public static final String fileDownloadOnlyOfficePath = "/file/downloadOnlyOffice";
    public static final String fileSaveOnlyOfficePath = "/file/saveOnlyOffice";

    /**
     * 服务对象
     */
    @Resource
    private FileService fileService;

    @Resource
    private FileTypeService fileTypeService;

    @Resource
    private NonStaticResourceHttpRequestHandler nonStaticResourceHttpRequestHandler;

    // 引入redis模板
    @Resource
    private StringRedisTemplate stringRedisTemplate;


    /**
     * onlyOffice保存文件的接口
     * @param token token
     * @param fileId 文件id
     * @param request 请求
     * @return 是否保存成功码
     */
    @PostMapping( "saveOnlyOffice")
    public String save(@NotNull(message = "token不能为空") @RequestParam String token,@RequestParam Integer fileId, HttpServletRequest request) {
        Integer userId = Ug666TokenUtils.getUserId(token);
        try {
            // 获取数据文件信息
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            StreamUtils.copy(request.getInputStream(), byteArrayOutputStream);
            String fileInfoStr = byteArrayOutputStream.toString();
            byteArrayOutputStream.close();
            if (fileInfoStr.isEmpty()) {
                return "request的输入流为空";
            }
            System.out.println(fileInfoStr);
            // 转化字符串对象转化为JSON对象
            JSONObject fileInfoObj = JSON.parseObject(fileInfoStr);
            // 获取编辑文件的状态
            int status = (Integer) fileInfoObj.get("status");
            int saved = 0;
            // 关闭正在编辑的文档10秒钟后，会收到该消息
            if(status == 2 || status == 3) {
                // 获取文件数据
                try {
                    URL url = new URL((String) fileInfoObj.get("url"));
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    InputStream inputStream = connection.getInputStream();
                    if (inputStream == null){
                        throw new ServiceException(3333, "Stream is null");
                    }
                    // 保存编辑后的数据
                    LambdaQueryWrapper<FileBean> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                    lambdaQueryWrapper.eq(FileBean::getFileId, fileId)
                            .eq(FileBean::getUserId , userId);
                    FileBean byId = fileService.getOne(lambdaQueryWrapper);
                    if(byId == null){
                        return "未找到该文件，或该文件不属于你";
                    }
                    String path = fileUploadPath + byId.getFileUrl().replace(fileDownloadPath, StrUtil.SLASH);
                    System.out.println(path);
                    File file = new File(path);
                    // 复制数据流
                    FileOutputStream outputStream = new FileOutputStream(file);
                    StreamUtils.copy(inputStream, outputStream);
                    // 关闭数据资源
                    outputStream.close();
                    inputStream.close();
                    connection.disconnect();
                    //删除redis中的缓存key
                    stringRedisTemplate.delete("fileCacheKey:" + fileId);
                } catch (Exception ex) {
                    saved = 1;
                    ex.printStackTrace();
                }
            }
            System.out.println("保存文件成功");
            return "{\"error\":" + saved + "}";
        } catch (IOException e) {
            throw new ServiceException(3334, "保存文件异常");
        }
    }

    /**
     * onlyOffice文件获取的接口
     * @param fileId 主键
     * @param token token
     */
    @GetMapping("downloadOnlyOffice")
    public void downloadOnlyOffice(@NotNull(message = "token不能为空") @RequestParam String token, @RequestParam Integer fileId, HttpServletResponse response, HttpServletRequest request) {
        Integer userId = Ug666TokenUtils.getUserId(token);
        LambdaQueryWrapper<FileBean> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(FileBean::getFileId, fileId)
                .eq(FileBean::getUserId, userId);
        FileBean byId = fileService.getOne(lambdaQueryWrapper);
        //判断文件是否存在
        if(byId == null || byId.getIsDelete() == 1){
            throw new ServiceException(4032, "文件不存在");
        }
        //判断是否为文件夹
        if(byId.getIsDir() == 1){
            throw new ServiceException(4033, "文件夹不支持下载,打包后即可下载");
        }
        //创建文件对象
        File file = new File(fileUploadPath + byId.getFileUrl().replaceFirst(fileDownloadPath, "/"));
        System.out.println(file.getPath());

        //判断文件是否存在,存在则下载
        try{
            if(file.exists()){
                //设置响应头，下载时将名字转码
                response.addHeader("Content-Disposition", "attachment;filename="+ URLEncoder.encode(byId.getFileName(), StandardCharsets.UTF_8) + StrUtil.DOT + byId.getFileSuffix());

                request.setAttribute(NonStaticResourceHttpRequestHandler.ATTR_FILE, file.getPath());
                nonStaticResourceHttpRequestHandler.handleRequest(request, response);
            }else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.setCharacterEncoding(StandardCharsets.UTF_8.toString());
            }
        } catch (ServletException | IOException ignored) {
        }
    }

    /**
     * onlyOffice预览文件的接口
     * @param previewOnlyOfficeDTO 文件预览DTO
     */
    @PostMapping("previewOnlyOffice")
    public Result<OnlyOfficeVo> previewOnlyOffice(@CurrentUser User user, @RequestBody PreviewOnlyOfficeDTO previewOnlyOfficeDTO, @RequestHeader String authorization) {
        LambdaQueryWrapper<FileBean> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(FileBean::getFileId, previewOnlyOfficeDTO.getFileId())
                .eq(FileBean::getUserId, user.getId());
        FileBean byId = fileService.getOne(lambdaQueryWrapper);
        //判断文件是否存在
        if(byId == null || byId.getIsDelete() == 1){
            throw new ServiceException(4032, "文件不存在");
        }
        //判断是否为文件夹
        if(byId.getIsDir() == 1){
            throw new ServiceException(4033, "文件夹不支持下载,打包后即可下载");
        }


        //返回的onlyOffice获取文件参数
        String fileCacheKey = getFileCacheKey(byId.getFileId());
        String url = fileDownloadOnlyOfficePath + "?token=" + authorization + "&fileId=" + previewOnlyOfficeDTO.getFileId();
        String callbackUrl = fileSaveOnlyOfficePath + "?token=" + authorization + "&fileId=" + previewOnlyOfficeDTO.getFileId();

        List<String> word = Arrays.asList("doc", "docm", "docx", "docxf", "dot", "dotm", "dotx", "epub", "fodt", "fb2", "htm", "html", "mht", "odt", "oform", "ott", "oxps", "pdf", "rtf", "txt", "djvu", "xml", "xps");
        List<String> cell = Arrays.asList("csv", "fods", "ods", "ots", "xls", "xlsb", "xlsm", "xlsx", "xlt", "xltm", "xltx");
        List<String> slide = Arrays.asList("fodp", "odp", "otp", "pot", "potm", "potx", "pps", "ppsm", "ppsx", "ppt", "pptm", "pptx");
        String documentType = null;
        if(word.contains(byId.getFileSuffix())) documentType = "word";
        if(cell.contains(byId.getFileSuffix())) documentType = "cell";
        if(slide.contains(byId.getFileSuffix())) documentType = "slide";
        if(documentType == null) return error(6776, "文件类型不支持预览");

        //创建返回结果对象
        OnlyOfficeVo onlyOfficeVo = new OnlyOfficeVo();
        onlyOfficeVo.setFileName(byId.getFileName() + StrUtil.DOT + byId.getFileSuffix());
        onlyOfficeVo.setFileType(byId.getFileSuffix());
        onlyOfficeVo.setKey(fileCacheKey);
        onlyOfficeVo.setDocumentType(documentType);
        onlyOfficeVo.setUrl(url);
        onlyOfficeVo.setFileId(previewOnlyOfficeDTO.getFileId());
        onlyOfficeVo.setCallbackUrl(callbackUrl);
        onlyOfficeVo.setMode(previewOnlyOfficeDTO.getIsEdit() ? "edit" : "view");
        onlyOfficeVo.setUserId(user.getId());
        onlyOfficeVo.setName(user.getNickname());
        onlyOfficeVo.setDocumentServerUrl(onlyOfficeHost);
        System.out.println(onlyOfficeVo);
        return success(onlyOfficeVo);
    }

    /**
     * 上传文件到指定的目录中
     *
     * @param file 文件
     * @param targetFilePath 上传目标文件路径
     * @return 单条数据
     */
    @PostMapping("upload")
    public Result<String> upload(@NotNull(message = "上传的文件不能为空") MultipartFile file, @RequestParam(defaultValue = StrUtil.SLASH)@NotNull(message = "上传的文件路径不能为空")String targetFilePath, @CurrentUser User user) throws IOException {
        //判断上传的文件是否存在
        if(!isExist(FileUtil.mainName(file.getOriginalFilename()), targetFilePath, 0, user.getId())){
            return error(6010, "文件已存在");
        }
        //判断目标文件夹是否存在
        if(!targetFilePath.equals("/")) {
            String targetFilePathName = getFilePathLastName(targetFilePath);
            String targetFilePathParent = getNotLastFilePath(targetFilePath);
            if(isExist(targetFilePathName, targetFilePathParent, 1, user.getId())){
                return error(6011, "目标目录不存在");
            }
        }
        //判断文件大小是否超过限制
        boolean enoughVolume = isEnoughVolume(file.getSize(), user);
        if (!enoughVolume) return error(6002, "您的网盘空间不足");
        //上传文件并保存到数据库
        boolean upload = this.fileService.upload(file, targetFilePath, user.getId());
        if (upload) {
            return success("文件上传成功");
        }
        return error(6001, "文件上传失败");
    }

    /**
     * 预览文件
     * @param fileId 主键
     */
    @GetMapping("download")
    public void download(@NotNull(message = "要预览的文件id不能为空")Integer fileId, HttpServletRequest request, HttpServletResponse response) {
        FileBean byId = fileService.getById(fileId);
        //判断文件是否存在
        if(byId == null || byId.getIsDelete() == 1) throw new ServiceException(4032, "文件不存在");
        //判断是否为文件夹
        if(byId.getIsDir() == 1) throw new ServiceException(4033, "文件夹不支持下载,打包后即可下载");
        //创建文件对象
        File file = new File(fileUploadPath + byId.getFileUrl().replaceFirst(fileDownloadPath, "/"));
        System.out.println(file.getPath());
        //判断文件是否存在,存在则下载
        try{
            if(file.exists()){
                //设置响应头，下载时将名字转码
                response.addHeader("Content-Disposition", "attachment;filename="+ URLEncoder.encode(byId.getFileName(), StandardCharsets.UTF_8) + StrUtil.DOT + byId.getFileSuffix());
                //不加这个前端拿不到名字
                response.setHeader("Access-Control-Expose-Headers","Content-Disposition");

                request.setAttribute(NonStaticResourceHttpRequestHandler.ATTR_FILE, file.getPath());
                nonStaticResourceHttpRequestHandler.handleRequest(request, response);
            }else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.setCharacterEncoding(StandardCharsets.UTF_8.toString());
            }
        } catch (ServletException | IOException ignored) {
        }
    }

    /**
     * 根据文件路径获取文件列表
     *
     * @param getListFileDTO 获取文件对象
     * @return 文件列表
     */
    @PostMapping("getFileListByFilePath")
    public Result<List<FileListVO>> getFileListByFilePath(@RequestBody GetListFileDTO getListFileDTO, @CurrentUser User user) {
//        if(getListFileDTO.getPageNum() == null || getListFileDTO.getPageSize() == null){
//            getListFileDTO.setPageNum(1);
//            getListFileDTO.setPageSize(5);
//        }
        LambdaQueryWrapper<FileBean> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(FileBean::getIsDelete, 0)
                .eq(FileBean::getUserId, user.getId())
                //根据文件名模糊查询,不传值则查询所有
                .like(StrUtil.isNotBlank(getListFileDTO.getSearch()), FileBean::getFileName, getListFileDTO.getSearch());
        if(getListFileDTO.getFileType() != null) {
            if (getListFileDTO.getFileType() !=  0) {
                LambdaQueryWrapper<FileType> in = new LambdaQueryWrapper<>();
                in.eq(FileType::getFileType, getListFileDTO.getFileType());
                List<FileType> fileTypes = fileTypeService.list(in);
                //获取对象中的文件后缀
                List<String> fileSuffixList = fileTypes.stream().map(FileType::getFileExtendName).collect(Collectors.toList());
                lambdaQueryWrapper.in(FileBean::getFileSuffix, fileSuffixList)
                        .orderBy(true, false, FileBean::getUpdateTime);
            }else {
                lambdaQueryWrapper.eq(FileBean::getFilePath, getListFileDTO.getFilePath())
                        .orderBy(true, false, FileBean::getIsDir )
                        .orderBy(true, false, FileBean::getUpdateTime);
            }
        }else {
            lambdaQueryWrapper.eq(FileBean::getFilePath, getListFileDTO.getFilePath())
                    .orderBy(true, false, FileBean::getIsDir )
                    .orderBy(true, false, FileBean::getUpdateTime);
        }
//        IPage<FileBean> page = new Page<>(getListFileDTO.getPageNum(), getListFileDTO.getPageSize());
//        IPage<FileBean> fileList = fileService.page(page, lambdaQueryWrapper);
        //将文件列表转换为VO
//        IPage<FileListVO> files = new Page<>();
//        BeanUtil.copyProperties(fileList, files);
//        List<FileListVO> fileListVOS = BeanUtil.copyToList(fileList.getRecords(), FileListVO.class);
//        files.setRecords(fileListVOS);
        List<FileBean> list = fileService.list(lambdaQueryWrapper);
        List<FileListVO> fileListVOS = BeanUtil.copyToList(list, FileListVO.class);

        return success(fileListVOS);
    }

    /**
     * 新建目录
     *
     * @param createFoldDTO 创建目录参数
     * @return 文件信息
     */
    @PostMapping ("createDir")
    public Result<String> createDir(@Validated @RequestBody CreateFoldDTO createFoldDTO, @CurrentUser User user) {

        //判断目标目录是否存在
        if(!createFoldDTO.getTargetFilePath().equals("/")) {
            if (isExist(getFilePathLastName(createFoldDTO.getTargetFilePath()), getNotLastFilePath(createFoldDTO.getTargetFilePath()), 1, user.getId())) {
                return error(6011, "目标目录不存在");
            }
        }
        //判断新建目录是否存在
        if(!isExist(createFoldDTO.getNewFileName(), createFoldDTO.getTargetFilePath(), 1, user.getId())){
            return error(6012, "该目录已存在");
        }

        FileBean newFileBean = new FileBean();
        newFileBean.setFileName(createFoldDTO.getNewFileName());
        newFileBean.setFilePath(createFoldDTO.getTargetFilePath());
        newFileBean.setIsDir(1);
        newFileBean.setIsDelete(0);
        newFileBean.setUserId(user.getId());
        boolean save = fileService.save(newFileBean);
        if(save){
            return success("新建目录成功");
        }
        return error(6015, "新建目录失败");
    }

    /**
     * 重命名文件或目录
     *
     * @param renameFileDTO 重命名参数信息
     * @return 文件信息
     */
    @PostMapping("renameFile")
    public Result<String> renameFile(@Validated @RequestBody RenameFileDTO renameFileDTO, @CurrentUser User user) {
        FileBean fileBean = fileService.getById(renameFileDTO.getFileId());
        //判断文件是否存在
        if(fileBean == null){
            return error(6013, "文件不存在");
        }
        //判断文件是否已被删除
        if(fileBean.getIsDelete() == 1){
            return error(6014, "文件已被删除");
        }
        //判断文件或目录是否已存在
        if(!isExist(renameFileDTO.getNewFileName(), fileBean.getFilePath(), fileBean.getIsDir(), user.getId())){
            return error(6012, "该文件或目录已存在");
        }
        //将文件或目录重命名
        LambdaUpdateWrapper<FileBean> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(FileBean::getFileName, renameFileDTO.getNewFileName())
                .eq(FileBean::getFileId, renameFileDTO.getFileId())
                .eq(FileBean::getUserId, user.getId());
        boolean update = fileService.update(lambdaUpdateWrapper);
        //如果是目录，将该目录下的所有文件及目录的路径修改
        if (1 == fileBean.getIsDir()) {
            //获取该目录下的所有文件及目录
            List<FileBean> list = fileService.selectUserFileByLikeRightFilePath(getFilePath(fileBean.getFilePath()) + StrUtil.SLASH + fileBean.getFileName(), user.getId());
            //循环将文件或目录的路径修改
            for (FileBean newUserFile : list) {
                newUserFile.setFilePath(newUserFile.getFilePath().replaceFirst(getFilePath(fileBean.getFilePath()) + StrUtil.SLASH + fileBean.getFileName(), getFilePath(fileBean.getFilePath()) + StrUtil.SLASH + renameFileDTO.getNewFileName()));
                fileService.updateById(newUserFile);
            }
        }

        if(update){
            return success("重命名成功");
        }
        return error(6015, "重命名失败");
    }

    /**
     * 批量删除文件或目录
     *
     * @param deleteFileDto 删除文件参数
     * @return 文件信息
     */
    @PostMapping("deleteFile")
    public Result<String> deleteFile(@Validated @RequestBody DeleteFileDTO deleteFileDto, @CurrentUser User user) {
        String fileIds = deleteFileDto.getFileIds();
        String[] fileIdList = fileIds.split(",");
        for (String fileId : fileIdList) {
            fileService.deleteFile(fileId, user.getId());
        }

        return success("文件删除成功");

    }

    /**
     * 批量移动文件或目录
     *
     * @param moveFileDTO 移动文件参数
     * @return 文件信息
     */
    @PostMapping("moveFile")
    public Result<String> moveFile(@Validated @RequestBody MoveFileDTO moveFileDTO, @CurrentUser User user) {

        String newFilePath = moveFileDTO.getTargetFilePath();
        //判断目标目录是否存在
        if(!moveFileDTO.getTargetFilePath().equals("/")) {
            if (isExist(getFilePathLastName(newFilePath), getNotLastFilePath(newFilePath), 1, user.getId())) {
                return error(6011, "目标目录不存在");
            }
        }
        //循环遍历所有要移动的文件id，进行文件的批量移动
        String[] fileIdArr = moveFileDTO.getFileIds().split(",");
        for (String fileId : fileIdArr) {
            FileBean file = fileService.getById(fileId);
            if(!file.getUserId().equals(user.getId())){
                return error(6010, "无权限操作");
            }
            String oldFilePath = file.getFilePath();
            String fileName = file.getFileName();
            //判断文件是否是目录，另一种方法，判断是否有后缀名
            if (StrUtil.isEmpty(file.getFileSuffix())) {
                //判断要移动的目录是否是自身或其子目录下
                if (newFilePath.startsWith(getFilePath(oldFilePath) + StrUtil.SLASH + fileName + StrUtil.SLASH) || newFilePath.equals(getFilePath(oldFilePath) + StrUtil.SLASH + fileName)) {
                    return error(6016, "不能将文件移动到自身或其子目录下");
                }
            }
            //批量移动文件,移动目录过去后会产生多余的目录，需要删除
            fileService.updateFilePathByFileId(fileId, newFilePath, user.getId());
            //删除重复的子目录
            deleteRepeatSubDirFile(newFilePath, user.getId());
        }
        return success("文件移动成功");
    }

    /**
     * 批量复制文件或目录
     *
     * @param copyFileDTO 复制文件参数
     * @return 文件信息
     */
    @PostMapping("copyFile")
    public Result<String> copyFile(@Validated @RequestBody CopyFileDTO copyFileDTO, @CurrentUser User user) {
        //获取要复制到的目录路径
        String targetFilePath = copyFileDTO.getTargetFilePath();
        //判断目标目录是否存在
        if(!copyFileDTO.getTargetFilePath().equals("/")) {
            if (isExist(getFilePathLastName(targetFilePath), getNotLastFilePath(targetFilePath), 1, user.getId())) {
                return error(6011, "目标目录不存在");
            }
        }
        //获取要复制的文件id集合
        String[] fileIdArr = copyFileDTO.getFileIds().split(",");
        //循环遍历所有要复制的文件id，进行文件的批量复制
        for (String userFileId : fileIdArr) {
            FileBean userFile = fileService.getById(userFileId);
            //判断文件大小是否超过限制
            boolean enoughVolume = isEnoughVolume(userFile.getFileSize(), user);
            if (!enoughVolume) return error(6002, "您的网盘空间不足");
            if(!Objects.equals(userFile.getUserId(), user.getId())){
                return error(6010, "无权限操作");
            }
            String oldFilePath = userFile.getFilePath();
            String fileName = userFile.getFileName();
            //判断文件是否是目录，另一种方法，判断是否有后缀名
            if (StrUtil.isEmpty(userFile.getFileSuffix())) {
                //判断要移动的目录是否是自身或其子目录下
                if (targetFilePath.startsWith(getFilePath(oldFilePath) + StrUtil.SLASH + fileName + StrUtil.SLASH) || targetFilePath.equals(getFilePath(oldFilePath) + StrUtil.SLASH + fileName)) {
                    return error(6016, "不能将文件移动到自身或其子目录下");
                }
            }
            //批量复制文件,文件夹也会复制
            fileService.userFileCopy(userFileId, targetFilePath, user.getId());
            //删除重复的子目录
            deleteRepeatSubDirFile(targetFilePath, user.getId());
        }
        return success();
    }

    /**
     * 解压文件
     *
     * @param unzipFileDTO 解压文件参数
     * @return 文件信息
     */
    @PostMapping("unzipFile")
    public Result<String> unzipFile(@RequestBody UnzipFileDTO unzipFileDTO, @CurrentUser User user) {
        //判断模板目录是否存在
        if(! unzipFileDTO.getTargetFilePath().equals("/")) {
            if (isExist(getFilePathLastName(unzipFileDTO.getTargetFilePath()), getNotLastFilePath(unzipFileDTO.getTargetFilePath()), 1, user.getId())) {
                return error(6011, "目标目录不存在");
            }
        }
        FileBean file = fileService.getById(unzipFileDTO.getFileId());
        //判断文件大小是否超过限制
        boolean enoughVolume = isEnoughVolume(file.getFileSize(), user);
        if (!enoughVolume) return error(6002, "您的网盘空间不足");
        //解压文件
        boolean b = fileService.unzipFile(unzipFileDTO.getFileId(), unzipFileDTO.getTargetFilePath(), user.getId());
        if (!b) {
            return error(6012, "文件解压失败");
        }
        deleteRepeatSubDirFile(unzipFileDTO.getTargetFilePath(), user.getId());
        return success("文件解压成功");
    }

    /**
     * 压缩文件
     *
     * @param zipFileDto 压缩文件参数
     * @return 文件信息
     */
    @PostMapping("zipFile")
    public Result<String> zipFile(@RequestBody ZipFileDTO zipFileDto, @CurrentUser User user) {
        //判断模板目录是否存在
        if(! zipFileDto.getTargetFilePath().equals("/")) {
            if (isExist(getFilePathLastName(zipFileDto.getTargetFilePath()), getNotLastFilePath(zipFileDto.getTargetFilePath()), 1, user.getId())) {
                return error(6011, "目标目录不存在");
            }
        }
        boolean b = fileService.zipFile(zipFileDto.getFileIds(), zipFileDto.getTargetFilePath(), zipFileDto.getZipFileName(), user.getId());
        if (!b) {
            return error(6013, "文件压缩失败");
        }
        return success("文件压缩成功");
    }

    /**
     * 获取回收站文件列表
     *
     * @return 结果对象
     */
    @PostMapping("getRecycleBinFileList")
    public Result<List<FileBean>> getRecycleBinFileList(@RequestBody GetRecycleBinFileDTO getRecycleBinFileDTO, @CurrentUser User user){
        //获取回收站文件列表
        LambdaQueryWrapper<FileBean> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(FileBean::getIsDelete, 1)
                .eq(FileBean::getUserId, user.getId())
                .eq(FileBean::getDeleteFilePath, getRecycleBinFileDTO.getTargetPath())
                .like(StrUtil.isNotEmpty(getRecycleBinFileDTO.getSearch()), FileBean::getFileName, getRecycleBinFileDTO.getSearch());
        List<FileBean> recycleBinFileList = fileService.list(lambdaQueryWrapper);
        return success(recycleBinFileList);
    }

    /**
     * 恢复回收站中已删除的文件
     *
     * @param recycleBinFileDTO 恢复回收站中已删除的文件参数
     * @return 结果对象
     */
    @PostMapping("restoreRecycleBinFile")
    public Result<String> restoreRecycleBinFile(@RequestBody RecycleBinFileDTO recycleBinFileDTO, @CurrentUser User user){
        //获取要恢复的文件id集合
        String[] fileIdArr = recycleBinFileDTO.getFileIds().split(",");
        //循环遍历所有要恢复的文件id，进行文件的恢复
        for (String userFileId : fileIdArr) {
            FileBean userFile = fileService.getById(userFileId);
            if(userFile.getIsDir() == 1){
                LambdaQueryWrapper<FileBean> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                lambdaQueryWrapper.eq(FileBean::getIsDelete, 1)
                        .eq(FileBean::getUserId, user.getId())
                        .likeRight(FileBean::getFilePath, userFile.getFilePath() + StrUtil.SLASH + userFile.getFileName());
                List<FileBean> fileBeanList = fileService.list(lambdaQueryWrapper);
                for (FileBean fileBean : fileBeanList) {
                    LambdaUpdateWrapper<FileBean> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                    lambdaUpdateWrapper.eq(FileBean::getFileId, fileBean.getFileId())
                            .set(FileBean::getIsDelete, 0)
                            .set(FileBean::getDeleteTime, null)
                            .set(FileBean::getDeleteFilePath, null);
                    boolean update = fileService.update(lambdaUpdateWrapper);
                    if(!update){
                        return error(6014, "文件恢复失败");
                    }
                }
            }
            //恢复文件
            LambdaUpdateWrapper<FileBean> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            lambdaUpdateWrapper.eq(FileBean::getFileId, userFileId)
                    .set(FileBean::getIsDelete, 0)
                    .set(FileBean::getDeleteTime, null)
                    .set(FileBean::getDeleteFilePath, null);
            boolean update = fileService.update(lambdaUpdateWrapper);
            if(!update){
                return error(6014, "文件恢复失败");
            }
            //删除重复的子目录
            deleteRepeatSubDirFile(userFile.getFilePath(), user.getId());
        }
        return success("文件恢复成功");
    }

    /**
     * 彻底删除回收站文件
     *
     * @param recycleBinFileDTO 删除回收站中已删除的文件参数
     * @return 结果对象
     */
    @PostMapping("deleteRecycleBinFile")
    public Result<String> deleteRecycleBinFile(@RequestBody RecycleBinFileDTO recycleBinFileDTO, @CurrentUser User user){
        //获取要删除的文件id集合
        String[] fileIdArr = recycleBinFileDTO.getFileIds().split(",");
        //循环遍历所有要删除的文件id，进行文件的删除
        for (String userFileId : fileIdArr) {
            FileBean userFile = fileService.getById(userFileId);
            if(userFile.getIsDir() == 1){
                LambdaQueryWrapper<FileBean> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                lambdaQueryWrapper.eq(FileBean::getIsDelete, 1)
                        .eq(FileBean::getUserId, user.getId())
                        .likeRight(FileBean::getFilePath, userFile.getFilePath() + StrUtil.SLASH + userFile.getFileName());
                List<FileBean> fileBeanList = fileService.list(lambdaQueryWrapper);
                for (FileBean fileBean : fileBeanList) {
                    fileBean.setIsDelete(2);
                    boolean update = fileService.updateById(fileBean);
                    if(!update){
                        return error(6016, "文件彻底删除失败");
                    }
                }
            }
            //删除文件
            userFile.setIsDelete(2);
            boolean update = fileService.updateById(userFile);
            if(!update){
                return error(6016, "文件彻底删除失败");
            }
        }
        return success("文件彻底删除成功");
    }

    /**
     * 打包文件下载
     */
    @PostMapping("downloadZip")
    public void downloadZip(@RequestBody DownloadFileDTO downloadFileDTO, @CurrentUser User user, HttpServletResponse response) {
        //获取要下载的文件id集合
        String[] fileIdArr = downloadFileDTO.getFileIds().split(",");
        String uuid = UUID.randomUUID().toString().replace("-", "");
        File zipFile = new File(fileUploadPath + StrUtil.SLASH + "temp" + StrUtil.SLASH + uuid);
        if(!zipFile.exists()){
            boolean mkdir = zipFile.mkdir();
            if(!mkdir) {
                throw new ServiceException(6033, "临时目录创建失败");
            }
        }
        for (String fileId : fileIdArr) {
            //获取要下载的文件列表
            LambdaQueryWrapper<FileBean> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(FileBean::getFileId, fileId)
                    .eq(FileBean::getUserId, user.getId())
                    .eq(FileBean::getIsDelete, 0);
            FileBean fileBean = fileService.getOne(lambdaQueryWrapper);
            if(fileBean == null){
                throw new ServiceException(6017, "文件不存在");
            }
            forZipFile(fileBean, uuid);

        }
        String zipFilePath = fileUploadPath + StrUtil.SLASH + "temp" + StrUtil.SLASH + uuid + ".zip";
        File zip = ZipUtil.zip(zipFile.getPath(), zipFilePath, false);
        try{
            if(zip.exists()) {
                //设置响应头，下载时将名字转码
                response.addHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(uuid, StandardCharsets.UTF_8) + StrUtil.DOT + "zip");
                //不加这个前端拿不到名字
                response.setHeader("Access-Control-Expose-Headers","Content-Disposition");
                //设置响应类型，下载时为二进制流
                response.setContentType("application/zip");
                byte[] bytes = FileUtil.readBytes(zip.getPath());//通过文件的路径读取文件字节流
                OutputStream os = response.getOutputStream();//通过response的输出流返回文件
                os.write(bytes);
                os.flush();
                os.close();
            }
        } catch (IOException e) {
            throw new ServiceException(6032, "下载失败");
        }

        boolean delete = zip.delete();
        if(!delete){
            throw new ServiceException(6034, "临时文件删除失败");
        }
    }

    /**
     * 获取文件树
     * @return 文件树
     */
    @GetMapping("getFileTree")
    public Result<List<FileTreeVO>> getFileTree(@CurrentUser User user){
        List<FileTreeVO> fileTreeVOList = new ArrayList<>();
        forFileTree(fileTreeVOList, StrUtil.SLASH, user.getId());
        return success(fileTreeVOList);
    }






    //根据文件名与路径判断文件是否存在
    public boolean isExist(String fileName, String targetFilePath, Integer isDir, Integer userId){
        LambdaQueryWrapper<FileBean> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(FileBean::getFileName, fileName)
                .eq(FileBean::getFilePath, targetFilePath)
                .eq(FileBean::getIsDelete, 0)
                .eq(FileBean::getIsDir, isDir)
                .eq(FileBean::getUserId, userId);
        List<FileBean> fileList = fileService.list(lambdaQueryWrapper);
        //如果文件不存在，返回true
        return fileList.size() == 0;
    }
    //移动文件，删除多余的目录
    public void deleteRepeatSubDirFile(String filePath, Integer userId) {
        log.debug("删除子目录：" + filePath);
        LambdaQueryWrapper<FileBean> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.select(FileBean::getFileName, FileBean::getFilePath)
                .likeRight(FileBean::getFilePath, formatLikePath(filePath))
                .eq(FileBean::getIsDir, 1)
                .eq(FileBean::getIsDelete, 0)
                .eq(FileBean::getUserId, userId)
                .groupBy(FileBean::getFilePath)
                .groupBy(FileBean::getFileName)
                .having("count(file_name) >= 2");
        List<FileBean> repeatList = fileService.list(lambdaQueryWrapper);

        for (FileBean userFile : repeatList) {
            LambdaQueryWrapper<FileBean> lambdaQueryWrapper1 = new LambdaQueryWrapper<>();
            lambdaQueryWrapper1.eq(FileBean::getFilePath, userFile.getFilePath())
                    .eq(FileBean::getFileName, userFile.getFileName())
                    .eq(FileBean::getIsDelete, 0);
            List<FileBean> userFiles = fileService.list(lambdaQueryWrapper1);
            for (int i = 0; i < userFiles.size() - 1; i++) {
                fileService.removeById(userFiles.get(i).getFileId());
            }
        }
    }
    //递归压缩文件
    public void forZipFile(FileBean fileBean, String zipFileName) {
        if (fileBean.getIsDir() == 1) {
            LambdaQueryWrapper<FileBean> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(FileBean::getFilePath, getFilePath(fileBean.getFilePath()) + StrUtil.SLASH + fileBean.getFileName())
                    .eq(FileBean::getIsDelete, 0)
                    .eq(FileBean::getUserId, fileBean.getUserId());
            List<FileBean> list = fileService.list(lambdaQueryWrapper);
            if (!CollectionUtils.isEmpty(list)) {
                for (FileBean fileBean1 : list) {
                    forZipFile(fileBean1, zipFileName);
                }
            }
            File temp = new File(fileUploadPath + StrUtil.SLASH + "temp" + StrUtil.SLASH + zipFileName + getFilePath(fileBean.getFilePath()) + StrUtil.SLASH + fileBean.getFileName());
            if (!temp.exists()) {
                FileUtil.mkdir(temp);
            }
        } else {
            File file = new File(fileUploadPath + fileBean.getFileUrl().replaceFirst(fileDownloadPath, ""));
            File temp = new File(fileUploadPath + StrUtil.SLASH + "temp" + StrUtil.SLASH + zipFileName + getFilePath(fileBean.getFilePath()) + StrUtil.SLASH + fileBean.getFileName() + StrUtil.DOT + fileBean.getFileSuffix());
            if (!temp.exists()) {
                FileUtil.copyFile(file, temp);
            }
        }
    }
    //递归获取文件树
    public void forFileTree(List<FileTreeVO> fileTreeVOList, String filePath, Integer userId) {
        //获取用户根目录下所有文件与目录
        LambdaQueryWrapper<FileBean> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(FileBean::getUserId, userId)
                .eq(FileBean::getIsDelete, 0)
                .eq(FileBean::getFilePath, filePath)
                .eq(FileBean::getIsDir, 1);
        List<FileBean> rootFile = fileService.list(lambdaQueryWrapper);
        //获取文件树
        if (!CollectionUtils.isEmpty(rootFile)) {
            for(FileBean fileBean : rootFile){
                FileTreeVO fileTree = new FileTreeVO();
                if(fileBean.getIsDir() == 1) {
                    List<FileTreeVO> fileTreeList = new ArrayList<>();
                    forFileTree(fileTreeList, getFilePath(fileBean.getFilePath()) + StrUtil.SLASH + fileBean.getFileName(), userId);
                    fileTree.setFileId(fileBean.getFileId());
                    fileTree.setFileName(fileBean.getFileName());
                    fileTree.setIsDir(1);
                    fileTree.setFilePath(getFilePath(fileBean.getFilePath()) + StrUtil.SLASH + fileBean.getFileName());
                    fileTree.setFilelist(fileTreeList);
                    fileTreeVOList.add(fileTree);
                }
//                }else {
//                    fileTree.setFileId(fileBean.getFileId());
//                    fileTree.setFileName(fileBean.getFileName() + StrUtil.DOT + fileBean.getFileSuffix());
//                    fileTree.setIsDir(0);
//                    fileTree.setFilePath(getFilePath(fileBean.getFilePath()) + StrUtil.SLASH + fileBean.getFileName());
//                    fileTree.setFilelist(null);
//                    fileTreeVOList.add(fileTree);
//                }
            }
        }
    }
    //判断网盘空间是否足够
    public boolean isEnoughVolume(long size, User user) {
        //判断文件大小是否超过网盘容量
        return size / 1024 <= (user.getVolume() - fileService.getUserAllFileSize(user.getId()));
    }
    //获取文件缓存Key
    public String getFileCacheKey(Integer fileId) {
        String key = stringRedisTemplate.opsForValue().get("fileCacheKey:" + fileId);
        if(key == null || key.equals("")) {
            String uuid = UUID.randomUUID().toString().replace("-", "");
            stringRedisTemplate.opsForValue().set("fileCacheKey:" + fileId, uuid, 1, TimeUnit.DAYS);
            key = uuid;
        }
        return key;
    }
}

