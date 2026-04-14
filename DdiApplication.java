package com.ddi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class DdiApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(DdiApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(DdiApplication.class, args);
        System.out.println("DDI App started!");
    }

    @Bean
    public ServletRegistrationBean<LoginServlet> loginServlet() {
        ServletRegistrationBean<LoginServlet> bean =
            new ServletRegistrationBean<>(new LoginServlet(), "/LoginServlet", "/loginServlet");
        bean.setName("LoginServlet");
        return bean;
    }

    @Bean
    public ServletRegistrationBean<LogoutServlet> logoutServlet() {
        ServletRegistrationBean<LogoutServlet> bean =
            new ServletRegistrationBean<>(new LogoutServlet(), "/LogoutServlet", "/logoutServlet");
        bean.setName("LogoutServlet");
        return bean;
    }

    @Bean
    public ServletRegistrationBean<SessionInfoServlet> sessionInfoServlet() {
        ServletRegistrationBean<SessionInfoServlet> bean =
            new ServletRegistrationBean<>(new SessionInfoServlet(), "/SessionInfoServlet", "/sessionInfoServlet");
        bean.setName("SessionInfoServlet");
        return bean;
    }
}