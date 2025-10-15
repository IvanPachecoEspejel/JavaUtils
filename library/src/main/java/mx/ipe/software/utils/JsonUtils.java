package mx.ipe.software.utils;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.ToNumberPolicy;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import com.jayway.jsonpath.Configuration;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.PathNotFoundException;

/**
 * This class is a utility to manages JSON
 * 
 * @author Ivan Pacheco Espejel
 */
public class JsonUtils {

    private static final Logger logger = LoggerFactory.getLogger(JsonUtils.class);

    public static JsonUtils INSTANCE;

    private static final Gson gson;

    private static final Configuration CONFIG = Configuration.defaultConfiguration();

    static {
        GsonBuilder gb = new GsonBuilder();
        gb.registerTypeAdapter(Date.class, new JsonDeserializer<Date>() {
            public Date deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                    throws JsonParseException {
                return new Date(json.getAsJsonPrimitive().getAsLong());
            }
        });
        gb.registerTypeAdapter(Long.class, new TypeAdapter<Long>() {

            @Override
            public void write(JsonWriter out, Long value) throws IOException {
                if (value == null) {
                    out.nullValue();
                } else {
                    out.value(value);
                }
            }

            @Override
            public Long read(JsonReader in) throws IOException {
                JsonToken token = in.peek();
                if (token == JsonToken.NULL) {
                    in.nextNull();
                    return 0l;
                }
                if (token == JsonToken.NUMBER) {
                    return in.nextLong();
                }
                if (token == JsonToken.STRING) {

                    String value = in.nextString();
                    try {
                        return Long.parseLong(value);
                    } catch (NumberFormatException e) {
                        logger.debug("Reading Long | This value is not a valid long ! We will try to cast from date: "
                                + value);
                    }
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssX");
                    try {
                        Date date = sdf.parse(value);
                        return date.getTime();
                    } catch (Exception e) {
                        logger.error("Reading Long | Error casting date to long [" + value + "]: "
                                + ExceptionUtils.getRootCauseMessage(e));
                        throw new IOException("The value : " + value + " not is a valid date or long value.");
                    }
                }
                in.skipValue();
                return 0l;
            }
        });

        gb.setObjectToNumberStrategy(ToNumberPolicy.LONG_OR_DOUBLE);

        gb.setExclusionStrategies(new ExclusionStrategy() {

            @Override
            public boolean shouldSkipField(FieldAttributes f) {
                return f.getDeclaredType() == InputStream.class;
            }

            @Override
            public boolean shouldSkipClass(Class<?> clazz) {

                return false;
            }

        });
        gson = gb.create();
    }

    public static <T> T searchPath(Object jsonObject, String jsonPath) {
        T value = null;
        
        if(jsonObject == null) {
            return null;
        }
        
        try {
            value = JsonPath.using(CONFIG).parse(String.valueOf(jsonObject)).read(jsonPath);
        } catch (PathNotFoundException pnfe) {
            return null;
        } catch (Exception e) {
            logger.error("Error searching path: " + ExceptionUtils.getRootCauseMessage(e), e);
            return null;
        }
        return value;
    }

    public static String toJson(Object obj) {

        return gson.toJson(obj);

    }

    public static Boolean isJson(Object obj) {
        try {
            JsonParser.parseString(String.valueOf(obj));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static <T> T fromJson(String json, Class<T> classOfT) {

        if (StringUtils.isEmpty(json)) {
            return null;
        }

        return gson.fromJson(json, classOfT);
    }

    public static <T> T fromJson(String json, TypeToken<T> typeOfT) {

        if (StringUtils.isEmpty(json)) {
            return null;
        }

        return gson.fromJson(json, typeOfT);

    }

    public static <T> T fromJson(String json, Type typeOfT) {

        if (StringUtils.isEmpty(json)) {
            return null;
        }

        return gson.fromJson(json, typeOfT);
    }

    public static String mergeJsonObj(Object obj1, Object obj2) {

        String j1 = JsonUtils.toJson(obj1);
        String j2 = JsonUtils.toJson(obj2);
        return mergeJsonsObj(j1, j2);

    }

    /**
     * Merges two JSON object, overriding the value of the first object with the
     * value of the second object
     * 
     * @param json1
     * @param json2
     * @return the JSON object merged
     */
    public static String mergeJsonsObj(String json1, String json2) {

        JsonObject jo1 = JsonUtils.fromJson(json1, JsonObject.class);
        JsonObject jo2 = JsonUtils.fromJson(json2, JsonObject.class);

        Map<String, JsonElement> map = jo1.asMap();
        map.putAll(jo2.asMap());

        return JsonUtils.toJson(map);

    }

    /**
     * Search the value of the attribute inside the JSON object
     * 
     * @param jsonObject
     * @param field
     * @return value of the field
     */
    public static String getValue(JsonObject jsonObject, String field) {

        try {
            JsonElement je = jsonObject.get(field);
            if (Objects.isNull(je)) {
                return null;
            }
            return je.getAsJsonPrimitive().getAsString();
        } catch (Exception e) {
            logger.error("Error getValue from JSON: " + ExceptionUtils.getRootCauseMessage(e), e);
        }

        return null;

    }

    /**
     * Orders the object's keys alphabetically
     * 
     * @param strJson
     * @return The JSON ordered alphabetically
     */
    public static String normalizeJson(String strJson) {
        JsonElement je = gson.fromJson(strJson, JsonElement.class);
        return gson.toJson(je);
    }

    /**
     * Generates an unique value for the given JSON
     * 
     * @param strJson
     * @return a unique value for the JSON
     */
    public static String getJsonHash(String strJson) {
        String hash = "";
        try {
            // Step 1 : Get hash algorithm
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            // Step 2 : Normalize JSON
            String strJsonNormalized = JsonUtils.normalizeJson(strJson);

            // Step 3 : Generate HASH
            byte[] bh = digest.digest(strJsonNormalized.getBytes(StandardCharsets.UTF_8));

            // Step 4 : Cast HASH to string
            StringBuilder hexString = new StringBuilder(2 * bh.length);
            for (byte b : bh) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            hash = hexString.toString();
        } catch (NoSuchAlgorithmException e) {

            // If the algorithm not exists generate default hash code
            hash = String.valueOf(strJson.hashCode());
        }
        return hash;
    }
}
