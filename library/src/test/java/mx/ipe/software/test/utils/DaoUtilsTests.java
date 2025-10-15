package mx.ipe.software.test.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import mx.ipe.software.test.TestApplication;
import mx.ipe.software.utils.DaoUtils;

@SpringBootTest(classes = TestApplication.class)
public class DaoUtilsTests {
    
    @Autowired
    private DaoUtils daoUtils;
    
    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.auto-commit", () -> "true");
        registry.add("spring.datasource.url", () -> "jdbc:postgresql://172.18.192.117:5432/conlogq?currentSchema=CON_LOG");
        registry.add("spring.datasource.username", () -> "APL_CONLOG");
        registry.add("spring.datasource.password", () -> "491$c0nl06zS");
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
    }
    
    @Test
    public void testSavePersistingTemplate() {
        String jsonToPersists = """
                {
                    "planes" :[
                        {
                            "plan_id" : "1",
                            "conductor" : "mcqueen",
                            "fecha" : "2025/09/25",
                            "routes" : [
                                {
                                    "route_id" : "r11",
                                    "zona" : "z1",
                                    "visits" : [
                                        {
                                            "visit_id" : "v111",
                                            "client" : "Ivan Pacheco Espejel",
                                            "telefono" : "5555555555",
                                            "calle" : "Joyas"
                                        },
                                        {
                                            "visit_id" : "v112",
                                            "client" : "Ronaldo",
                                            "telefono" : "5555555555",
                                            "calle" : "Brazil"
                                        }
                                    ]
                                },
                                {
                                    "route_id" : "r12",
                                    "zona" : "z2",
                                    "visits" : [
                                        {
                                            "visit_id" : "v121",
                                            "client" : "Zidane",
                                            "telefono" : "5555555555",
                                            "calle" : "France"
                                        },
                                        {
                                            "visit_id" : "v122",
                                            "client" : "Bufon",
                                            "telefono" : "5555555555",
                                            "calle" : "Italy"
                                        }
                                    ]
                                }
                            ]
                
                        },
                        {
                            "plan_id" : "2",
                            "conductor" : "mate",
                            "fecha" : "2025/09/25",
                            "routes" : [
                                {
                                    "route_id" : "r21",
                                    "zona" : "z1",
                                    "visits" : [
                                        {
                                            "visit_id" : "v211",
                                            "client" : "Hugo",
                                            "telefono" : "5555555555",
                                            "calle" : "Mexico"
                                        },
                                        {
                                            "visit_id" : "v212",
                                            "client" : "Messi",
                                            "telefono" : "5555555555",
                                            "calle" : "Argentina"
                                        }
                                    ]
                                },
                                {
                                    "route_id" : "r2",
                                    "zona" : "z2",
                                    "visits" : [
                                        {
                                            "visit_id" : "v221",
                                            "client" : "Pabel",
                                            "telefono" : "5555555555",
                                            "calle" : "Mexico"
                                        },
                                        {
                                            "visit_id" : "v222",
                                            "client" : "Borgueti",
                                            "telefono" : "5555555555",
                                            "calle" : "Mexico"
                                        }
                                    ]
                                }
                            ]
                
                        }
                    ]
                }
                """;
        
        String persistingTemplate = """
                {
                    "tasks" : [
                        {
                            "jpItem_s" : "$.planes",
                            "sqlStatement" : "insert into \\"CON_LOG\\".b_plan(plan_id, driver, planed_date) values (:v_i.plan_id, :v_i.conductor, :v_i.fecha)",
                            "batchSize" : "100",
                            "subTasks" : 
                            [
                                {
                                    "jpItem_s" : "$.routes",
                                    "sqlStatement" : "insert into \\"CON_LOG\\".b_route(route_id, plan_id, zone) values (:v_i.route_id, :v_p.plan_id, :v_i.zona)",
                                    "batchSize" : "100",
                                    "subTasks" : 
                                    [
                                        {
                                            "jpItem_s" : "$.visits",
                                            "sqlStatement" : "insert into \\"CON_LOG\\".b_visit(visit_id, route_id, client, phone_number, address) values (:v_i.visit_id, :v_p.route_id, :v_i.client, :v_i.telefono, :v_i.calle)",
                                            "batchSize" : "100"
                                        }
                                    ]
                                }
                            ]
                            
                        }
                    ]
                }
                """;
        
        Integer rowsAffected = 0;
        try {
            rowsAffected = daoUtils.savePersistingTemplate(persistingTemplate, jsonToPersists);
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        
        assertEquals(14, rowsAffected);
        
    }

}
