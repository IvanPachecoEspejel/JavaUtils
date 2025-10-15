package mx.ipe.software.test.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jayway.jsonpath.JsonPath;
import mx.ipe.software.utils.JsonUtils;

@ExtendWith(MockitoExtension.class)
public class JsonUtilsTests {
    
    @Test
    public void testSavePersistingTemplate() {
        String json = """
                [
                  {"non_field_errors":["The fields add_on_id, key must make a unique set."]},
                  {"non_field_errors":["The fields add_on_id, key must make a unique set."]}
                ]

                """;
        
        Object sp = JsonPath.read(json, "$[1]");
        Object sp2 = JsonUtils.searchPath(json, "$[0]");
        System.out.println("hola: " +  sp);
        System.out.println("adios: " +  sp2);
        
    }

}
