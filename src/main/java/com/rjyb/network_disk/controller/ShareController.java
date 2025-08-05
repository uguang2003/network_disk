package com.rjyb.network_disk.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.rjyb.network_disk.config.ServiceException;
import com.rjyb.network_disk.config.interceptor.CurrentUser;
import com.rjyb.network_disk.entity.dto.onlyoffice.PreviewOnlyOfficeDTO;
import com.rjyb.network_disk.entity.dto.share.CancelShareDTO;
import com.rjyb.network_disk.entity.dto.share.DownloadShareFileDTO;
import com.rjyb.network_disk.entity.dto.share.SaveShareFileDTO;
import com.rjyb.network_disk.entity.dto.share.ShareFileDTO;
import com.rjyb.network_disk.entity.result.ApiController;
import com.rjyb.network_disk.entity.result.Result;
import com.rjyb.network_disk.entity.sql.FileBean;
import com.rjyb.network_disk.entity.sql.Share;
import com.rjyb.network_disk.entity.sql.ShareFile;
import com.rjyb.network_disk.entity.sql.User;
import com.rjyb.network_disk.entity.vo.onlyolffice.OnlyOfficeVo;
import com.rjyb.network_disk.entity.vo.share.ShareFileListVO;
import com.rjyb.network_disk.service.FileService;
import com.rjyb.network_disk.service.ShareFileService;
import com.rjyb.network_disk.service.ShareService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.rjyb.network_disk.utils.UG666FileUtils.getFilePath;

/**
 * (Share)表控制层
 *
 * @author UG666
 * @since 2023-06-01 23:31:57
 */
@RestController
@RequestMapping("share")
public class ShareController extends ApiController {
    /**
     * 服务对象
     */
    @Resource
    private ShareService shareService;

    @Resource
    private ShareFileService shareFileService;

    @Resource
    private FileService fileService;

    @Value("${file.upload.path}")
    private String fileUploadPath;

    @Value("${onlyOffice.host}")
    private String onlyOfficeHost;

    public static final String fileDownloadPath = "/file/download";
    public static final String fileDownloadOnlyOfficePath = "/file/downloadOnlyOffice";
    public static final String fileSaveOnlyOfficePath = "/file/saveOnlyOffice";

    /**
     * 分享文件
     * @param shareFileDTO 分享文件DTO
     * @return 结果对象
     */
    @PostMapping("shareFile")
    public Result<String> shareFile(@RequestBody @Validated ShareFileDTO shareFileDTO, @CurrentUser User user){
        //获取分享文件id
        String[] shareFileIds = shareFileDTO.getFileIds().split(",");
        //获取分享批次号
        String uuid = UUID.randomUUID().toString().replace("-", "");
        //循环分享文件
        for (String shareFileId : shareFileIds) {
            //根据文件id获取文件信息
            LambdaQueryWrapper<FileBean> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(FileBean::getFileId, shareFileId)
                    .eq(FileBean::getUserId, user.getId())
                    .eq(FileBean::getIsDelete, 0);
            FileBean byId = fileService.getOne(wrapper);
            //判断文件是否存在
            if(byId == null) return error(8821, "文件不存在");
            //判断文件是否是文件夹,如果是文件夹则分享文件夹下所有文件
            ShareFile shareFile = new ShareFile();
            if(byId.getIsDir() == 1) {
                //根据文件夹路径获取文件夹下所有文件
                List<FileBean> fileBeans = fileService.selectUserFileByLikeRightFilePath(getFilePath(byId.getFilePath()) + StrUtil.SLASH + byId.getFileName(), user.getId());
                System.out.println(fileBeans);
                //循环分享文件夹下所有文件
                for (FileBean fileBean : fileBeans) {
                    //添加分享文件信息
                    shareFile.setShareFileId(null);
                    shareFile.setShareBatchNum(uuid);
                    shareFile.setShareFilePath(fileBean.getFilePath().replaceFirst(byId.getFilePath(), StrUtil.SLASH));
                    shareFile.setFileId(fileBean.getFileId());
                    boolean save = shareFileService.save(shareFile);
                    if(!save) return error(8812, "分享失败");
                }
            }
            shareFile.setShareFileId(null);
            shareFile.setShareBatchNum(uuid);
            shareFile.setShareFilePath(StrUtil.SLASH);
            shareFile.setFileId(Integer.parseInt(shareFileId));
            boolean save = shareFileService.save(shareFile);
            if(!save) return error(8812, "分享失败");
        }
        //添加分享信息
        Share share = new Share();
        share.setStatus(0);
        share.setShareCode(RandomUtil.randomNumbers(6));
        share.setShareTime(DateUtil.now());
        share.setEndTime(shareFileDTO.getEndTime());
        share.setShareBatchNum(uuid);
        share.setUserId(user.getId());
        boolean save = shareService.save(share);
        if(!save) return error(8812, "分享失败");

        return success("/share/" + share.getShareBatchNum() + "验证码为:" + share.getShareCode());
    }

