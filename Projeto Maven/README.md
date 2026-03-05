# viaceploading

Aplicacao Java (console) que consulta a API ViaCEP em uma thread e exibe uma animacao de carregamento enquanto aguarda a resposta.

## Requisitos
- Java JDK 21+
- Maven
- VS Code (Extension Pack for Java)

## Como executar
1. Compile:
   mvn clean compile

2. Execute (pelo VS Code):
   Abra `src/main/java/com/LuizFelip908/Main.java` e clique em Run.

## Como funciona
- O usuario informa um CEP (8 digitos).
- A aplicacao inicia uma thread para chamar a API ViaCEP:
  https://viacep.com.br/ws/{CEP}/json/
- Enquanto a thread busca os dados, um spinner (animacao) e exibido no terminal.
- Ao finalizar, sao exibidos: Logradouro, Bairro, Cidade e UF.
