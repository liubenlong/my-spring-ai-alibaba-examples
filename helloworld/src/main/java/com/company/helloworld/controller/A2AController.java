/*
 * Copyright 2024-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.company.helloworld.controller;

import com.company.helloworld.bo.AiJob;
import com.company.helloworld.service.TicketService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;


@RestController
@RequestMapping("/a2a")
public class A2AController {

    @Autowired
    ChatClient planningChatClient;
    @Autowired
    ChatClient botChatClient;


    /**
     * 响应式编程
     *
     * @param query
     * @return
     */
    @GetMapping(value = "/fluxtest", produces = "text/stream;charset=UTF8")
    public Flux<String> fluxtest(@RequestParam(value = "query") String query) {
        Sinks.Many<String> sink = Sinks.many().unicast().onBackpressureBuffer();

        // 异步任务，持有 sink 引用，持续推送
        CompletableFuture.runAsync(() -> {
            try {
                sink.tryEmitNext("正在计划任务<br/>");

                // ==================== 这里开始就是你的 Agent 逻辑 ====================

                // 1. 可以先做一些前置思考（很多 UI 都喜欢看到这一步）
                sink.tryEmitNext("正在分析问题...<br/>");
                Thread.sleep(800);

                // 2. 这里是你真正的「思考/工具调用」核心逻辑
                //    现在我先用模拟演示，后面会给你贴真实 Grok + function calling 版
                sink.tryEmitNext("检测到需要实时信息，正在调用搜索工具...<br/>");
                Thread.sleep(1200);

                sink.tryEmitNext("工具返回：2025年12月07日，Bitcoin 价格约为 $102,345（模拟数据）<br/>");
                Thread.sleep(800);

                sink.tryEmitNext("正在综合信息生成最终答案...<br/>");
                Thread.sleep(1000);

                sink.tryEmitNext("""
                        <strong>最终答案：</strong><br/>
                        根据最新数据，Bitcoin 当前价格约为 $102,345。<br/>
                        过去 24 小时涨幅 3.8%，市值排名第一。<br/>
                        <br/>
                        （如果需要更详细的技术分析或图表，请继续问我）<br/>""");

                // ==================== 结束 ====================

                sink.tryEmitComplete();

            } catch (Exception e) {
                sink.tryEmitError(e);
            }
        });

        return sink.asFlux();
    }


    /**
    * A2A
    * */
    @GetMapping(value = "/call", produces = "text/stream;charset=UTF8")
    public Flux<String> call(@RequestParam(value = "query") String query) {
        Sinks.Many<String> sink = Sinks.many().unicast().onBackpressureBuffer();

        // 异步任务，持有 sink 引用，持续推送
        CompletableFuture.runAsync(() -> {
            try {
                AiJob.Job job = planningChatClient.prompt().user(query).call().entity(AiJob.Job.class);

                switch (Objects.requireNonNull(job).jobType()) {
                    case CANCLE -> {
                        System.out.println(job);
                        if (job.keyInfos().isEmpty()) {
                            sink.tryEmitNext("请输入姓名和预定号。");
                        } else {
                            sink.tryEmitNext("退票成功。");
                        }
                    }
                    case QUERY -> {
                        System.out.println(job);
                        sink.tryEmitNext("正在查询。。。");
                    }
                    case OTHER -> {
                        System.out.println(job);
                        Flux<String> content = botChatClient.prompt().user(query).stream().content();
                        content.doOnNext(sink::tryEmitNext) // 推送每条AI流信息
                                .doOnComplete(sink::tryEmitComplete)
                                .subscribe();
                    }
                    default -> {
                        System.out.println(job);
                        sink.tryEmitNext("解析失败！");
                    }
                }
            } catch (Exception e) {
                sink.tryEmitError(e);
            }
        });

        return sink.asFlux();
    }



}
