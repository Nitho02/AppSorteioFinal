package com.example.appsorteio

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseHelperTest {

    private lateinit var dbHelper: DatabaseHelper

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase("appsorteio.db")
        dbHelper = DatabaseHelper(context)
    }

    @After
    fun tearDown() {
        dbHelper.close()
    }

    @Test
    fun testInsertAndGetAllSorteios() {
        val sorteio1 = Sorteio(
            titulo = "Sorteio Números Teste",
            tipo = "NÚMEROS",
            parametros = "Início: 1, Fim: 10, Qtd: 2, Ordem crescente: Sim",
            resultado = "3, 8",
            data = "12/06/2026 10:00:00"
        )
        val sorteio2 = Sorteio(
            titulo = "Sorteio Nomes Teste",
            tipo = "NOMES",
            parametros = "Participantes: Ana, Bruno, Carlos",
            resultado = "Bruno",
            data = "12/06/2026 10:05:00"
        )

        val id1 = dbHelper.insertSorteio(sorteio1)
        val id2 = dbHelper.insertSorteio(sorteio2)

        assertTrue(id1 > 0)
        assertTrue(id2 > 0)

        val todos = dbHelper.getAllSorteios()
        assertEquals(2, todos.size)
        // Ordered newest first (id2 then id1)
        assertEquals("Sorteio Nomes Teste", todos[0].titulo)
        assertEquals("Sorteio Números Teste", todos[1].titulo)
    }

    @Test
    fun testGetSorteioById() {
        val sorteio = Sorteio(
            titulo = "Sorteio Busca ID",
            tipo = "NÚMEROS",
            parametros = "Início: 10, Fim: 20, Qtd: 1, Ordem crescente: Não",
            resultado = "15",
            data = "12/06/2026 11:00:00"
        )
        val id = dbHelper.insertSorteio(sorteio)

        val encontrado = dbHelper.getSorteioById(id)
        assertNotNull(encontrado)
        assertEquals("Sorteio Busca ID", encontrado?.titulo)
        assertEquals("15", encontrado?.resultado)
    }

    @Test
    fun testUpdateSorteio() {
        val sorteio = Sorteio(
            titulo = "Título Original",
            tipo = "NOMES",
            parametros = "Participantes: Maria, Joao",
            resultado = "Maria",
            data = "12/06/2026 12:00:00"
        )
        val id = dbHelper.insertSorteio(sorteio)
        sorteio.id = id
        sorteio.titulo = "Título Alterado"
        sorteio.parametros = "Participantes: Maria, Joao, Pedro"

        val rows = dbHelper.updateSorteio(sorteio)
        assertEquals(1, rows)

        val atualizado = dbHelper.getSorteioById(id)
        assertEquals("Título Alterado", atualizado?.titulo)
        assertEquals("Participantes: Maria, Joao, Pedro", atualizado?.parametros)
    }

    @Test
    fun testDeleteSorteio() {
        val sorteio = Sorteio(
            titulo = "Para Deletar",
            tipo = "NÚMEROS",
            parametros = "Início: 1, Fim: 5, Qtd: 1, Ordem crescente: Sim",
            resultado = "4",
            data = "12/06/2026 13:00:00"
        )
        val id = dbHelper.insertSorteio(sorteio)

        val rowsDeleted = dbHelper.deleteSorteio(id)
        assertEquals(1, rowsDeleted)

        val busca = dbHelper.getSorteioById(id)
        assertNull(busca)
    }
}
