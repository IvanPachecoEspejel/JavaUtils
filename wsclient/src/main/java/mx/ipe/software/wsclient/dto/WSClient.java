package mx.ipe.software.wsclient.dto;

import java.io.Serializable;
import java.util.Date;

import mx.ipe.software.utils.DaoUtils.PersistingTemplate;
import mx.ipe.software.utils.HttpClient.RequestTemplate;

public class WSClient implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 7566792867574924754L;

    private String name;
    private Date creationDate;

    private PersistingTemplate persistingTemplate;
    private RequestTemplate requestTemplate;
    private String sqlStatementInputData;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
    }

    public PersistingTemplate getPersistingTemplate() {
        return persistingTemplate;
    }

    public void setPersistingTemplate(PersistingTemplate persistingTemplate) {
        this.persistingTemplate = persistingTemplate;
    }

    public RequestTemplate getRequestTemplate() {
        return requestTemplate;
    }

    public void setRequestTemplate(RequestTemplate requestTemplate) {
        this.requestTemplate = requestTemplate;
    }

    public String getSqlStatementInputData() {
        return sqlStatementInputData;
    }

    public void setSqlStatementInputData(String sqlStatementInputData) {
        this.sqlStatementInputData = sqlStatementInputData;
    }

}
