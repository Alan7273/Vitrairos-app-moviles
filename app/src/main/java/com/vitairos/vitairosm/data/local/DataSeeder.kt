package com.vitairos.vitairosm.data.local

import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.util.Constantes
import com.vitairos.vitairosm.util.FechaUtil
import com.vitairos.vitairosm.util.Hash

class DataSeeder(private val db: AppDatabase) {

    suspend fun sembrarSiVacio() {
        if (db.profesionalDao().contar() == 0) db.profesionalDao().insertarTodos(profesionales())
        if (db.recursoDao().contar() == 0) db.recursoDao().insertarTodos(recursos())

        if (db.usuarioDao().buscarPorEmail(Constantes.DEMO_EMAIL) == null) {
            val salDemo = Hash.nuevaSal()
            val uid = db.usuarioDao().insertar(
                UsuarioEntity(
                    alias = "Persona Demo", email = Constantes.DEMO_EMAIL,
                    password = Hash.sha256(Constantes.DEMO_PASS, salDemo), sal = salDemo,
                    rol = Constantes.ROL_USUARIO, contactoNombre = "Contacto Demo",
                    contactoTelefono = "+56911111111", avatar = "🌱",
                    objetivo = "Tomarme pausas durante la semana"
                )
            )
            val ahora = System.currentTimeMillis()
            val animos = listOf(3, 4, 2, 3, 4)
            val cats = listOf("Estudios/Académico", "Sueño/Descanso", "Estudios/Académico", "Familia", "Salud/Bienestar")
            animos.forEachIndexed { i, a ->
                db.checkInDao().insertar(
                    CheckInEntity(
                        usuarioId = uid, animo = a, categoria = cats[i],
                        etiquetas = if (a >= 4) "Calma,Gratitud" else "Cansancio",
                        energia = a, nota = "Registro de demostración",
                        fecha = ahora - (i + 1) * FechaUtil.DIA_MS
                    )
                )
            }
        }
        if (db.usuarioDao().buscarPorEmail(Constantes.PROF_EMAIL) == null) {
            val salProf = Hash.nuevaSal()
            db.usuarioDao().insertar(
                UsuarioEntity(
                    alias = "Profesional Demo", email = Constantes.PROF_EMAIL,
                    password = Hash.sha256(Constantes.PROF_PASS, salProf), sal = salProf,
                    rol = Constantes.ROL_PROFESIONAL, contactoNombre = "", contactoTelefono = ""
                )
            )
        }
    }

    private fun profesionales() = listOf(
        ProfesionalEntity(
            nombre = "Dra. Valentina Rojas", rol = "Psicóloga",
            especialidades = "Estrés académico, Ansiedad cotidiana, Sueño",
            descripcion = "Perfil ficticio. Acompaña a estudiantes en estrés académico y hábitos de descanso.",
            disponibilidad = "Lun y Mié 15:00 a 19:00"
        ),
        ProfesionalEntity(
            nombre = "Ps. Matías Fuentes", rol = "Psicólogo",
            especialidades = "Relaciones, Regulación emocional, Familia",
            descripcion = "Perfil ficticio. Trabaja en vínculos y manejo general de emociones.",
            disponibilidad = "Mar y Jue 10:00 a 14:00"
        ),
        ProfesionalEntity(
            nombre = "Daniela Soto", rol = "Tutora de bienestar",
            especialidades = "Organización, Rutinas, Estrés académico",
            descripcion = "Perfil ficticio. Ayuda a ordenar tareas y construir rutinas posibles.",
            disponibilidad = "Lun a Vie 09:00 a 13:00"
        ),
        ProfesionalEntity(
            nombre = "Ps. Camilo Vera", rol = "Psicólogo",
            especialidades = "Trabajo, Estrés laboral, Sueño",
            descripcion = "Perfil ficticio. Orienta ante sobrecarga laboral y descanso.",
            disponibilidad = "Mié y Vie 16:00 a 20:00"
        )
    )

    private fun recursos(): List<RecursoEntity> {
        val demo = "Contenido de demostración VITAIROS-M"
        return listOf(
            RecursoEntity(titulo = "Una pausa de respiración de 1 minuto", categoria = "Respiración y relajación",
                contenido = "Siéntate cómodo/a. Inhala por la nariz contando hasta 4, sostén un momento y exhala lento contando hasta 6. Repite durante un minuto. Si te mareas, vuelve a respirar con normalidad.", fuente = demo),
            RecursoEntity(titulo = "Anclaje 5-4-3-2-1", categoria = "Respiración y relajación",
                contenido = "Nombra 5 cosas que ves, 4 que puedes tocar, 3 que escuchas, 2 que hueles y 1 que saboreas. Es una forma sencilla de volver al presente.", fuente = demo),
            RecursoEntity(titulo = "Primeros pasos para descansar mejor", categoria = "Sueño y descanso",
                contenido = "Intenta acostarte y levantarte en horarios parecidos, baja el uso de pantallas antes de dormir y evita comidas pesadas tarde. Si el sueño te preocupa de forma persistente, puedes considerar consultar a un profesional.", fuente = demo),
            RecursoEntity(titulo = "Cuando el estudio se acumula", categoria = "Estrés académico y laboral",
                contenido = "Prueba bloques de 25 minutos con pausas de 5. Elige una sola tarea pequeña para empezar. Terminar algo breve suele ayudar a retomar el ritmo.", fuente = demo),
            RecursoEntity(titulo = "Escribir lo que preocupa", categoria = "Emociones",
                contenido = "Anota en pocas líneas qué te preocupa y qué parte depende de ti hoy. Luego elige una acción pequeña. Escribir ayuda a poner distancia y ordenar ideas.", fuente = demo),
            RecursoEntity(titulo = "Ordenar una sobrecarga en 3 pasos", categoria = "Organización ante sobrecarga",
                contenido = "1) Haz una lista de todo lo pendiente. 2) Marca lo que puede esperar. 3) Elige solo una cosa para hoy. Puedes pedir ayuda con lo demás.", fuente = demo),
            RecursoEntity(titulo = "Apoyarte en tu red", categoria = "Apoyo social",
                contenido = "Si te sirve, escríbele o llama a alguien de confianza. No necesitas explicarlo todo: puedes partir con «hoy ando un poco cansado/a, ¿hablamos?».", fuente = demo),
            RecursoEntity(titulo = "Rutinas pequeñas de autocuidado", categoria = "Autocuidado y rutinas",
                contenido = "Elige una acción de 5 minutos que puedas repetir: caminar, tomar agua, estirarte o escuchar música. Lo pequeño y repetible suele sostenerse mejor.", fuente = demo),
            RecursoEntity(titulo = "¿Cuándo considerar apoyo profesional?", categoria = "Apoyo profesional",
                contenido = "Si hace varias semanas te cuesta cumplir con tu día a día o sientes que lo que vives te sobrepasa, hablar con un profesional puede ayudar. VITAIROS-M no reemplaza esa atención.", fuente = demo),
            RecursoEntity(titulo = "Ayuda urgente en Chile", categoria = "Ayuda urgente",
                contenido = "Fono Prevención del Suicidio: *4141. Salud Responde: 600 360 7777. Emergencias de salud (SAMU): 131. Verifica siempre los números vigentes en los canales oficiales del MINSAL.",
                fuente = "MINSAL (verificar vigencia)")
        )
    }
}