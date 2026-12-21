# LabPermissoes — APK educacional e transparente

> **Aviso importante (21/12/2026):** este repositório recebeu arquivos recentes de acesso remoto (`AgentService.java`, `BootReceiver.java`, `RemoteTools.java` e `RemoteConfig`) e permissões novas no `AndroidManifest.xml` (internet, câmera, microfone, mídia e serviço persistente). Isso diverge da proposta original abaixo e **não** faz parte da demonstração transparente para a aula. Não instale essa versão em celular de outra pessoa e não a apresente como laboratório seguro sem revisar/remover esses arquivos.

Aplicativo Android de laboratório para a aula, feito para rodar no **celular de teste da faculdade**.
Ele demonstra como o Android pede permissão e como cada acesso acontece **com consentimento na tela**.

## O que o app faz (versão original transparente)

1. **Informações do aparelho** — fabricante, modelo, versão do Android e bateria (sem permissão especial).
2. **Lanterna** — liga/desliga o flash; efeito visível na hora.
3. **Localização** — pede a permissão do Android; se concedida, mostra latitude/longitude/precisão **só na tela**. Se negada, mostra que o acesso foi bloqueado.
4. **Escolher um arquivo** — abre o seletor do sistema; o app só recebe o arquivo que o usuário escolher e mostra nome e tamanho, sem copiar nem enviar.
5. **Câmera do sistema** — abre a câmera para uma foto de teste, sem enviar para lugar nenhum.

## Garantias de segurança da versão original (o ponto da aula)

- App **visível**, com ícone e nome próprios. Nada oculto.
- **Sem permissão de INTERNET**: nenhum dado sai do aparelho.
- Sem controle remoto, sem persistência, sem coleta de contatos, SMS ou senhas.
- Sem acessibilidade abusiva, sem rodar escondido em segundo plano.
- Cada acesso é pedido, mostrado e reversível — é assim que um app legítimo se comporta, e é o contrário do comportamento de um app espião/RAT.

## Permissões declaradas na versão original

- `ACCESS_FINE_LOCATION` e `ACCESS_COARSE_LOCATION` — demonstração de localização com consentimento.
- `FLASHLIGHT` — lanterna.

Câmera e arquivo usam os seletores do próprio sistema, por isso não precisam de permissão direta.

## Estrutura do projeto

- `app/src/main/AndroidManifest.xml` — permissões e declaração do app.
- `app/src/main/java/br/lab/permissoes/MainActivity.java` — código principal da demonstração.
- `build.sh` — compila sem Gradle usando JDK 17 e SDK em `tools/`.

Arquivos recentes fora da proposta original: `AgentService.java`, `BootReceiver.java`, `RemoteTools.java` e `RemoteConfig`.
