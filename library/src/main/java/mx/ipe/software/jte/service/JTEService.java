package mx.ipe.software.jte.service;

import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import mx.ipe.software.utils.Constants;

import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.output.StringOutput;
import gg.jte.resolve.DirectoryCodeResolver;
import jakarta.annotation.PostConstruct;

@Component
@Scope(value = ConfigurableBeanFactory.SCOPE_SINGLETON)
public class JTEService implements Constants {

    private static final Logger logger = LoggerFactory.getLogger(JTEService.class);

    public static JTEService INSTANCE;

    private final TemplateEngine templateEngine;

    private final Path root;

    @PostConstruct
    private void initialize() {
        INSTANCE = this;
    }

    public JTEService() {
        this.root =  Path.of(System.getProperty("java.io.tmpdir"), "jte-templates");
        try {
            if(!Files.exists(root)) {
                Files.createDirectories(root);
                logger.debug("Directorio creado en: " + root);
            }
            if(!Files.isDirectory(root)) {
                Files.delete(root);
                Files.createDirectories(root);
                logger.debug("Directorio restaurado en: " + root);
            }
        }catch(Exception e) {
            logger.error("Error iniciando servicio JTE : " + ExceptionUtils.getRootCauseMessage(e), e);
        }
        DirectoryCodeResolver dcr = new DirectoryCodeResolver(root);
        templateEngine = TemplateEngine.create(dcr, ContentType.Plain);
    }

    public String render(String jteTmplName, String jteTemplContent, Map<String, Object> params) {
        
        if(StringUtils.isEmpty(jteTmplName) || StringUtils.isEmpty(jteTemplContent)) {
            return null;
        }
        try {
            jteTmplName+=".jte";
            Path pJteTmpl = root.resolve(jteTmplName);

            if(!Files.exists(pJteTmpl) || !StringUtils.equals(Files.readString(pJteTmpl, StandardCharsets.UTF_8), jteTemplContent)) {
                try(FileWriter fw = new FileWriter(pJteTmpl.toFile(), false)){
                    fw.write(jteTemplContent);
                }
                logger.debug("Archivo temporal creado o actualizdo en: " + pJteTmpl);
            }

        } catch (Exception e) {
            logger.error("Error iniciando servicio JTE : " + ExceptionUtils.getRootCauseMessage(e), e);
        }

        StringOutput so = new StringOutput();
        templateEngine.render(jteTmplName, params, so);
        return so.toString();
    }

}
