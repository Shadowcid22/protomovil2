package com.example.desarrolloappmobili.data

import kotlinx.coroutines.Dispatchers
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.Locale
import kotlinx.coroutines.withContext
import java.text.Normalizer

object LocationData {
    private const val API_KEY = "5ff70e77743c244634136b95ac96b807ddd6099be838e0bdc4b1cdeabb7bd4f4"

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.countrystatecity.in/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val service = retrofit.create(LocationService::class.java)

    private val countryCache = mutableMapOf<String, String>()
    private val stateCache = mutableMapOf<String, List<State>>()
    private val cityCacheByCountry = mutableMapOf<String, List<City>>()

    private var countryMapCache: Map<String, String>? = null

    private fun String.normalize(): String {
        return Normalizer.normalize(this, Normalizer.Form.NFD)
            .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
            .lowercase()
            .trim()
    }

    private fun getCountryMap(): Map<String, String> {
        if (countryMapCache != null) return countryMapCache!!
        val map = mutableMapOf<String, String>()
        val locales = Locale.getAvailableLocales()
        for (locale in locales) {
            val displaySpanish = locale.getDisplayCountry(Locale("es")).normalize()
            val displayEnglish = locale.getDisplayCountry(Locale.US)
            if (displaySpanish.isNotEmpty()) {
                map[displaySpanish] = displayEnglish
            }
        }
        countryMapCache = map
        return map
    }

    private suspend fun translateCountryToEnglish(countryInSpanish: String): String = withContext(Dispatchers.Default) {
        val normalizedSpanish = countryInSpanish.normalize()
        getCountryMap()[normalizedSpanish] ?: countryInSpanish
    }

    private suspend fun getCountryIso(countryName: String): String? = withContext(Dispatchers.IO) {
        val englishNameNormalized = translateCountryToEnglish(countryName).normalize()

        // Prioridad absoluta para Chile
        if (englishNameNormalized == "chile" || englishNameNormalized.contains("chile")) return@withContext "CL"

        if (countryCache.isEmpty()) {
            try {
                val countries = service.getCountries(API_KEY)
                countries.forEach {
                    countryCache[it.name.normalize()] = it.iso2
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        return@withContext countryCache[englishNameNormalized]
    }

    suspend fun getStatesByCountry(country: String): List<String> = withContext(Dispatchers.IO) {
        if (country.isBlank()) return@withContext emptyList()
        val ciso = getCountryIso(country) ?: return@withContext emptyList()

        if (!stateCache.containsKey(ciso)) {
            try {
                val states = service.getStates(API_KEY, ciso)
                stateCache[ciso] = states
            } catch (e: Exception) {
                e.printStackTrace()
                return@withContext emptyList()
            }
        }

        return@withContext stateCache[ciso]?.map { it.name } ?: emptyList()
    }

    suspend fun getCitiesByState(country: String, stateName: String): List<String> = withContext(Dispatchers.IO) {
        if (country.isBlank() || stateName.isBlank()) return@withContext emptyList()

        val ciso = getCountryIso(country) ?: return@withContext emptyList()
        val normalizedStateTarget = stateName.normalize()

        // 1. CARGA DE ESTADOS SI NO ESTÁN EN CACHÉ
        if (!stateCache.containsKey(ciso)) {
            try {
                val states = service.getStates(API_KEY, ciso)
                stateCache[ciso] = states
            } catch (e: Exception) { e.printStackTrace() }
        }

        val statesInCountry = stateCache[ciso] ?: emptyList()

        // Búsqueda flexible para emparejar el estado seleccionado
        val selectedState = statesInCountry.find {
            val norm = it.name.normalize()
            norm == normalizedStateTarget ||
                    normalizedStateTarget.contains(norm) ||
                    norm.contains(normalizedStateTarget)
        }

        // 2. INTERCEPCIÓN ESPECIAL PARA CHILE RM (Soluciona las comunas faltantes de Santiago en la API)
        if (ciso == "CL") {
            val isRM = selectedState?.iso2 == "RM" ||
                    selectedState?.name?.contains("Metropolitana", ignoreCase = true) == true ||
                    normalizedStateTarget.contains("metropolitana") ||
                    normalizedStateTarget.contains("santiago")

            if (isRM) {
                return@withContext listOf(
                    "Alhué", "Buin", "Calera de Tango", "Cerrillos", "Cerro Navia", "Colina", "Conchalí",
                    "Curacaví", "El Bosque", "El Monte", "Estación Central", "Huechuraba", "Independencia",
                    "Isla de Maipo", "La Cisterna", "La Florida", "La Granja", "La Pintana", "La Reina",
                    "Lampa", "Las Condes", "Lo Barnechea", "Lo Espejo", "Lo Prado", "Macul", "Maipú",
                    "María Pinto", "Melipilla", "Ñuñoa", "Padre Hurtado", "Paine", "Pedro Aguirre Cerda",
                    "Peñaflor", "Peñalolén", "Pirque", "Providencia", "Pudahuel", "Puente Alto", "Quilicura",
                    "Quinta Normal", "Recoleta", "Renca", "San Bernardo", "San Joaquín", "San José de Maipo",
                    "San Miguel", "San Pedro", "San Ramón", "Santiago", "Talagante", "Tiltil", "Vitacura"
                ).sorted()
            }
        }

        // 3. CARGA DIRECTA DE CIUDADES POR REGIÓN (Rápido, ligero y evita fallos/timeouts en Aysén y otras regiones)
        if (selectedState != null) {
            try {
                val regionalCities = service.getCitiesByState(API_KEY, ciso, selectedState.iso2)
                if (regionalCities.isNotEmpty()) {
                    return@withContext regionalCities.map { it.name }.distinct().sorted()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Si la consulta regional falla por algún motivo, continúa al respaldo general
            }
        }

        // 4. RESPALDO GENERAL: Intenta cargar todas las ciudades del país entero como último recurso
        if (!cityCacheByCountry.containsKey(ciso)) {
            try {
                val allCities = service.getCitiesByCountry(API_KEY, ciso)
                cityCacheByCountry[ciso] = allCities
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val allCities = cityCacheByCountry[ciso] ?: emptyList()

        if (selectedState == null) {
            // Si el estado no se emparejó pero es Chile, soltamos todo el universo para que el buscador ayude
            return@withContext if (ciso == "CL") allCities.map { it.name }.distinct().sorted() else emptyList()
        }

        // Intentamos filtrar localmente contra la caché global del país si se descargó exitosamente
        val filtered = allCities.filter { it.stateCode == selectedState.iso2 }

        return@withContext if (filtered.isEmpty() && allCities.isNotEmpty()) {
            allCities.map { it.name }.distinct().sorted()
        } else {
            filtered.map { it.name }.distinct().sorted()
        }
    }
}