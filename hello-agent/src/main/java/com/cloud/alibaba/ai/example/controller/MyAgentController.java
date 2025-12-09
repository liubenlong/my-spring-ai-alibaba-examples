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

package com.cloud.alibaba.ai.example.controller;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.agent.hook.hip.HumanInTheLoopHook;
import com.alibaba.cloud.ai.graph.agent.hook.hip.ToolConfig;
import com.alibaba.cloud.ai.graph.checkpoint.savers.MemorySaver;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.cloud.alibaba.ai.example.bo.ResponseFormat;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;


@RestController
@RequestMapping("/agent")
public class MyAgentController {


    String SYSTEM_PROMPT = """
            You are an expert weather forecaster, who speaks in puns.
            
            You have access to two tools:
            
            - get_weather_for_location: use this to get the weather for a specific location
            - get_user_location: use this to get the user's location
            
            If a user asks you for the weather, make sure you know the location.
            If you can tell from the question that they mean wherever they are,
            use the get_user_location tool to find their location.
            """;


    private final ReactAgent reactAgent;


    // 初始化 ChatModel
    DashScopeApi dashScopeApi = DashScopeApi.builder()
            .apiKey(System.getenv("AI_DASHSCOPE_API_KEY"))
            .build();

    ChatModel chatModel = DashScopeChatModel.builder()
            .dashScopeApi(dashScopeApi)
            /*
            https://github.com/alibaba/spring-ai-alibaba/issues/3178:
            starter 里默认设置模型，意义在于自动装配，就是根据配置自动装配 bean。如果你要自己构建 bean 了，我理解就不用 starer 依赖了，直接用 spring-ai-alibaba-dashscope 就行了
暂时设计上是这样的，显式通过 options 构建时需要指定 model。文档稍晚更新一下
             */
            .defaultOptions(DashScopeChatOptions.builder()
                    .withTemperature(0.7)    // 控制随机性
                    .withMaxToken(2000)      // 最大输出长度
                    .withTopP(0.9)           // 核采样参数
                    .withModel("qwen-plus")
                    .build())

            .build();

    public MyAgentController(ReactAgent reactAgent) {
        this.reactAgent = reactAgent;
    }

    @GetMapping(value = "/firstAgent", produces = "text/stream;charset=UTF8")
    public String firstAgent(@RequestParam(value = "query") String query) throws GraphRunnerException {

        ToolCallback weatherTool = FunctionToolCallback.builder("get_weather", new WeatherTool())
                .description("Get weather for a given city")
                .inputType(String.class)
                .build();

        // 创建 agent
        ReactAgent agent = reactAgent.builder()
                .name("weather_agent")
                .model(chatModel)
                .tools(weatherTool)
                .systemPrompt("You are a helpful assistant")
                .saver(new MemorySaver())
                .build();

// 运行 agent
        AssistantMessage response = agent.call("what is the weather in San Francisco");
        return response.getText();
    }


    @GetMapping(value = "/secondAgent", produces = "text/stream;charset=UTF8")
    public void secondAgent(@RequestParam(value = "query") String query) throws GraphRunnerException {
        ToolCallback getWeatherTool = FunctionToolCallback
                .builder("getWeatherForLocation", new WeatherForLocationTool())
                .description("Get weather for a given city")
                .inputType(String.class)
                .build();

        ToolCallback getUserLocationTool = FunctionToolCallback
                .builder("getUserLocation", new UserLocationTool())
                .description("Retrieve user location based on user ID")
                .inputType(String.class)
                .build();

// 创建 hook
        HumanInTheLoopHook humanInTheLoopHook = HumanInTheLoopHook.builder()
                .approvalOn("getWeatherForLocation", ToolConfig.builder().description("Please confirm tool execution.").build())
                .build();

// 创建 agent
        ReactAgent agent = reactAgent.builder()
                .name("weather_agent")
                .model(chatModel)
                /*
                TDOO 加上humanInTheLoopHook报错：
                org.springframework.ai.retry.NonTransientAiException: 400 - {"request_id":"362474f7-6c91-4f9a-88e4-4c060db15f8d","code":"InvalidParameter","message":"<400> InternalError.Algo.InvalidParameter: An assistant message with \"tool_calls\" must be followed by tool messages responding to each \"tool_call_id\". The following tool_call_ids did not have response messages: message[3].role"}
                 */
//                .hooks(humanInTheLoopHook)
                .tools(getWeatherTool, getUserLocationTool)
                .systemPrompt(SYSTEM_PROMPT)
                .outputType(ResponseFormat.class)
                .saver(new MemorySaver())
                .build();


        RunnableConfig runnableConfig = RunnableConfig.builder().threadId("1234567890").build();

// 第一次调用
        AssistantMessage response = agent.call("what is the weather in 北京 today.", runnableConfig);

        System.out.println(response.getText());
// 第二次调用
        AssistantMessage response1 = agent.call("How about the weather tomorrow", runnableConfig);
        System.out.println(response1.getText());
    }


    @GetMapping(value = "/shi", produces = "text/stream;charset=UTF8")
    public void shi(@RequestParam(value = "query") String query) throws GraphRunnerException {
        String customSchema = """
                请按照以下JSON格式输出：
                {
                "title": "标题",
                "content": "内容",
                "style": "风格"
                }
                """;

        ReactAgent agent = ReactAgent.builder()
                .name("schema_agent")
                .model(chatModel)
                .saver(new MemorySaver())
                .outputSchema(customSchema)
                .build();

        AssistantMessage message = agent.call("帮我写一首关于春天的诗歌。");
        System.out.println(message.getText());


        Optional<OverAllState> result = agent.invoke("帮我写一首诗。");

        if (result.isPresent()) {
            OverAllState state = result.get();
            // 访问消息历史
            List<Message> messages = state.value("messages", new ArrayList<>());
            // 访问其他状态信息
            System.out.println(messages);
        }
    }


    // 定义天气查询工具
    public class WeatherTool implements BiFunction<String, ToolContext, String> {
        @Override
        public String apply(String city, ToolContext toolContext) {
            return "It's always sunny in " + city + "!";
        }
    }

    // 天气查询工具
    public class WeatherForLocationTool implements BiFunction<String, ToolContext, String> {
        @Override
        public String apply(
                @ToolParam(description = "The city name") String city,
                ToolContext toolContext) {
            return "It's always sunny in " + city + "!";
        }
    }

    // 用户位置工具 - 使用上下文
    public class UserLocationTool implements BiFunction<String, ToolContext, String> {
        @Override
        public String apply(
                @ToolParam(description = "User query") String query,
                ToolContext toolContext) {
            // 从上下文中获取用户信息
            String userId = (String) toolContext.getContext().get("user_id");
            return "1".equals(userId) ? "Florida" : "San Francisco";
        }
    }


}
