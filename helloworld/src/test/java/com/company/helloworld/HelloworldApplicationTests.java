package com.company.helloworld;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import org.junit.jupiter.api.Test;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;
import reactor.core.publisher.Flux;

@SpringBootTest
class HelloworldApplicationTests {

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
        ChatClient chatClient = builder.build();
        String content = chatClient.prompt().user("你是谁？").call().content();
        System.out.println(content);
    }


    /*
    项目只配置了一个模型时，可以这样写。
    如果是多个，则需要通过`ChatClient.builder(chatModel)`传入chatModel
    */
//    @Test
//    void testChatClientStream(@Autowired ChatClient.Builder builder) {
//        ChatClient chatClient = builder.build();
//        Flux<String> content = chatClient.prompt().user("你是谁？").stream().content();
//        content.toIterable().forEach(System.out::println);
//    }


    @Test
    void testDashScopeChatModel(@Autowired DashScopeChatModel chatModel) {
        ChatClient chatClient = ChatClient.builder(chatModel).build();
        String response = chatClient.prompt().user("你是谁？用的什么模型？").call().content();
        System.out.println(response);
    }

    @Test
    void testAnthropicChatModel(@Autowired AnthropicChatModel anthropicChatModel) {
        ChatClient chatClient = ChatClient.builder(anthropicChatModel).build();
        String response = chatClient.prompt().user("你是谁？用的什么模型？").call().content();
        System.out.println(response);
    }


    /**
     * 设置Options。
     * 可以代码配置，也可以yml文件里配置
     *
     * @param chatModel
     */
    @Test
    void testOptionis(@Autowired DashScopeChatModel chatModel) {
        ChatClient chatClient = ChatClient.builder(chatModel)
                .defaultOptions(ChatOptions.builder().temperature(0.5).model("deepseek-v3").build()).build();

        String response = chatClient.prompt().user("你是谁？用的什么模型？").call().content();
        System.out.println(response);
    }




    /**
     * 系统提示词
     *
     * @param chatModel
     */
    @Test
    void testPrompt(@Autowired DashScopeChatModel chatModel) {
        ChatClient chatClient = ChatClient.builder(chatModel)
                .defaultSystem("你是资深法律顾问，请根据你的专业知识进行回答") // 这里是系统公共提示词
                .defaultOptions(ChatOptions.builder().temperature(0.5).model("deepseek-v3").build()).build();

        String response = chatClient
                .prompt()
                .user("你如何看待吸毒记录封存？") // 用户提示词
                .call().content();
        System.out.println(response);

        System.out.println("====================================");

        String response1 = chatClient
                .prompt()
                .system("你是一位农民。")// 单独为当前对话的系统提示词
                .user("你如何看待吸毒记录封存？") // 用户提示词
                .call().content();
        System.out.println(response1);
    }



    /**
     * 系统提示词--占位符
     *
     * @param chatModel
     */
    @Test
    void testPrompt1(@Autowired DashScopeChatModel chatModel) {
        ChatClient chatClient = ChatClient.builder(chatModel)
                .defaultSystem("你是{role}，请根据你的专业知识进行回答") // 这里是系统公共提示词
                .defaultOptions(ChatOptions.builder().temperature(0.5).model("deepseek-v3").build()).build();

        String response = chatClient
                .prompt()
                .system(p -> p.param("role", "资深律师"))
                .user("你如何看待吸毒记录封存？") // 用户提示词
                .call().content();
        System.out.println(response);

        System.out.println("====================================");

        String response1 = chatClient
                .prompt()
                .system(p -> p.param("role", "警察"))
                .user("你如何看待吸毒记录封存？") // 用户提示词
                .call().content();
        System.out.println(response1);
    }


    /**
     * 系统提示词--加载外部文件提示词
     *
     * @param chatModel
     */
    @Test
    void testPrompt2(@Autowired DashScopeChatModel chatModel, @Value("classpath:prompt/myPrompt.txt")Resource resource) {
        ChatClient chatClient = ChatClient.builder(chatModel)
                .defaultSystem(resource) // 这里是系统公共提示词
                .defaultOptions(ChatOptions.builder().temperature(0.5).model("deepseek-v3").build()).build();

        String response = chatClient
                .prompt()
                .system(p -> p.param("role", "资深律师"))
                .user("你如何看待吸毒记录封存？") // 用户提示词
                .call().content();
        System.out.println(response);

    }



}
