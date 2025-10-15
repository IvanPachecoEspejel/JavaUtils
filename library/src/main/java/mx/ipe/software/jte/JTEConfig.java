package mx.ipe.software.jte;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

@Configuration
@ComponentScan(basePackages = {"mx.ipe.software.jte"})
public class JTEConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(JTEConfig.class);
    
    @PostConstruct
    public void potConstruct() {
        logger.info("JTE service started [OK]");
    }

}
