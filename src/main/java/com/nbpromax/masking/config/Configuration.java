package com.nbpromax.masking.config;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONReader;
import com.alibaba.fastjson2.JSONWriter;
import com.nbpromax.masking.exception.MaskingException;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.CharUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.*;
import java.util.*;

/**
 * Configuration provides multi-level JSON configuration information lossless storage
 * <p>
 * Sample code:
 * <p>
 * Get job configuration information
 * Configuration configuration = Configuration.from(new File("Config.json"));
 * String jobContainerClass = configuration.getString("core.container.job.class");
 * <p>
 * Set multi-level List
 * configuration.set("job.reader.parameter.jdbcUrl", Arrays.asList(new String[] {"jdbc", "jdbc"}));
 * <p>
 * Merge Configuration:
 * configuration.merge(another);
 * <p>
 * Configuration has two good implementation methods:
 * 1. Flatten all keys in the JSON configuration and use a.b.c cascade method as the Map key,
 * internally using a Map to save information
 * 2. Directly use a structured tree structure to save JSON objects
 * <p>
 * Currently using the second implementation method. Problems with using the first method:
 * 1. Difficult to insert new objects. For example, a.b.c="bazhen", if you need to insert a="bazhen",
 * all types under the first layer of the root directory must be discarded and "bazhen" used as value.
 * The first method uses strings to represent keys, making it difficult to handle this kind of problem.
 * 2. Returning tree structure. For example, a.b.c.d = "bazhen". If returning all elements under "a",
 * it's actually a Map that needs to be merged.
 * 3. Outputting JSON. Converting the above object to JSON requires converting the multi-level keys of the Map
 * to a tree structure and outputting it as JSON.
 */
public class Configuration {

    /**
     * For encrypted keyPath, need to record it
     * This is for distributed scenarios where the value is encrypted and thrown to DataXServer
     */
    private Set<String> secretKeyPathSet =
            new HashSet<String>();

    private Object root = null;

    private Configuration(final String json) {
        try {
            this.root = JSON.parse(json, JSONReader.Feature.AllowUnQuotedFieldNames);
        } catch (Exception e) {
            throw MaskingException.of(String.format("Configuration error. The configuration information you provided is not in valid JSON format: %s. Please provide configuration information in standard json format.", e.getMessage()));
        }
    }

    /**
     * Initialize blank Configuration
     */
    public static Configuration newDefault() {
        return Configuration.from("{}");
    }

    /**
     * Load Configuration from JSON string
     */
    public static Configuration from(String json) {
//        json = StrUtil.replaceVariable(json);
        checkJSON(json);

        try {
            return new Configuration(json);
        } catch (Exception e) {
            throw MaskingException.of(
                    e);
        }

    }

    /**
     * Load Configuration from File including json
     */
    public static Configuration from(File file) {
        try {
            return Configuration.from(IOUtils
                    .toString(new FileInputStream(file)));
        } catch (FileNotFoundException e) {
            throw MaskingException.of(
                    String.format("Configuration error. The configuration file [%s] you provided does not exist. Please check your configuration file.", file.getAbsolutePath()));
        } catch (IOException e) {
            throw MaskingException.of(
                    String.format("Configuration error. Failed to read the configuration file [%s] you provided. Error: %s. Please check the permissions of your configuration file.",
                            file.getAbsolutePath(), e));
        }
    }

    /**
     * Load Configuration from InputStream including json
     */
    public static Configuration from(InputStream is) {
        try {
            return Configuration.from(IOUtils.toString(is));
        } catch (IOException e) {
            throw MaskingException.of(
                    String.format("Please check your configuration file. Failed to read the configuration file you provided. Error: %s. Please check the permissions of your configuration file.", e));
        }
    }

    /**
     * Load Configuration from Map object
     */
    public static Configuration from(final Map<String, Object> object) {
        return Configuration.from(Configuration.toJSONString(object));
    }

    /**
     * Load Configuration from List object
     */
    public static Configuration from(final List<Object> object) {
        return Configuration.from(Configuration.toJSONString(object));
    }

    private static void checkJSON(final String json) {
        if (StringUtils.isBlank(json)) {
            throw MaskingException.of(
                    "Configuration error. The configuration information you provided is not in valid JSON format. JSON cannot be blank. Please provide configuration information in standard json format.");
        }
    }

