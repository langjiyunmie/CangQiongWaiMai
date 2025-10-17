package com.sky.test;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.DataType;
import org.springframework.data.redis.core.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

//@SpringBootTest : 测试完成把这个注释了，这样不会耽误我们启动
public class SpringDataRedisTest {
    @Autowired
    private RedisTemplate redisTemplate;

    @Test
    public void testRedisTemplate(){
        System.out.println(redisTemplate);
        // String
        ValueOperations valueOperations = redisTemplate.opsForValue();
        // Hash
        HashOperations hashOperations = redisTemplate.opsForHash();
        // list
        ListOperations listOperations = redisTemplate.opsForList();
        // set
        SetOperations setOperations = redisTemplate.opsForSet();
        // zet
        ZSetOperations zSetOperations = redisTemplate.opsForZSet();
    }

    @Test
    public void testString(){
        // set
        redisTemplate.opsForValue().set("name","小明");
        String people = (String) redisTemplate.opsForValue().get("name");
        System.out.println(people);
        redisTemplate.opsForValue().set("code","123456",3, TimeUnit.MINUTES);
        redisTemplate.opsForValue().setIfAbsent("lock","1");
        redisTemplate.opsForValue().setIfAbsent("lock","2");
    }

    @Test
    public void testHash(){
        HashOperations hashOperations = redisTemplate.opsForHash();

        hashOperations.put("100","name","tom");
        hashOperations.put("100","age","20");

        String name = (String) hashOperations.get("100","name");
        System.out.println(name);
        // 获取 key = "100" 这个 hash 中所有字段名（返回一个 Set）,只想拿到所有字段名（keys）
        Set keys = hashOperations.keys("100");
        System.out.println(keys);

        // 获取 key = "100" 这个 hash 中所有字段对应的值（返回一个 List）,只想拿到所有值（values）
        Set values = hashOperations.keys("100");
        System.out.println(values);

        // 从 key = "100" 的 hash 中删除字段 "age"
        // hashOperations.delete("100","age");

    }

    public void testList() {
        // 获取针对 list 的操作对象（对 Redis 的 list 类型进行操作）
        ListOperations listOperations = redisTemplate.opsForList();

        // 在名为 "mylist" 的列表左侧依次插入 "a","b","c"（相当于 LPUSH multiple）
        listOperations.leftPushAll("mylist", "a", "b", "c");
        // 在名为 "mylist" 的列表左侧插入单个元素 "d"（d 将成为新的头部）
        listOperations.leftPush("mylist", "d");

        // 获取 mylist 列表从索引 0 到 -1 的所有元素（0..最后），-1 表示最后一个元素
        List mylist = listOperations.range("mylist", 0, -1);
        System.out.println(mylist);
        // 从 mylist 的右侧弹出并返回一个元素（相当于 RPOP）
        listOperations.rightPop("mylist");
        // 获取 mylist 的当前长度（对应 LLEN）
        Long size = listOperations.size("mysize");
        System.out.println(size);
    }

    /**
     * 操作 Set 类型的数据
     */
    @Test
    public void testSet() {
        // 获取针对 set 的操作对象（对 Redis 的无序集合进行操作）
        SetOperations setOperations = redisTemplate.opsForSet();

        // 向集合 set1 中添加元素 a,b,c,d（SADD）
        setOperations.add("set1","a","b");
        // 向集合 set2 中添加元素 a,b,x,y（SADD）
        setOperations.add("set2","a","b");

        // 获取集合 set1 的所有成员（SMEMBERS）
        Set members = setOperations.members("set1");
        System.out.println(members);

        // 获取集合 set1 的基数（元素数量，SCARD）
        Long size = setOperations.size("set1");
        System.out.println(size);

        // 计算 set1 和 set2 的交集（SINTER），返回交集的成员集合
        Set intersect = setOperations.intersect("set1","set2");
        System.out.println(intersect);
        // 计算 set1 和 set2 的并集（SUNION），返回并集的成员集合
        Set union = setOperations.union("set1","set2");
        System.out.println(union);

        // 从集合 set1 中移除元素 "a" 和 "b"（SREM）
        setOperations.remove("set1","a","b");

    }

    /**
     * 操作 有序集合（ZSet） 类型的数据
     */
    @Test
    public void testZset(){
        // 获取针对有序集合的操作对象（对 Redis 的 ZSET 类型进行操作）
        ZSetOperations zSetOperations = redisTemplate.opsForZSet();

        // 向有序集合 zset1 中添加成员 "a" 并设置 score 为 10（ZADD）
        zSetOperations.add("zset1","a",10);
        // 向 zset1 中添加成员 "b" 并设置 score 为 12
        zSetOperations.add("zset1","b",12);
        // 向 zset1 中添加成员 "c" 并设置 score 为 9
        zSetOperations.add("zset1","c",9);

        // 按 score 升序获取 zset1 中索引 0 到 -1（即全部成员）
        Set zset1 = zSetOperations.range("zset1", 0, -1);
        // 打印有序集合的成员（按 score 升序）
        System.out.println(zset1);

        // 将成员 "c" 的 score 增加 10（ZINCRBY），返回更新后的 score（此处未接收返回值）
        zSetOperations.incrementScore("zset1","c",10);

        // 从 zset1 中移除成员 "a" 和 "b"（ZREM）
        zSetOperations.remove("zset1","a","b");
    }
    @Test
    public void testCommon(){
        // keys("*")：根据给定的模式查找所有匹配的 key 并返回一个 Set（注意：KEYS * 是 O(N) 操作，生产环境尽量不要用，会阻塞 Redis）
        Set keys = redisTemplate.keys("*");
        // 打印查询到的 key 集合到控制台，方便调试
        System.out.println(keys);

        // hasKey("name")：判断 Redis 中是否存在 key 为 "name" 的键，返回 Boolean（true 表示存在）
        Boolean name = redisTemplate.hasKey("name");
        // hasKey("set1")：判断是否存在 key 为 "set1" 的键
        Boolean set1 = redisTemplate.hasKey("set1");

        // 遍历 keys 集合（注意在 keys 为 null 时要先判断，避免 NPE）
        for (Object key : keys) {
            // type(key)：获取当前 key 对应的 Redis 数据类型（返回 DataType，如 STRING, LIST, HASH, SET, ZSET 等）
            DataType type = redisTemplate.type(key);
            // 打印该 key 的类型名称（例如 "STRING"）
            System.out.println(type.name());
        }

        // delete("mylist")：删除名为 "mylist" 的 key（如果存在就删，不存在则无操作）
        redisTemplate.delete("mylist");
    }


}
