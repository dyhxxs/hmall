package com.dyh.gateway.routers;

import cn.hutool.json.JSONUtil;
import com.alibaba.cloud.nacos.NacosConfigManager;
import com.alibaba.nacos.api.config.listener.Listener;
import com.alibaba.nacos.api.exception.NacosException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionWriter;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import javax.annotation.PostConstruct;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executor;

@Component
@Slf4j
@RequiredArgsConstructor
public class DynamicRouteLoader {
    private final NacosConfigManager nacosConfigManager;
    private final RouteDefinitionWriter routeDefinitionWriter;

    private final String dataId = "gateway.json";
    private final String group = "DEFAULT_GROUP";

    private final Set<String> routeIds = new HashSet<>();
    @PostConstruct
    public void initRouteLoader() throws NacosException {
//        项目启动时，先加载一次配置，并且添加监听，每次更新配置时，都会调用processConfigInfo方法
        log.info("initRouteLoader");
        String configInfo = nacosConfigManager.getConfigService()
                .getConfigAndSignListener(dataId, group, 5000, new Listener() {
                    @Override
                    public Executor getExecutor() {
                        return null;
                    }

                    @Override
                    public void receiveConfigInfo(String s) {
//2.监听到配置更新时，会调用此方法，我们只需要在此方法中更新路由表即可。
                        log.info("receiveConfigInfo:{}", s);
                        updateConfigInfo(s);
                    }
                });
//        3.第一次加载配置时，也会调用此方法，我们只需要在此方法中更新路由表即可。
        log.info("initRouteLoader:{}", configInfo);
        updateConfigInfo(configInfo);
    }
    public void updateConfigInfo(String configInfo) {
        log.debug("updateConfigInfo:{}", configInfo);
//1.解析配置信息，转换为RouteDefinition对象，然后添加到路由定义列表中
        List<RouteDefinition> routeDefinitions = JSONUtil.toList(configInfo, RouteDefinition.class);
//2.删除旧的路由表
       routeIds.forEach(routeId -> {
            routeDefinitionWriter.delete(Mono.just(routeId)).subscribe();
       });
        routeIds.clear();
// 3更新路由
        routeDefinitions.forEach(routeDefinition -> {
//            3.1更新路由信息
            routeDefinitionWriter.save(Mono.just(routeDefinition)).subscribe();
//            3.2记录路由id，便于后续删除
            routeIds.add(routeDefinition.getId());
        });

    }
}

