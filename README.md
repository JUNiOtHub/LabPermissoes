# LabPermissoes — APK educacional e transparente

Aplicativo Android de laboratório para a aula, feito para rodar no **celular de teste da faculdade**.
Ele demonstra como o Android pede permissão e como cada acesso acontece **com consentimento na tela**.

## O que o app faz

1. **Informações do aparelho** — fabricante, modelo, versão do Android e bateria (sem permissão especial).
2. **Lanterna** — liga/desliga o flash; efeito visível na hora.
3. **Localização** — pede a permissão do Android; se concedida, mostra latitude/longitude/precisão **só na tela**. Se negada, mostra que o acesso foi bloqueado.
4. **Escolher um arquivo** — abre o seletor do sistema; o app só recebe o arquivo que o usuário escolher e mostra nome e tamanho, sem copiar nem enviar.
5. **Câmera do sistema** — abre a câmera para uma foto de teste, sem enviar para lugar nenhum.

## Garantias de segurança (o ponto da aula)

- App **visível**, com ícone e nome próprios. Nada oculto.
- **Sem permissão de INTERNET**: nenhum dado sai do aparelho.
- Sem controle remoto, sem persistência, sem coleta de contatos, SMS ou senhas.
- Sem acessibilidade abusiva, sem rodar escondido em segundo plano.
- Cada acesso é pedido, mostrado e reversível — é assim que um app legítimo se comporta,
  e é o contrário do comportamento de um app espião/RAT.

## Permissões declaradas

- `ACCESS_FINE_LOCATION` e `ACCESS_COARSE_LOCATION` — demonstração de localização com consentimento.
- `FLASHLIGHT` — lanterna.

Câmera e arquivo usam os seletores do próprio sistema, por isso não precisam de permissão direta.

## Como instalar no celular de teste

1. Copie `LabPermissoes-debug.apk` para o celular de teste (cabo USB, Drive ou WhatsApp para você mesmo).
2. Toque no arquivo e permita "instalar apps de fontes desconhecidas" **só para esse instalador**, se o Android pedir.
3. Instale e abra o **LabPermissoes**.
4. Teste cada botão e observe os pedidos de permissão. Para repetir a demonstração de localização,
   vá em Configurações → Apps → LabPermissoes → Permissões e revogue a localização.

É um APK de depuração (debug), assinado com chave de teste — normal para laboratório, não é para publicar em loja.

## Como explicar ao professor

> "Professor, fiz um APK de laboratório transparente para o celular de teste. Ele demonstra os acessos
> que um app pode pedir — informações do aparelho, lanterna, localização, arquivo e câmera — mas do
> jeito legítimo: visível, pedindo permissão na tela, mostrando o resultado e sem enviar nada para fora,
> porque ele nem tem permissão de internet. A ideia é entender o modelo de permissões do Android e
> reconhecer o que diferencia um app normal de um app espião, que esconde o acesso. Posso evoluir a
> demonstração a partir daqui, sempre com consentimento visível."

Se a tarefa pedir acesso oculto, vale pedir o enunciado por escrito: criar app espião, mesmo para teste,
pode gerar problema se o arquivo sair da sala. A demonstração transparente atinge o objetivo de aprendizado
(permissões, consentimento e defesa) sem esse risco.

## Estrutura do projeto

- `app/src/main/AndroidManifest.xml` — permissões e declaração do app.
- `app/src/main/java/br/lab/permissoes/MainActivity.java` — todo o código, comentado.
- `build.sh` — compila sem Gradle (aapt2 + javac + d8 + zipalign + apksigner) usando JDK 17 e SDK em `tools/`.
- APK final: `~/workspace/your_files/LabPermissoes-debug.apk`.

Para abrir no Android Studio: importe a pasta `android-lab` como projeto e copie `app/src/main` para um
módulo Android padrão, ou simplesmente leia/edite o `MainActivity.java` — é Java puro, sem biblioteca externa.
