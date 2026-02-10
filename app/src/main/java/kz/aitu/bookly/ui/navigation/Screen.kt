package kz.aitu.bookly.ui.navigation

sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object Search : Screen("search")
    object BookDetails : Screen("book_details/{bookId}") {
        fun createRoute(bookId: String) = "book_details/$bookId"
    }
    object Library : Screen("library")
    object Profile : Screen("profile")
}
