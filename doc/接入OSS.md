素材池的表中（material_pool表）目前图片是存储在服务器本地目录的，前端查询时，也是按到本地路径进行下载。这种方式不适合分布式部署，性能也不够高，因此我想切换到OSS对象存储上，将图片存储到OSS中，给前端返回下载图片的url可供下载。
涉及的改动范围可能会比较大，目前代码中写入和读取图片的都需要调整，请你给我出个方案，当前代码中各个功能和读写入口应该如何设计，直接考虑切换到OSS，不需要考虑过渡期的兼容方案，即直接切换为OSS存储和查询。

可能涉及的改造范围包括如下（如有遗漏你应该补充）：
1、管理端功能：包括管理端页面操作的增删改查。可参考后端接口代码：ruoyi-admin/src/main/java/com/ruoyi/web/controller/material/MaterialPoolController.java
2、给客户端访问的接口，该接口需要返回给客户端素材下载的url，便于客户端拿到图片直接下载，下载Url不需要增加鉴权，只要拿到url均可下载。可参考后端代码：ruoyi-admin/src/main/java/com/ruoyi/web/controller/material/MaterialConfigOpenController.java


另外，如果数据库表需要新增字段，可以一并新增，用于记录对象存储相关信息，便于查询等。原有的数据库或DTO模型中，字段改修改或调整的也可以调整，甚至包括注释。



阿里云OSS Jdk官方接入文档说明：
1、快速入门：https://help.aliyun.com/zh/oss/user-guide/oss-sdk-quick-start?spm=a2c4g.11186623.help-menu-31815.d_0_0_3_3.19e46a75Wa6C0J
2、详细配置说明：https://help.aliyun.com/zh/oss/developer-reference/oss-java-sdk/?spm=a2c4g.11186623.help-menu-31815.d_1_1_1.57d06e0awuXxaw&scm=20140722.H_32008._.OR_help-T_cn~zh-V_1

桶名、访问ACCESS_KEY的ID需要放到环境变量中，以区分不同环境。
生产环境bucket：sjz-zmkj-background
测试环境bucket：sjz-zmkj-background-test

