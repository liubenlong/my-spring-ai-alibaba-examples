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

package com.company.helloworld.config;

import com.alibaba.cloud.ai.autoconfigure.dashscope.DashScopeChatProperties;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.memory.jdbc.MysqlChatMemoryRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;


/**
 * @author yuluo
 * @author <a href="mailto:yuluo08290126@gmail.com">yuluo</a>
 */

@Configuration
public class ToolsConfig {


    /**
     * 任务规划
     * @param chatModel
     * @param mysqlChatMemoryRepository
     * @return
     */
	@Bean
	public ChatClient planningChatClient(DashScopeChatModel chatModel,
//                                         DashScopeChatOptions chatProperties,
                                         MysqlChatMemoryRepository mysqlChatMemoryRepository) {
//        DashScopeChatOptions dashScopeChatOptions = DashScopeChatOptions.fromOptions(chatProperties);
        MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(mysqlChatMemoryRepository)
                .maxMessages(10)
                .build();

        return ChatClient.builder(chatModel)
                .defaultAdvisors(  // 拦截器
                        new SimpleLoggerAdvisor()  // 日志
                        , MessageChatMemoryAdvisor.builder(chatMemory).build() // 添加内存记忆
                )
                .defaultSystem("""
                        # 票务助手任务拆分规划
                        ## 要求
                        根据用户输入内容识别任务类型
                        
                        ## 任务
                        ### JobType:退票（CANCLE），要求用户输入姓名和预定号, 或者从对话中提取
                        ### JobType:查票（QUERY）， 要求用户输入预定号，或者从对话中提取
                        ### JobType:其他（OTHER）
                        """) // 这里是系统公共提示词
                .defaultOptions(ChatOptions.builder().temperature(0.7).model("deepseek-v3").build()).build();
    }

    /**
     * 智能聊天
     * @param chatModel
     * @param mysqlChatMemoryRepository
     * @return
     */
    @Bean
    public ChatClient botChatClient(DashScopeChatModel chatModel,
//                                         DashScopeChatOptions chatProperties,
                                         MysqlChatMemoryRepository mysqlChatMemoryRepository) {
//        DashScopeChatOptions dashScopeChatOptions = DashScopeChatOptions.fromOptions(chatProperties);
        MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(mysqlChatMemoryRepository)
                .maxMessages(10)
                .build();

        return ChatClient.builder(chatModel)
                .defaultAdvisors(  // 拦截器
                        new SimpleLoggerAdvisor()  // 日志
                        , MessageChatMemoryAdvisor.builder(chatMemory).build() // 添加内存记忆
                )
                .defaultSystem("你是资深客服助理，请以友好的语气与客户聊天") // 这里是系统公共提示词
                .defaultOptions(ChatOptions.builder().temperature(1.2).model("deepseek-v3").build()).build();
    }


}
