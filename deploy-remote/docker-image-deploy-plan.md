## 若依后端 Docker 镜像（方案 B）部署改造方案

> 目标：在保留现有 `docker-compose.yml` 与远程目录结构的基础上，引入  
> **「本地构建 Docker 镜像 → 打包成 tar → scp 到远程 → 远程 docker load」** 的部署方式，  
> 并通过 Spring Boot profile + 环境变量方式区分环境（dev/uat/prod 等）。

---

## 一、当前部署方式与存在的问题（现状说明）

- **现状 1：容器运行方式**
  - `deploy-remote/DockerFile` / `DockerFile copy`：
    - 基于 `oraclejdk:1.8`，`WORKDIR /app`，`EXPOSE 8080(,5005)`。
    - `CMD` 启动：`java -jar /app/jars/ruoyi-admin.jar --spring.config.location=/app/conf/application.yml`。
  - `deploy-remote/docker-compose.yml`：
    - service 名为 `java-app`，`build: .` 基于当前目录 Dockerfile 构建镜像。
    - 宿主机挂载目录：
      - `/opt/dockerMount/java/app/conf -> /app/conf`
      - `/opt/dockerMount/java/app/logs -> /app/logs`
      - `/opt/dockerMount/java/app/jars -> /app/jars`
    - 暴露端口 `8080:8080`, `5005:5005`。

- **现状 2：部署脚本方式**
  - `deploy-remote/deploy_backend.sh` 当前流程：
    1. 本地执行 `mvn clean package -DskipTests`，生成 `ruoyi-admin/target/ruoyi-admin.jar`。
    2. 通过 `scp` 上传 jar 到远程 `/opt/dockerMount/java/app/package`，文件名带时间戳。
    3. 远程备份旧 jar 至 `/opt/dockerMount/java/app/backup`，并替换 `/opt/dockerMount/java/app/jars/ruoyi-admin.jar`。
    4. 进入 `/home/dockerFile/java` 执行 `docker compose down` / `docker compose up -d`。
    5. 调用 `/api/check/c1` 做健康检查，必要时自动回滚 jar。

- **现有方式的问题 / 局限：**
  - 实际部署的是「**jar + docker-compose**」，而非「镜像版本」：
    - 容器镜像长期不变，只是挂载目录里的 `ruoyi-admin.jar` 更新。
    - 难以在镜像层面管理版本与回滚（比如按镜像 tag 区分版本）。
  - 环境区分主要依赖挂载配置和远程目录，未系统化利用 **profile + 环境变量**。

---

## 二、目标方案概览（方案 B + profile + 环境变量）

### 1. 部署目标

1. 在本地完成：
   - 使用 Maven 打包后端 fat-jar。
   - 基于 Dockerfile 本地构建镜像（镜像内包含 jar）。
   - 将镜像通过 `docker save` 导出为 tar 文件。
2. 使用 `scp` 将镜像 tar 及环境变量文件上传到远程服务器。
3. 远程服务器：
   - 使用 `docker load` 导入镜像。
   - 通过 `docker run` 或 `docker compose` 以新镜像启动容器。
4. 使用 **Spring Boot profiles + 环境变量** 区分 dev/uat/prod 配置。

### 2. 环境区分原则

- 使用 **profiles 作为环境维度**：
  - `spring.profiles.active=dev | uat | prod` 等。
  - 每个 profile 下只保留「结构化、非敏感」配置（如日志级别、开关等）。
- 使用 **环境变量承载敏感 & 强环境相关配置**：
  - 数据库：`MYSQL_HOST`、`MYSQL_PORT`、`MYSQL_DATABASE`、`MYSQL_USERNAME`、`MYSQL_PASSWORD`。
  - Redis：`REDIS_HOST`、`REDIS_PORT`、`REDIS_PASSWORD`。
  - 业务地址：`CALLBACK_URL` 等。
- Docker 容器启动时，通过：
  - `--env-file /path/to/env.xxx` 或
  - 显式 `-e KEY=VALUE`
  将这些变量注入，Spring Boot 通过 `${VAR_NAME:default}` 读取。

