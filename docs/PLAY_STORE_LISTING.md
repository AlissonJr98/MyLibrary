# Material da Google Play — My Library

## Textos da Loja (PT-BR)
- **Título (<= 30 chars):** `My Library: Estante de Livros` (29 caracteres)
- **Descrição curta (<= 80 chars):** `Organize sua estante offline, acompanhe leituras, metas e compare preços.` (73 caracteres)
- **Descrição completa:**
  Organize sua biblioteca pessoal 100% offline com o My Library.
  - Cadastre livros buscando online (Google Books / Open Library), escaneando o código de barras ISBN ou manualmente.
  - Controle o que você possui, o que está lendo, já leu, quer ler e sua lista de desejos.
  - Acompanhe estatísticas anuais com gráficos de gêneros, livros por mês e meta anual.
  - Compare preços entre Amazon, Shopee e Mercado Livre considerando o frete e receba alertas de preço-alvo.
  - Faça backup completo em JSON/CSV e importe sua biblioteca do Goodreads.
  - Privacidade total: sem login, sem anúncios e sem rastreamento.

## Store Listing (EN)
- **Title (<= 30 chars):** `My Library: Book Tracker` (24 chars)
- **Short description (<= 80 chars):** `Offline personal book shelf, reading stats, annual goals, and price tracker.` (76 chars)

## Data Safety (Segurança dos Dados)
- Coleta de dados? **Não**
- Compartilhamento de dados com terceiros? **Não**
- Criptografia em trânsito (HTTPS)? **Sim**

## Classificação indicativa e Público-alvo
- Classificação: **Livre (Everyone)**
- Público-alvo: 13+ (evita restrições de política infantil sem necessidade)

## Checklist vigente da Google Play (2026)
- [x] `targetSdk = 36` (Android 16)
- [x] Flavor `play` sem `REQUEST_INSTALL_PACKAGES` e com Play In-App Updates
- [x] Política de Privacidade hospedável no GitHub Pages (`docs/PRIVACY_POLICY.md`)
- [ ] **Conta pessoal nova:** cumprir teste fechado com **mínimo de 12 testadores** opt-in por **14 dias contínuos** antes de liberar produção
- [ ] **Play App Signing:** importar o mesmo keystore (`my-library-release.jks`) via PEPK para manter compatibilidade com quem instalou pelo GitHub
- [ ] **Assets gráficos:** Feature Graphic `1024x500` PNG + 4 a 8 screenshots em celular (Estante, Busca, Estatísticas, Preços)

## Roteiro de Publicação
1. **Teste Interno** (validação rápida com sua própria conta)
2. **Teste Fechado** (12+ testadores por 14 dias contínuos)
3. **Produção** (liberação gradual)