    /**
     * 获取自己分享的文件列表
     * @return 结果对象
     */
    @GetMapping("getMyShareFileList")
    public Result<List<Share>> getMyShareFileList(@CurrentUser User user){
        //根据用户id获取分享信息
        LambdaQueryWrapper<Share> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Share::getUserId, user.getId())
                .eq(Share::getStatus, 0);
        List<Share> list = shareService.list(wrapper);
        return  success(list);
    }

    /**
     * 获取分享的文件列表
     * @param shareBatchNum 分享批次号
     * @param shareCode 分享验证码
     * @return 结果对象
     */
    @GetMapping("getShareFileList/{shareBatchNum}")
    public Result<List<ShareFileListVO>> getShareFile(@PathVariable String shareBatchNum, @RequestParam String shareCode, @RequestParam(defaultValue = StrUtil.SLASH) String targetPath, @RequestParam String search){
        //判断验证码是否为空
        if(shareCode == null || shareCode.equals("")) return error(8811, "分享验证码不能为空");
        //根据分享批次号获取分享信息
        LambdaQueryWrapper<Share> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Share::getShareBatchNum, shareBatchNum)
                .eq(Share::getShareCode, shareCode)
                .eq(Share::getStatus, 0);
        Share one = shareService.getOne(wrapper);
        //判断分享信息是否存在
        if(one == null) return error(8822, "分享信息不存在");
        //判断分享是否过期
        if(DateUtil.parse(one.getEndTime()).getTime() < DateUtil.date().getTime()) return error(8823, "分享已过期");
        //多表连查出分享文件信息列表
        MPJLambdaWrapper<FileBean> mpjWrapper = new MPJLambdaWrapper<>();
        mpjWrapper.selectAll(FileBean.class)
                .selectAll(ShareFile.class)
                .leftJoin(ShareFile.class, ShareFile::getFileId, FileBean::getFileId)
                .eq(ShareFile::getShareBatchNum, shareBatchNum)
                .eq(FileBean::getIsDelete, 0)
                .eq(ShareFile::getShareFilePath, targetPath)
                .like(StrUtil.isNotBlank(search), FileBean::getFileName, search);
        List<ShareFileListVO> shareFileListVOList = fileService.selectJoinList(ShareFileListVO.class, mpjWrapper);
        return success(shareFileListVOList);
    }

    /**
     * 保存分享文件到自己的网盘
     * @param saveShareFileDTO 保存网盘文件DTO
     * @return 结果对象
     */
    @PostMapping("saveShareFile")
    public Result<String> saveShareFile(@RequestBody SaveShareFileDTO saveShareFileDTO, @CurrentUser User user) {
        //获取文件id
        String[] fileIds = saveShareFileDTO.getFileIds().split(",");
        //获取分享批次号
        String shareBatchNum = saveShareFileDTO.getShareBatchNum();
        //获取分享验证码
        String shareCode = saveShareFileDTO.getShareCode();
        //获取分享文件路径
        String shareFilePath = saveShareFileDTO.getSavePath();
        //根据分享批次号获取分享信息
        LambdaQueryWrapper<Share> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Share::getShareBatchNum, shareBatchNum)
                .eq(Share::getShareCode, shareCode)
                .eq(Share::getStatus, 0);
        Share one = shareService.getOne(wrapper);
        //判断分享信息是否存在
        if(one == null) return error(8822, "分享信息不存在");
        //判断分享是否过期
        if(DateUtil.parse(one.getEndTime()).getTime() < DateUtil.date().getTime()) return error(8823, "分享已过期");
        //获取该批次号的文件id
        LambdaQueryWrapper<ShareFile> shareFileWrapper = new LambdaQueryWrapper<>();
        shareFileWrapper.eq(ShareFile::getShareBatchNum, shareBatchNum);
        List<ShareFile> shareFiles = shareFileService.list(shareFileWrapper);
        //循环保存文件
        for (String fileId : fileIds) {
            LambdaQueryWrapper<FileBean> fileWrapper = new LambdaQueryWrapper<>();
            fileWrapper.eq(FileBean::getFileId, fileId)
                    .eq(FileBean::getIsDelete, 0);
            FileBean fileBean = fileService.getOne(fileWrapper);
            //判断文件是否存在
            if(fileBean == null) return error(8821, "文件不存在");
            if(fileBean.getIsDir() == 1) {
                List<FileBean> fileBeans1 = fileService.selectUserFileByLikeRightFilePath(getFilePath(fileBean.getFilePath()) + StrUtil.SLASH + fileBean.getFileName(), fileBean.getUserId());
                for (FileBean f : fileBeans1) {
                    for (ShareFile s : shareFiles) {
                        if (f.getFileId().equals(s.getFileId())) {
                            boolean enoughVolume = isEnoughVolume(f.getFileSize(), user);
                            if(!enoughVolume) return error(8813, "网盘容量不足");
                            f.setFileName(getRepeatFileName(f, getFilePath(shareFilePath) + s.getShareFilePath()));
                            f.setUserId(user.getId());
                            f.setFilePath(getFilePath(shareFilePath) + s.getShareFilePath());
                            f.setFileId(null);
                            fileService.save(f);
                            break;
                        }
                    }
                }
            }
            boolean enoughVolume = isEnoughVolume(fileBean.getFileSize(), user);
            if(!enoughVolume) return error(8813, "网盘容量不足");
            fileBean.setFileName(getRepeatFileName(fileBean, shareFilePath));
            fileBean.setUserId(user.getId());
            fileBean.setFilePath(shareFilePath);
            fileBean.setFileId(null);
            boolean save = fileService.save(fileBean);
            if(!save) return error(8812, "保存失败");
        }
        return success("保存成功");
    }

    /**
     * 打包下载分享文件
     * @param downloadShareFile 下载网盘文件DTO
     */
    @PostMapping("downloadShareFile")
    public void downloadShareFile(@RequestBody DownloadShareFileDTO downloadShareFile, HttpServletResponse response) {
        //获取文件id
        String[] fileIds = downloadShareFile.getFileIds().split(",");
        //获取分享批次号
        String shareBatchNum = downloadShareFile.getShareBatchNum();
        //获取分享验证码
        String shareCode = downloadShareFile.getShareCode();
        //根据分享批次号获取分享信息
        LambdaQueryWrapper<Share> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Share::getShareBatchNum, shareBatchNum)
                .eq(Share::getShareCode, shareCode)
                .eq(Share::getStatus, 0);
        Share one = shareService.getOne(wrapper);
        //判断分享信息是否存在
        if(one == null) throw new ServiceException(8822, "分享信息不存在");
        //判断分享是否过期
        if(DateUtil.parse(one.getEndTime()).getTime() < DateUtil.date().getTime()) throw new ServiceException(8823, "分享已过期");

        //上面是检查分享信息是否正确，下面开始打包下载
        String uuid = UUID.randomUUID().toString().replace("-", "");
        File zipFile = new File(fileUploadPath + StrUtil.SLASH + "temp" + StrUtil.SLASH + uuid);
        if(!zipFile.exists()){
            boolean mkdir = zipFile.mkdir();
            if(!mkdir) {
                throw new ServiceException(6033, "临时目录创建失败");
            }
        }
        //获取所有分享文件的信息
        LambdaQueryWrapper<ShareFile> shareFileWrapper = new LambdaQueryWrapper<>();
        shareFileWrapper.eq(ShareFile::getShareBatchNum, shareBatchNum);
        List<ShareFile> shareFiles = shareFileService.list(shareFileWrapper);
        List<Integer> shareFileIds = new ArrayList<>();
        for (ShareFile shareFile : shareFiles) {
            shareFileIds.add(shareFile.getFileId());
        }
        //循环要下载的文件
        for (String fileId : fileIds) {
            FileBean file = fileService.getById(fileId);
            //获取要下载的文件
            LambdaQueryWrapper<FileBean> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(FileBean::getFileId, fileId)
                    .eq(FileBean::getUserId, file.getUserId())
                    .eq(FileBean::getIsDelete, 0);
            FileBean fileBean = fileService.getOne(lambdaQueryWrapper);
            if(fileBean == null){
                throw new ServiceException(6017, "文件不存在");
            }
            forZipFile(fileBean, uuid, shareFileIds);
        }
        //打包下载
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
        } catch (IOException ignored) {
            throw new ServiceException(6032, "下载失败");
        }
        boolean delete = zip.delete();
        if(!delete){
            throw new ServiceException(6034, "临时文件删除失败");
        }
    }

    /**
     * 取消文件分享
     */
    @PostMapping("cancelShare")
    public Result<String> cancelShare(@RequestBody CancelShareDTO cancelShareDTO, @CurrentUser User user) {
        //获取分享批次号
        String shareBatchNum = cancelShareDTO.getShareBatchNum();
        //根据分享批次号获取分享信息
        LambdaQueryWrapper<Share> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Share::getShareBatchNum, shareBatchNum)
                .eq(Share::getStatus, 0)
                .eq(Share::getUserId, user.getId());
        Share one = shareService.getOne(wrapper);
        //判断分享信息是否存在
        if(one == null) return error(8822, "分享信息不存在");
        //取消分享
        one.setStatus(1);
        boolean update = shareService.updateById(one);
        if(!update) error(8824, "取消分享失败");
        return success("取消分享成功");
    }

    /**
     * 分享文件的onlyOffice预览文件的接口
     * @param previewOnlyOfficeDTO 文件预览DTO
     */
    @PostMapping("previewShareFile")
    public Result<OnlyOfficeVo> previewShareFile(@CurrentUser User user, @RequestBody PreviewOnlyOfficeDTO previewOnlyOfficeDTO, @RequestHeader String authorization) {
        //根据分享批次号获取分享信息
        LambdaQueryWrapper<Share> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Share::getShareBatchNum, previewOnlyOfficeDTO.getShareBatchNum())
                .eq(Share::getShareCode, previewOnlyOfficeDTO.getShareCode())
                .eq(Share::getStatus, 0);
        Share one = shareService.getOne(wrapper);
        //判断分享信息是否存在
        if(one == null) throw new ServiceException(8822, "分享信息不存在");
        LambdaQueryWrapper<ShareFile> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ShareFile::getFileId, previewOnlyOfficeDTO.getFileId())
                .eq(ShareFile::getShareBatchNum, one.getShareBatchNum());
        ShareFile shareFile = shareFileService.getOne(lambdaQueryWrapper);
        //判断分享文件是否存在
        if(shareFile == null) throw new ServiceException(8823, "分享文件不存在");
        FileBean byId = fileService.getById(previewOnlyOfficeDTO.getFileId());
        //判断文件是否存在
        if(byId == null || byId.getIsDelete() == 1){
            throw new ServiceException(4032, "文件不存在");
        }
        //判断是否为文件夹
        if(byId.getIsDir() == 1){
            throw new ServiceException(4033, "文件夹不支持下载,打包后即可下载");
        }
        //返回的onlyOffice获取文件参数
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
        onlyOfficeVo.setKey(UUID.randomUUID().toString().replaceFirst("-", ""));
        onlyOfficeVo.setDocumentType(documentType);
        onlyOfficeVo.setUrl(url);
        onlyOfficeVo.setFileId(previewOnlyOfficeDTO.getFileId());
        onlyOfficeVo.setCallbackUrl(callbackUrl);
        onlyOfficeVo.setMode("view");
        onlyOfficeVo.setUserId(user.getId());
        onlyOfficeVo.setName(user.getNickname());
        onlyOfficeVo.setDocumentServerUrl(onlyOfficeHost);
        System.out.println(onlyOfficeVo);
        return success(onlyOfficeVo);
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
        List<FileBean> list = fileService.list(lambdaQueryWrapper);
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
            list = fileService.list(lambdaQueryWrapper1);

        }

        return fileName + "(" + i + ")";

    }
    //递归压缩文件
    public void forZipFile(FileBean fileBean, String zipFileName, List<Integer> shareFileIds) {
        if (fileBean.getIsDir() == 1) {
            LambdaQueryWrapper<FileBean> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(FileBean::getFilePath, getFilePath(fileBean.getFilePath()) + StrUtil.SLASH + fileBean.getFileName())
                    .eq(FileBean::getIsDelete, 0)
                    .eq(FileBean::getUserId, fileBean.getUserId());
            List<FileBean> list = fileService.list(lambdaQueryWrapper);
            if (!CollectionUtils.isEmpty(list)) {
                for (FileBean fileBean1 : list) {
                    if(shareFileIds.contains(fileBean1.getFileId())) {
                        forZipFile(fileBean1, zipFileName, shareFileIds);
                    }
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
    //判断网盘空间是否足够
    public boolean isEnoughVolume(long size, User user) {
        //判断文件大小是否超过网盘容量
        return size / 1024 <= (user.getVolume() - fileService.getUserAllFileSize(user.getId()));
    }

}