---

## 三、目录与文件规划（本地 & 远程）

### 1. 本地目录（开发机）

在项目根目录（`RuoYi-Vue`）下：

- `deploy-remote/`（已有）
  - `DockerFile` / `DockerFile copy` / `docker-compose.yml` / `deploy_backend.sh`
  - 新增建议：
    - `deploy_backend_docker.sh`（未来：镜像方案的部署脚本）
    - `env.dev` / `env.uat` / `env.prod`（容器用的 env 文件，可基于现有 `env.local` / `env.remote` 拆分）

### 2. 远程目录（服务器）

沿用现有结构，并为镜像 tar / env 做轻微扩展：

- `/opt/dockerMount/java/app/`
  - `conf/`：Spring Boot 外部配置（如 `application.yml`，如仍需外挂）。
  - `logs/`：日志挂载目录。
  - `jars/`：**过渡期仍可保留**，但镜像方案中不再强依赖。
  - `package/`：旧 jar 方案上传目录（兼容）。
  - `backup/`：旧 jar 方案备份目录（兼容）。
  - `images/`：**新增**，用于保存 `docker save` 导出的镜像 tar。
  - `env/`：**新增**，保存 `env.dev` / `env.uat` / `env.prod` 等环境变量文件。

- `/home/dockerFile/java/`
  - `docker-compose.yml`：可演进为基于镜像 tag 启动容器的 compose 文件。
  - 也可以选择：**镜像方案阶段先用 `docker run`，后续再改造 compose**。

---

## 四、Docker 镜像设计原则

### 1. 镜像内容

- 仅包含：
  - JRE（例如 `openjdk:8-jre-alpine` 或其他兼容基础镜像）。
  - 应用 jar：`/app/ruoyi-admin.jar`。
- 不在镜像内部写死数据库、Redis 等环境信息，只保留：
  - `EXPOSE 8080`（以及可选调试端口 5005）。
  - `ENTRYPOINT` / `CMD`：`java -jar /app/ruoyi-admin.jar` 之类命令。

### 2. 配置注入方式

- Spring Boot 配置文件：
  - 继续使用仓库中的 `application.yml` + `application-druid.yml` 等。
  - 如需外部覆盖，仍然可以用挂载目录 `/opt/dockerMount/java/app/conf`。
- 环境变量：
  - Docker 启动时通过 `--env-file` 或 `-e` 注入。
  - 典型变量：
    - `SPRING_PROFILES_ACTIVE=prod`
    - `MYSQL_HOST` / `MYSQL_PORT` / `MYSQL_DATABASE` / `MYSQL_USERNAME` / `MYSQL_PASSWORD`
    - `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD`
    - `CALLBACK_URL` 等。

---

## 五、完整部署流程（方案 B）

以下是从「开发机」到「远程服务器」的一次完整部署流程（假设环境为 `prod`）：

### 步骤 1：本地构建 JAR

> 这一步还是传统 Java 项目的打包：把后端代码编译成一个可运行的 `jar` 包，为后面做 Docker 镜像准备。

1. 在开发机项目根目录执行：
   - `mvn -pl ruoyi-admin -am clean package -DskipTests`
   - 含义：
     - `-pl ruoyi-admin -am`：只指定 `ruoyi-admin` 模块，但会自动把依赖的模块也一起构建。
     - `clean package`：先清理旧产物，再重新打包。
     - `-DskipTests`：跳过单元测试，加快打包速度（生产环境一般已有其他测试保障）。
2. 生成产物：
   - `ruoyi-admin/target/ruoyi-admin.jar`

> 与当前 `deploy_backend.sh` 的第一步一致，可以复用已有逻辑，只是后续改为构建镜像而不是上传 jar。

### 步骤 2：本地构建 Docker 镜像

> 这一步是把刚才打好的 `jar` 包「封装」进一个 Docker 镜像里，相当于做出一个“可复制、可版本化的运行环境”。

