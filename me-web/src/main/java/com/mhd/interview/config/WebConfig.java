package com.mhd.interview.config;

import com.mhd.interview.common.constant.ImgConstant;
import com.mhd.interview.common.util.file.FileUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


/**
 * @author zhao-hao-dong
 **/
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * springboot 2.0配置WebMvcConfigurationSupport之后，会导致默认配置被覆盖，要访问静态资源需要重写addResourceHandlers方法
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String prefix = "file:";
        String suffix = FileUtils.FILE_SEPARATOR;
        registry.addResourceHandler("/upload/**")
                .addResourceLocations(prefix + ImgConstant.UPLOAD_BASE_PATH + suffix).setCachePeriod(0);
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/resources/")
                .addResourceLocations("classpath:/static/")
                .addResourceLocations("classpath:/admin/")
                .addResourceLocations("classpath:/front/")
                .addResourceLocations("classpath:/public/");
    }
}
