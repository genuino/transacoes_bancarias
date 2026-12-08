package br.com.dio.desafio.transacoes;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;

@SpringBootTest
//@EnabledIfEnvironmentVariable(named = "SPRING_AI_GOOGLE_GENAI_API_KEY", matches = ".+")
public class LigacaoComGenai {
    
	@Autowired
    private ChatModel chatModel;

	@Value("${spring.ai.google.genai.api-key}")
    private String apiKey;

    @Test
    void should_executeSum_when_prompted() {
        
    	try(Client client = Client.builder().apiKey(apiKey).build()) {
        	
    		System.setProperty("java.net.preferIPv4Stack", "true");
        	
    		// Construindo o conteúdo corretamente usando a API do SDK
            Content content = Content.builder()
                    .parts(List.of(Part.builder().text("Some 10 mais 20. Depois subtraia 30 do resultado anterior. Exiba apenas o resultado final sem explicações").build()))
                    .build();
    		
        	GenerateContentResponse responseGenAi = client.models.generateContent(
                    "gemini-3.5-flash-lite",
                    List.of(content), 
                    null);
        	
        	assertThat(responseGenAi.text()).contains("0");
        	System.out.println("Resposta do SDK Google GenAI: " + responseGenAi.text());
        	    
        } catch(Throwable t) {
        	
        	t.printStackTrace();
        }
    
    }
}
