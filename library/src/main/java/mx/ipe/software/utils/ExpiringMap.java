package mx.ipe.software.utils;

import java.util.concurrent.ConcurrentHashMap;

/**
 * This class is a utility to manages expired values
 * @author Ivan Pacheco Espejel
 */
public class ExpiringMap<K, V> extends ConcurrentHashMap<K, ExpiringMap.ExpiringValue<V>> implements Constants {

    /**
     * 
     */
    private static final long serialVersionUID = 6752775988716434903L;

    public V getValue(Object key) {
        ExpiringValue<V> eV = super.get(key);
        if (eV.isExpired()) {
            super.remove(key);
            return null;
        }
        return eV.getValue();
    }

    public V putValue(K key, V value) {
        ExpiringValue<V> eV = new ExpiringValue<V>(value, PARAMS_DEFAULT_EXPIRE_PARAM);
        super.put(key, eV);
        return value;
    }

    public V putValue(K key, V value, Long ttlInMillis) {
        ExpiringValue<V> eV = new ExpiringValue<V>(value, ttlInMillis);
        super.put(key, eV);
        return value;
    }

    public void removeValue(Object key) {
        super.remove(key);
    }

    public Long getTtl(Object key) {
        ExpiringValue<V> eV = super.get(key);
        if (eV.isExpired()) {
            super.remove(key);
            return 0L;
        }
        return System.currentTimeMillis() - eV.getExpirationTime();
    }

    public static class ExpiringValue<V> {

        private Long expirationTimestamp;
        private V value;

        public ExpiringValue(V value, long ttlInMillis) {
            if (ttlInMillis == -1L) {
                expirationTimestamp = -1L;
            } else {
                this.expirationTimestamp = System.currentTimeMillis() + ttlInMillis;
            }
            this.value = value;
        }

        public boolean isExpired() {
            if (expirationTimestamp == -1L) {
                return false;
            }
            return System.currentTimeMillis() > expirationTimestamp;
        }

        public V getValue() {
            return value;
        }

        public Long getExpirationTime() {
            return this.expirationTimestamp;
        }

    }

}
