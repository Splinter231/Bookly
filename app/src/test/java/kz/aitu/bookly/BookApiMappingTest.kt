package kz.aitu.bookly

import kz.aitu.bookly.data.mapper.toDomain
import kz.aitu.bookly.data.remote.model.BookItemDto
import kz.aitu.bookly.data.remote.model.VolumeInfoDto
import org.junit.Assert.assertEquals
import org.junit.Test

class BookApiMappingTest {

    @Test
    fun `Remote DTO to Domain mapping handles null authors and images`() {
        val dto = BookItemDto(
            id = "id_123",
            volumeInfo = VolumeInfoDto(
                title = "Title",
                authors = null,
                description = null,
                imageLinks = null,
                previewLink = "http://preview",
                categories = null
            )
        )
        
        val domain = dto.toDomain()
        
        assertEquals("Unknown author", domain.authors)
        assertEquals("No description", domain.description)
        assertEquals("", domain.imageUrl)
        // Проверка исправления протокола
        assertEquals("http://preview", domain.previewLink) 
    }
}
