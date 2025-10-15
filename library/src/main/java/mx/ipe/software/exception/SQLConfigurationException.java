package mx.ipe.software.exception;

import java.sql.SQLException;

public class SQLConfigurationException extends SQLException{

    /**
     * 
     */
    private static final long serialVersionUID = 6759722101094918603L;
    
    public SQLConfigurationException(String  message) {
        super(message);
    }
    
    public SQLConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    

}
