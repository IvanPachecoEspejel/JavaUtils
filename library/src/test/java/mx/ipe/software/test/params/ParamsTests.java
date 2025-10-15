package mx.ipe.software.test.params;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Date;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import mx.ipe.software.params.dao.ParamsDao;
import mx.ipe.software.params.service.ParamsService;
import mx.ipe.software.test.TestApplication;

@SpringBootTest(classes = TestApplication.class)
//@Testcontainers
public class ParamsTests {

//    @Container
//    static PostgreSQLContainer<?> postgres;

    @Autowired
    private ParamsService params;

    @Autowired
    private ParamsDao paramsDao;

    static {
//        try (PostgreSQLContainer<?> postgreSQLContainer = new PostgreSQLContainer<>("postgres:14.19")) {
//            postgres = postgreSQLContainer.withDatabaseName("conlogq").withUsername("APL_4PL")
//                    .withInitScript("init_schema.sql").withPassword("test");
//        }
    }

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.auto-commit", () -> "true");

        // registry.add("spring.datasource.url", postgres::getJdbcUrl);
        // registry.add("spring.datasource.username", postgres::getUsername);
        // registry.add("spring.datasource.password", postgres::getPassword);
        // registry.add("spring.datasource.driver-class-name",
        // postgres::getDriverClassName);

        registry.add("spring.datasource.url",
                () -> "jdbc:postgresql://172.18.168.55:5432/ges4pld_oms?currentSchema=CON_LOG");
        registry.add("spring.datasource.username", () -> "APL_4PL");
        registry.add("spring.datasource.password", () -> "4pL_Liv_2023_##_p0ol");
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
    }

    @Test
    public void testPersistDefaultParam() {
        // Checks that default value is returned
        assertEquals("orginal_value", params.get("params_unit_tests_persist", "orginal_value"));
        // Checks that default value was persisted and the new default value was ignored
        assertEquals("orginal_value", params.get("params_unit_tests_persist", "value_changed"));
        // Clean tests
        paramsDao.delete("params_unit_tests_persist");
    }

    @Test
    public void testDeleteParam() {
        // Checks that default value is returned
        assertEquals("orginal_value", params.get("params_unit_tests", "orginal_value"));
        // Checks that default value was persisted and the new default value was ignored
        assertEquals("orginal_value", params.get("params_unit_tests", "value_changed"));
        // Deletes param
        paramsDao.delete("params_unit_tests");
        Long currentTime = new Date().getTime();
        try {
            while (new Date().getTime() - currentTime < 5000) {
                if (params.contains("params_unit_test_refresh")) {
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        // Checks that the param was deleted and updated in cache
        assertEquals(params.get("params_unit_tests"), "");
    }

    @Test
    public void testRefreshParams() {
        paramsDao.create("params_unit_test_refresh", "ok");
        Long currentTime = new Date().getTime();
        try {
            while (new Date().getTime() - currentTime < 5000) {
                if (params.contains("params_unit_test_refresh")) {
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        // Checks that the param was loaded in cache
        assertEquals("ok", params.get("params_unit_test_refresh"));
        paramsDao.delete("params_unit_test_refresh");
    }

}
