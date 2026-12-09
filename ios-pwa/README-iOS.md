# Boletim de Campo — Como instalar no iPhone / iPad (iOS)

Esta pasta (`ios-pwa`) contém a versão **PWA 100% offline** do **Boletim de Campo**, pronta para rodar no iPhone ou iPad **sem precisar de Mac, Xcode ou conta paga da Apple Developer**.

---

## Passo 1 — Exportar o projeto
No Google AI Studio, abra o menu do projeto e escolha **Exportar ZIP** (ou **Enviar para o GitHub**).
Extraia o ZIP e localize a pasta **`ios-pwa`**.

## Passo 2 — Publicar gratuitamente com HTTPS (1 minuto)
Escolha **uma** das opções gratuitas abaixo (todas fornecem HTTPS automático):

### Opção A — Netlify Drop (mais rápido, sem instalar nada)
1. Acesse [https://app.netlify.com/drop](https://app.netlify.com/drop) pelo navegador do computador.
2. Arraste a pasta **`ios-pwa`** inteira para a área indicada.
3. Em poucos segundos, você receberá um link `https://...netlify.app`.

### Opção B — GitHub Pages (gratuito e permanente)
1. Envie o repositório para o GitHub.
2. Em **Settings → Pages**, configure a publicação para a pasta `ios-pwa` (ou suba os arquivos de `ios-pwa` para a raiz de um repositório dedicado).
3. Use o endereço `https://seu-usuario.github.io/seu-repositorio/`.

### Opção C — Cloudflare Pages
1. Acesse Cloudflare Pages → **Upload assets**.
2. Arraste a pasta **`ios-pwa`** e clique em **Deploy**.

---

## Passo 3 — Instalar na Tela de Início do iPhone (Safari)
1. Abra o link `https://...` no navegador **Safari** do iPhone (precisa ser o Safari).
2. Aguarde a página carregar completamente uma vez (isso salva o app inteiro no cache offline do aparelho).
3. Toque no botão **Compartilhar** (quadrado com seta para cima, na barra inferior).
4. Role e toque em **Adicionar à Tela de Início**.
5. Confirme o nome **Boletim de Campo** e toque em **Adicionar**.

Pronto! O ícone do **Boletim de Campo** aparecerá na tela inicial do iPhone, abrirá em tela cheia como um aplicativo nativo e funcionará **100% offline**, salvando todos os registros e rascunhos diretamente no aparelho.