    private static String toJSONString(final Object object) {
        return JSON.toJSONString(object);
    }

    public String getNecessaryValue(String key) {
        String value = this.getString(key, null);
        if (StringUtils.isBlank(value)) {
            throw MaskingException.of(
                    String.format("Your configuration file is incorrect. [%s] is a required parameter and cannot be empty or blank.", key));
        }

        return value;
    }

    public String getUnnecessaryValue(String key, String defaultValue) {
        String value = this.getString(key, defaultValue);
        if (StringUtils.isBlank(value)) {
            value = defaultValue;
        }
        return value;
    }

    public Boolean getNecessaryBool(String key) {
        Boolean value = this.getBool(key);
        if (value == null) {
            throw MaskingException.of(
                    String.format("Your configuration file is incorrect. [%s] is a required parameter and cannot be empty or blank.", key));
        }

        return value;
    }

    /**
     * Find specific objects based on the json path provided by the user.
     * <p>
     * NOTE: Currently only supports Map and List index addressing, for example:
     * <p>
     * For the following JSON:
     * {"a": {"b": {"c": [0,1,2,3]}}}
     * <p>
     * config.get("") returns the entire Map
     * config.get("a") returns the entire Map under a
     * config.get("a.b.c") returns the array List corresponding to c
     * config.get("a.b.c[0]") returns the number 0
     *
     * @return Java representation of JSON object. If the path does not exist or the object does not exist, return null.
     */
    public Object get(final String path) {
        this.checkPath(path);
        try {
            return this.findObject(path);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * User specifies part of the path to get a subset of Configuration
     * <p>
     * If the path or object obtained by the path does not exist, return null
     */
    public Configuration getConfiguration(final String path) {
        Object object = this.get(path);
        if (null == object) {
            return null;
        }

        return Configuration.from(Configuration.toJSONString(object));
    }

    /**
     * Find String object based on the json path provided by the user
     *
     * @return String object. If the path does not exist or String does not exist, return null
     */
    public String getString(final String path) {
        Object string = this.get(path);
        if (null == string) {
            return null;
        }
        return String.valueOf(string);
    }

    /**
     * Find String object based on the json path provided by the user.
     * If the object does not exist, return the default string
     *
     * @return String object. If the path does not exist or String does not exist, return the default string
     */
    public String getString(final String path, final String defaultValue) {
        String result = this.getString(path);

        if (null == result) {
            return defaultValue;
        }

        return result;
    }

    /**
     * Find Character object based on the json path provided by the user
     *
     * @return Character object. If the path does not exist or Character does not exist, return null
     */
    public Character getChar(final String path) {
        String result = this.getString(path);
        if (null == result) {
            return null;
        }

        try {
            return CharUtils.toChar(result);
        } catch (Exception e) {
            throw MaskingException.of(

                    String.format("Error reading configuration file. The value of configuration path [%s] is invalid, expected character type: %s. Please check your configuration and make modifications.", path,
                            e.getMessage()));
        }
    }

    /**
     * Find Character object based on the json path provided by the user.
     * If the object does not exist, return the default Character object
     *
     * @return Character object. If the path does not exist or Character does not exist, return the default Character object
     */
    public Character getChar(final String path, char defaultValue) {
        Character result = this.getChar(path);
        if (null == result) {
            return defaultValue;
        }
        return result;
    }

    /**
     * Find Boolean object based on the json path provided by the user
     *
     * @return Boolean object. If the path value is not true or false, an error will be reported.
     * Note: When the path does not exist, it will return: null.
     */
    public Boolean getBool(final String path) {
        String result = this.getString(path);

        if (null == result) {
            return null;
        } else if ("true".equalsIgnoreCase(result)) {
            return Boolean.TRUE;
        } else if ("false".equalsIgnoreCase(result)) {
            return Boolean.FALSE;
        } else {
            throw MaskingException.of(
                    String.format("Your configuration information is incorrect. The value [%s] obtained from [%s] cannot be converted to bool type. Please check the source table configuration and make the corresponding modifications.",
                            path, result));
        }

    }

    /**
     * Find Boolean object based on the json path provided by the user.
     * If the object does not exist, return the default Boolean object
     *
     * @return Boolean object. If the path does not exist or Boolean does not exist, return the default Boolean object
     */
    public Boolean getBool(final String path, boolean defaultValue) {
        Boolean result = this.getBool(path);
        if (null == result) {
            return defaultValue;
        }
        return result;
    }

    /**
     * Find Integer object based on the json path provided by the user
     *
     * @return Integer object. If the path does not exist or Integer does not exist, return null
     */
    public Integer getInt(final String path) {
        String result = this.getString(path);
        if (null == result) {
            return null;
        }

        try {
            return Integer.valueOf(result);
        } catch (Exception e) {
            throw MaskingException.of(

                    String.format("Error reading configuration file. The value of configuration path [%s] is invalid, expected integer type: %s. Please check your configuration and make modifications.", path,
                            e.getMessage()));
        }
    }

    /**
     * Find Integer object based on the json path provided by the user.
     * If the object does not exist, return the default Integer object
     *
     * @return Integer object. If the path does not exist or Integer does not exist, return the default Integer object
     */
    public Integer getInt(final String path, int defaultValue) {
        Integer object = this.getInt(path);
        if (null == object) {
            return defaultValue;
        }
        return object;
    }

    /**
     * Find Long object based on the json path provided by the user
     *
     * @return Long object. If the path does not exist or Long does not exist, return null
     */
    public Long getLong(final String path) {
        String result = this.getString(path);
        if (StringUtils.isBlank(result)) {
            return null;
        }

        try {
            return Long.valueOf(result);
        } catch (Exception e) {
            throw MaskingException.of(

                    String.format("Error reading configuration file. The value of configuration path [%s] is invalid, expected integer type: %s. Please check your configuration and make modifications.", path,
                            e.getMessage()));
        }
    }

    /**
     * Find Long object based on the json path provided by the user.
     * If the object does not exist, return the default Long object
     *
     * @return Long object. If the path does not exist or Integer does not exist, return the default Long object
     */
    public Long getLong(final String path, long defaultValue) {
        Long result = this.getLong(path);
        if (null == result) {
            return defaultValue;
        }
        return result;
    }

    /**
     * Find Double object based on the json path provided by the user
     *
     * @return Double object. If the path does not exist or Double does not exist, return null
     */
    public Double getDouble(final String path) {
        String result = this.getString(path);
        if (StringUtils.isBlank(result)) {
            return null;
        }

        try {
            return Double.valueOf(result);
        } catch (Exception e) {
            throw MaskingException.of(

                    String.format("Error reading configuration file. The value of configuration path [%s] is invalid, expected floating point type: %s. Please check your configuration and make modifications.", path,
                            e.getMessage()));
        }
    }

    /**
     * Find Double object based on the json path provided by the user.
     * If the object does not exist, return the default Double object
     *
     * @return Double object. If the path does not exist or Double does not exist, return the default Double object
     */
    public Double getDouble(final String path, double defaultValue) {
        Double result = this.getDouble(path);
        if (null == result) {
            return defaultValue;
        }
        return result;
    }

    /**
     * Find List object based on the json path provided by the user.
     * If the object does not exist, return null
     */
    @SuppressWarnings("unchecked")
    public List<Object> getList(final String path) {
        List<Object> list = this.get(path, List.class);
        if (null == list) {
            return null;
        }
        return list;
    }

    public <T> List<T> getListWithJson(final String path, Class<T> t) {
        Object object = this.get(path, List.class);
        if (null == object) {
            return null;
        }

        return JSON.parseArray(JSON.toJSONString(object), t);
    }

    /**
     * Find List object based on the json path provided by the user.
     * If the object does not exist, return null
     */
    @SuppressWarnings("unchecked")
    public <T> List<T> getList(final String path, Class<T> t) {
        Object object = this.get(path, List.class);
        if (null == object) {
            return null;
        }

        List<T> result = new ArrayList<T>();

        List<Object> origin = (List<Object>) object;
        for (final Object each : origin) {
            result.add((T) each);
        }

        return result;
    }

    /**
     * Find List object based on the json path provided by the user.
     * If the object does not exist, return the default List
     */
    @SuppressWarnings("unchecked")
    public List<Object> getList(final String path,
                                final List<Object> defaultList) {
        Object object = this.getList(path);
        if (null == object) {
            return defaultList;
        }
        return (List<Object>) object;
    }

    /**
     * Find List object based on the json path provided by the user.
     * If the object does not exist, return the default List
     */
    public <T> List<T> getList(final String path, final List<T> defaultList,
                               Class<T> t) {
        List<T> list = this.getList(path, t);
        if (null == list) {
            return defaultList;
        }
        return list;
    }

    /**
     * Find List containing Configuration based on the json path provided by the user.
     * If the object does not exist, return null by default
     */
    public List<Configuration> getListConfiguration(final String path) {
        List<Object> lists = getList(path);
        if (lists == null) {
            return null;
        }

        List<Configuration> result = new ArrayList<Configuration>();
        for (final Object object : lists) {
            result.add(Configuration.from(Configuration.toJSONString(object)));
        }
        return result;
    }

    /**
     * Find Map object based on the json path provided by the user.
     * If the object does not exist, return null
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getMap(final String path) {
        Map<String, Object> result = this.get(path, Map.class);
        if (null == result) {
            return null;
        }
        return result;
    }

    /**
     * Find Map object based on the json path provided by the user.
     * If the object does not exist, return null
     */
    @SuppressWarnings("unchecked")
    public <T> Map<String, T> getMap(final String path, Class<T> t) {
        Map<String, Object> map = this.get(path, Map.class);
        if (null == map) {
            return null;
        }

        Map<String, T> result = new HashMap<String, T>();
        for (final String key : map.keySet()) {
            result.put(key, (T) map.get(key));
        }

        return result;
    }

    /**
     * Find Map object based on the json path provided by the user.
     * If the object does not exist, return the default map
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getMap(final String path,
                                      final Map<String, Object> defaultMap) {
        Object object = this.getMap(path);
        if (null == object) {
            return defaultMap;
        }
        return (Map<String, Object>) object;
    }

    /**
     * Find Map object based on the json path provided by the user.
     * If the object does not exist, return the default map
     */
    public <T> Map<String, T> getMap(final String path,
                                     final Map<String, T> defaultMap, Class<T> t) {
        Map<String, T> result = getMap(path, t);
        if (null == result) {
            return defaultMap;
        }
        return result;
    }

    /**
     * Find Map containing Configuration based on the json path provided by the user.
     * If the object does not exist, return null by default
     */
    @SuppressWarnings("unchecked")
    public Map<String, Configuration> getMapConfiguration(final String path) {
        Map<String, Object> map = this.get(path, Map.class);
        if (null == map) {
            return null;
        }

        Map<String, Configuration> result = new HashMap<String, Configuration>();
        for (final String key : map.keySet()) {
            result.put(key, Configuration.from(Configuration.toJSONString(map
                    .get(key))));
        }

        return result;
    }

    /**
     * Find specific objects based on the json path provided by the user and convert to the type provided by the user
     * <p>
     * NOTE: Currently only supports Map and List index addressing, for example:
     * <p>
     * For the following JSON:
     * {"a": {"b": {"c": [0,1,2,3]}}}
     * <p>
     * config.get("") returns the entire Map
     * config.get("a") returns the entire Map under a
     * config.get("a.b.c") returns the array List corresponding to c
     * config.get("a.b.c[0]") returns the number 0
     *
     * @return Java representation of JSON object. If the transformation fails, an exception will be thrown
     */
    @SuppressWarnings("unchecked")
    public <T> T get(final String path, Class<T> clazz) {
        this.checkPath(path);
        return (T) this.get(path);
    }

    /**
     * Format Configuration output
     */
    public String beautify() {
        return JSON.toJSONString(this.getInternal(),
                JSONWriter.Feature.PrettyFormat);
    }

    /**
     * Insert the specified object based on the json path provided by the user,
     * and return the previously existing object (if any)
     * <p>
     * Currently only supports . and array index addressing, for example:
     * <p>
     * config.set("a.b.c[3]", object);
     * <p>
     * For inserting objects, Configuration does not impose any restrictions,
     * but please make sure that the object is a simple object
     * (including Map<String, Object>, List<Object>),
     * do not use custom objects, otherwise undefined behavior may occur
     * for subsequent JSON serialization situations.
     *
     * @param path   JSON path object
     * @param object Object to be inserted
     * @return Java representation of JSON object
     */
    public Object set(final String path, final Object object) {
        checkPath(path);

        Object result = this.get(path);

        setObject(path, extractConfiguration(object));

        return result;
    }

    /**
     * Get all leaf node keys under Configuration
     * <p>
     * For
     * {"a": {"b": {"c": [0,1,2,3]}}, "x": "y"}
     * <p>
     * The keys include: a.b.c[0],a.b.c[1],a.b.c[2],a.b.c[3],x
     */
    public Set<String> getKeys() {
        Set<String> collect = new HashSet<String>();
        this.getKeysRecursive(this.getInternal(), "", collect);
        return collect;
    }

    /**
     * Delete the value corresponding to the path. If the path does not exist, an exception will be thrown.
     */
    public Object remove(final String path) {
        final Object result = this.get(path);
        if (null == result) {
            throw MaskingException.of(
                    String.format("The corresponding Key [%s] in the configuration file does not exist. This situation is a code programming error. Please contact the DataX team.", path));
        }

        this.set(path, null);
        return result;
    }

    /**
     * Merge other Configuration and modify KV configurations that conflict between the two
     *
     * @param another            Merged third-party Configuration
     * @param updateWhenConflict When KV conflicts occur between the merge parties,
     *                           choose to update the current KV or ignore the KV
     * @return Returns the merged object
     */
    public Configuration merge(final Configuration another,
                               boolean updateWhenConflict) {
        Set<String> keys = another.getKeys();

        for (final String key : keys) {
            // If using the update strategy, all keys existing in another need to be updated
            if (updateWhenConflict) {
                this.set(key, another.get(key));
                continue;
            }

            // Using the ignore strategy, only keys that exist in another Configuration
            // but not in the current Configuration need to be updated
            boolean isCurrentExists = this.get(key) != null;
            if (isCurrentExists) {
                continue;
            }

            this.set(key, another.get(key));
        }
        return this;
    }

    @Override
    public String toString() {
        return this.toJSON();
    }

    /**
     * Output Configuration as JSON
     */
    public String toJSON() {
        return Configuration.toJSONString(this.getInternal());
    }

    /**
     * Copy the current Configuration. Note that deep copy is used here to avoid conflicts
     */
    public Configuration clone() {
        Configuration config = Configuration
                .from(Configuration.toJSONString(this.getInternal()));
        config.addSecretKeyPath(this.secretKeyPathSet);
        return config;
    }

    /**
     * Path in configuration required format
     * For example:
     * a.b.c
     * a.b[2].c
     *
     * @param path
     */
    public void addSecretKeyPath(String path) {
        if (StringUtils.isNotBlank(path)) {
            this.secretKeyPathSet.add(path);
        }
    }

    public void addSecretKeyPath(Set<String> pathSet) {
        if (pathSet != null) {
            this.secretKeyPathSet.addAll(pathSet);
        }
    }

    public boolean isSecretPath(String path) {
        return this.secretKeyPathSet.contains(path);
    }

    @SuppressWarnings("unchecked")
    void getKeysRecursive(final Object current, String path, Set<String> collect) {
        boolean isRegularElement = !(current instanceof Map || current instanceof List);
        if (isRegularElement) {
            collect.add(path);
            return;
        }

        boolean isMap = current instanceof Map;
        if (isMap) {
            Map<String, Object> mapping = ((Map<String, Object>) current);
            for (final String key : mapping.keySet()) {
                if (StringUtils.isBlank(path)) {
                    getKeysRecursive(mapping.get(key), key.trim(), collect);
                } else {
                    getKeysRecursive(mapping.get(key), path + "." + key.trim(),
                            collect);
                }
            }
            return;
        }

        boolean isList = current instanceof List;
        if (isList) {
            List<Object> lists = (List<Object>) current;
            for (int i = 0; i < lists.size(); i++) {
                getKeysRecursive(lists.get(i), path + String.format("[%d]", i),
                        collect);
            }
            return;
        }

        return;
    }

    public Object getInternal() {
        return this.root;
    }

    private void setObject(final String path, final Object object) {
        Object newRoot = setObjectRecursive(this.root, split2List(path), 0,
                object);

        if (isSuitForRoot(newRoot)) {
            this.root = newRoot;
            return;
        }

        throw MaskingException.of(
                String.format("Value [%s] cannot be adapted to the [%s] you provided. This exception represents a system programming error. Please contact the DataX development team!",
                        ToStringBuilder.reflectionToString(object), path));
    }

    @SuppressWarnings("unchecked")
    private Object extractConfiguration(final Object object) {
        if (object instanceof Configuration) {
            return extractFromConfiguration(object);
        }

        if (object instanceof List) {
            List<Object> result = new ArrayList<Object>();
            for (final Object each : (List<Object>) object) {
                result.add(extractFromConfiguration(each));
            }
            return result;
        }

        if (object instanceof Map) {
            Map<String, Object> result = new HashMap<String, Object>();
            for (final String key : ((Map<String, Object>) object).keySet()) {
                result.put(key,
                        extractFromConfiguration(((Map<String, Object>) object)
                                .get(key)));
            }
            return result;
        }

        return object;
    }

    private Object extractFromConfiguration(final Object object) {
        if (object instanceof Configuration) {
            return ((Configuration) object).getInternal();
        }

        return object;
    }

    Object buildObject(final List<String> paths, final Object object) {
        if (null == paths) {
            throw MaskingException.of(
                    "Path cannot be null. This exception represents a system programming error. Please contact the DataX development team!");
        }

        if (1 == paths.size() && StringUtils.isBlank(paths.get(0))) {
            return object;
        }

        Object child = object;
        for (int i = paths.size() - 1; i >= 0; i--) {
            String path = paths.get(i);

            if (isPathMap(path)) {
                Map<String, Object> mapping = new HashMap<String, Object>();
                mapping.put(path, child);
                child = mapping;
                continue;
            }

            if (isPathList(path)) {
                List<Object> lists = new ArrayList<Object>(
                        this.getIndex(path) + 1);
                expand(lists, this.getIndex(path) + 1);
                lists.set(this.getIndex(path), child);
                child = lists;
                continue;
            }

            throw MaskingException.of(
                    String.format(
                            "Illegal value type [%s] appears in path [%s]. This exception represents a system programming error. Please contact the DataX development team!",
                            StringUtils.join(paths, "."), path));
        }

        return child;
    }

    @SuppressWarnings("unchecked")
    Object setObjectRecursive(Object current, final List<String> paths,
                              int index, final Object value) {

        // If it is already beyond the path, we return value, as the bottom leaf node
        boolean isLastIndex = index == paths.size();
        if (isLastIndex) {
            return value;
        }

        String path = paths.get(index).trim();
        boolean isNeedMap = isPathMap(path);
        if (isNeedMap) {
            Map<String, Object> mapping;

            // The current is not a map, so all are replaced with map, and the newly created map object is returned
            boolean isCurrentMap = current instanceof Map;
            if (!isCurrentMap) {
                mapping = new HashMap<String, Object>();
                mapping.put(
                        path,
                        buildObject(paths.subList(index + 1, paths.size()),
                                value));
                return mapping;
            }

            // The current is a map, but there is no corresponding key,
            // that is, we create an object and insert it into the map, and return the map
            mapping = ((Map<String, Object>) current);
            boolean hasSameKey = mapping.containsKey(path);
            if (!hasSameKey) {
                mapping.put(
                        path,
                        buildObject(paths.subList(index + 1, paths.size()),
                                value));
                return mapping;
            }

            // The current is a map, and there is actually this value, well, continue to traverse recursively
            current = mapping.get(path);
            mapping.put(path,
                    setObjectRecursive(current, paths, index + 1, value));
            return mapping;
        }

        boolean isNeedList = isPathList(path);
        if (isNeedList) {
            List<Object> lists;
            int listIndexer = getIndex(path);

            // The current is a list, create a new one and return
            boolean isCurrentList = current instanceof List;
            if (!isCurrentList) {
                lists = expand(new ArrayList<Object>(), listIndexer + 1);
                lists.set(
                        listIndexer,
                        buildObject(paths.subList(index + 1, paths.size()),
                                value));
                return lists;
            }

            // The current is a list, but the corresponding indexer does not have a specific value,
            // that is, we create an object and then insert it into the list, and return the List
            lists = (List<Object>) current;
            lists = expand(lists, listIndexer + 1);

            boolean hasSameIndex = lists.get(listIndexer) != null;
            if (!hasSameIndex) {
                lists.set(
                        listIndexer,
                        buildObject(paths.subList(index + 1, paths.size()),
                                value));
                return lists;
            }

            // The current is a list, and there is a corresponding index, there is no way to continue recursive search
            current = lists.get(listIndexer);
            lists.set(listIndexer,
                    setObjectRecursive(current, paths, index + 1, value));
            return lists;
        }

        throw MaskingException.of(
                "This exception represents a system programming error. Please contact the DataX development team!");
    }

    private Object findObject(final String path) {
        boolean isRootQuery = StringUtils.isBlank(path);
        if (isRootQuery) {
            return this.root;
        }

        Object target = this.root;

        for (final String each : split2List(path)) {
            if (isPathMap(each)) {
                target = findObjectInMap(target, each);
                continue;
            } else {
                target = findObjectInList(target, each);
                continue;
            }
        }

        return target;
    }

    @SuppressWarnings("unchecked")
    private Object findObjectInMap(final Object target, final String index) {
        boolean isMap = (target instanceof Map);
        if (!isMap) {
            throw new IllegalArgumentException(String.format(
                    "Your configuration file is incorrect. Path [%s] needs to configure a Json format Map object, but the node found the actual type is [%s]. Please check your configuration and make modifications.",
                    index, target.getClass().toString()));
        }

        Object result = ((Map<String, Object>) target).get(index);
        if (null == result) {
            throw new IllegalArgumentException(String.format(
                    "Your configuration file is incorrect. Path [%s] value is null, datax cannot recognize this configuration. Please check your configuration and make modifications.", index));
        }

        return result;
    }

    @SuppressWarnings({"unchecked"})
    private Object findObjectInList(final Object target, final String each) {
        boolean isList = (target instanceof List);
        if (!isList) {
            throw new IllegalArgumentException(String.format(
                    "Your configuration file is incorrect. Path [%s] needs to configure a Json format Map object, but the node found the actual type is [%s]. Please check your configuration and make modifications.",
                    each, target.getClass().toString()));
        }

        String index = each.replace("[", "").replace("]", "");
        if (!StringUtils.isNumeric(index)) {
            throw new IllegalArgumentException(
                    String.format(
                            "System programming error. The list index must be of numeric type, but the node found the actual type is [%s]. This exception represents a system programming error. Please contact the DataX development team!",
                            index));
        }

        return ((List<Object>) target).get(Integer.valueOf(index));
    }

    private List<Object> expand(List<Object> list, int size) {
        int expand = size - list.size();
        while (expand-- > 0) {
            list.add(null);
        }
        return list;
    }

    private boolean isPathList(final String path) {
        return path.contains("[") && path.contains("]");
    }

    private boolean isPathMap(final String path) {
        return StringUtils.isNotBlank(path) && !isPathList(path);
    }

    private int getIndex(final String index) {
        return Integer.valueOf(index.replace("[", "").replace("]", ""));
    }

    private boolean isSuitForRoot(final Object object) {
        if (null != object && (object instanceof List || object instanceof Map)) {
            return true;
        }

        return false;
    }

    private String split(final String path) {
        return StringUtils.replace(path, "[", ".[");
    }

    private List<String> split2List(final String path) {
        return Arrays.asList(StringUtils.split(split(path), "."));
    }

    private void checkPath(final String path) {
        if (null == path) {
            throw new IllegalArgumentException(
                    "System programming error. This exception represents a system programming error. Please contact the DataX development team!");
        }

        for (final String each : StringUtils.split(path, ".")) {
            if (StringUtils.isBlank(each)) {
                throw new IllegalArgumentException(String.format(
                        "System programming error. Path [%s] is illegal. Blank characters cannot appear between path levels.", path));
            }
        }
    }

    @SuppressWarnings("unused")
    private String toJSONPath(final String path) {
        return (StringUtils.isBlank(path) ? "$" : "$." + path).replace("$.[",
                "$[");
    }

    public Set<String> getSecretKeyPathSet() {
        return secretKeyPathSet;
    }

    public void setSecretKeyPathSet(Set<String> keyPathSet) {
        if (keyPathSet != null) {
            this.secretKeyPathSet = keyPathSet;
        }
    }
}
