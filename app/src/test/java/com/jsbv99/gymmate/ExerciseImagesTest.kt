package com.jsbv99.gymmate

import com.jsbv99.gymmate.data.exercises.generatedExerciseImageIds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExerciseImagesTest {
    @Test fun everyGeneratedCatalogIdHasAnAsset() {
        val assets = File("src/main/assets/exercises")
        assertTrue("No se encontró la carpeta de imágenes", assets.isDirectory)
        val idsOnDisk = assets.listFiles().orEmpty().mapNotNull {
            Regex("wger-(\\d+)\\.webp").matchEntire(it.name)?.groupValues?.get(1)?.toInt()
        }.toSet()
        assertEquals(93, generatedExerciseImageIds.size)
        assertEquals(generatedExerciseImageIds, idsOnDisk)
        assertTrue(File(assets, "wger_snapshot.json").isFile)
        listOf("sentadilla", "flexiones", "remo", "plancha", "press", "curl").forEach {
            assertTrue("Falta la imagen de $it", File(assets, "$it-v2.webp").isFile)
        }
        assertTrue("Hay imágenes PNG antiguas en el paquete", assets.listFiles().orEmpty().none { it.extension == "png" })
    }
}
