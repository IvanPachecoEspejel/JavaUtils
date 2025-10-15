package mx.ipe.software.utils;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.util.TimeValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import com.google.gson.reflect.TypeToken;
import mx.ipe.software.jte.service.JTEService;
import mx.ipe.software.pojo.JsonWrapper;

import jakarta.annotation.PostConstruct;

/**
 * This class is a utility to manages HTTP requests and responses
 * 
 * @author Ivan Pacheco Espejel
 */
@Component
@Scope(value = ConfigurableBeanFactory.SCOPE_SINGLETON)
public class HttpClient {

    private static final Logger logger = LoggerFactory.getLogger(HttpClient.class);

    @Autowired
    private JTEService jteService;

    public static HttpClient INSTANCE;

    private Map<String, RestTemplate> clients;

    public HttpClient() {
        this.clients = new ConcurrentHashMap<String, RestTemplate>();
    }

    @PostConstruct
    private void initialize() {
        INSTANCE = this;
    }

    public void doReq(RequestTemplate rt, Function<ResponseEntity<String>, Boolean> consumerResponse) {
        ResponseEntity<String> response = null;
        try {

            boolean thereAreMoreData = true;

            RestTemplate restTemplate = getClient(rt);

            while (thereAreMoreData) {
                logger.debug("Doing request to : " + JsonUtils.toJson(rt));

                if (rt.getJteParams() == null) {
                    rt.setJteParams(new HashMap<String, Object>());
                }

                if (rt.getPaginator() != null) {
                    rt.getJteParams().put("pag", rt.getPaginator());
                }

                rt.setEndpoint(jteService.render("HttpClient-Endpoint-" + rt.getName(), rt.getJteEndpoint(), rt.getJteParams()));
                rt.setRequest(jteService.render("HttpClient-Request-" + rt.getName(), rt.getJteRequest(), rt.getJteParams()));
                rt.setHeaders(jteService.render("HttpClient-Headers-" + rt.getName(), rt.getJteHeaders(), rt.getJteParams()));

                Type mapType = new TypeToken<Map<String, Object>>() {}.getType();
                Map<String, String> mh = JsonUtils.fromJson(rt.getHeaders(), mapType);

                HttpHeaders httpHeaders = new HttpHeaders();
                for (Entry<String, String> h : mh.entrySet()) {
                    httpHeaders.add(h.getKey(), h.getValue());
                }

                HttpEntity<?> entity = new HttpEntity<>(rt.getRequest(), httpHeaders);
                
                response = restTemplate.exchange(rt.getEndpoint(), rt.getHttpMethod(), entity, String.class);

                logger.debug("Response : " + JsonUtils.toJson(response));

                rt.getJteParams().put("jwRes",  new JsonWrapper(response.getBody()));
                String jsonGR = jteService.render("HttpClient-Response-" + rt.getName(), rt.getJteResponse(), rt.getJteParams());
                rt.setGr(JsonUtils.fromJson(jsonGR, GenericResponse.class));

                thereAreMoreData = consumerResponse.apply(response);

                if (rt.getPaginator() == null) {
                    return;
                }

            }

        } catch (HttpClientErrorException | HttpServerErrorException ex) {

            response = new ResponseEntity<String>(ex.getResponseBodyAsString(), ex.getStatusCode());

            logger.debug("ERR - Response : " + JsonUtils.toJson(response));

        } catch (Exception e) {

            response = new ResponseEntity<String>(ExceptionUtils.getRootCauseMessage(e),
                    HttpStatus.INTERNAL_SERVER_ERROR);

            logger.debug("ERR - Response : " + JsonUtils.toJson(response));

        }

        if (response != null) {

            JsonWrapper jw = new JsonWrapper(response.getBody());

            Map<String, Object> jteParams = new HashMap<String, Object>();
            jteParams.put("jwRes", jw);

            String jsonGR = jteService.render("HttpClient-Response-" + rt.getName(), rt.getJteResponse(), jteParams);

            rt.setGr(JsonUtils.fromJson(jsonGR, GenericResponse.class));

            consumerResponse.apply(response);

        } else {
            response = new ResponseEntity<String>("Sin respuesta del servicio", HttpStatus.INTERNAL_SERVER_ERROR);

            rt.setGr(new GenericResponse());
            rt.getGr().setOk(false);

            consumerResponse.apply(response);
        }

    }

    private RestTemplate getClient(RequestTemplate rt) {
        return clients.computeIfAbsent(rt.getName(), key -> {

            PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager();
            connectionManager.setMaxTotal(rt.getMaxConn().intValue());

            CloseableHttpClient httpClient = HttpClients.custom().setConnectionManager(connectionManager)
                    .evictExpiredConnections().evictIdleConnections(TimeValue.ofMilliseconds(rt.getIdleTimeout()))
                    .build();

            HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory(httpClient);
            factory.setConnectTimeout(rt.getTimeoutConnection());
            factory.setConnectionRequestTimeout(rt.getTimeoutGetPoolConn());
            factory.setReadTimeout(rt.getTimeoutRead());

            return new RestTemplate(factory);
        });
    }

    public static class RequestTemplate implements Serializable {

        /**
         * 
         */
        private static final long serialVersionUID = -157347778964833935L;

