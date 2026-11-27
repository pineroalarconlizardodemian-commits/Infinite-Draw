package com.pineroalarconlizardodemian.infinitedraw.data

import android.content.Context
import com.google.gson.Gson
import com.pineroalarconlizardodemian.infinitedraw.model.Hoja
import java.io.File

class HojaRepository(private val context: Context) {

    private val gson = Gson()
    private val dir: File
        get() = File(context.filesDir, "hojas").apply { if (!exists()) mkdirs() }

    fun listar(): List<Hoja> {
        return dir.listFiles { f -> f.extension == "json" }
            ?.mapNotNull { runCatching { gson.fromJson(it.readText(), Hoja::class.java) }.getOrNull() }
            ?.sortedByDescending { it.nombre }
            ?: emptyList()
    }

    fun guardar(hoja: Hoja) {
        File(dir, "${hoja.id}.json").writeText(gson.toJson(hoja))
    }

    fun cargar(id: String): Hoja? {
        val file = File(dir, "$id.json")
        if (!file.exists()) return null
        return runCatching { gson.fromJson(file.readText(), Hoja::class.java) }.getOrNull()
    }

    fun eliminar(id: String) {
        File(dir, "$id.json").delete()
    }
}
