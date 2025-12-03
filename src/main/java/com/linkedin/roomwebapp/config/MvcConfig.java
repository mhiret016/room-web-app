package com.linkedin.roomwebapp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class MvcConfig implements WebMvcConfigurer {
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("index");//this maps the root URL to the index view
        registry.addViewController("/login").setViewName("login");//this maps the /login URL to the login view
    } // this class configures view controllers for the web application
}
