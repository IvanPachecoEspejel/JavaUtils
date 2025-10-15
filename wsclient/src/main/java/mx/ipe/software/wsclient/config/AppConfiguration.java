package mx.ipe.software.wsclient.config;

import org.apache.catalina.connector.Connector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import mx.ipe.software.jte.JTEConfig;
import mx.ipe.software.logging.LoggingConfig;
import mx.ipe.software.params.ParamsConfig;
import mx.ipe.software.utils.UtilsConfig;

import jakarta.annotation.PostConstruct;

@Configuration
@EnableWebMvc
@ComponentScan(basePackages = { "mx.ipe.software.wsclient"})
@Import({
    ParamsConfig.class, 
    LoggingConfig.class,
    UtilsConfig.class,
    JTEConfig.class
})
public class AppConfiguration {
    
    @Value("${http.port}")
    private int httpPort;
    
    @PostConstruct
    public void potConstruct() {
    }
    
    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> containerCustomizer() {
        return factory -> {
            Connector connector = new Connector(TomcatServletWebServerFactory.DEFAULT_PROTOCOL);
            connector.setPort(httpPort);
            factory.addAdditionalTomcatConnectors(connector);
        };
    }

}
