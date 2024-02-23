package com.zb.kl.util;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Range;
import org.springframework.data.redis.connection.RedisZSetCommands;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.scripting.support.StaticScriptSource;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * redis工具类
 */
@Slf4j
@Component
public class RedisUtil {

    public static final String ln = System.getProperty("line.separator");

    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    @Autowired
    private ObjectMapper objectMapper;

    //==================================common==================================

    /**
     * 是否包含 key
     * @param key
     * @return
     */
    public boolean containKey(String key) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.error("Failed to judge contain key!", e);
            return false;
        }
    }

    /**
     * 指定缓存的有效时间
     * 时间秒
     */
    public boolean expire(String key, long time) {
        try {
            if (time >= 0) {
                redisTemplate.expire(key, time, TimeUnit.SECONDS);

            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 根据key获取过期时间
     * 返回0代表永久有效
     */
    public long getExpire(String key) {
        return redisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    /**
     * 判断key是否存在
     */
    public boolean hasKey(String key) {
        try {
            return redisTemplate.hasKey(key);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 删除key及value
     */

    public void del(String... key) {
        if (key != null && key.length > 0) {
            if (key.length == 1) {
                redisTemplate.delete(key[0]);
            } else {
                redisTemplate.delete(StrUtil.toStringOrNull(CollectionUtils.arrayToList(key)));
            }
        }
    }

    /**
     * 根据前缀批量删除
     */
    public void delPrefix(String prefix) {
        Set<String> keys = scan(prefix + "*");
        redisTemplate.delete(keys);
    }

    /**
     * 根据后缀批量删除
     */
    public void delSuffix(String suffix) {
        Set<String> keys = scan("*" + suffix);
        redisTemplate.delete(keys);
    }

    /**
     * 获取key
     */

    public Set<String> getListKey(String prefix) {
        Set<String> keys = new HashSet<>();
        try {
            keys = scan(StrUtil.nullToDefault(prefix,"").concat("*"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return keys;
    }

    /**
     * scan模糊查询
     * @param pattern
     * @return
     */
    public Set<String> scan(String pattern) {
        Set<String> keys = new HashSet<>();
        Cursor<byte[]> cursor = null;
        try {
            cursor = (Cursor) redisTemplate.execute((RedisCallback) redisConnection -> redisConnection.scan(ScanOptions.scanOptions().match(pattern).count(10000).build()));
            if (cursor == null){
                return Collections.emptySet();
            }
            while (cursor.hasNext()) {
                keys.add(new String(cursor.next()));
            }
        } catch (Exception e) {

        } finally {
            if (cursor != null) {
                try {
                    cursor.close();
                } catch (Exception e) {
                    //....
                }
            }
        }
        return keys;
    }

    /**
     * 通过key查询内存占用
     * @param key redis key
     * @return
     */
    public Long memoryUsage(String key) {
        // 执行 lua 脚本
        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
        // 指定 lua 脚本
        redisScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("redis/memoryUse.lua")));
        // 指定返回类型
        redisScript.setResultType(Long.class);
        // 参数一：redisScript，参数二：key列表，参数三：arg（可多个）
        Long result = redisTemplate.execute(redisScript, Collections.singletonList(key));
        return result;
    }

    //=============================String=============================

    /**
     * range
     * return true 成功
     * return false 失败
     * @return
     */
    public List<String> range(String key, long start, long end) {
        try {
            return redisTemplate.opsForList().range(key, start, end);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * set key-value
     * return true 成功
     * return false 失败
     */
    public boolean set(String key, String value) {
        try {
            redisTemplate.opsForValue().set(key, value);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 根据key获取value
     */

    public String get(String key) {
        return key == null ? null : redisTemplate.opsForValue().get(key);
    }

    /**
     * 普通key放入并设置时间
     * key 键
     * value 值
     * time 时间(秒) time要大于0 如果time小于等于0 将设置无限期
     * return true 成功 false 失败
     */

    public boolean set(String key, String value, long time) {
        try {
            if (time >= 0) {
                redisTemplate.opsForValue().set(key, value, time, TimeUnit.SECONDS);
            } else {
                set(key, value);
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 递增
     */

    public long incr(String key, long delta) {
        if (delta < 0) {
            throw new RuntimeException("递增因子要大于0");
        }
        return redisTemplate.opsForValue().increment(key, delta);
    }

    /**
     * 递减
     */

    public long decr(String key, long delta) {
        if (delta < 0) {
            throw new RuntimeException("递减因子要大于0");
        }
        return redisTemplate.opsForValue().decrement(key, delta);
    }

    //=============================Hash=============================

    /**
     * set key-value
     * return true 成功
     * return false 失败
     */
    public boolean set(String key, String hashKey, String value) {
        try {
            redisTemplate.opsForHash().put(key, hashKey, value);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 是否包含 key
     * @param key
     * @return
     */
    public boolean containHashKey(String key,String hashKey) {
        try {
            return Boolean.TRUE.equals(redisTemplate.opsForHash().hasKey(key,hashKey));
        } catch (Exception e) {
            log.error("Failed to judge contain key!", e);
            return false;
        }
    }

    //=============================list=============================

    /**
     * leftPush key-value
     * return true 成功
     * return false 失败
     */
    public boolean leftPush(String key, String value) {
        try {
            redisTemplate.opsForList().leftPush(key, value);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    //=============================set=============================

    /**
     * leftPush key-value
     * return true 成功
     * return false 失败
     */
    public boolean add(String key, String... value) {
        try {
            redisTemplate.opsForSet().add(key, value);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    //=============================publish&subscribe=============================
    /**
     * reedis发布消息
     * @param channel
     * @param msg
     * @return
     */
    public boolean publish(String channel, String msg) {
        try {
            redisTemplate.convertAndSend(channel, msg);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ================================Map=================================

    /**
     * HashGet
     *
     * @param key  键 不能为null
     * @param item 项 不能为null
     * @return 值
     */
    public Object hashGet(String key, String item) {
        return redisTemplate.opsForHash().get(key, item);
    }

    /**
     * 获取 hash value
     * @param key
     * @param hashKey
     * @return
     */
    public Object getHashValue(String key, Object hashKey) {
        try {
            return redisTemplate.opsForHash().get(key, hashKey);
        } catch (Exception e) {
            log.error("Failed to get hash-value from redis!", e);
            return null;
        }
    }

    /**
     * 获取hashKey对应的所有键值
     *
     * @param key 键
     * @return 对应的多个键值
     */
    public Map<Object, Object> hashEntries(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    /**
     * 以set集合的方式获取变量中的值
     *
     * @param key 键
     * @return 对应的多个键值
     */
    public List<Object> hashMultiGet(String key, Set<Object> item) {
        return redisTemplate.opsForHash().multiGet(key, item);
    }

    /**
     * 以map集合的形式添加键值对
     *
     * @param key 键
     * @param map 对应多个键值
     */
    public void hashPutAll(String key, Map<String, Object> map) {
        redisTemplate.opsForHash().putAll(key, map);
    }

    /**
     * 以map集合的形式添加键值对，并设置时间
     *
     * @param key  键
     * @param map  对应多个键值
     * @param time 时间(秒)
     * @return true 成功 false 失败
     */
    public Boolean hashPutAll(String key, Map<String, Object> map, long time) {
        Assert.isTrue(time > 0, "time必须大于0");

        redisTemplate.opsForHash().putAll(key, map);
        return expire(key, time);
    }

    /**
     * 向一张hash表中放入数据,如果不存在将创建
     *
     * @param key   键
     * @param item  项
     * @param value 值
     * @return true 成功 false 失败
     */
    public void hashPut(String key, String item, Object value) {
        redisTemplate.opsForHash().put(key, item, value);
    }

    /**
     * 向一张hash表中放入数据, 如果不存在将创建
     *
     * @param key   键
     * @param item  项
     * @param value 值
     * @param time  时间(秒) 注意:如果已存在的hash表有时间,这里将会替换原有的时间
     * @return true 成功 false 失败
     */
    public Boolean hashPut(String key, String item, Object value, long time) {
        Assert.isTrue(time > 0, "time必须大于0");

        redisTemplate.opsForHash().put(key, item, value);
        return expire(key, time);
    }

    /**
     * 删除hash表中的值
     *
     * @param key  键 不能为null
     * @param item 项 可以使多个 不能为null
     * @return 返回删除成功数量
     */
    public Long hashDelete(String key, Object... item) {
        return redisTemplate.opsForHash().delete(key, item);
    }

    /**
     * 从stream中取所有数据
     */
    public List<MapRecord<String, Object, Object>> xrang(String key) {
        List<MapRecord<String, Object, Object>> rangeLimit = redisTemplate.opsForStream().range(key, Range.unbounded(), RedisZSetCommands.Limit.unlimited());
        return rangeLimit;
    }

    /**
     * 从stream中取num条数据
     */
    public List<MapRecord<String, Object, Object>> xrangLimit(String key, Integer num) {
        List<MapRecord<String, Object, Object>> rangeLimit = redisTemplate.opsForStream().range(key, Range.unbounded(), RedisZSetCommands.Limit.limit().count(num));
        return rangeLimit;
    }

    /**
     * Hash中字段值递增,hashKey和field没有时会自动创建
     * @param hashKey hash的key
     * @param field 字段
     * @param delta 递增值
     * @return
     */
    public long hIncr(String hashKey, String field, long delta) {
        if (delta < 0) {
            throw new RuntimeException("递增因子要大于0");
        }
        return redisTemplate.opsForHash().increment(hashKey, field, delta);
    }

    /**
     * 获取 hash entries
     * @param key
     * @return
     */
    public Map<Object, Object> getHashEntries(String key) {
        try {
            return redisTemplate.opsForHash().entries(key);
        } catch (Exception e) {
            log.error("Failed to get hash-entries from redis!", e);
            return new HashMap<>();
        }
    }

    /**
     * 限制 key 数量,多少秒内限制多少重复key
     * @param key
     * @param time 毫秒
     * @param count
     * @return
     */
    public boolean limitKeyCount(String key, Long time, Integer count) {
        try {
            DefaultRedisScript<Object> redisScript = new  DefaultRedisScript<>();
            redisScript.setResultType(Object.class);
            redisScript.setScriptSource(new StaticScriptSource(getLua()));

            List<String> list = new ArrayList<>();
            list.add("{limit_" + key + "}");
            list.add("{limit_" + key + "}1");
            Object result = redisTemplate.execute(redisScript, list, String.valueOf(time), String.valueOf(count));
            List<Long> resultList = objectMapper.convertValue(result, new TypeReference<List<Long>>() {});
            log.error("limit key {}", resultList);
            return "1".equals(resultList.get(0).toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 获取 lua 脚本
     * @return
     */
    public static String  getLua() {
        StringBuffer  sb = new StringBuffer();
        sb.append(" local num = redis.call('incr',KEYS[1]) ");
        sb.append(ln);
        sb.append(" if tonumber(num)==1 then");
        sb.append(ln);
        sb.append("    redis.call('expire',KEYS[1],ARGV[1])");
        sb.append(ln);
        sb.append("    return 1");
        sb.append(ln);
        sb.append("   elseif tonumber(num)>tonumber(ARGV[2]) then");
        sb.append(ln);
        sb.append("    return 0 ");
        sb.append(ln);
        sb.append("   else ");
        sb.append(ln);
        sb.append("    return 1 ");
        sb.append(" end");
        return sb.toString();
    }

}
