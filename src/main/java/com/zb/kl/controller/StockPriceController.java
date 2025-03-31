package com.zb.kl.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Slf4j
@RestController
public class StockPriceController {
    private static final String resultPattern = "</think>";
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

    public static void main(String[] args) {
       try {
           test();
       }catch (Exception e){
           e.printStackTrace();
       }

        System.out.println(1);

//        String r = "ABc";
//        String replace = r.replace("c", "C");
//        System.out.println();
//
//
//        String content = "<think>\n好的，我现在需要处理用户的请求：“介绍一下自己”。首先，用户希望我自我介绍，作为MagicAIAgent，我需要说明自己的功能和能力。让我仔细分析需要使用哪些工具。\n\n首先，用户提到的工具包括magicAgentTool、fileSaver、browserUse、baiduSearch和terminate。不过当前可用的工具里没有magicAgentTool，可能是一个笔误或者用户提到的其他工具？看提供的tools列表，主要有browserUse、fileSaver、baiduSearch和terminate。所以可能用户想让我用这些工具来辅助介绍自己？\n\n不过自我介绍一般不需要调用外部工具，除非需要展示特定功能。例如，如果用户要求我介绍时展示保存文件或浏览器操作的例子，可能需要调用工具。但当前用户的请求比较笼统，只是“介绍一下自己”，所以可能不需要立即使用工具，而是直接生成回答。\n\n不过，我需要确保回答中准确描述我的功能和可用的工具。例如，我可以提到能够使用browserUse来浏览网页，fileSaver保存文件，baiduSearch进行搜索等。但不需要实际调用这些工具，除非用户要求具体的演示。\n\n因此，正确的做法是直接生成自我介绍的文本，说明我的能力和可用工具，而不需要调用任何函数。检查是否有可能需要使用工具的情况，比如如果介绍需要动态信息，但通常自我介绍是静态的，所以不需要。因此，接下来应该用terminate工具结束交互，并返回自我介绍的内容。\n</think>\n\n";
//        String[] split = content.split("\n</think>\n\n");
//
//        if (split.length > 1) {
//            String replaced = split[1].replace("\n", "\\n");
//            String result = new StringBuilder()
//                    .append("<result>")
//                    .append(replaced)
//                    .append("</result>")
//                    .toString();
//            System.out.println(result);
//        }
    }

