package mx.ipe.software.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import jakarta.annotation.PostConstruct;

@Configuration
@EnableTransactionManagement
@ComponentScan(basePackages = {"mx.ipe.software.utils"})
public class UtilsConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(UtilsConfig.class);
    
    @PostConstruct
    public void potConstruct() {
        logger.info("Liverpool Utils started [OK]");
    }

}
