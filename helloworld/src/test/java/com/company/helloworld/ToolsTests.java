package com.company.helloworld;


import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.memory.jdbc.JdbcChatMemoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@SpringBootTest
class ToolsTests {

    ChatClient chatClient;

    @BeforeEach
    public void init(@Autowired DashScopeChatModel chatModel,
                     @Autowired ChatMemory chatMemory) {
        chatClient = ChatClient.builder(chatModel)
//                .defaultAdvisors(  // 拦截器
//                        new SimpleLoggerAdvisor()  // 日志
//                        , MessageChatMemoryAdvisor.builder(chatMemory).build() // 添加记忆
//                )
                .build();

    }

    @TestConfiguration
    static class TestConfig {
        @Bean
        ChatMemory chatMemory(@Autowired JdbcChatMemoryRepository jdbcChatMemoryRepository) {
            return MessageWindowChatMemory.builder()
                    .chatMemoryRepository(jdbcChatMemoryRepository)
                    .maxMessages(10)
                    .build();
        }



    }


    /**
     * 结构化输出
     */
    @Test
    void test1() {
        String conversationId = "333";

        Boolean response = chatClient
                .prompt()
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId)) // 添加唯一标识CONVERSATION_ID，所有记录都与此挂钩
                .system("判断用于意图，如果是投诉，返回true, 否则返回false。")
                .user("我要退货") // 用户提示词
                .call()
                .entity(Boolean.class);
        System.out.println(response);


    }


}
