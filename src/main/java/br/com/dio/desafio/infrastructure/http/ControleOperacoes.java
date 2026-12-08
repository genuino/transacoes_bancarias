package br.com.dio.desafio.infrastructure.http;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.List;

import javax.sound.sampled.AudioFormat;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.Part;
import com.google.genai.types.PrebuiltVoiceConfig;
import com.google.genai.types.SpeechConfig;
import com.google.genai.types.VoiceConfig;

import br.com.dio.desafio.application.CompraMoedaEstrangeiraUseCase;
import br.com.dio.desafio.application.CotacaoUseCase;
import br.com.dio.desafio.application.SaldoUseCase;
import br.com.dio.desafio.application.TransacaoFinanceiraUseCase;
import br.com.dio.desafio.application.VendaMoedaEstrangeiraUseCase;
import de.sciss.jump3r.lowlevel.LameEncoder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/transactions")
public class ControleOperacoes {

    private final ChatClient chatClient;
    private final CotacaoUseCase cotacaoUseCase;
    private final CompraMoedaEstrangeiraUseCase compraMoedaEstrangeiraUseCase;
    private final SaldoUseCase saldoUseCase;
    private final TransacaoFinanceiraUseCase transacaoFinanceiraUseCase;
    private final VendaMoedaEstrangeiraUseCase vendaMoedaEstrangeiraUseCase;
    private final String apiKey;
    
    public ControleOperacoes(
            CotacaoUseCase cotacaoUseCase,
            CompraMoedaEstrangeiraUseCase compraMoedaEstrangeiraUseCase,
            SaldoUseCase saldoUseCase,
            TransacaoFinanceiraUseCase transacaoFinanceiraUseCase,
            VendaMoedaEstrangeiraUseCase vendaMoedaEstrangeiraUseCase,
            @Value("classpath:prompts/system-message.st") Resource systemPrompt,
            @Value("${spring.ai.google.genai.api-key}") String apiKey,
            ChatClient.Builder chatClientBuilder) throws IOException {
    	
    	log.info("Entrou no construtor ControleOperacoes");
    	
        this.cotacaoUseCase = cotacaoUseCase;
        this.compraMoedaEstrangeiraUseCase = compraMoedaEstrangeiraUseCase;
        this.saldoUseCase = saldoUseCase;
        this.transacaoFinanceiraUseCase = transacaoFinanceiraUseCase;
        this.vendaMoedaEstrangeiraUseCase = vendaMoedaEstrangeiraUseCase;
        
        this.apiKey = apiKey;
        
        String systemPromptContent = systemPrompt.getContentAsString(Charset.defaultCharset());
        String dataHoje = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("MM-dd-yyyy"));
        String promptDinamico = systemPromptContent.replace("{data_atual}", dataHoje);
        
        this.chatClient = chatClientBuilder
                .defaultSystem(promptDinamico)
                .defaultTools(cotacaoUseCase, compraMoedaEstrangeiraUseCase, saldoUseCase,
                		transacaoFinanceiraUseCase, vendaMoedaEstrangeiraUseCase)
                .build();
        
        log.info("chatClient da IA configurado");
    }
    
    @PostMapping(value = "/ai", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = "audio/mpeg")
    public ResponseEntity<Resource> transcribe(@RequestParam("file") MultipartFile file) throws IOException {
        
        String transcription;
        
        // 1. Transcreve o áudio enviado usando o SDK nativo do Google
        try (Client client = Client.builder().apiKey(apiKey).build()) {
        	
        	// Corrige caso o tipo venha como genérico application/octet-stream
            String mimeType = file.getContentType();
            if (mimeType == null || mimeType.equals("application/octet-stream")) {
                mimeType = "audio/mp3";
            }
        	var response = client.models.generateContent(
                "gemini-3.5-flash-lite",
                com.google.genai.types.Content.builder()
                    .parts(List.of(
                        Part.fromBytes(file.getBytes(), mimeType),
                        Part.fromText("Transcreva este áudio fielmente para texto.")
                    ))
                    .build(),
                null
            );
            
        	log.debug("Recebendo o áudio via http");
        	log.info("Transcrição do áudio para texto: ".concat(response.text()));
        	transcription = response.text();
        }
        
        // 2. Processa o texto com o ChatClient
        var result = chatClient.prompt().user(transcription).call().content();
        
        log.debug("Depois de enviar a descrição via prompt para utilizar Spring IA e receber a resposta da mesma");
    	log.info("Resposta da IA: ".concat(result));
    	log.debug("Converter a resposta para um áudio no formato MP3");
        
        // 3. Gera o áudio de resposta (TTS) usando o SDK nativo do Google (igual ao seu teste TextoParaAudioGenai)
        byte[] pcmBytes;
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

            var ttsResponse = client.models.generateContent(
                    "gemini-3.8-flash-lite-tts",
                    result,
                    config
            );

            pcmBytes = ttsResponse.candidates()
                    .orElseThrow(() -> new IllegalStateException("Nenhum candidate retornado no TTS: " + ttsResponse))
                    .stream()
                    .flatMap(c -> c.content().stream())
                    .flatMap(content -> content.parts().stream().flatMap(List::stream))
                    .flatMap(part -> part.inlineData().stream())
                    .flatMap(blob -> blob.data().stream())
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("A resposta não contém áudio (inlineData)."));
        }

        /*byte[] wavBytes = adicionarCabecalhoWav(pcmBytes, 24000, 1, 16);
        var resource = new ByteArrayResource(wavBytes);*/
        byte[] mp3Bytes = pcmParaMp3(pcmBytes, 24000);
        var resource = new ByteArrayResource(mp3Bytes);
        
        return ResponseEntity.ok()
        		.contentType(MediaType.parseMediaType("audio/mpeg"))
        		.header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename("audio.mp3")
                                .build()
                                .toString())
                .body(resource);
    }

    private byte[] pcmParaMp3(byte[] pcm, int sampleRate) {
        AudioFormat format = new AudioFormat(sampleRate, 16, 1, true, false); // signed, little-endian
        LameEncoder encoder = new LameEncoder(format, 128, LameEncoder.CHANNEL_MODE_AUTO, LameEncoder.QUALITY_MIDDLE, false);

        ByteArrayOutputStream mp3 = new ByteArrayOutputStream();
        byte[] buffer = new byte[encoder.getPCMBufferSize()];

        int pos = 0;
        int toTransfer;
        while ((toTransfer = Math.min(encoder.getPCMBufferSize(), pcm.length - pos)) > 0) {
            int written = encoder.encodeBuffer(pcm, pos, toTransfer, buffer);
            pos += toTransfer;
            mp3.write(buffer, 0, written);
        }
        int last = encoder.encodeFinish(buffer);
        mp3.write(buffer, 0, last);
        encoder.close();

        return mp3.toByteArray();
    }
    
    /*private byte[] adicionarCabecalhoWav(byte[] pcmData, int sampleRate, int channels, int bitsPerSample) {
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
        buffer.putInt(16);
        buffer.putShort((short) 1);
        buffer.putShort((short) channels);
        buffer.putInt(sampleRate);
        buffer.putInt(byteRate);
        buffer.putShort((short) blockAlign);
        buffer.putShort((short) bitsPerSample);
        buffer.put("data".getBytes());
        buffer.putInt(dataSize);
        buffer.put(pcmData);

        return buffer.array();
    }*/
}