1. 使用 `deploy-remote/DockerFile` 或新建更适配的 Dockerfile，执行：
   - `docker build -t ruoyi-admin:prod-<版本号或时间戳> -f deploy-remote/DockerFile .`
   - 含义：
     - `docker build`：构建镜像。
     - `-t ruoyi-admin:prod-<版本号或时间戳>`：给镜像起一个名字（`ruoyi-admin`）和版本（tag），例如：`ruoyi-admin:prod-20260203-1a2b3c`。
     - `-f deploy-remote/DockerFile`：指定使用哪个 Dockerfile。
     - `.`：构建上下文是当前目录（Dockerfile 中 COPY 时的相对路径以此为基准）。
2. 镜像命名建议：
   - `ruoyi-admin:<环境>-<日期>-<短 hash>`  
   例如：`ruoyi-admin:prod-20260203-1a2b3c`，方便回滚和追踪。

### 步骤 3：本地导出镜像为 tar

> 这一步是把本地构建好的镜像打成一个 `tar` 压缩包文件，方便通过 `scp` 上传到远程服务器。可以理解为：**把“镜像”变成一个文件**。

1. 执行：
   - `docker save -o ruoyi-admin-prod-20260203-1a2b3c.tar ruoyi-admin:prod-20260203-1a2b3c`
   - 含义：
     - `docker save`：导出已有镜像。
     - `-o ruoyi-admin-prod-20260203-1a2b3c.tar`：导出到当前目录的这个 tar 文件。
     - `ruoyi-admin:prod-20260203-1a2b3c`：指定刚刚构建的镜像名和 tag。
2. 输出文件：
   - 存放在本地 `deploy-remote/` 目录或临时目录中。

### 步骤 4：准备环境变量文件

> 这一步是给容器准备好“配置文件”，但形式是环境变量，而不是 yml：  
> 不同环境（uat / prod）有不同的数据库地址、账号、回调地址等，就在不同的 `env.xxx` 文件里写。

1. 在本地为不同环境准备 env 文件，例如：
   - `deploy-remote/env.prod`：
     - 从现有 `env.remote` 提取 / 复制相关变量：
       - `MYSQL_HOST` / `MYSQL_PORT` / `MYSQL_DATABASE` / `MYSQL_USERNAME` / `MYSQL_PASSWORD`
       - `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD`
       - `CALLBACK_URL`
       - `SPRING_PROFILES_ACTIVE=prod`
2. 通过 `scp` 上传到远程：
   - `scp env.prod root@<REMOTE_HOST>:/opt/dockerMount/java/app/env/env.prod`
   - 含义：
     - `scp`：安全复制命令（secure copy），用来在本机和远程服务器之间传文件。
     - `env.prod`：本地文件名。
     - `root@<REMOTE_HOST>:/opt/.../env.prod`：远程服务器上存放 env 文件的路径。

### 步骤 5：上传镜像 tar 到远程

> 这一步就是把刚才生成的镜像 `tar` 文件，复制到远程服务器指定目录中，为后续 `docker load` 做准备。

1. 上传：
   - `scp ruoyi-admin-prod-20260203-1a2b3c.tar root@<REMOTE_HOST>:/opt/dockerMount/java/app/images/`
2. 日后可按时间或版本清理旧的 tar 文件。

### 步骤 6：远程加载镜像

> 这一步在远程服务器上执行：  
> 用 `docker load` 从 `tar` 文件中“恢复”出真正的 Docker 镜像，让服务器本地 Docker 能认识这张镜像。

1. SSH 到远程服务器：
   - `ssh root@<REMOTE_HOST>`
   - 含义：登录到目标服务器上，后续命令在服务器上执行。
2. 执行：
   - `docker load -i /opt/dockerMount/java/app/images/ruoyi-admin-prod-20260203-1a2b3c.tar`
   - 含义：
     - `docker load`：从 `tar` 文件加载镜像。
     - `-i`：指定输入文件路径。
