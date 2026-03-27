package com.mhd.interview.common.constant;

import com.mhd.interview.common.util.file.FileUtils;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 图片常量类
 *
 * @author zhao-hao-dong
 **/
public interface ImgConstant {
    Path UPLOAD_BASE_PATH = FileUtils.BASE_PATH.resolve("upload");
    Path DEFAULT_USER_AVATAR_PATH = Paths.get("upload", "img", "default", "default_user_avatar.jpg");
    Path USER_AVATAR_PATH = Paths.get("upload", "img", "avatar");
    Path BANNER_PATH = Paths.get("upload", "img", "banner");
}
