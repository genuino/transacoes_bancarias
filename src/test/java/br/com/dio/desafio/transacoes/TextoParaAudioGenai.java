package br.com.dio.desafio.transacoes;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.PrebuiltVoiceConfig;
import com.google.genai.types.SpeechConfig;
import com.google.genai.types.VoiceConfig;

@SpringBootTest
public class TextoParaAudioGenai {

	@Value("${spring.ai.google.genai.api-key}")
    private String apiKey;

    // Lê o modelo do properties, ou usa "gemini-3.8-flash" como fallback
    //@Value("${spring.ai.google.genai.chat.options.model:gemini-3.5-flash-lite}")
    //private String model;
	
    @Test
    public void should_produceAudio_when_textIsProvided() throws IOException {
    	
    	try (Client client = Client.builder().apiKey(apiKey).build()) {
    		
    		GenerateContentConfig config = GenerateContentConfig.builder()
    		        .responseModalities(List.of("AUDIO"))
    		        .speechConfig(SpeechConfig.builder()
    		                .voiceConfig(VoiceConfig.builder()
    		                        .prebuiltVoiceConfig(PrebuiltVoiceConfig.builder()
    		                                .voiceName("Kore")
    		                                .build())
    		                        .build())
    		                .build())
    		        .build();
            String prompt = "Poderia me passar o saldo em iene.";

            GenerateContentResponse response = client.models.generateContent(
                    "gemini-3.8-flash-lite-tts",
                    prompt,
                    config
            );

            byte[] pcmBytes = response.candidates()
                    .orElseThrow(() -> new IllegalStateException("Nenhum candidate retornado: " + response))
                    .stream()
                    .flatMap(c -> c.content().stream())
                    .flatMap(content -> content.parts().stream().flatMap(List::stream))
                    .flatMap(part -> part.inlineData().stream())
                    .flatMap(blob -> blob.data().stream())
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "A resposta não contém áudio (inlineData). Texto retornado: " + response.text()
                    ));
            
            assertThat(pcmBytes).hasSizeGreaterThan(1024);

            byte[] wavBytes = adicionarCabecalhoWav(pcmBytes, 24000, 1, 16);
            var tempFile = Files.createTempFile("AUDIO_SALDO_IENE", ".mp3");
            Files.write(tempFile, wavBytes);
            System.out.println("Áudio salvo em: " + tempFile.toAbsolutePath());
        }
    }
    
    private byte[] adicionarCabecalhoWav(byte[] pcmData, int sampleRate, int channels, int bitsPerSample) {
        int byteRate = sampleRate * channels * bitsPerSample / 8;
        int blockAlign = channels * bitsPerSample / 8;
        int dataSize = pcmData.length;
        int chunkSize = 36 + dataSize;

        java.nio.ByteBuffer buffer = java.nio.ByteBuffer.allocate(44 + dataSize);
        buffer.order(java.nio.ByteOrder.LITTLE_ENDIAN);

        buffer.put("RIFF".getBytes());
        buffer.putInt(chunkSize);
        buffer.put("WAVE".getBytes());
        buffer.put("fmt ".getBytes());
        buffer.putInt(16); // Subchunk1Size para PCM
        buffer.putShort((short) 1); // AudioFormat 1 = PCM
        buffer.putShort((short) channels);
        buffer.putInt(sampleRate);
        buffer.putInt(byteRate);
        buffer.putShort((short) blockAlign);
        buffer.putShort((short) bitsPerSample);
        buffer.put("data".getBytes());
        buffer.putInt(dataSize);
        buffer.put(pcmData);

        return buffer.array();
    }
}
