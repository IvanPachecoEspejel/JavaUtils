package mx.ipe.software.params.dao;

import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import mx.ipe.software.utils.ExpiringMap;

@Repository
public class ParamsDaoImpl implements ParamsDao {

    /**
     * 
     */
    private static final long serialVersionUID = 1527339791948136168L;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public ExpiringMap<String, String> getAll() {

        final String qry = "call \"CON_LOG\".\"param_get_all\"(?)";
        return jdbcTemplate.execute(qry, new CallableStatementCallback<ExpiringMap<String, String>>() {
            @Override

            public ExpiringMap<String, String> doInCallableStatement(final CallableStatement cstmt)
                    throws SQLException, DataAccessException {

                cstmt.getConnection().setAutoCommit(false);
                cstmt.registerOutParameter(1, Types.REF_CURSOR);
                cstmt.execute();

                final ResultSet resSet = (ResultSet) cstmt.getObject(1);

                final ExpiringMap<String, String> mapP = new ExpiringMap<String, String>();
                while (resSet.next()) {
                    mapP.putValue(resSet.getString("key"), resSet.getString("value"));
                }

                resSet.close();
                cstmt.close();
                return mapP;
            }
        });
    }

    public Integer create(String key, String value) {

        final String qry = "call \"CON_LOG\".\"param_create\"(?,?,?)";
        return jdbcTemplate.execute(qry, new CallableStatementCallback<Integer>() {
            @Override

            public Integer doInCallableStatement(final CallableStatement cstmt)
                    throws SQLException, DataAccessException {
                
                cstmt.getConnection().setAutoCommit(true);
                
                cstmt.setString(1, key);
                cstmt.setString(2, value);
                cstmt.registerOutParameter(3, Types.INTEGER);
                cstmt.execute();

                return cstmt.getInt(3);
            }
        });
    }

    public Integer delete(String key) {

        final String qry = "call \"CON_LOG\".\"param_delete\"(?,?)";
        return jdbcTemplate.execute(qry, new CallableStatementCallback<Integer>() {
            @Override

            public Integer doInCallableStatement(final CallableStatement cstmt)
                    throws SQLException, DataAccessException {

                cstmt.getConnection().setAutoCommit(true);
                
                cstmt.setString(1, key);
                cstmt.registerOutParameter(2, Types.INTEGER);
                cstmt.execute();

                return cstmt.getInt(2);
            }
        });
    }
	
	

}
