package com.morningstar.lab.lib;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.noear.solon.ai.chat.ChatModel;
import org.noear.solon.ai.chat.ChatResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;

@SpringBootTest
@Slf4j
public class AiTest {

    @Autowired
    private ChatModel chatModel;

    @Test
    void test() throws IOException {
        ChatResponse response = chatModel.prompt("说相声的于谦的父亲是干什么的?").call();
        log.info(response.getContent());
    }
}
