package com.lj.iot.config;

import org.apache.http.client.HttpClient;
import org.apache.http.impl.client.DefaultConnectionKeepAliveStrategy;
import org.apache.http.impl.client.DefaultHttpRequestRetryHandler;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.TimeUnit;


@Lazy(false)
public class RestClient {

    private static RestTemplate restTemplate;

    static {

        // 长连接保持时长30秒

        PoolingHttpClientConnectionManager pollingConnectionManager =

                new PoolingHttpClientConnectionManager(30, TimeUnit.SECONDS);

        //最大连接数

        pollingConnectionManager.setMaxTotal(1000);

        //单路由的并发数
        pollingConnectionManager.setDefaultMaxPerRoute(1000);

        HttpClientBuilder httpClientBuilder = HttpClients.custom();

        httpClientBuilder.setConnectionManager(pollingConnectionManager);

        // 重试次数2次，并开启
        httpClientBuilder.setRetryHandler(new DefaultHttpRequestRetryHandler(1, true));

        // 保持长连接配置，需要在头添加Keep-Alive

        httpClientBuilder.setKeepAliveStrategy(new DefaultConnectionKeepAliveStrategy());

        HttpClient httpClient = httpClientBuilder.build();

        // httpClient连接底层配置clientHttpRequestFactory

        HttpComponentsClientHttpRequestFactory clientHttpRequestFactory =

                new HttpComponentsClientHttpRequestFactory(httpClient);

        // 连接超时时长配置

        clientHttpRequestFactory.setConnectTimeout(15000);

        // 数据读取超时时长配置

        clientHttpRequestFactory.setReadTimeout(15000);

        // 连接不够用的等待时间，不宜过长，必须设置，比如连接不够用时，时间过长将是灾难性的

        clientHttpRequestFactory.setConnectionRequestTimeout(200);

        // 缓冲请求数据，默认值是true。通过POST或者PUT大量发送数据时，建议将此属性更改为false，以免耗尽内存。

        clientHttpRequestFactory.setBufferRequestBody(false);

        restTemplate = new RestTemplate();

        restTemplate.setRequestFactory(clientHttpRequestFactory);

        restTemplate.setErrorHandler(new DefaultResponseErrorHandler());

    }

    private RestClient() {

    }

    public static RestTemplate getClient() {

        return restTemplate;

    }

}


