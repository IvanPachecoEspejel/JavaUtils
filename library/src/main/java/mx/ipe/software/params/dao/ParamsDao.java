package mx.ipe.software.params.dao;

import java.io.Serializable;

import org.springframework.stereotype.Repository;

import mx.ipe.software.utils.ExpiringMap;

@Repository
public interface ParamsDao extends Serializable{
    
    
    public ExpiringMap<String, String> getAll();
    
    public Integer create(String key, String value);
    
    public Integer delete(String key);

}
