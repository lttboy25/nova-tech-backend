package nhom11.nova.config;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.List;

@Configuration
public class AiConfig {

    private ChatModel buildGroq(String key, String model) {
        OpenAiApi api = OpenAiApi.builder()
                .baseUrl("https://api.groq.com/openai")
                .apiKey(key.trim())
                .build();
        return OpenAiChatModel.builder()
                .openAiApi(api)
                .defaultOptions(OpenAiChatOptions.builder()
                        .model(model.trim())
                        .temperature(0.2)
                        .build())
                .build();
    }

    @Bean
    @Primary
    public ChatModel primaryChatModel(
            GoogleGenAiChatModel gemini,
            @Value("${app.ai.groq.key1}") String k1, @Value("${app.ai.groq.model1}") String m1,
            @Value("${app.ai.groq.key2}") String k2, @Value("${app.ai.groq.model2}") String m2,
            @Value("${app.ai.groq.key3}") String k3, @Value("${app.ai.groq.model3}") String m3) {

        List<ChatModel> groqModels = List.of(
                buildGroq(k1, m1),
                buildGroq(k2, m2),
                buildGroq(k3, m3));
        return new FallbackChatModel(groqModels, gemini);
    }
}