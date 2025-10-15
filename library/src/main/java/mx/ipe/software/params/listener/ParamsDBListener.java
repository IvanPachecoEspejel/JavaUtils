package mx.ipe.software.params.listener;

import java.sql.Connection;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.postgresql.PGConnection;
import org.postgresql.PGNotification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import mx.ipe.software.params.service.ParamsService;
import mx.ipe.software.utils.Constants;

@Repository
public class ParamsDBListener implements Constants {
    
    private static final Logger logger = LoggerFactory.getLogger(ParamsDBListener.class);
    
    @Autowired
    private ParamsService params;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    public Runnable createNotificationHandler() {
        return () -> {
            try {
                jdbcTemplate.execute((Connection c) -> {
                    try {
                        c.createStatement().execute("LISTEN " + PARAMS_LISTENER_NAME);
                        PGConnection pgconn = c.unwrap(PGConnection.class);
                        while(!Thread.currentThread().isInterrupted()) {
                            logger.info("Listening db notifications ...");
                            PGNotification[] nts = pgconn.getNotifications(0);
                            if ( nts == null || nts.length == 0 ) {
                                continue;
                            }
                            for(PGNotification pgn : nts) {
                                logger.info("DB notification : " + pgn.getParameter());
                                Pattern p = Pattern.compile(PARAMS_REFRESH_PARAM_REGEX);
                                Matcher m = p.matcher(pgn.getParameter());
                                if(m.find()) {
                                    if("DELETE".equals(m.group(1))) {
                                        params.remove(m.group(2));
                                    }else {
                                        params.put(m.group(2), m.group(3));
                                    }
                                }
                            }
                        }
                    }catch(Exception e) {
                        logger.error("Error listening params from database : " + ExceptionUtils.getRootCauseMessage(e), e);
                    }
                    return 0;
                });
            }catch(Exception e) {
                logger.error("Error listening params from database wrapper : " + ExceptionUtils.getRootCauseMessage(e));
            }
        };
    }

}
