package com.ruoyi.system.cache;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.ruoyi.system.domain.LinkConfig;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

public class LinkConfigCacheTest {

    @Test
    public void testGetAllBatchLoad() throws Exception {
        LinkConfigCache cache = new LinkConfigCache();

        // stub mapper implementing interface
        com.ruoyi.system.mapper.LinkConfigMapper mapperStub = new com.ruoyi.system.mapper.LinkConfigMapper() {
            @Override
            public LinkConfig selectLinkConfigById(Long linkConfigId) { return null; }
            @Override
            public java.util.List<LinkConfig> selectLinkConfigList(LinkConfig linkConfig) { return null; }
            @Override
            public LinkConfig selectMinIdConfig() { return null; }
            @Override
            public int insertLinkConfig(LinkConfig linkConfig) { return 0; }
            @Override
            public int updateLinkConfig(LinkConfig linkConfig) { return 0; }
            @Override
            public int deleteLinkConfigById(Long linkConfigId) { return 0; }
            @Override
            public int deleteLinkConfigByIds(Long[] ids) { return 0; }
            @Override
            public java.util.List<LinkConfig> selectLinkConfigByIds(java.util.List<Long> ids) {
                java.util.List<LinkConfig> res = new java.util.ArrayList<>();
                for (Long id : ids) {
                    LinkConfig lc = new LinkConfig();
                    lc.setLinkConfigId(id);
                    lc.setTitle("title-" + id);
                    res.add(lc);
                }
                return res;
            }
        };

        Field mapperField = LinkConfigCache.class.getDeclaredField("linkConfigMapper");
        mapperField.setAccessible(true);
        mapperField.set(cache, mapperStub);

        List<LinkConfig> loaded = cache.getAll(Arrays.asList(1L,2L,3L));
        assertEquals(3, loaded.size());
        assertEquals("title-1", loaded.get(0).getTitle());
        assertEquals("title-2", loaded.get(1).getTitle());
        assertEquals("title-3", loaded.get(2).getTitle());
    }
}


