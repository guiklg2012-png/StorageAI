# Storage AI — projeto Android inicial

Projeto nativo em Kotlin + Jetpack Compose, preparado para Android 8+ e target Android 15.

## O que esta base já estrutura
- Interface moderna em modo escuro.
- Seletor oficial de pastas do Android (SAF).
- Leitura recursiva de arquivos e subpastas.
- Seleção individual/em massa.
- Confirmação antes de excluir arquivos selecionados.
- Classificação inicial por tipo, tamanho e nome.

## Importante: estado deste protótipo
Esta é uma base de desenvolvimento, não um APK pronto para uso. A análise semântica por IA (ex.: reconhecer Gojo numa imagem), resumo real de documentos/áudios e comparação SHA-256 de duplicados ainda precisam ser implementados e testados. A exclusão depende das permissões do provedor de documentos e pode falhar em locais protegidos pelo Android. Nunca teste primeiro em pastas importantes.

## Como abrir
1. Em um computador, instale Android Studio estável.
2. Extraia o ZIP.
3. Android Studio > Open > escolha a pasta `StorageAI_Android`.
4. Aguarde a sincronização do Gradle.
5. Conecte o Moto G54 por USB com depuração USB ativada ou use o emulador.
6. Pressione Run para instalar a versão de desenvolvimento.

Para gerar APK: Build > Build Bundle(s) / APK(s) > Build APK(s).
O APK de teste normalmente aparece em `app/build/outputs/apk/debug/app-debug.apk`.

## Próximas etapas técnicas
1. Implementar hashing incremental com ContentResolver e agrupamento de duplicados.
2. Persistir a árvore SAF escolhida e restaurar permissões.
3. Adicionar prévias de imagens e metadados de áudio/vídeo.
4. Implementar extração de texto de PDF/Office e resumo local.
5. Integrar modelo de visão local ou serviço online opcional, com consentimento explícito.
6. Criar testes de exclusão e proteção de pastas críticas.


## Compilação na nuvem pelo celular
O workflow `.github/workflows/android.yml` permite compilar em GitHub Actions depois de enviar o projeto para um repositório GitHub. No celular:
1. Entre em github.com e crie um repositório privado chamado `StorageAI`.
2. Envie os arquivos e pastas deste projeto para o repositório (extraia o ZIP antes, se usar o navegador).
3. Abra a aba Actions e execute `Build Storage AI APK` com `Run workflow`.
4. Quando terminar, abra a execução e baixe o artefato `StorageAI-debug-apk`.
5. Extraia o APK e instale. O Android pode pedir autorização para instalar apps dessa origem.

Observação: a primeira compilação pode exigir ajustes de Gradle/SDK. A IA semântica (descrição de personagem, transcrição e resumo de conteúdo) ainda não está integrada.
