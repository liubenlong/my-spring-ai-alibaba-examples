package com.company.helloworld.bo;

import java.util.Map;

public class AiJob {

    public record Job(JobType jobType, Map<String, String> keyInfos) {}

    public enum JobType {
        CANCLE,QUERY,OTHER
    }

}
