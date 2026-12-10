Pré-requisitos:
 - JDK 25.0.5.1;
 - Docker em execução.

Após baixar o projeto gere sua chave de API do Google GenAI (Gemini API), o caminho mais rápido e gratuito é pelo Google AI Studio:   
 1) Entre em aistudio.google.com e faça login com sua conta Google.   
 2) Aceite os termos: Se for seu primeiro acesso, aceite os Termos de Serviço. O AI Studio costuma criar automaticamente um projeto padrão e uma primeira chave para você. 
 3) Vá para a seção de chaves: No menu lateral (ou no painel Dashboard), clique em API Keys (ou diretamente em aistudio.google.com/api-keys).   
 4) Crie ou copie a chave:Se já houver uma chave gerada na lista, basta clicar para copiá-la.   
 5) Caso contrário, clique em Create API key, selecione um projeto do Google Cloud (ou crie um novo na hora) e confirme.   

Executar no linux:
  1) No terminal execute o comando export SPRING_AI_GOOGLE_GENAI_API_KEY=sua-chave;
  2) Depois vá ao CAMINHO_DIRETORIO_APLICACAO e execute o comando: mvn spring-boot:run;
  3) Em outro terminal execute o comando: curl -X POST http://localhost:8080/transactions/ai \
                            -F "file=@CAMINHO_DIRETORIO_APLICACAO/src/main/resources/audios/AUDIO_DEPOSITO11682054892695888586.mp3;type=audio/mpeg" \
                            -o resposta.mp3
  4) Para ouvir o áudio resposta use o comando: ffplay -nodisp -autoexit resposta.mp3.
  
  Nota: Caso o programa ffplay não estiver instalado use o comando: sudo apt install ffmpeg. 

Executar no windows:
  1) Configurar a variável ambiente SPRING_AI_GOOGLE_GENAI_API_KEY=sua-chave;
  2) No terminal vá ao CAMINHO_DIRETORIO_APLICACAO e execute o comando: mvn spring-boot:run;
  3) Em outro terminal execute o comando: curl -X POST http://localhost:8080/transactions/ai \
                            -F "file=@CAMINHO_DIRETORIO_APLICACAO/src/main/resources/audios/AUDIO_DEPOSITO11682054892695888586.mp3;type=audio/mpeg" \
                            -o resposta.mp3
  4) Para ouvir o áudio resposta use o comando: start resposta.mp3.

Nota: Sempre inicie com o áudio AUDIO_DEPOSITO11682054892695888586.mp3. Caso queira criar mais áudiios pelo aplicativo execute via JUnit a classe AudioTextoGenai no pacote br.com.dio.desafio.transacoes. Os áudios estão todos no CAMINHO_DIRETORIO_APLICACAO/src/main/resources/audios/. 
