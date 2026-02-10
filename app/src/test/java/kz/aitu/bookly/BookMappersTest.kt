package kz.aitu.bookly

import kz.aitu.bookly.data.local.entity.BookEntity
import kz.aitu.bookly.data.mapper.toDomain
import kz.aitu.bookly.data.mapper.toEntity
import kz.aitu.bookly.domain.model.Book
import org.junit.Assert.assertEquals
import org.junit.Test

class BookMappersTest {

    @Test
    fun `Entity to Domain mapping is correct`() {
        val entity = BookEntity(
            id = "1",
            title = "Test",
            authors = "Author",
            description = "Desc",
            imageUrl = "url",
            previewLink = "link",
            lastUpdated = 123L
        )
        val domain = entity.toDomain()
        
        assertEquals(entity.id, domain.id)
        assertEquals(entity.title, domain.title)
        assertEquals(entity.previewLink, domain.previewLink)
    }

    @Test
    fun `Domain to Entity mapping is correct`() {
        val domain = Book(
            id = "1",
            title = "Test",
            authors = "Author",
            description = "Desc",
            imageUrl = "url",
            previewLink = "link"
        )
        val entity = domain.toEntity()

        assertEquals(domain.id, entity.id)
        assertEquals(domain.title, entity.title)
        assertEquals(domain.previewLink, entity.previewLink)
    }
}
