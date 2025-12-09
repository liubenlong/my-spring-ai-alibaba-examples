package com.company.helloworld;


import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.memory.jdbc.MysqlChatMemoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.core.io.Resource;

import java.util.List;

@SpringBootTest
class MemoryTests {


    private final InMemoryChatMemoryRepository chatMemoryRepository = new InMemoryChatMemoryRepository();

    private final int MAX_MESSAGES = 10;
    private final MessageWindowChatMemory messageWindowChatMemory = MessageWindowChatMemory.builder()
            .chatMemoryRepository(chatMemoryRepository)
            .maxMessages(MAX_MESSAGES)
            .build();

    /**
     * 内存记忆
     * mysql记忆参考：MysqlMemoryController
     *
     * @param chatModel
     */
    @Test
    void test1(@Autowired DashScopeChatModel chatModel, @Value("classpath:prompt/myPrompt.txt") Resource resource) {
        String conversationId = "1111";
        ChatClient chatClient = ChatClient.builder(chatModel)
                .defaultAdvisors(  // 拦截器
                        new SimpleLoggerAdvisor()  // 日志
                        , MessageChatMemoryAdvisor.builder(messageWindowChatMemory).build() // 添加内存记忆
                )
                .defaultSystem(resource) // 这里是系统公共提示词
                .defaultOptions(ChatOptions.builder().temperature(0.8).model("deepseek-v3").build()).build();

        String response = chatClient
                .prompt()
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId)) // 添加唯一标识CONVERSATION_ID，所有记录都与此挂钩
                .system(p -> p.param("role", "资深律师"))
                .user("我国宪法有几条内容？只输出条数.") // 用户提示词
                .call().content();
        System.out.println(response);

        String response1 = chatClient
                .prompt()
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId))
                .system(p -> p.param("role", "资深律师"))
                .user("我国民法典有几条内容?只输出条数.") // 用户提示词
                .call().content();
        System.out.println(response1);

        String response2 = chatClient
                .prompt()
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId))
                .system(p -> p.param("role", "资深律师"))
                .user("刚问了你几部法律问题？") // 用户提示词
                .call().content();
        System.out.println(response2);


        List<Message> messages = messageWindowChatMemory.get(conversationId);
        System.out.println(messages);

    }




}
