package mx.ipe.software.exception;

import java.sql.SQLException;

public class SQLPersistingTemplateException extends SQLException{
    
    /**
     * 
     */
    private static final long serialVersionUID = 566774860311428580L;

    public SQLPersistingTemplateException(String  message) {
        super(message);
    }
    
    public SQLPersistingTemplateException(String message, Throwable cause) {
        super(message, cause);
    }
    
    

}
