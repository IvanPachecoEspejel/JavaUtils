package mx.ipe.software.test;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

import mx.ipe.software.jte.JTEConfig;
import mx.ipe.software.params.ParamsConfig;
import mx.ipe.software.utils.UtilsConfig;

@SpringBootApplication
@Import({ParamsConfig.class, UtilsConfig.class, JTEConfig.class})
public class TestApplication {

}
