package mx.ipe.software.wsclient.dao;

import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import mx.ipe.software.exception.SQLConfigurationException;
import mx.ipe.software.utils.DaoUtils.PersistingTemplate;
import mx.ipe.software.utils.HttpClient.RequestTemplate;
import mx.ipe.software.utils.JsonUtils;
import mx.ipe.software.wsclient.dto.WSClient;

@Repository
public class WSClientDao {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    public WSClient getWsClient(String name) throws Exception {
        try {
            return this.jdbcTemplate.execute("call \"CON_LOG\".wsclient_get(?,?)",
                    new CallableStatementCallback<WSClient>() {

                        @Override
                        public WSClient doInCallableStatement(CallableStatement cs)
                                throws SQLException, DataAccessException {

                            cs.getConnection().setAutoCommit(false);

                            cs.setString(1, name);
                            cs.registerOutParameter(2, Types.REF_CURSOR);
                            cs.execute();

                            final ResultSet rs = (ResultSet) cs.getObject(2);

                            WSClient hc = null;

                            if (rs.next()) {
                                try {

                                    hc = new WSClient();
                                    hc.setName(rs.getString("name"));
                                    
                                    hc.setSqlStatementInputData(rs.getString("sql_statement_input_data"));
                                    hc.setRequestTemplate(JsonUtils.fromJson(rs.getString("request_template"), RequestTemplate.class));
                                    hc.setPersistingTemplate(JsonUtils.fromJson(rs.getString("persisting_template"), PersistingTemplate.class));

                                } catch (Exception e) {
                                    throw new SQLConfigurationException("Error reading hook client configuration : " + name, e);
                                }
                            }

                            rs.close();
                            cs.close();
                            return hc;
                        }
                    });
        } catch (Exception e) {
            throw new Exception("Error reading web hook client from DB: " + ExceptionUtils.getRootCauseMessage(e));
        }
    }
    
    public Integer createError(String wsClientName, String request, String response, String error) {

        final String qry = "call \"CON_LOG\".wsclient_create_error(?,?,?,?,?)";
        return jdbcTemplate.execute(qry, new CallableStatementCallback<Integer>() {
            @Override

            public Integer doInCallableStatement(final CallableStatement cstmt)
                    throws SQLException, DataAccessException {

                
                cstmt.setString(1, wsClientName);
                cstmt.setString(2, request);
                cstmt.setString(3, response);
                cstmt.setString(4, error);
                cstmt.registerOutParameter(5, Types.INTEGER);
                cstmt.execute();

                return cstmt.getInt(5);
            }
        });
    }

}
