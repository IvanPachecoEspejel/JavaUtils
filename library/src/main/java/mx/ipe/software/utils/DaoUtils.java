package mx.ipe.software.utils;

import java.io.Serializable;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.JsonObject;
import mx.ipe.software.exception.SQLPersistingTemplateException;
import mx.ipe.software.params.service.ParamsService;

/**
 * This class is a utility to persists complex data in the database
 * 
 * @author Ivan Pacheco Espejel
 */
@Component
public class DaoUtils implements Constants {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ParamsService params;
    
    @Transactional(noRollbackFor = PersistingTemplateException.class)
    public int savePersistingTemplate(String jsonPt, String jsonData) throws SQLPersistingTemplateException{
        PersistingTemplate pt = JsonUtils.fromJson(jsonPt, PersistingTemplate.class);
        return savePersistingTemplate(pt, jsonData);
    }
    
    @Transactional(noRollbackFor = PersistingTemplateException.class)
    public int savePersistingTemplate(PersistingTemplate pt, String jsonData) throws  SQLPersistingTemplateException {
        return doTasks(pt.getTasks(), jsonData);
    }
    
    @Transactional(noRollbackFor = PersistingTemplateException.class)
    public int doTasks(List<Task> tasks, String jsonData) throws  SQLPersistingTemplateException{
        Integer rowsAffected = 0;
        for(Task t : tasks) {
            rowsAffected += doTask(t, jsonData);
        }
        return rowsAffected;
    }

    @Transactional(noRollbackFor = SQLPersistingTemplateException.class)
    public int doTask(Task task, String jsonData) throws SQLPersistingTemplateException{
        Integer rowsAffected = 0;

        List<Object> items = new ArrayList<>();

        Object item_s = JsonUtils.searchPath(jsonData, task.getJpItem_s());
        if (item_s instanceof Map) {
            items.add(item_s);
        } else {
            items.addAll((List<?>) item_s);
        }
        
        Map<String, Object> statementData = new HashMap<>();
        statementData.put(params.get(PARAM_HC_PERSISTS_PARENT_KEY, PARAM_HC_PERSISTS_PARENT_KEY_DEFAULT), JsonUtils.fromJson(jsonData, JsonObject.class));
        
        String sqlStatement = getSqlStatement(task.getSqlStatement());
        
        List<List<Object>> batch = new ArrayList<List<Object>>();

        for (Object item : items) {
            
            statementData.put(params.get(PARAM_HC_PERSISTS_ITEM_KEY, PARAM_HC_PERSISTS_ITEM_KEY_DEFAULT), item);
            
            List<Object> sqlStatementParams = getSqlStatementParameters(statementData, task.getSqlStatement());
            
            if(batch.size() == 0) {
                rowsAffected += executeStatement(sqlStatement, sqlStatementParams);
            }else {
                batch.add(sqlStatementParams);
                
                if(batch.size() > 0 && batch.size()%task.getBatchSize() == 0) {
                    executeBatchStatements(sqlStatement, batch);
                    batch = new ArrayList<List<Object>>();
                }
            }
            
        }
        
        if(batch.size() > 0) {
            executeBatchStatements(sqlStatement, batch);
            batch = new ArrayList<List<Object>>();
        }
        
        for (Object item : items) {
            if (task.getSubTasks() != null) {
                rowsAffected += doTasks(task.getSubTasks(), JsonUtils.toJson(item));
            }
        }

        return rowsAffected;
    }
    
    @Transactional(noRollbackFor = SQLPersistingTemplateException.class)
    public List<Map<String, Object>> queryForList(final String sqlStatement, final String jsonData) throws SQLPersistingTemplateException {
        
        String sql = getSqlStatement(sqlStatement);
        List<Object> sqlStatementParams = getSqlStatementParameters(jsonData, sqlStatement);
        
        return this.jdbcTemplate.queryForList(sql, sqlStatementParams);
        
    }

    @Transactional(noRollbackFor = SQLPersistingTemplateException.class)
    public Integer executeStatement(final String sqlStatement, final List<Object> params) throws SQLPersistingTemplateException{
        try {
            return this.jdbcTemplate.execute(sqlStatement, new CallableStatementCallback<Integer>() {
                @Override
                public Integer doInCallableStatement(CallableStatement cstmt) throws SQLException, DataAccessException {

                    for (int idxParam = 0; idxParam < params.size(); idxParam++) {
                        cstmt.setObject(idxParam + 1, params.get(idxParam));
                    }

                    cstmt.execute();

                    return 1;
                }
            });
        }catch(Exception e) {
            throw new SQLPersistingTemplateException("Error persising data " + JsonUtils.toJson(params) + " using sql statement: " + sqlStatement,e);
        }
    }
    
