package com.example.data.model

import androidx.compose.runtime.Immutable

enum class HistoryEra(val label: String, val span: String) {
  ALL("All Eras", "3300 BCE–Present"),
  ANCIENT("Ancient", "3300 BCE–700 CE"),
  MEDIEVAL("Medieval", "700–1757 CE"),
  MODERN("Modern", "1757–1947 CE"),
  INDEPENDENT("Post-1947", "1947–Present"),
}

enum class IndiaRegion(val label: String, val shortLabel: String, val summary: String) {
  NORTH("North India", "North", "Himalayan peaks, fertile Indo-Gangetic plains, and historic imperial capitals."),
  WEST("West India", "West", "Thar desert, Arabian Sea coastline, volcanic plateaus, and maritime trade ports."),
  EAST("East India", "East", "Sacred river deltas, mineral-rich Chota Nagpur plateau, and ancient learning seats."),
  CENTRAL("Central India", "Central", "Dense Vindhya-Satpura forests, tiger reserves, and rock-cut temple heritage."),
  SOUTH("South India", "South", "Deccan plateau, Western & Eastern Ghats, spice coasts, and Dravidian architecture."),
  NORTHEAST("North-East India", "NE", "Mighty Brahmaputra valley, cloud-forested hills, living root bridges, and biodiversity."),
}

enum class GeographyCategory(val label: String) {
  STATES("States & UTs"),
  RIVERS("Rivers"),
  LANDFORMS("Landforms"),
  MONUMENTS("Monuments"),
}

enum class QuizTopic(val label: String, val description: String) {
  ALL("Grand Mix", "All history & geography"),
  ANCIENT_MEDIEVAL("Dynasties & Eras", "Indus to Mughals"),
  MODERN_HISTORY("Freedom & Modern", "1757 to Republic"),
  STATES_CAPITALS("States & UTs", "Capitals, regions & facts"),
  RIVERS_MOUNTAINS("Physical Atlas", "Rivers, peaks & passes"),
  HERITAGE("UNESCO & Culture", "Monuments & architecture"),
}

enum class QuizDifficulty(val label: String) {
  ALL("All Levels"),
  FOUNDATIONAL("Foundational"),
  SCHOLAR("Scholar"),
}

enum class EventArtType {
  HERO_HERITAGE,
  HISTORY_PILLAR,
  PHYSICAL_ATLAS,
  STEPWELL_MONUMENT,
}

@Immutable
data class GeoSitePin(
  val label: String,
  val mapX: Float,
  val mapY: Float,
)

@Immutable
data class HistoryEvent(
  val id: String,
  val yearLabel: String,
  val sortYear: Int,
  val title: String,
  val subtitle: String,
  val era: HistoryEra,
  val category: String,
  val region: IndiaRegion,
  val location: String,
  val summary: String,
  val keyFigures: List<String>,
  val impact: String,
  val mapX: Float, // Normalized 0..1 on India map
  val mapY: Float,
  val narratorName: String = "Chronicle Guide",
  val narratorTitle: String = "Historian of Bharat",
  val narratorPitch: Float = 1.0f,
  val narratorScript: String = summary,
  val quote: String = "",
  val quoteSource: String = "",
  val causes: String = "",
  val aftermath: String = "",
  val economyAndCulture: String = "",
  val primarySources: List<String> = emptyList(),
  val relatedSites: List<GeoSitePin> = emptyList(),
  val routePoints: List<Pair<Float, Float>> = emptyList(),
  val artType: EventArtType = EventArtType.HISTORY_PILLAR,
)

@Immutable
data class Dynasty(
  val id: String,
  val name: String,
  val period: String,
  val era: HistoryEra,
  val capital: String,
  val keyRulers: String,
  val peakExtent: String,
  val legacy: String,
  val architecture: String,
)

@Immutable
data class StateUt(
  val id: String,
  val name: String,
  val capital: String,
  val isUnionTerritory: Boolean,
  val region: IndiaRegion,
  val areaSqKm: Int,
  val formedYear: String,
  val languages: String,
  val majorRivers: String,
  val famousFor: String,
  val description: String,
  val mapX: Float,
  val mapY: Float,
)

@Immutable
data class RiverFeature(
  val id: String,
  val name: String,
  val system: String, // "Himalayan" or "Peninsular"
  val lengthKm: Int,
  val origin: String,
  val emptiesInto: String,
  val statesCovered: String,
  val tributaries: String,
  val significance: String,
  val pathPoints: List<Pair<Float, Float>>,
)

@Immutable
data class LandformFeature(
  val id: String,
  val name: String,
  val type: String, // Mountain Range, Peak, Desert, Plateau, Plain, Pass, Delta, Islands
  val elevationOrExtent: String,
  val region: IndiaRegion,
  val location: String,
  val description: String,
  val ecologicalNote: String,
  val mapX: Float,
  val mapY: Float,
)

@Immutable
data class MonumentFeature(
  val id: String,
  val name: String,
  val state: String,
  val builtEra: String,
  val isUnesco: Boolean,
  val architecturalStyle: String,
  val description: String,
  val historyNote: String,
  val region: IndiaRegion,
  val mapX: Float,
  val mapY: Float,
)

@Immutable
data class QuizQuestion(
  val id: String,
  val prompt: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String,
  val topic: QuizTopic,
  val difficulty: QuizDifficulty,
)

@Immutable
data class DidYouKnowFact(
  val id: String,
  val category: String,
  val fact: String,
  val detail: String,
)

sealed interface AtlasDetailItem {
  val itemId: String
  val itemType: String
  val displayTitle: String
  val displaySubtitle: String

  data class Event(val event: HistoryEvent) : AtlasDetailItem {
    override val itemId: String = event.id
    override val itemType: String = "HISTORY"
    override val displayTitle: String = event.title
    override val displaySubtitle: String = "${event.yearLabel} • ${event.location}"
  }

  data class Empire(val dynasty: Dynasty) : AtlasDetailItem {
    override val itemId: String = dynasty.id
    override val itemType: String = "DYNASTY"
    override val displayTitle: String = dynasty.name
    override val displaySubtitle: String = "${dynasty.period} • ${dynasty.capital}"
  }

  data class State(val state: StateUt) : AtlasDetailItem {
    override val itemId: String = state.id
    override val itemType: String = "STATE"
    override val displayTitle: String = state.name
    override val displaySubtitle: String = "Capital: ${state.capital} • ${state.region.label}"
  }

  data class River(val river: RiverFeature) : AtlasDetailItem {
    override val itemId: String = river.id
    override val itemType: String = "RIVER"
    override val displayTitle: String = river.name
    override val displaySubtitle: String = "${river.lengthKm} km • ${river.system} System"
  }

  data class Landform(val landform: LandformFeature) : AtlasDetailItem {
    override val itemId: String = landform.id
    override val itemType: String = "LANDFORM"
    override val displayTitle: String = landform.name
    override val displaySubtitle: String = "${landform.type} • ${landform.location}"
  }

  data class Monument(val monument: MonumentFeature) : AtlasDetailItem {
    override val itemId: String = monument.id
    override val itemType: String = "MONUMENT"
    override val displayTitle: String = monument.name
    override val displaySubtitle: String = "${monument.state} • ${monument.builtEra}"
  }
}
