package mx.ipe.software.test.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import mx.ipe.software.test.TestApplication;
import mx.ipe.software.utils.HttpClient;
import mx.ipe.software.utils.HttpClient.RequestTemplate;

@SpringBootTest(classes = TestApplication.class)
public class HttpClientTests {

    @Autowired
    private HttpClient httpClient;
    
    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.auto-commit", () -> "true");
        registry.add("spring.datasource.url", () -> "jdbc:postgresql://172.18.192.117:5432/conlogq?currentSchema=CON_LOG");
        registry.add("spring.datasource.username", () -> "APL_CONLOG");
        registry.add("spring.datasource.password", () -> "491$c0nl06zS");
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
    }

    @Test
    public void testGet() {
        
        RequestTemplate rt = new RequestTemplate();
        rt.setName("unit_test_req_post");
        rt.setJteHeaders("{\"Content-Type\" : \"application/json\" ,\"Authorization\": \"Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJyb2xlIjoibGl2ZXJwb29sX3Byb2QiLCJleHAiOjE3ODg5MTY2NTAuMH0.ntbTgcf5M-b1hJqTno84DZhnpKQl-mOv2SGYLvd13_o\"}");
        rt.setJteEndpoint("https://api-gateway.simpliroute.com/datamart/v1/visits");
        rt.setStrHttpMethod("GET");
        rt.setRequest("");
        rt.setMaxConn(1);
        rt.setIdleTimeout(5000);
        rt.setTimeoutConnection(3000);
        rt.setTimeoutRead(5000);
        rt.setTimeoutGetPoolConn(1000);
        
        httpClient.doReq(rt, (response) ->{
            assertEquals(HttpStatus.OK, response.getStatusCode());
            return false;
        });
    }
}