    private static void test() {
        try {
            int i = 1/0;
        } finally {
            log.error("组装工具信息、记忆信息失败1111");
        }
    }
    String string2 = "好的，我现在遇到了一个问题，用户让我通过百度搜索北京今天的天气并返回气温值。我之前尝试使用browserUse工具来导航到百度首页，然后输入搜索词“北京今天的天气”，但遇到了错误。现在需要分析问题并继续处理。";
    String string = "<think>\n" +
            "好的，我现在遇到了一个问题，用户让我通过百度搜索北京今天的天气并返回气温值。我之前尝试使用browserUse工具来导航到百度首页，然后输入搜索词“北京今天的天气”，但遇到了错误。现在需要分析问题并继续处理。\n" +
            "\n" +
            "首先，回顾之前的步骤：首先调用browserUse的navigate动作到百度首页，这成功了。接着尝试用input_text输入搜索词，但返回的错误是“Browser action 'input_text' failed: 0”。这说明在执行输入动作时出现了问题，可能涉及元素索引不正确或者元素没有被正确找到。\n" +
            "\n" +
            "接下来，我需要考虑可能的原因：\n" +
            "\n" +
            "1. **元素索引错误**：在百度首页的搜索框可能不是第一个元素（index 0）。可能需要调整index的值，比如尝试index 1或其他。\n" +
            "\n" +
            "2. **页面加载问题**：在导航到百度后，可能页面元素还没完全加载，导致输入时元素还未就绪，无法进行输入操作。\n" +
            "\n" +
            "3. **动作参数配置问题**：是否有遗漏的参数或者参数类型是否正确？比如，是否需要提供tab_id或者其他参数？\n" +
            "\n" +
            "接下来应该怎么做？\n" +
            "\n" +
            "首先，可能需要再次尝试输入操作，但调整元素索引。例如尝试index为1，因为有时候表单元素可能是在其他元素之后。\n" +
            "\n" +
            "或者，可以尝试先获取页面的元素内容，比如调用get_html或read_links来查看当前页面的结构，从而确定搜索框的正确索引。这可能有助于确认正确的元素位置。\n" +
            "\n" +
            "另一个思路：是否能通过直接使用baiduSearch工具来搜索，避免手动浏览器操作？用户提到的baiduSearch工具可能直接返回搜索结果，这可能更直接。不过需要确认该工具是否存在，并查看其参数要求。\n" +
            "\n" +
            "根据用户提供的工具列表，确实有baiduSearch：执行网络信息检索。所以可能更高效的解决方案是直接调用baiduSearch来搜索“北京今天的天气”，然后解析返回的结果。\n" +
            "\n" +
            "这或许会更直接有效，而不是逐级操作浏览器元素，特别是如果之前的元素定位问题复杂的话。\n" +
            "\n" +
            "因此，现在应尝试使用baiduSearch工具来执行搜索。\n" +
            "\n" +
            "步骤建议：\n" +
            "\n" +
            "1. 使用baiduSearch函数，传入搜索关键词“北京今天的天气”。\n" +
            "2. 获取搜索结果内容，从中提取气温值。\n" +
            "3. 如果结果不包含足够的信息，可能需要进一步处理或提示用户。\n" +
            "\n" +
            "现在需要确认如何调用baiduSearch函数。根据用户提供的工具说明，baiduSearch的描述是“执行网络信息检索”，但具体的函数参数结构没有详细描述。不过根据通常情况，可能需要一个关键词参数。因此，假设参数应包含一个“keywords”字段，或者可能直接传递搜索词。\n" +
            "\n" +
            "由于之前未定义baiduSearch的JSON结构，可能需要用其他方式处理。或者，可能用户提到的baiduSearch可以作为独立函数调用，其参数可能有搜索词。\n" +
            "\n" +
            "即使函数的具体参数不确定，考虑到用户可能期望使用该工具，尝试调用baiduSearch可能是下一步的最佳选择。\n" +
            "\n" +
            "因此，生成调用baiduSearch的tool_call，并传递搜索词作为参数。\n" +
            "\n" +
            "假设其参数包括“query”或“keywords”，所以可能的调用如下：\n" +
            "\n" +
            "{\n" +
            "  \\\\\\\"name\\\\\\\": \\\\\\\"baiduSearch\\\\\\\",\n" +
            "  \\\\\\\"arguments\\\\\\\": {\n" +
            "    \\\\\\\"query\\\\\\\": \\\\\\\"北京今天的天气\\\\\\\"\n" +
            "  }\n" +
            "}\n" +
            "\n" +
            "这样直接执行搜索，可能返回结构化的结果，从而更容易提取温度信息。\n" +
            "\n" +
            "如果成功获取到搜索结果，可以解析返回的数据，如天气信息中的温度部分，然后返回给用户。\n" +
            "\n" +
            "如果仍然遇到问题，可能需要回退继续浏览器操作步骤，并尝试其他索引或调整方法。\n" +
            "\n" +
            "综上所述，现在尝试使用baiduSearch工具以更高效地获取搜索结果，避免浏览器元素定位的问题。\n" +
            "</think>";

    // 创建一个接口来提供实时股票价格流
    @GetMapping("/realtime-stock-prices")
    public Flux<String> getRealtimeStockPrices() {
        Sinks.Many<String> stockPriceSink = Sinks.many().unicast().onBackpressureBuffer();
//        Sinks.Many<String> stockPriceSink = Sinks.many().replay().latest();

        threadPoolExecutor.submit(() -> {
            for (int i = 0; i < 5; i++) {
                stockPriceSink.tryEmitNext(string.replace("\n", "\\n"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                if (i == 4) {
                    stockPriceSink.tryEmitComplete();
                }
            }
        });

        return stockPriceSink.asFlux();
        // 订阅Sink，获取实时数据流
    }


}