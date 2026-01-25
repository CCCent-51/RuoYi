package com.ruoyi.system.ip2region;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.net.URL;
import java.nio.file.Paths;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class Ip2RegionServiceTest {

    private static String v4Path;

    @BeforeAll
    public static void setup() throws Exception {
        URL res = Thread.currentThread().getContextClassLoader().getResource("ip2region/ip2region_v4.xdb");
        assertNotNull(res, "v4 xdb resource must exist for tests");
        v4Path = Paths.get(res.toURI()).toString();
    }

    @Test
    public void testPrivateIpReturnsEmpty() throws Exception {
        Ip2RegionService service = new Ip2RegionService();
        Ip2RegionProperties props = new Ip2RegionProperties();
        props.setDbPathV4(v4Path);

        Field f = Ip2RegionService.class.getDeclaredField("properties");
        f.setAccessible(true);
        f.set(service, props);

        service.init();

        Optional<String[]> res = service.resolveProvinceCity("192.168.1.1");
        assertFalse(res.isPresent(), "private IP should return empty");
    }

    @Test
    public void testInvalidIpReturnsEmpty() throws Exception {
        Ip2RegionService service = new Ip2RegionService();
        Ip2RegionProperties props = new Ip2RegionProperties();
        props.setDbPathV4(v4Path);

        Field f = Ip2RegionService.class.getDeclaredField("properties");
        f.setAccessible(true);
        f.set(service, props);

        service.init();

        Optional<String[]> res = service.resolveProvinceCity("not_an_ip");
        assertFalse(res.isPresent(), "invalid ip should return empty");
    }

    @Test
    public void testChinaIpReturnsPresent() throws Exception {
        Ip2RegionService service = new Ip2RegionService();
        Ip2RegionProperties props = new Ip2RegionProperties();
        props.setDbPathV4(v4Path);

        Field f = Ip2RegionService.class.getDeclaredField("properties");
        f.setAccessible(true);
        f.set(service, props);

        service.init();

        // example China IP from docs
        Optional<String[]> res = service.resolveProvinceCity("113.92.157.29");
        assertTrue(res.isPresent(), "expected China IP to resolve to province/city");
        String[] arr = res.get();
        assertEquals(2, arr.length);
        assertNotNull(arr[0]);
        assertNotNull(arr[1]);
    }

    @Test
    public void testSpecificIps() throws Exception {
        Ip2RegionService service = new Ip2RegionService();
        Ip2RegionProperties props = new Ip2RegionProperties();
        props.setDbPathV4(v4Path);

        Field f = Ip2RegionService.class.getDeclaredField("properties");
        f.setAccessible(true);
        f.set(service, props);

        service.init();

        // 172.20.10.2 是私网 IP，按设计应返回 empty
        Optional<String[]> r1 = service.resolveProvinceCity("172.20.10.2");
        System.out.println("172.20.10.2 -> " + (r1.isPresent() ? String.join(",", r1.get()) : "EMPTY"));

        // 121.41.33.84 期望杭州
        Optional<String[]> r2 = service.resolveProvinceCity("121.41.33.84");
        System.out.println("121.41.33.84 -> " + (r2.isPresent() ? String.join(",", r2.get()) : "EMPTY"));
    }
}


