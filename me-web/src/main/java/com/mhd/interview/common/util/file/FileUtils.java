package com.mhd.interview.common.util.file;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.mhd.interview.common.enums.ErrorCodeEnum;
import com.mhd.interview.common.exception.BusinessException;
import com.mhd.interview.common.util.date.DateUtils;
import com.mhd.interview.common.util.validation.ValidationObjectUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;

/**
 * @author zhao-hao-dong
 **/
@Slf4j
public class FileUtils {
    public static final Path BASE_PATH = Paths.get(System.getProperty("user.dir"));
    public static final String FILE_SEPARATOR = FileSystems.getDefault().getSeparator();

    private FileUtils() {
    }

    /**
     * 获取不带扩展名的文件名
     */
    public static String getFileNameNoEx(String filename) {
        if ((filename != null) && (!filename.isEmpty())) {
            int dot = filename.lastIndexOf('.');
            if (dot > -1) {
                return filename.substring(0, dot);
            }
        }
        return filename;
    }

    /**
     * 获取文件扩展名，不带 .
     */
    public static String getExtensionName(String filename) {
        if ((filename != null) && (!filename.isEmpty())) {
            int dot = filename.lastIndexOf('.');
            if ((dot > -1) && (dot < (filename.length() - 1))) {
                return filename.substring(dot + 1);
            }
        }
        return filename;
    }

    /**
     * 验证文件大小是否超出限制
     *
     * @param maxSize 限制的大小，单位 MB
     * @param size    文件大小
     */
    public static boolean validSize(long maxSize, long size) {
        // 1M
        int len = 1024 * 1024;
        return size <= (maxSize * len);
    }

    /**
     * 格式化文件大小
     *
     * @param size 文件大小（字节）
     * @return 格式化后的大小字符串
     */
    public static String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.1f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", size / (1024.0 * 1024.0));
        } else {
            return String.format("%.1f GB", size / (1024.0 * 1024.0 * 1024.0));
        }
    }

    /**
     * 将文件上传到指定路径
     */
    public static void upload(MultipartFile file, Path destPath) {
        if (file == null || file.isEmpty() || destPath == null) {
            log.error("上传参数错误");
            throw new BusinessException(ErrorCodeEnum.FILE_UPLOAD_ERROR, "上传参数错误");
        }
        try {
            Path realFilePath = FileUtils.BASE_PATH.resolve(destPath);
            // 检查路径是否存在，如果不存在则创建
            if (Files.notExists(realFilePath.getParent())) {
                Files.createDirectories(realFilePath.getParent());
                log.debug("路径不存在，已创建: {}", realFilePath.getParent());
            }
            // 文件写入
            Files.copy(file.getInputStream(), realFilePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCodeEnum.FILE_UPLOAD_ERROR, "文件上传失败");
        }
    }

    public static String generateUniqueName(String prefix, String suffix) {
        StringBuilder stringBuilder = new StringBuilder();
        if (StrUtil.isNotBlank(prefix)) {
            stringBuilder.append(prefix);
            stringBuilder.append("-");
        }
        stringBuilder.append(IdUtil.fastSimpleUUID());
        stringBuilder.append("-");
        stringBuilder.append(DateUtils.getCurrentDateOfString(DateUtils.STANDARD_PATTERN_15));
        if (StrUtil.isNotBlank(suffix)) {
            stringBuilder.append(".");
            stringBuilder.append(suffix);
        }
        return stringBuilder.toString();
    }

    /**
     * 读取文件内容
     *
     * @param filePath 文件路径
     * @return 文件内容
     * @throws IOException 读取异常
     */
    public static String readFileContent(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            throw new IOException("文件不存在: " + filePath);
        }
        byte[] bytes = Files.readAllBytes(path);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /**
     * 写入文件内容
     *
     * @param filePath 文件路径
     * @param content  文件内容
     * @throws IOException 写入异常
     */
    public static void writeFileContent(String filePath, String content) throws IOException {
        Path path = Paths.get(filePath);
        // 确保父目录存在
        Path parentDir = path.getParent();
        if (parentDir != null && !Files.exists(parentDir)) {
            Files.createDirectories(parentDir);
        }
        Files.write(path, content.getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    /**
     * 复制文件
     */
    public static void copyFile(Path sourceFilePath, Path destinationFilePath) {
        try {
            if (Files.notExists(destinationFilePath.getParent())) {
                Files.createDirectories(destinationFilePath.getParent());
                log.debug("路径不存在，已创建: {}", destinationFilePath.getParent());
            }
            Files.copy(sourceFilePath, destinationFilePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            log.error("文件复制失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 删除相对路径文件
     */
    public static boolean deleteRelativeFile(Path filePath) {
        try {
            // 如果文件路径为空，且不是外部链接，则删除图片
            if (StrUtil.isNotBlank(filePath.toString()) && !ValidationObjectUtils.validExternalLink(filePath.toString())) {
                Path realAvatarPath = FileUtils.BASE_PATH.resolve(filePath);
                Files.deleteIfExists(realAvatarPath);
            }
            return true; // 文件不存在也算删除成功
        } catch (IOException e) {
            log.error("删除文件失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 删除文件
     *
     * @param absolutePath 文件路径
     * @return 是否删除成功
     */
    public static boolean deleteAbsolutePathFile(Path absolutePath) {
        try {
            Files.deleteIfExists(absolutePath);
            log.info("已删除文件: {}", absolutePath);
            return true;
        } catch (IOException e) {
            log.error("删除文件失败: {}", absolutePath, e);
            return false;
        }
    }


    /**
     * 删除目录以及目录下的所有文件
     */
    public static void deleteDirectory(Path directory) throws IOException {
        Files.walkFileTree(directory, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                if (exc == null) {
                    if (!dir.equals(directory)) {
                        Files.delete(dir);
                    }
                    return FileVisitResult.CONTINUE;
                } else {
                    throw exc;
                }
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) throws IOException {
                throw exc;
            }
        });
    }
}
