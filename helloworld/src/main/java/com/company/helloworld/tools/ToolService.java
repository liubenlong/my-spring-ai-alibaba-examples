package com.company.helloworld.tools;

import com.company.helloworld.service.TicketService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/*
说明：
tools出入参不能是异步future，流式flux, function等。推荐pojo, record, java基础类型（list, map）
描述里要写清楚tool是做什么的，也可以添加一些用法说明
参数无法自动推算：描述写清楚；调大温度（只是缓解，不要乱用）；前面流程中提取出参数内容
入参校验：
    - tool的描述或者系统提示词添加限制，说明清楚参数类型，以及限制（无法完全杜绝非法参数）
    - service里再次校验，java校验，100%
tool参数名要有业务意义，独立，易于区分
tools不适合长耗时操作
tools过多：选择困难症；token上限
    - tools入库（记忆功能），RAG检索后，动态设置tools绑定。
 */
@Service
public class ToolService {

    @Autowired
    private TicketService ticketService;

    @Tool(description = "退票服务")
    public String cancle(@ToolParam(description = "ticketNo") String ticketNo, @ToolParam(description = "name") String name ){
        ticketService.cancle(ticketNo, name);
        return "退票成功";
    }
}
