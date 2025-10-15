package mx.ipe.software.utils;

/**
 * Constants and defaults methods for the project 
 */
public interface Constants {

    /**
     * System configuration
     */
    public static final String PARAMS_JOB_NAME = "params-refresh-job";
    public static final String PARAMS_LISTENER_NAME = "params";
    public static final String PARAMS_THREAD_LISTENER_NAME = "params-listener";
    public static final Long PARAMS_DEFAULT_EXPIRE_PARAM = -1L;
    public static final String PARAMS_REFRESH_PARAM_REGEX = "\"(.*)\"<-->\"(.*)\"<-->\"(.*)\"";
    
    public static final String LOGGIG_FILTER_REQUEST_ID_NAME = "REQUEST-ID";

    /**
     * Data base parameters
     */
    public static final String PARAM_REFRESH_WAIT_FOR_NEW_EVENT = "PARAMS_REFRESH_WAIT_FOR_NEW_EVENT";
    public static final Integer PARAM_WAIT_FOR_NEW_EVENT_REFRESH_DEFAULT = 5000;
    
    /**
     * HOOK CLIENT
     */
    
    public static final String PARAM_HC_REGEX_SQL_VARIABLE = "HC_REGEX_STATEMENT_VARIABLE";
    public static final String PARAM_HC_REGEX_SQL_VARIABLE_DEFAULT = "([^\\:])(\\:v_)([^\\s\\{\\}\"\\(\\):,=\\!\\;]+)";

    public static final String PARAM_HC_PERSISTS_PARENT_KEY ="HC_PERSISTS_PARENT_KEY";
    public static final String PARAM_HC_PERSISTS_PARENT_KEY_DEFAULT ="p";

    public static final String PARAM_HC_PERSISTS_ITEM_KEY ="HC_PERSISTS_ITEM_KEY";
    public static final String PARAM_HC_PERSISTS_ITEM_KEY_DEFAULT ="i";
    
    public enum HC_STATUS{
        LISTENING,
        ERR_LISTENING,
        STOPED,
        ERR_STOPING
    }

}
