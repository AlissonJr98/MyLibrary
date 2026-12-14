package io.github.alissonjr98.mylibrary.domain.model

enum class BookGenre(val displayNamePt: String, val displayNameEn: String) {
    ROMANCE("Romance", "Romance"),
    SCI_FI("Ficção Científica", "Science Fiction"),
    FANTASY("Fantasia", "Fantasy"),
    THRILLER("Suspense/Thriller", "Thriller"),
    HORROR("Terror", "Horror"),
    MYSTERY("Policial/Mistério", "Mystery/Crime"),
    BIOGRAPHY("Biografia", "Biography"),
    HISTORY("História", "History"),
    SELF_HELP("Autoajuda", "Self-Help"),
    BUSINESS("Negócios/Finanças", "Business/Finance"),
    TECHNOLOGY("Tecnologia", "Technology"),
    SCIENCE("Ciência", "Science"),
    PHILOSOPHY("Filosofia", "Philosophy"),
    RELIGION("Religião/Espiritualidade", "Religion/Spirituality"),
    COMICS("Quadrinhos/HQ/Mangá", "Comics/Manga"),
    YOUNG_ADULT("Infantojuvenil", "Young Adult/Children"),
    POETRY("Poesia", "Poetry"),
    CLASSICS("Clássicos", "Classics"),
    TECHNICAL("Técnico/Didático", "Technical/Educational"),
    OTHER("Outros", "Other")
}
