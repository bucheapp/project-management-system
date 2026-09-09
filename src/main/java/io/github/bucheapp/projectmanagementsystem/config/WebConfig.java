package io.github.bucheapp.projectmanagementsystem.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/resource/public/**")
		.addResourceLocations(
			"file:app/resource/public/",
			"file:resource/public/",
			"classpath:/static/resource/public/"
		);
		registry.addResourceHandler("/resource/private/**")
		.addResourceLocations(
			"file:app/resource/private/",
			"file:resource/private/"
		);
	}
}