3. 确认镜像：
   - `docker images | grep ruoyi-admin`
   - 含义：
     - `docker images`：列出当前机器上的所有镜像。
     - `grep ruoyi-admin`：只显示包含 `ruoyi-admin` 关键字的行，方便确认镜像是否加载成功。

### 步骤 7：基于新镜像启动容器

#### 方式 A：直接 `docker run`（推荐作为第一步改造）

- 在远程执行类似命令（示意）：

```bash
docker stop ruoyi-admin || true
docker rm ruoyi-admin || true

docker run -d \
  --name ruoyi-admin \
  --restart=always \
  --env-file /opt/dockerMount/java/app/env/env.prod \
  -p 8080:8080 \
  -v /opt/dockerMount/java/app/logs:/app/logs \
  -v /opt/dockerMount/java/app/conf:/app/conf \
  ruoyi-admin:prod-20260203-1a2b3c
```

- 逐行解释：
  - `docker stop ruoyi-admin || true`：如果有同名容器先停掉（没有也不会报错）。
  - `docker rm ruoyi-admin || true`：删除旧容器，避免名字冲突。
  - `docker run -d \`：以守护进程模式（后台）启动容器。
  - `--name ruoyi-admin`：容器名字，方便后面 `docker logs`, `docker stop` 等命令。
  - `--restart=always`：容器异常退出后自动重启，适合生产环境。
  - `--env-file .../env.prod`：指定刚才上传的环境变量文件，让 Spring Boot 读到正确的配置。
  - `-p 8080:8080`：把宿主机 8080 端口映射到容器内 8080 端口，对外提供 HTTP 服务。
  - `-v /opt/.../logs:/app/logs`：把服务器的 logs 目录挂载到容器的 `/app/logs`，日志持久化。
  - `-v /opt/.../conf:/app/conf`：如需要外部配置文件，可将宿主机配置挂载进容器。
  - `ruoyi-admin:prod-20260203-1a2b3c`：指定要运行的镜像和版本（tag）。

- 日后可将该命令写进远程的 shell 脚本（例如 `/home/dockerFile/java/run_ruoyi_admin.sh`），由本地脚本通过 `ssh` 调用。

#### 方式 B：演进为基于镜像的 docker-compose

- 在 `/home/dockerFile/java/docker-compose.yml` 中，将 `build: .` 改为使用镜像：
  - `image: ruoyi-admin:prod-20260203-1a2b3c`
- 并添加：
  - `env_file: /opt/dockerMount/java/app/env/env.prod` 或 `environment` 字段。
- 本地脚本在上传镜像并 `docker load` 后，通过：
  - `ssh root@REMOTE_HOST "cd /home/dockerFile/java && docker compose up -d"`
  启动服务。

> 改造顺序建议：先用 `docker run` 探通镜像方案 → 再逐步让 compose 也使用镜像，而不再依赖挂载 jar。

### 步骤 8：健康检查与回滚

1. 健康检查逻辑可以沿用当前 `deploy_backend.sh` 的思路：
   - 调用 `HEALTH_CHECK_URL`（如 `http://47.95.33.13:180/api/check/c1`）。
   - 返回 `200` 且 body 为 `0` 视为成功。
2. 回滚方案：
   - **镜像维度回滚**：预先保留前一版本镜像 tag（例如 `ruoyi-admin:prod-20260201-xxxxxx`），回滚时：
     - 停当前容器 → 用旧 tag 重新 `docker run` / `docker compose up`。
   - **兼容旧 jar 方案**（过渡期）：
     - 在紧急情况下仍可用现有 `deploy_backend.sh` + jar 方式回滚。

---

## 六、本地一键脚本的改造思路（与现有 deploy_backend.sh 的关系）

> 本节只给出设计思路，不直接给出脚本实现代码，方便后续按需要落地。

### 1. 新增脚本：`deploy_backend_docker.sh`

建议在 `deploy-remote/` 下新增一个专门针对镜像流程的脚本，职责：

