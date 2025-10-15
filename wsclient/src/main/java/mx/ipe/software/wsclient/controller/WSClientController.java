package mx.ipe.software.wsclient.controller;

import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import mx.ipe.software.dto.LiverpoolResponse;
import mx.ipe.software.logging.annotation.AddMDC;
import mx.ipe.software.utils.Constants;
import mx.ipe.software.utils.JsonUtils;
import mx.ipe.software.wsclient.service.WSClientService;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@AddMDC(key = "API", value = "WS-CLIENT")
public class WSClientController implements Constants {
    
    private static final Logger logger = LoggerFactory.getLogger(WSClientController.class);
    
    @Autowired
    private WSClientService wsClientService;
    
    @AddMDC(key = "OP", value = "CONSUME")
    @PostMapping(value = "consume/{wsName}", headers = "Accept=application/json;charset=UTF-8")
    public @ResponseBody LiverpoolResponse<String> consumeWS(@RequestBody(required = false) String jsonIn,
            @PathVariable String wsName, HttpServletResponse response) {

        LiverpoolResponse<String> gr = new LiverpoolResponse<>(response);

        try {

            logger.info("[" + wsName + "] - Request : " + jsonIn);

            Integer resCode = wsClientService.consumeWS(wsName, jsonIn);

            if (resCode == 1) {
                gr.setCode(HttpStatus.BAD_REQUEST);
                gr.setMessage("No se encontro la confiugracion del ws-client: " + wsName);
            }else if(resCode == 2){
                gr.setCode(HttpStatus.BAD_REQUEST);
                gr.setMessage("No se encontro la confiugracion para consumir el servicio web: " + wsName);
            }else if(resCode == 3){
                gr.setCode(HttpStatus.INTERNAL_SERVER_ERROR);
                gr.setMessage("Error consumiendo el servicio web" + wsName);
            }else if(resCode == 4){
                gr.setCode(HttpStatus.INTERNAL_SERVER_ERROR);
                gr.setMessage("Error persistiendo los datos del servicio web" + wsName);
            }else {
                gr.setCode(HttpStatus.OK);
                gr.setMessage("Web service consumido [OK]");
            }

            gr.setDate(new Date());

            logger.info("[" + wsName + "] - Response : " + JsonUtils.toJson(gr));

        } catch (Exception e) {

            logger.error("[" + wsName + "] - Error consuming web service : " + wsName + " - " + MDC.get(LOGGIG_FILTER_REQUEST_ID_NAME), e);

            gr.setCode(HttpStatus.INTERNAL_SERVER_ERROR);
            gr.setDate(new Date());
            gr.setMessage("Error desconocido, favor de reportar este id y la fecha del incidente al administrador:  " + MDC.get(LOGGIG_FILTER_REQUEST_ID_NAME));
        }

        return gr;
    }

}
