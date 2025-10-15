package mx.ipe.software.params;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import mx.ipe.software.params.listener.ParamsDBListener;
import mx.ipe.software.utils.Constants;

import jakarta.annotation.PostConstruct;

@Configuration
@ComponentScan(basePackages = { "mx.ipe.software.params"})
public class ParamsConfig implements Constants {
    
    private static final Logger logger = LoggerFactory.getLogger(ParamsConfig.class);
    
    @PostConstruct
    public void potConstruct() {
        logger.info("Params service started [OK]");
    }

    @Bean
    CommandLineRunner startListener(ParamsDBListener notifier) {
        return (args) -> {
            Runnable listener = notifier.createNotificationHandler();            
            Thread t = new Thread(listener, PARAMS_THREAD_LISTENER_NAME);
            t.start();
        };
    }

}