1. 解析参数：
   - `--env`：`dev` / `uat` / `prod`。
   - `--host` 或使用配置中的服务器列表（后续可扩展多台）。
2. 本地构建：
   - `mvn clean package -DskipTests`
   - `docker build` 产出镜像（包含环境维度与版本号的 tag）。
   - `docker save` 到 tar 文件。
3. 上传：
   - `scp` tar 到 `/opt/dockerMount/java/app/images/`。
   - `scp` 对应 `env.<env>` 到 `/opt/dockerMount/java/app/env/`。
4. 远程执行：
   - `docker load -i ...`。
   - 停旧容器、启新容器（`docker run` 或 `docker compose up -d`）。
5. 健康检查与失败回滚：
   - 调用 `/api/check/c1`。
   - 如果失败：
     - 使用上一个镜像 tag 回滚（或暂时退回到 jar 方案）。

### 2. 保留现有 `deploy_backend.sh` 作为过渡/应急手段

- 在镜像方案稳定前：
  - 可以先在测试环境（UAT）全面使用镜像方案。
  - 生产环境保留 jar 方案脚本作为 fallback。
- 当镜像部署方案稳定后：
  - 将 `deploy_backend_docker.sh` 升级为主流部署入口。
  - `deploy_backend.sh` 仅作为历史/应急脚本保留或逐步下线。

---

## 七、环境配置文件的拆分建议

结合现有的：

- `env.local`：本地开发（非 Docker）使用。
- `env.remote`：远程部署使用。

建议改造为：

- 本地开发：
  - 保持 `env.local`，继续用于 `start-local.sh` 或 IDE 运行。
- 远程部署：
  - 将 `env.remote` 拆分为（或重命名）：
    - `env.uat`：测试/预发布环境。
    - `env.prod`：正式生产环境。
  - 内容结构与现在类似，只是根据环境修改实际值。
- Docker 使用：
  - 将 `env.uat` / `env.prod` 上传到 `/opt/dockerMount/java/app/env/`。
  - 容器启动时通过 `--env-file` 指定。

---

## 八、实施顺序建议

1. **阶段 1：设计 & 准备**
   - 确定镜像命名规范、环境名（dev/uat/prod）及对应服务器 IP。
   - 确定 Dockerfile 内容（保证镜像内能跑 `ruoyi-admin.jar`）。
   - 在远程服务器创建 `images/`、`env/` 目录。
2. **阶段 2：UAT 环境先行试点**
   - 在 UAT 环境上按本文流程手工执行一次：
     - 本地 build 镜像 → save → scp → load → docker run。
   - 验证业务功能与监控、日志等是否正常。
3. **阶段 3：编写 `deploy_backend_docker.sh` 一键脚本**
   - 将手工步骤固化为脚本：参数化环境 & 服务器。
   - 增加健康检查与简单回滚逻辑。
4. **阶段 4：推广到生产环境**
   - 先少量发布 / 灰度（如只有一台 prod 服务器用镜像方案）。
   - 稳定后逐步替换所有生产节点。
5. **阶段 5：逐步弱化 jar 直传方案**
   - 保留 `deploy_backend.sh` 作为应急手段。
   - 新版本主要通过镜像部署。

---

## 九、小结

- 通过本方案，你的后端部署将从「jar + docker-compose」升级为「标准 Docker 镜像部署」：
  - 镜像在本地构建、打 tag，有利于版本管理与回滚。
  - 远程只负责 `docker load` + 启动，服务器压力与复杂度较低。
- 环境区分采用业界主流的：
  - `spring.profiles.active` + 多 profile 配置文件。
  - 配合环境变量管理 DB/Redis 等敏感与强环境相关配置。
- 现有脚本与目录结构可以平滑复用，不需要推倒重来：
  - 只是把「上传 jar + 替换」改造成「上传镜像 tar + load + run」。

后续如需，我可以基于本方案直接帮你补全：
- 新的 Dockerfile 示例；
- `deploy_backend_docker.sh` 脚本实现；
- 针对 dev/uat/prod 的 env 文件模板。


