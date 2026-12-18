package org.example.budgetvault;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "GEMINI_API_KEY", matches = ".+")
public class ToolCallingIT {
    @Autowired
    GoogleGenAiChatModel chatModel;

    static class MathTools {

        @Tool(description = "add two numbers, a and b")
        public int sum(int a, int b){
            return a + b;
        }

        @Tool(description = "subtract two numbers, a and b")
        public int diff(int a, int b){
            return a - b;
        }
    }


    @Test
    void should_Execute_Sum_When_Prompted() {
        var chatClient = ChatClient.builder(chatModel)
                .defaultTools(new MathTools())
                .defaultSystem("you're a mathematician")
                .build();

        var response = chatClient.prompt("add 10 plus 20, then take away 20 from the previous result. Print only the result.")
                .call().content();

        assertThat(response).contains("0");
        System.out.println(response);
    }
}
