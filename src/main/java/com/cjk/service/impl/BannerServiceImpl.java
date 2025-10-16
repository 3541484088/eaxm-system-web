package com.cjk.service.impl;

import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.cjk.entity.Banner;
import com.cjk.mapper.BannerMapper;
import com.cjk.service.BannerService;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cjk.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 轮播图服务实现类
 */
@Service
public class BannerServiceImpl extends ServiceImpl<BannerMapper, Banner> implements BannerService {

    @Autowired
    private FileUploadService fileUploadService;
    @Override
    public String uploadBannerImage(MultipartFile file) {
        if(file.isEmpty()){
            throw new RuntimeException("上传文件不能为空");
        }
        String contentType = file.getContentType();
        if(ObjectUtils.isEmpty(contentType)||!contentType.startsWith("image/")){
            throw new RuntimeException("上传文件格式错误");
        }
        String url = fileUploadService.uploadFile("banner", file);
        return url;
    }
}