    @Transactional(noRollbackFor = SQLPersistingTemplateException.class)
    public int[][] executeBatchStatements(final String sqlStatement, List<List<Object>> batchPrams) throws SQLPersistingTemplateException{
        try {
        int[][] res = this.jdbcTemplate.batchUpdate(
                sqlStatement, 
                batchPrams, 
                batchPrams.size(), 
                (PreparedStatement ps, List<Object> params) -> {
                    for (int idxParam = 0; idxParam < params.size(); idxParam++) {
                        ps.setObject(idxParam + 1, params.get(idxParam));
                    }
                }); 
        return res;
        }catch(Exception e) {
            throw new SQLPersistingTemplateException("Error persising batch data using sql statement: " + sqlStatement + ", params : " + JsonUtils.toJson(batchPrams), e);
        }
    }
    
    private List<Object> getSqlStatementParameters(Object item, String sqlStatement) {
        return getSqlStatementParameters(JsonUtils.toJson(item), sqlStatement);
    }

    private List<Object> getSqlStatementParameters(String jsonItem, String query) {

        List<Object> valorParametros = new ArrayList<>();

        Pattern pattern = Pattern
                .compile(params.get(PARAM_HC_REGEX_SQL_VARIABLE, PARAM_HC_REGEX_SQL_VARIABLE_DEFAULT));
        Matcher matcher = pattern.matcher(query);

        while (matcher.find()) {
            Object value = JsonUtils.searchPath(jsonItem, "$." + matcher.group(3));
            valorParametros.add(value);
        }

        return valorParametros;

    }

    private String getSqlStatement(String query) {

        return query.replaceAll(
                params.get(PARAM_HC_REGEX_SQL_VARIABLE, PARAM_HC_REGEX_SQL_VARIABLE_DEFAULT), "$1?");

    }

    public static class PersistingTemplate implements Serializable {

        /**
         * 
         */
        private static final long serialVersionUID = -7519117375457311569L;

        private List<Task> tasks;

        public List<Task> getTasks() {
            return tasks;
        }

        public void setTasks(List<Task> tasks) {
            this.tasks = tasks;
        }
    }

    public static class Task implements Serializable {

        /**
         * 
         */
        private static final long serialVersionUID = 618756955105144286L;

        private String jpItem_s;
        private String jpItemKey;
        private String sqlStatement;
        private String varName;
        private Integer batchSize;
        private List<Task> subTasks;

        public String getJpItem_s() {
            return jpItem_s;
        }

        public void setJpItem_s(String jpItem_s) {
            this.jpItem_s = jpItem_s;
        }

        public String getJpItemKey() {
            return jpItemKey;
        }

        public void setJpItemKey(String jpItemKey) {
            this.jpItemKey = jpItemKey;
        }

        public String getSqlStatement() {
            return sqlStatement;
        }

        public void setSqlStatement(String sqlStatement) {
            this.sqlStatement = sqlStatement;
        }

        public String getVarName() {
            return varName;
        }

        public void setVarName(String varName) {
            this.varName = varName;
        }

        public Integer getBatchSize() {
            return batchSize;
        }

        public void setBatchSize(Integer batchSize) {
            this.batchSize = batchSize;
        }

        public List<Task> getSubTasks() {
            return subTasks;
        }

        public void setSubTasks(List<Task> subTasks) {
            this.subTasks = subTasks;
        }

    }
    
    public static class PersistingTemplateException extends Exception{

        /**
         * 
         */
        private static final long serialVersionUID = 4649186956913506373L;
        
        private List<?> batch;
        
        public PersistingTemplateException() {
            super();
        }
        
        public PersistingTemplateException(String message) {
            super(message);
        }
        
        public PersistingTemplateException(String message, List<?> batch) {
            super(message);
            this.batch = batch;
        }

        public List<?> getBatch() {
            return batch;
        }

        public void setBatch(List<?> batch) {
            this.batch = batch;
        }
        
    }

}
