package com.ruoyi.system.cache;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.ruoyi.system.domain.LaunchLink;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

public class LaunchLinkCacheTest {

    @Test
    public void testGetAllBatchLoad() throws Exception {
        LaunchLinkCache cache = new LaunchLinkCache();

        // stub mapper implementing interface
        com.ruoyi.system.mapper.LaunchLinkMapper mapperStub = new com.ruoyi.system.mapper.LaunchLinkMapper() {
            @Override
            public LaunchLink selectLaunchLinkById(Long id) { return null; }
            @Override
            public java.util.List<LaunchLink> selectLaunchLinkList(LaunchLink launchLink) { return null; }
            @Override
            public int insertLaunchLink(LaunchLink launchLink) { return 0; }
            @Override
            public int updateLaunchLink(LaunchLink launchLink) { return 0; }
            @Override
            public int deleteLaunchLinkById(Long id) { return 0; }
            @Override
            public int deleteLaunchLinkByIds(Long[] ids) { return 0; }
            @Override
            public LaunchLink selectLaunchLinkByLinkId(String linkId) { return null; }
            @Override
            public java.util.List<LaunchLink> selectLaunchLinkByLinkIds(java.util.List<String> linkIds) {
                java.util.List<LaunchLink> res = new java.util.ArrayList<>();
                for (String id : linkIds) {
                    LaunchLink ll = new LaunchLink();
                    ll.setLinkId(id);
                    ll.setRemark("remark-" + id);
                    res.add(ll);
                }
                return res;
            }
        };

        Field mapperField = LaunchLinkCache.class.getDeclaredField("launchLinkMapper");
        mapperField.setAccessible(true);
        mapperField.set(cache, mapperStub);

        List<LaunchLink> loaded = cache.getAll(Arrays.asList("L1","L2","L3"));
        assertEquals(3, loaded.size());
        assertEquals("remark-L1", loaded.get(0).getRemark());
    }
}


