package com.company.helloworld;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.company.helloworld.advisor.MyAdvisor;
import org.junit.jupiter.api.Test;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;
import reactor.core.publisher.Flux;

import java.util.Arrays;
import java.util.List;

@SpringBootTest
class AdvisorTests {


    /**
     * advisor
     *
     * @param chatModel
     */
    @Test
    void test1(@Autowired DashScopeChatModel chatModel, @Value("classpath:prompt/myPrompt.txt")Resource resource) {
        ChatClient chatClient = ChatClient.builder(chatModel)
                .defaultAdvisors(  // 拦截器
                        new SimpleLoggerAdvisor()  // 日志
//                        , new SafeGuardAdvisor(List.of("吸毒")) // 敏感词
                        , new MyAdvisor()
                )
                .defaultSystem(resource) // 这里是系统公共提示词
                .defaultOptions(ChatOptions.builder().temperature(0.8).model("deepseek-v3").build()).build();

        String response = chatClient
                .prompt()
                .system(p -> p.param("role", "资深律师"))
                .user("你如何看待吸毒记录封存？") // 用户提示词
                .call().content();
        System.out.println(response);

    }



}
