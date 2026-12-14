package io.github.alissonjr98.mylibrary.domain.model

object GenreMapper {

    private val keywordRules: List<Pair<List<String>, BookGenre>> = listOf(
        listOf("science fiction", "sci-fi", "ficção científica", "cyberpunk", "dystop") to BookGenre.SCI_FI,
        listOf("fantasy", "fantasia", "magic", "epic fantasy") to BookGenre.FANTASY,
        listOf("horror", "terror", "ghost", "occult") to BookGenre.HORROR,
        listOf("thriller", "suspense", "espionage") to BookGenre.THRILLER,
        listOf("mystery", "detective", "crime", "policial", "mistério") to BookGenre.MYSTERY,
        listOf("romance", "love stories") to BookGenre.ROMANCE,
        listOf("biography", "autobiography", "memoir", "biografia") to BookGenre.BIOGRAPHY,
        listOf("history", "história", "historical", "world war") to BookGenre.HISTORY,
        listOf("self-help", "autoajuda", "personal growth", "motivation", "psychology") to BookGenre.SELF_HELP,
        listOf("business", "economics", "finance", "negócios", "finanças", "investing", "management") to BookGenre.BUSINESS,
        listOf("computers", "technology", "programming", "software", "tecnologia") to BookGenre.TECHNOLOGY,
        listOf("science", "ciência", "physics", "biology", "mathematics", "nature") to BookGenre.SCIENCE,
        listOf("philosophy", "filosofia", "ethics", "logic") to BookGenre.PHILOSOPHY,
        listOf("religion", "religião", "spirituality", "espiritualidade", "bible", "theology") to BookGenre.RELIGION,
        listOf("comics", "graphic novel", "manga", "mangá", "quadrinhos") to BookGenre.COMICS,
        listOf("juvenile", "young adult", "children", "infanto", "infantil") to BookGenre.YOUNG_ADULT,
        listOf("poetry", "poesia", "poems") to BookGenre.POETRY,
        listOf("classic", "clássico", "literary", "literature") to BookGenre.CLASSICS,
        listOf("education", "study aids", "reference", "law", "medical", "técnico", "didático") to BookGenre.TECHNICAL
    )

    fun map(rawCategories: List<String>?): BookGenre {
        if (rawCategories.isNullOrEmpty()) return BookGenre.OTHER
        val normalized = rawCategories.joinToString(" ").lowercase()
        for ((keywords, genre) in keywordRules) {
            if (keywords.any { normalized.contains(it) }) {
                return genre
            }
        }
        return BookGenre.OTHER
    }
}
