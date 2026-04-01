package com.teamproject8.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration for static resource serving.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

  private final String imagesDir = "/app/target/images/";

  /**
   * Add resource handlers for static resource URLs.
   *
   * @param registry ResourceHandlerRegistry instance.
   */
  @Override
  public void addResourceHandlers(ResourceHandlerRegistry registry) {
    // Images created at runtime.
    registry.addResourceHandler("/target/images/**")
        .addResourceLocations("file:" + imagesDir);
    // Images packaged in JAR.
    registry.addResourceHandler("/static/images/**")
        .addResourceLocations("classpath:/static/images/");
  }
}
