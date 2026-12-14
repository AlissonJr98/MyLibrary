# My Library

Catálogo pessoal de livros para Android, feito em Kotlin + Jetpack Compose + Material 3.

## Recursos planejados
- Estante offline (Room) com abas: Estante, Lendo, Lidos, Quero ler e Lista de desejos
- Busca online (Google Books + Open Library) e scanner de ISBN pela câmera
- Estatísticas de leitura com gráficos em Canvas (gêneros, livros por mês e meta anual)
- Comparação de preços com histórico, cálculo de frete e alertas de preço-alvo
- Backup em JSON/CSV e importação do Goodreads
- Atualização automática via GitHub Releases (flavor `github`) e preparação para Google Play (flavor `play`)

## Variantes (Product Flavors)
- **`github`**: distribuição via GitHub Releases com atualizador embutido.
- **`play`**: distribuição via Google Play, sem código de instalação de APK.

## Permissões
- `INTERNET`: usada apenas para buscar livros/capas e verificar atualizações.
- `REQUEST_INSTALL_PACKAGES` *(somente flavor `github`)*: usada para instalar novas versões baixadas do GitHub Releases.

## Como compilar
1. Clone o repositório e abra a pasta no Android Studio.
2. Selecione a Build Variant desejada (`githubDebug` ou `playDebug`).
3. Clique em **Run**.
