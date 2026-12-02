package com.vitairos.vitairosm.ui.screens.auth
import com.vitairos.vitairosm.MainDispatcherRule
import com.vitairos.vitairosm.TestData
import com.vitairos.vitairosm.data.local.SessionManager
import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.data.repository.*
import com.vitairos.vitairosm.util.*
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import com.vitairos.vitairosm.data.local.dao.UsuarioDao

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val dao = mockk<UsuarioDao>()
    private val session = mockk<SessionManager>()
    private val vm = AuthViewModel(UsuarioRepository(dao), session)

    init { coEvery { session.iniciarSesion(any()) } just Runs }

    // Usuario como queda guardado en la BD: password con hash + sal
    private fun guardado(password: String, id: Long = 1, rol: String = Constantes.ROL_USUARIO): UsuarioEntity {
        val sal = Hash.nuevaSal()
        return TestData.usuario(id = id, rol = rol).copy(sal = sal, password = Hash.sha256(password, sal))
    }

    @Test fun login_con_correo_invalido() {
        vm.login("x", "123456") {}
        assertEquals("Ingresa un correo válido", vm.state.value.error)
    }
    @Test fun login_sin_password() {
        vm.login("ana@mail.cl", "") {}
        assertEquals("Ingresa tu contraseña", vm.state.value.error)
    }
    @Test fun login_incorrecto() {
        coEvery { dao.buscarPorEmail("ana@mail.cl") } returns guardado("123456")
        vm.login("ana@mail.cl", "mala12") {}
        assertEquals("Correo o contraseña incorrectos", vm.state.value.error)
        assertFalse(vm.state.value.cargando)
    }
    @Test fun login_correcto_guarda_sesion_y_entrega_rol() {
        coEvery { dao.buscarPorEmail("ana@mail.cl") } returns guardado("123456", id = 7)
        var rol: String? = null
        vm.login("ana@mail.cl", "123456") { rol = it }
        coVerify { session.iniciarSesion(7L) }
        assertEquals(Constantes.ROL_USUARIO, rol)
    }
    @Test fun login_demo_profesional() {
        coEvery { dao.buscarPorEmail(Constantes.PROF_EMAIL) } returns
            guardado(Constantes.PROF_PASS, id = 3, rol = Constantes.ROL_PROFESIONAL)
        var rol: String? = null
        vm.loginDemo(true) { rol = it }
        assertEquals(Constantes.ROL_PROFESIONAL, rol)
    }
    @Test fun registrar_valida_cada_campo() {
        vm.registrar("", "ana@mail.cl", "123456", Constantes.ROL_USUARIO, "Mamá", "+56912345678") {}
        assertEquals("Escribe un alias o nombre de preferencia", vm.state.value.error)
        vm.registrar("Ana", "malo", "123456", Constantes.ROL_USUARIO, "Mamá", "+56912345678") {}
        assertEquals("Ingresa un correo válido", vm.state.value.error)
        vm.registrar("Ana", "ana@mail.cl", "123", Constantes.ROL_USUARIO, "Mamá", "+56912345678") {}
        assertEquals("La contraseña debe tener al menos 6 caracteres", vm.state.value.error)
        vm.registrar("Ana", "ana@mail.cl", "123456", Constantes.ROL_USUARIO, "", "+56912345678") {}
        assertEquals("Indica el nombre de tu persona de confianza", vm.state.value.error)
        vm.registrar("Ana", "ana@mail.cl", "123456", Constantes.ROL_USUARIO, "Mamá", "123") {}
        assertEquals("Ingresa un teléfono válido para tu persona de confianza", vm.state.value.error)
    }
    @Test fun registrar_ok_inicia_sesion() {
        coEvery { dao.buscarPorEmail("ana@mail.cl") } returns null
        coEvery { dao.insertar(any()) } returns 8L
        var rol: String? = null
        vm.registrar("Ana", "ana@mail.cl", "123456", Constantes.ROL_USUARIO, "Mamá", "+56912345678") { rol = it }
        coVerify { session.iniciarSesion(8L) }
        assertEquals(Constantes.ROL_USUARIO, rol)
    }
    @Test fun registrar_profesional_no_exige_contacto() {
        coEvery { dao.buscarPorEmail("pro@mail.cl") } returns null
        coEvery { dao.insertar(any()) } returns 9L
        var rol: String? = null
        vm.registrar("Pro", "pro@mail.cl", "123456", Constantes.ROL_PROFESIONAL, "", "") { rol = it }
        assertEquals(Constantes.ROL_PROFESIONAL, rol)
    }
    @Test fun registrar_correo_repetido() {
        coEvery { dao.buscarPorEmail("ana@mail.cl") } returns TestData.usuario()
        vm.registrar("Ana", "ana@mail.cl", "123456", Constantes.ROL_USUARIO, "Mamá", "+56912345678") {}
        assertEquals("Ese correo ya está registrado", vm.state.value.error)
    }
}
