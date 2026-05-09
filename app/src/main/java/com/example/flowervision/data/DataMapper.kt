package com.example.flowervision.data

import android.net.Uri
import androidx.core.net.toUri
import com.example.flowervision.data.source.network.model.perenual.FlowerCare
import com.example.flowervision.data.source.network.model.perenual.PerenualFlowers
import com.example.flowervision.data.source.network.model.plantnet.Prediction
import com.example.flowervision.domain.Distribution
import com.example.flowervision.domain.profile.Favorite
import com.example.flowervision.domain.Flower
import com.example.flowervision.domain.FlowerSpecieCare
import com.example.flowervision.domain.FlowerSpecieCareGuide
import com.example.flowervision.domain.FlowerSpecieDetails
import com.example.flowervision.domain.FlowerSpeciePictures
import com.example.flowervision.domain.FlowerSpecieSource
import com.example.flowervision.domain.PredictedFlower
import com.example.flowervision.domain.util.Converter.toSimpleString
import java.util.Locale

fun Array<String>.toListOfUri(): List<Uri> {
    val result = mutableListOf<Uri>()
    forEach { result.add(it.toUri()) }
    return result
}

fun List<Distribution>.toListOfPair(): List<Pair<String, Int>> {
    val result = mutableListOf<Pair<String, Int>>()
    forEach { result.add(Pair(it.location, it.count)) }
    return result
}

fun Favorite.toFlower(): Flower {
    return Flower(
        id = flowerId ?: -1,
        defaultPicture = defaultPicture,
        commonName = commonName,
        scientificName = scientificName,
        genus = flowerGenus,
        family = flowerFamily
    )
}

fun Prediction.toPredicatedFlowersList(): List<PredictedFlower> {
    val list = mutableListOf<PredictedFlower>()
    results?.forEach { it ->
        val pictures = mutableListOf<String>()
        it.images?.let { images ->
            images.forEach { image ->
                pictures.add(image.url.o)
            }
        }
        list.add(
            PredictedFlower(
                id = it.powo?.id ?: "",
                commonName = if (it.species?.commonNames.isNullOrEmpty()) "-" else it.species.commonNames[0],
                scientificName = it.species?.scientificNameWithoutAuthor ?: "-",
                probabilityScore = (it.score?.times(100))?.toInt() ?: 0,
                images = pictures,
                family = it.species?.family?.scientificNameWithoutAuthor ?: "-",
                genus = it.species?.genus?.scientificNameWithoutAuthor ?: "-",
            )
        )
    }
    return list
}

fun PerenualFlowers.toFlowersList(): List<Flower> {
    val list = mutableListOf<Flower>()
    data?.forEach {
        list.add(
            Flower(
                id = it.id,
                defaultPicture = it.default_image?.original_url,
                commonName = if (it.common_name != null) it.common_name.capitalize(Locale.ROOT) else "-",
                scientificName = if (it.scientific_name != null && it.scientific_name.isNotEmpty()) it.scientific_name[0] else "-",
                genus = it.genus ?: "-",
                family = it.family ?: "-"
            )
        )
    }
    return list
}

