package com.example.data

import com.example.model.RadioStation

/**
 * Curated, high-availability public live internet radio streams (Turkish & international)
 * so playback starts immediately even before the remote Radio Browser directory loads.
 */
object CuratedStations {
    val defaults: List<RadioStation> = listOf(
        RadioStation(
            id = "curated_trt_fm",
            name = "TRT FM",
            streamUrl = "https://rd-trtfm.medya.trt.com.tr/master.m3u8",
            genre = "Türkçe Pop",
            countryCode = "TR",
            bitrate = 128,
            frequencyMHz = 91.4f,
            tags = "turkish,pop,türkçe,trt"
        ),
        RadioStation(
            id = "curated_trt_radyo3",
            name = "TRT Radyo 3",
            streamUrl = "https://rd-trtradyo3.medya.trt.com.tr/master.m3u8",
            genre = "Klasik & Caz",
            countryCode = "TR",
            bitrate = 128,
            frequencyMHz = 88.2f,
            tags = "turkish,classic,jazz,klasik,caz,trt"
        ),
        RadioStation(
            id = "curated_trt_nagme",
            name = "TRT Nağme",
            streamUrl = "https://rd-trtnagme.medya.trt.com.tr/master.m3u8",
            genre = "Türk Sanat Müziği",
            countryCode = "TR",
            bitrate = 128,
            frequencyMHz = 101.6f,
            tags = "turkish,türkçe,sanat,classic,trt"
        ),
        RadioStation(
            id = "curated_trt_turku",
            name = "TRT Türkü",
            streamUrl = "https://rd-trtturku.medya.trt.com.tr/master.m3u8",
            genre = "Türk Halk Müziği",
            countryCode = "TR",
            bitrate = 128,
            frequencyMHz = 98.6f,
            tags = "turkish,türkçe,folk,trt"
        ),
        RadioStation(
            id = "curated_trt_haber",
            name = "TRT Radyo Haber",
            streamUrl = "https://rd-trtradyohaber.medya.trt.com.tr/master.m3u8",
            genre = "Haber",
            countryCode = "TR",
            bitrate = 128,
            frequencyMHz = 95.6f,
            tags = "turkish,haber,news,trt"
        ),
        RadioStation(
            id = "curated_somafm_groove",
            name = "SomaFM Groove Salad",
            streamUrl = "https://ice1.somafm.com/groovesalad-128-mp3",
            genre = "Chill & Lo-Fi",
            countryCode = "US",
            bitrate = 128,
            frequencyMHz = 93.2f,
            tags = "ambient,chill,lofi,jazz,downtempo"
        ),
        RadioStation(
            id = "curated_swiss_jazz",
            name = "Radio Swiss Jazz",
            streamUrl = "https://stream.srg-ssr.ch/m/rsj/mp3_128",
            genre = "Caz & Soul",
            countryCode = "CH",
            bitrate = 128,
            frequencyMHz = 96.8f,
            tags = "jazz,caz,soul,blues,chill"
        ),
        RadioStation(
            id = "curated_swiss_classic",
            name = "Radio Swiss Classic",
            streamUrl = "https://stream.srg-ssr.ch/m/rsc_de/mp3_128",
            genre = "Klasik Müzik",
            countryCode = "CH",
            bitrate = 128,
            frequencyMHz = 89.8f,
            tags = "classical,classic,klasik,orchestra"
        ),
        RadioStation(
            id = "curated_somafm_indie",
            name = "SomaFM Indie Pop Rocks!",
            streamUrl = "https://ice1.somafm.com/indiepop-128-mp3",
            genre = "Indie & Rock",
            countryCode = "US",
            bitrate = 128,
            frequencyMHz = 104.2f,
            tags = "rock,indie,pop,alternative"
        ),
        RadioStation(
            id = "curated_fip",
            name = "FIP Radio",
            streamUrl = "https://icecast.radiofrance.fr/fip-midfi.mp3",
            genre = "Eklektik & Caz",
            countryCode = "FR",
            bitrate = 128,
            frequencyMHz = 105.1f,
            tags = "jazz,pop,eclectic,caz,chill"
        ),
        RadioStation(
            id = "curated_somafm_lush",
            name = "SomaFM Lush",
            streamUrl = "https://ice1.somafm.com/lush-128-mp3",
            genre = "Akustik & Lo-Fi",
            countryCode = "US",
            bitrate = 128,
            frequencyMHz = 90.4f,
            tags = "lofi,chill,vocal,ambient,jazz"
        ),
        RadioStation(
            id = "curated_somafm_metal",
            name = "SomaFM Underground 80s",
            streamUrl = "https://ice1.somafm.com/u80s-128-mp3",
            genre = "80'ler & Rock",
            countryCode = "US",
            bitrate = 128,
            frequencyMHz = 106.4f,
            tags = "rock,80s,synthpop,pop"
        )
    )
}
