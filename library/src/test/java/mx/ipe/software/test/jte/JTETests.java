package mx.ipe.software.test.jte;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import mx.ipe.software.jte.service.JTEService;

@ExtendWith(MockitoExtension.class)
public class JTETests {

    @InjectMocks
    private JTEService jteService;

    @Test
    public void testRender() {
        String jteTemplateContent = """
                @param String nombre
                Mi nombre es: ${nombre}
                """;
        String jteTemplName = "testRender";
        Map<String, Object> params = new HashMap<>();

        params.put("nombre", "Ivan");
        String jsonResult = jteService.render(jteTemplName, jteTemplateContent, params);
        // Checks render functionality
        assertEquals("Mi nombre es: Ivan\n", jsonResult);

    }

    @Test
    public void testRenderCache() {
        String jteTemplateContent = """
                @param String nombre
                Mi nombre es: ${nombre}
                """;
        String jteTemplName = "testRenderCache";

        Map<String, Object> params = new HashMap<>();
        Date ds = new Date();
        params.put("nombre", "Juan");
        String jsonResult = jteService.render(jteTemplName, jteTemplateContent, params);
        // Checks render functionality
        assertEquals("Mi nombre es: Juan\n", jsonResult);
        // Checks how long the process took, if the template is new,
        // it has to be compiled and it takes more time
        assertTrue((new Date().getTime() - ds.getTime()) > 15);

        ds = new Date();
        params.put("nombre", "Pedro");
        jsonResult = jteService.render(jteTemplName, jteTemplateContent, params);
        assertEquals("Mi nombre es: Pedro\n", jsonResult);
        // Checks how long the process took, if the template is not new,
        // it has to be more faster
        assertTrue((new Date().getTime() - ds.getTime()) < 15);

        jteTemplateContent = """
                @param String nombre
                Hola mundo, mi nombre es ${nombre} y esta es una prueba para
                ver que la cache se refresca
                """;

        ds = new Date();
        params.put("nombre", "Hugo");
        jsonResult = jteService.render(jteTemplName, jteTemplateContent, params);
        assertEquals("""
                Hola mundo, mi nombre es Hugo y esta es una prueba para
                ver que la cache se refresca
                """, jsonResult);
        assertTrue((new Date().getTime() - ds.getTime()) > 15);

        ds = new Date();
        params.put("nombre", "Paco");
        jsonResult = jteService.render(jteTemplName, jteTemplateContent, params);
        assertEquals("""
                Hola mundo, mi nombre es Paco y esta es una prueba para
                ver que la cache se refresca
                """, jsonResult);
        assertTrue((new Date().getTime() - ds.getTime()) < 15);
    }

    @Test
    public void testRenderInteger() {
        String jteTemplateContent = """
                @param String nombre
                @param Integer edad
                Hola soy ${nombre} tengo: ${edad}
                """;
        String jteTemplName = "testRenderInteger";

        Map<String, Object> params = new HashMap<>();
        params.put("nombre", "Ivan");
        params.put("edad", 32);
        String jsonResult = jteService.render(jteTemplName, jteTemplateContent, params);
        // Checks render functionality
        assertEquals("Hola soy Ivan tengo: 32\n", jsonResult);
    }

    @Test
    public void testRenderMap() {
        String jteTemplateContent = """
                @import java.util.Map
                @param Map<String, Object> persona
                Hola soy ${String.valueOf(persona.get("nombre"))} tengo: ${String.valueOf(persona.get("edad"))}
                """;
        String jteTemplName = "testRenderMap";

        Map<String, Object> params = new HashMap<>();
        Map<String, Object> persona = new HashMap<>();
        params.put("persona", persona);

        persona.put("nombre", "Ivan");
        persona.put("edad", 32);
        String jsonResult = jteService.render(jteTemplName, jteTemplateContent, params);
        // Checks render functionality
        assertEquals("Hola soy Ivan tengo: 32\n", jsonResult);
    }

}
