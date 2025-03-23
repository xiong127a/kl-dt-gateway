package com.zb.kl.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@RestController
public class StockPriceController {
    private final ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>());
    // 创建一个 Sink，用于生成实时数据流
//    private final Sinks.Many<String> stockPriceSink = Sinks.many().replay().latest();

    // 模拟每秒钟生成一个新的股票价格
    /*public StockPriceController() {
        Flux.interval(Duration.ofSeconds(1))
                // 每隔1秒生成数据
                .map(sequence -> "Stock Price: $" + (100 + new Random().nextInt(50)))
                // 随机生成价格
                .doOnNext(stockPriceSink::tryEmitNext) // 将股票价格推送到Sink中
                .subscribe();
    }*/

    // 创建一个接口来提供实时股票价格流
    @GetMapping("/realtime-stock-prices")
    public Flux<String> getRealtimeStockPrices() {
        Sinks.Many<String> stockPriceSink = Sinks.many().replay().latest();

        threadPoolExecutor.submit(() -> {
            for (int i = 0; i < 5; i++) {
                stockPriceSink.tryEmitNext(String.format("一共5条消息，这是第%d条",i));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                if (i == 4){
                    stockPriceSink.tryEmitComplete();
                }
            }
        });

        return stockPriceSink.asFlux();
        // 订阅Sink，获取实时数据流
    }
}