package mx.ipe.software.pojo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import mx.ipe.software.utils.JsonUtils;

public class JsonWrapper extends Object{

    private final Object value;
    
    public JsonWrapper(String json) {
        this.value = JsonUtils.searchPath(json, "$");
    }
    
    private JsonWrapper(Object value) {
        this.value = value;
    }
    
    public Boolean contains(String key) {
        if(!isMap()) {
            return false;
        }
        return asMap().containsKey(key);
    }

    public JsonWrapper get(String key) {
        if (isMap()) {
            Map<String, JsonWrapper> map = asMap();
            return map.get(key);
        }
        return new JsonWrapper(null);
    }

    public JsonWrapper get(int index) {
        if (isLst()) {
            List<JsonWrapper> list = asLst();
            if (index >= 0 && index < list.size()) {
                return list.get(index);
            }
        }
        return new JsonWrapper(null);
    }

    public JsonWrapper getByPath(String jsonPathExpression) {
        try {
            Object result = JsonUtils.searchPath(value, jsonPathExpression);
            return new JsonWrapper(result);
        } catch (Exception e) {
            return new JsonWrapper(null);
        }
    }

    public List<JsonWrapper> getAsLst(String key) {
        return get(key).asLst();
    }

    public Map<String, JsonWrapper> getAsMap(String key) {
        return get(key).asMap();
    }

    public String getAsStr(String key) {
        return get(key).asStr();
    }

    public Number getAsNum(String key) {
        return get(key).asNum();
    }

    public Boolean getAsBool(String key) {
        return get(key).asBool();
    }

    public Map<String, JsonWrapper> asMap() {
        if(!isMap()) {
            return null;
        }
        Map<String, JsonWrapper> mapJw = new HashMap<String, JsonWrapper>();
        Map<?, ?> map = (Map<?, ?>) value;
        for(Entry<?,?> attr : map.entrySet()) {
            mapJw.put(String.valueOf(attr.getKey()), new JsonWrapper(attr.getValue()));
        }
        return mapJw;
    }

    public List<JsonWrapper> asLst() {
        if(!isLst()) {
            return null;
        }
        List<?> lst = (List<?>) value ;
        List<JsonWrapper> lstJw = new ArrayList<JsonWrapper>();
        for(Object item : lst) {
            lstJw.add(new JsonWrapper(item));
        }
        return lstJw;
    }

    public String asStr() {
        return isStr() ? (String) value : (value != null ? String.valueOf(value) : null);
    }

    public Number asNum() {
        return isNum() ? (Number) value : null;
    }

    public Boolean asBool() {
        return isBool() ? (Boolean) value : null;
    }

    public boolean isMap() {
        return value instanceof Map;
    }

    public boolean isLst() {
        return value instanceof List;
    }

    public boolean isStr() {
        return value instanceof String;
    }

    public boolean isNum() {
        return value instanceof Number;
    }

    public boolean isBool() {
        return value instanceof Boolean;
    }

    public boolean isNull() {
        return value == null;
    }

    public Object getRawValue() {
        return value;
    }

    @Override
    public String toString() {
        return value == null ? null : String.valueOf(value);
    }

}
