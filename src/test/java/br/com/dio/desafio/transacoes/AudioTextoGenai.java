package br.com.dio.desafio.transacoes;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;

import com.google.genai.Client;
import com.google.genai.types.Part;

@SpringBootTest
public class AudioTextoGenai {
	
	@Value("${spring.ai.google.genai.api-key}")
    private String apiKey;

    @Test
    public void transcribe() throws IOException {
        var resource = new ClassPathResource("AUDIO_15920165773037560772.mp3");
        byte[] audioBytes = resource.getContentAsByteArray();

        try (Client client = Client.builder().apiKey(apiKey).build()) {
            // Utiliza o modelo multimodal do Gemini para interpretar o áudio diretamente via SDK nativo
            var response = client.models.generateContent(
                "gemini-3.5-flash-lite",
                com.google.genai.types.Content.builder()
                    .parts(java.util.List.of(
                        Part.fromBytes(audioBytes, "audio/mp3"),
                        Part.fromText("Transcreva este áudio fielmente para texto.")
                    ))
                    .build(),
                null
            );

            String transcription = response.text();
            assertThat(transcription).isNotNull();
            System.out.println("Descrição do áudio: " + transcription);
        }
    }
}
