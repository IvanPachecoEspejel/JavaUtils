package mx.ipe.software.params.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import mx.ipe.software.params.dao.ParamsDao;
import mx.ipe.software.utils.Constants;
import mx.ipe.software.utils.ExpiringMap;
import mx.ipe.software.utils.ExpiringMap.ExpiringValue;

import jakarta.annotation.PostConstruct;

/**
 * This class store database configuration and it is updated when the database
 * notify any changes
 * @author Ivan Pacheco Espejel
 */
@Component
@Scope(value = ConfigurableBeanFactory.SCOPE_SINGLETON)
public class ParamsService implements Constants {

    private static final Logger logger = LoggerFactory.getLogger(ParamsService.class);

    public static ParamsService INSTANCE;

    @Autowired
    private ParamsDao paramsDao;

    private ExpiringMap<String, String> values;
    private List<Long> refreshPetitions;
    private List<Thread> refreshThread; 

    @PostConstruct
    private void initialize() {
        refreshPetitions = new ArrayList<>();
        refreshThread = new ArrayList<>();
        values = paramsDao.getAll();
        INSTANCE = this;
        logger.debug("Parameters cached: " + values.size());
    }
    
    public static ParamsService getInstance() {
        return INSTANCE;
    }

    public Boolean contains(String key) {
        return this.values != null && this.values.containsKey(key);
    }

    public String get(String key) {
        if(this.contains(key)) {
            return this.values.getValue(key);
        }
        return "";
    }

    public String get(String key, String dafaultValue) {
        return values.computeIfAbsent(key, k -> {
            logger.warn("The parameter " + key + " was not found, using default value : " + dafaultValue);
            this.persistsMissingParam(k,  dafaultValue);
            return new ExpiringValue<String>(dafaultValue, PARAMS_DEFAULT_EXPIRE_PARAM);
        }).getValue();
    }

    public Integer getAsInt(String key, Integer defaultValue) {
        try {
            String intValue = this.values.computeIfAbsent(key, k -> {
                logger.warn("The parameter " + key + " not exists using default value: " + defaultValue);
                this.persistsMissingParam(key,  defaultValue);
                return new ExpiringValue<String>(String.valueOf(defaultValue), PARAMS_DEFAULT_EXPIRE_PARAM);
            }).getValue();
            
            return Integer.parseInt(intValue);
        }catch(Exception e) {
            logger.warn("The parameter " + key + " is invalid: " + ExceptionUtils.getRootCauseMessage(e));
        }
        return defaultValue;
    }

    public List<String> getAsList(String key, String separator){
        if(this.contains(key)) {
            return  Arrays.asList(this.values.getValue(key).split(separator));
        }
        logger.warn("The parameter " + key + " was not found, using default value : empty list");
        return new ArrayList<String>();
    }

    public void put(String key, String value) {
        this.values.putValue(key, value);
    }

    public void put(String key, String value, Long expireSeconds) {
        this.values.putValue(key, value, expireSeconds);
    }

    public void remove(String key) {
        if(this.contains(key)) {
            this.values.remove(key);
        }
    }

    private void persistsMissingParam(String key, Object value) {

        if(value == null) {
            value = "";
        }

        try {
            logger.info("Persisting value : " + key + " <-> " + value);
            paramsDao.create(key, String.valueOf(value));
        }catch(Exception e) {
            logger.error("Error persisting param " + key + " : " + value + ", -> ", e);
        }
    }

    public void refreshParam(String paramName, String paramValue) {
        this.put(paramName, paramValue);
    }

    public Thread refresh() {
        synchronized (refreshPetitions) {

            refreshPetitions.add(new Date().getTime());
            synchronized (refreshThread) {

                if(refreshThread.size() == 0) {
                    refreshThread.add(new Thread(refreshJob(null), PARAMS_JOB_NAME));
                    refreshThread.get(0).start();
                }
            }
        }
        return refreshThread.get(0);
    }

    public Runnable refreshJob(final Long waitToRefresh) {
        return () -> {

            Long atomicWaitToRefresh = this.getAsInt(PARAM_REFRESH_WAIT_FOR_NEW_EVENT, PARAM_WAIT_FOR_NEW_EVENT_REFRESH_DEFAULT) * 1L;;
            if(waitToRefresh != null) {
                atomicWaitToRefresh = waitToRefresh;
            }

            try {

                TimeUnit.MILLISECONDS.sleep(atomicWaitToRefresh);
                synchronized (refreshPetitions) {
                    Long currentTime = new Date().getTime();

                    synchronized (refreshThread) {

                        if(currentTime - refreshPetitions.get(refreshPetitions.size()-1) > atomicWaitToRefresh) {

                            values = paramsDao.getAll();
                            refreshPetitions = new ArrayList<>();
                            refreshThread = new ArrayList<>();

                            logger.debug("Refresh cache applied OK: " + values.size());

                        }else {

                            refreshThread.set(0, new Thread(refreshJob(atomicWaitToRefresh - (currentTime - refreshPetitions.get(refreshPetitions.size()-1))), PARAMS_JOB_NAME));
                            refreshThread.get(0).start();

                        }
                    }
                }
            } catch (InterruptedException e) {
                logger.error("Error refreshing properties cache : " + ExceptionUtils.getRootCauseMessage(e) ,e);
            }
        };
    }

}