fun FlowerWrapper.toFlowerSpecieDetails(): FlowerSpecieDetails {
    val synonym = trefleFlower?.data?.synonyms.toSimpleString() ?: ""
    val nativeDistributions = trefleFlower?.data?.distributions?.native
        ?.distinctBy { it.name }
        ?.sortedByDescending { it.species_count }
        ?.take(5)
        ?.sortedBy { it.name }

    val distributions = mutableListOf<Distribution>()

    if (nativeDistributions != null && nativeDistributions.isNotEmpty()) {
        nativeDistributions.forEach {
            distributions.add(Distribution(it.name, it.species_count))
        }
    }

    return FlowerSpecieDetails(
        id = perenualFlower?.id ?: 0,
        commonName = if (perenualFlower?.common_name.isNullOrEmpty()) "-" else perenualFlower.common_name.capitalize(Locale.ROOT),
        scientificName = if (perenualFlower?.scientific_name.isNullOrEmpty()) "-" else perenualFlower.scientific_name[0],
        defaultPicture = perenualFlower?.default_image?.original_url ?: "",
        family = perenualFlower?.family ?: "-",
        genus = perenualFlower?.genus ?: "-",
        status = trefleFlower?.data?.status ?: "-",
        medicinal = perenualFlower?.medicinal ?: false,
        edible = perenualFlower?.edible_fruit == true || perenualFlower?.edible_leaf == true,
        poisonousToHuman = perenualFlower?.poisonous_to_humans ?: false,
        poisonousToPets = perenualFlower?.poisonous_to_pets ?: false,
        maintenance = perenualFlower?.maintenance ?: "-",
        indoorFlower = perenualFlower?.indoor ?: false,
        thornyFlower = perenualFlower?.thorny ?: false,
        invasiveFlower = perenualFlower?.invasive,
        minDimension = if (perenualFlower?.dimensions.isNullOrEmpty()) 0.0 else perenualFlower.dimensions[0].min_value,
        maxDimension = if (perenualFlower?.dimensions.isNullOrEmpty()) 0.0 else perenualFlower.dimensions[0].max_value,
        droughtTolerant = perenualFlower?.drought_tolerant,
        saltTolerant = perenualFlower?.salt_tolerant,
        growthHabit = trefleFlower?.data?.specifications?.growth_habit ?: "-",
        growthRate = trefleFlower?.data?.specifications?.growth_rate ?: "-",
        floweringSeason = perenualFlower?.flowering_season ?: "-",
        propagation = if (perenualFlower?.propagation.isNullOrEmpty()) "-" else perenualFlower.propagation[0],
        hardinessMapUrl = perenualFlower?.hardiness_location?.full_url ?: "",
        distributions = distributions,
        origin = if (perenualFlower?.origin.isNullOrEmpty()) "-" else perenualFlower.origin[0],
        description = perenualFlower?.description ?: "No data available",
        synonyms = synonym
    )
}

fun FlowerWrapper.toFlowerSpecieSource(): FlowerSpecieSource {
    return FlowerSpecieSource(
        id = perenualFlower?.id ?: 0,
        year = if (trefleFlower?.data?.year != null) trefleFlower.data.year.toString() else "-",
        author = trefleFlower?.data?.author ?: "-",
        bibliography = trefleFlower?.data?.bibliography ?: "-"
    )
}

fun FlowerWrapper.toFlowerSpeciePictures(): FlowerSpeciePictures {
    val flowerPictures = mutableListOf<String>()
    val leafPictures = mutableListOf<String>()

    trefleFlower?.data?.images?.let { images ->
        images.flower?.forEach { image ->
            image.image_url?.let { url ->
                flowerPictures.add(url)
            }
        }
        images.leaf?.forEach { image ->
            image.image_url?.let { url ->
                leafPictures.add(url)
            }
        }
    }
    return FlowerSpeciePictures(flowerPictures, leafPictures)
}

fun FlowerCare.toFlowerSpecieCareGuide(): FlowerSpecieCareGuide {
    return FlowerSpecieCareGuide(
        data?.get(0)?.section[0]?.description ?: "No data available",
        data?.get(0)?.section[1]?.description ?: "No data available",
        data?.get(0)?.section[2]?.description ?: "No data available"
    )
}

fun FlowerWrapper.toFlowerSpecieCare(): FlowerSpecieCare {
    return FlowerSpecieCare(
        id = perenualFlower?.id ?: 0,
        careLevel = perenualFlower?.care_level ?: "-",
        sunlight = if (perenualFlower?.sunlight.isNullOrEmpty()) "-" else perenualFlower.sunlight[0],
        watering = perenualFlower?.watering ?: "-",
        wateringPeriod = (perenualFlower?.watering_general_benchmark?.value ?: "-") + " " + (perenualFlower?.watering_general_benchmark?.unit ?: ""),
        soilTexture = if (perenualFlower?.soil.isNullOrEmpty()) "-" else perenualFlower.soil[0],
        minSoilPh = trefleFlower?.data?.growth?.ph_minimum?.toString() ?: "",
        maxSoilPh = trefleFlower?.data?.growth?.ph_maximum?.toString() ?: "",
        soilSalinityScore = if (trefleFlower?.data?.growth?.soil_salinity != null) trefleFlower.data.growth.soil_salinity.toString() else "-",
        soilNutrimentsScore = if (trefleFlower?.data?.growth?.soil_nutriments != null) trefleFlower.data.growth.soil_nutriments.toString() else "-",
        pestSusceptibility = if (perenualFlower?.pest_susceptibility.isNullOrEmpty()) "-" else perenualFlower.pest_susceptibility.joinToString(", "),
        attracts = if (perenualFlower?.attracts.isNullOrEmpty()) "-" else perenualFlower.attracts.joinToString(", "),
        pruningMonths = if (perenualFlower?.pruning_month.isNullOrEmpty()) "-" else perenualFlower.pruning_month.distinct().joinToString(", "),
        pruningCount = "-",
    )
}
