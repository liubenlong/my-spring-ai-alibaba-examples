package com.company.helloworldonemodel;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Flux;

@SpringBootTest
class HelloWorldOneModelApplicationTests {

    @Test
    void testQwen(@Autowired DashScopeChatModel dashScopeChatModel) {
        String result = dashScopeChatModel.call("你是谁？");
        System.out.println(result);
    }


    @Test
    void testQwenStream(@Autowired DashScopeChatModel dashScopeChatModel) {
        Flux<String> stream = dashScopeChatModel.stream("你是谁？");
        stream.toIterable().forEach(System.out::println);
    }


    @Test
    void testChatClient(@Autowired ChatClient.Builder builder) {
        ChatClient build = builder.build();
        String content = build.prompt().user("你是谁？").call().content();
        System.out.println(content);
    }


    @Test
    void testChatClientStream(@Autowired ChatClient.Builder builder) {
        ChatClient build = builder.build();
        Flux<String> content = build.prompt().user("你是谁？").stream().content();
        content.toIterable().forEach(System.out::println);
    }





}
