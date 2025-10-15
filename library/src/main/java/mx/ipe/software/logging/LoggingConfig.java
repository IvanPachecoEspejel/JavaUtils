package mx.ipe.software.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

import mx.ipe.software.logging.filter.LoggingFilter;

import jakarta.annotation.PostConstruct;

@Configuration
@EnableAspectJAutoProxy
@ComponentScan(basePackages = {"mx.ipe.software.logging"})
public class LoggingConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(LoggingConfig.class);
    
    @PostConstruct
    public void potConstruct() {
        logger.info("Logging filter configured [OK]");
    }
    
    @Bean
    public FilterRegistrationBean<LoggingFilter> requestIdFilter() {
        FilterRegistrationBean<LoggingFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new LoggingFilter());
        registrationBean.addUrlPatterns("/*");
        return registrationBean;
    }
}
