# My Library

Catálogo pessoal de livros para Android (Kotlin + Jetpack Compose + Material 3), 100% offline, sem anúncios e sem rastreamento.

## Funcionalidades
- **Estante e Lista de Desejos:** abas Estante, Lendo, Lidos, Quero ler e Desejos, busca local, filtros por gênero, ordenação e desfazer exclusão.
- **Cadastro rápido:** busca online (Google Books + Open Library com mapeamento automático para 20 gêneros fixos), scanner de ISBN pela câmera (Google Code Scanner, sem permissão de câmera) e cadastro manual com validação de ISBN e detecção de duplicados.
- **Estatísticas:** total lido (geral e por ano), total de páginas, média de dias por livro, autor mais lido, gênero favorito, meta anual, gráfico donut de gêneros e barras mensais em Canvas.
- **Comparação de preços:** busca rápida em Amazon, Shopee e Mercado Livre, histórico com frete, destaque do mais barato (economia em R$ e %), e-books da Play Livros, preço-alvo com notificação (WorkManager) e interface `PriceProvider` pronta para APIs oficiais.
- **Backup e Importação:** exportar/importar JSON completo, exportar CSV e importar biblioteca do Goodreads via Storage Access Framework.
- **Atualização automática (flavor `github`):** verifica GitHub Releases, baixa com progresso e retomada, valida SHA-256 + assinatura digital e instala via `PackageInstaller`.

## Instalação pela primeira vez (APK do GitHub Releases)
1. Baixe o arquivo `my-library-vX.Y.Z.apk` na aba **Releases**.
2. Ao instalar fora da Play Store, o **Google Play Protect** pode exibir um aviso padrão de app desconhecido. Selecione **Instalar assim mesmo** (o APK é assinado e compilado automaticamente pelo GitHub Actions a partir deste código-fonte aberto).
3. Para atualizações futuras dentro do app, libere **Instalar apps desconhecidos** para o My Library quando solicitado.
4. **Alternativa:** você também pode acompanhar e atualizar este app automaticamente usando o [Obtainium](https://github.com/ImranR98/Obtainium) apontando para `https://github.com/AlissonJr98/MyLibrary`.

## Permissões e Privacidade
- `INTERNET`: busca de livros/capas e verificação de atualizações.
- `POST_NOTIFICATIONS` *(opcional)*: alertas de preço-alvo.
- `REQUEST_INSTALL_PACKAGES` *(exclusivo do flavor `github`)*: instalação de novas versões do GitHub Releases.

Consulte a [Política de Privacidade](docs/PRIVACY_POLICY.md).

## Como gerar uma nova Release
```bash
git checkout main
git merge develop
git tag v1.0.0
git push origin main --tags
```
O GitHub Actions compila o APK assinado, gera o `.sha256` e publica a release automaticamente.
