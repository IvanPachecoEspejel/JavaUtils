package mx.ipe.software.wsclient.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mx.ipe.software.exception.SQLPersistingTemplateException;
import mx.ipe.software.pojo.JsonWrapper;
import mx.ipe.software.utils.DaoUtils;
import mx.ipe.software.utils.HttpClient;
import mx.ipe.software.utils.JsonUtils;
import mx.ipe.software.wsclient.dao.WSClientDao;
import mx.ipe.software.wsclient.dto.WSClient;

@Service
public class WSClientService {

    @Autowired
    private WSClientDao wSClientDao;

    @Autowired
    private HttpClient httpClient;

    @Autowired
    private DaoUtils daoUtils;

    public Integer consumeWS(String wsName, String jsonInput) throws Exception {

        // Step 1 : Looks for web hook configuration
        WSClient wsC = wSClientDao.getWsClient(wsName);

        // Step 2 : Validates that web service client exists
        if (wsC == null) {
            return 1;
        }

        // Step 3 : Validates that web service configuration exists
        if (wsC.getRequestTemplate() == null) {
            return 2;
        }

        List<Map<String, Object>> items =  new ArrayList<Map<String,Object>>();
        
        // Step 4 : Gets input data for web service request
        JsonWrapper jwIn = new JsonWrapper(jsonInput);
        if(!StringUtils.isEmpty(wsC.getSqlStatementInputData())) {
            items = daoUtils.queryForList(wsC.getSqlStatementInputData(), jsonInput);
        }else if(jwIn.isMap()){
            items.add(new HashMap<String, Object>(jwIn.asMap()));
        }else {
            items.add(new HashMap<String, Object>());
        }
        
        // Step 5 : Per each item in the input data consume the web service
        AtomicInteger ai = new AtomicInteger(0);
        for(Map<String, Object> item : items) {
            
            wsC.getRequestTemplate().setJteParams(item);
            
            httpClient.doReq(wsC.getRequestTemplate(), (response) -> {

                if (!wsC.getRequestTemplate().getGr().isOk()) {
                    ai.set(3);
                    wSClientDao.createError(wsName, JsonUtils.toJson(wsC.getRequestTemplate()), JsonUtils.toJson(response), "Error consumiendo WS");
                    return false;
                }

                String strResponse = response.getBody();

                if (!wsC.getRequestTemplate().getGr().getHasMoreData() || !JsonUtils.isJson(strResponse)) {
                    return false;
                }

                try {
                    daoUtils.savePersistingTemplate(wsC.getPersistingTemplate(), strResponse);
                } catch (SQLPersistingTemplateException e) {
                    wSClientDao.createError(wsName, JsonUtils.toJson(wsC.getRequestTemplate()), JsonUtils.toJson(response), "Error persistiendo datos: " + ExceptionUtils.getRootCauseMessage(e));
                    ai.set(4);
                    return false;
                }

                wsC.getRequestTemplate().getPaginator().nextPage();

                return true;
            });
        }

        return ai.get();
    }

}
