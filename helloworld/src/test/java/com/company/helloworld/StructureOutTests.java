package com.company.helloworld;


import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.memory.jdbc.JdbcChatMemoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@SpringBootTest
class StructureOutTests {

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

        Address address = chatClient
                .prompt()
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId)) // 添加唯一标识CONVERSATION_ID，所有记录都与此挂钩
                .system("从文本中提取收货地址信息")
                .user("北京市朝阳区南大街3号，刘邦，18645672342收") // 用户提示词
                .call()
                .entity(Address.class);
        System.out.println(address);


    }

    public record Address(
            String name,
            String phone,
            String province,
            String city,
            String district,
            String detail

    ) {
    }


}