        private String name;
        private String strHttpMethod;
        private String jteEndpoint;
        private String jteRequest;
        private String jteHeaders;
        private Paginator paginator;
        private String jteResponse;
        private Integer maxConn;
        private Integer idleTimeout;
        private Integer timeoutGetPoolConn;
        private Integer timeoutConnection;
        private Integer timeoutRead;

        private String endpoint;
        private String request;
        private String headers;

        private GenericResponse gr;

        private Map<String, Object> jteParams;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getStrHttpMethod() {
            return strHttpMethod;
        }

        public void setStrHttpMethod(String strHttpMethod) {
            this.strHttpMethod = strHttpMethod;
        }

        public String getJteRequest() {
            return jteRequest;
        }

        public void setJteRequest(String request) {
            this.jteRequest = request;
        }

        public String getJteHeaders() {
            return jteHeaders;
        }

        public void setJteHeaders(String jteHeaders) {
            this.jteHeaders = jteHeaders;
        }

        public String getJteResponse() {
            return jteResponse;
        }

        public void setJteResponse(String response) {
            this.jteResponse = response;
        }

        public Integer getMaxConn() {
            return maxConn;
        }

        public void setMaxConn(Integer maxConn) {
            this.maxConn = maxConn;
        }

        public Integer getIdleTimeout() {
            return idleTimeout;
        }

        public void setIdleTimeout(Integer idleTimeout) {
            this.idleTimeout = idleTimeout;
        }

        public Integer getTimeoutGetPoolConn() {
            return timeoutGetPoolConn;
        }

        public void setTimeoutGetPoolConn(Integer timeoutGetPoolConn) {
            this.timeoutGetPoolConn = timeoutGetPoolConn;
        }

        public Integer getTimeoutConnection() {
            return timeoutConnection;
        }

        public void setTimeoutConnection(Integer timeoutConnection) {
            this.timeoutConnection = timeoutConnection;
        }

        public Integer getTimeoutRead() {
            return timeoutRead;
        }

        public void setTimeoutRead(Integer timeoutRead) {
            this.timeoutRead = timeoutRead;
        }

        public Paginator getPaginator() {
            return paginator;
        }

        public void setPaginator(Paginator paginator) {
            this.paginator = paginator;
        }

        public HttpMethod getHttpMethod() {
            return HttpMethod.valueOf(this.strHttpMethod);
        }

        public String getJteEndpoint() {
            return jteEndpoint;
        }

        public void setJteEndpoint(String endpoint) {
            this.jteEndpoint = endpoint;
        }

        public Map<String, Object> getJteParams() {
            return jteParams;
        }

        public void setJteParams(Map<String, Object> jteParams) {
            this.jteParams = jteParams;
        }

        public String getEndpoint() {
            return endpoint;
        }

        public void setEndpoint(String endpoint) {
            this.endpoint = endpoint;
        }

        public String getRequest() {
            return request;
        }

        public void setRequest(String request) {
            this.request = request;
        }

        public String getHeaders() {
            return headers;
        }

        public void setHeaders(String headers) {
            this.headers = headers;
        }

        public GenericResponse getGr() {
            return gr;
        }

        public void setGr(GenericResponse gr) {
            this.gr = gr;
        }

    }

    public static class Paginator implements Serializable {

        /**
         * 
         */
        private static final long serialVersionUID = 8079796824024586375L;

        private Integer pageRows;
        private Integer startPage;
        private Integer endPage;
        private Integer currentPage;

        public Integer getPageRows() {
            return pageRows;
        }

        public void setPageRows(Integer pageRows) {
            this.pageRows = pageRows;
        }

        public Integer getStartPage() {
            return startPage;
        }

        public void setStartPage(Integer startPage) {
            this.startPage = startPage;
        }

        public Integer getEndPage() {
            return endPage;
        }

        public void setEndPage(Integer endPage) {
            this.endPage = endPage;
        }

        public Integer getCurrentPage() {
            return currentPage;
        }

        public void setCurrentPage(Integer currentPage) {
            this.currentPage = currentPage;
        }
        
        public Integer getOffset() {
            return this.currentPage -1  * this.pageRows; 
        }
        
        public void nextPage() {
            this.currentPage = this.currentPage + 1;  
        }
        
        public void previusPage() {
            this.currentPage = this.currentPage - 1;  
        }

    }

    public class GenericResponse implements Serializable {

        /**
         * 
         */
        private static final long serialVersionUID = 2371453990720214501L;

        private boolean ok;
        private boolean hasMoreData;
        private String messageResponse;
        private JsonWrapper data;
        private Date responseDate;

        public boolean isOk() {
            return ok;
        }

        public void setOk(boolean ok) {
            this.ok = ok;
        }

        public boolean getHasMoreData() {
            return hasMoreData;
        }

        public void setHasMoreData(boolean hasMoreData) {
            this.hasMoreData = hasMoreData;
        }

        public String getMessageResponse() {
            return messageResponse;
        }

        public void setMessageResponse(String messageResponse) {
            this.messageResponse = messageResponse;
        }

        public JsonWrapper getData() {
            return data;
        }

        public void setData(JsonWrapper data) {
            this.data = data;
        }

        public Date getResponseDate() {
            return responseDate;
        }

        public void setResponseDate(Date responseDate) {
            this.responseDate = responseDate;
        }
    }
}
