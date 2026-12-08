Após baixar o projeto gere sua chave de API do Google GenAI (Gemini API), o caminho mais rápido e gratuito é pelo Google AI Studio:   
 1) Acesse o portal: Entre em aistudio.google.com e faça login com sua conta Google.   
 2) Aceite os termos: Se for seu primeiro acesso, aceite os Termos de Serviço. O AI Studio costuma criar automaticamente um projeto padrão e uma primeira chave para você. 
 3) Vá para a seção de chaves: No menu lateral (ou no painel Dashboard), clique em API Keys (ou diretamente em aistudio.google.com/api-keys).   
 4) Crie ou copie a chave:Se já houver uma chave gerada na lista, basta clicar para copiá-la.   
 5) Caso contrário, clique em Create API key, selecione um projeto do Google Cloud (ou crie um novo na hora) e confirme.   

Executar no linux:
  1) export SPRING_AI_GOOGLE_GENAI_API_KEY=sua-chave;
  2) No terminal vá ao DIRETORIO_APLICACAO e execute o comando: mvn spring-boot:run;
  3) Execute o comando  
