package com.example.data

object DatabaseInitializer {

    val mockProfiles = listOf(
        ProfileEntity(
            uid = "user_aria",
            displayName = "Aria Stella",
            age = 22,
            birthDate = "2004-03-12",
            gender = "Wanita",
            interestedIn = "Pria",
            bio = "Suka kopi hitam sambil mematung menatap nebula. Let's talk about black holes! ☕✨",
            avatarId = 1, // Saturn
            tags = "Kopi,Sains,Membaca,Tech",
            distanceKm = 3,
            isMe = false
        ),
        ProfileEntity(
            uid = "user_leo",
            displayName = "Leo Orion",
            age = 26,
            birthDate = "2000-08-15",
            gender = "Pria",
            interestedIn = "Wanita",
            bio = "Pecinta fotografi galaksi & mendaki bukit demi langit bersih. Mau berburu rasi bintang bareng? 🌌📸",
            avatarId = 2, // Star
            tags = "Fotografi,Olahraga,Traveling,Musik",
            distanceKm = 7,
            isMe = false
        ),
        ProfileEntity(
            uid = "user_nova",
            displayName = "Nova Cosmic",
            age = 24,
            birthDate = "2002-05-18",
            gender = "Non-binary",
            interestedIn = "Semua",
            bio = "Music producer & synth fan. Mencari frekuensi yang selaras di alam semesta ini. 🎛️🛸",
            avatarId = 3, // Nebula / UFO
            tags = "Musik,Seni,Game,Traveling",
            distanceKm = 12,
            isMe = false
        ),
        ProfileEntity(
            uid = "user_lyra",
            displayName = "Lyra Vega",
            age = 25,
            birthDate = "2001-11-30",
            gender = "Wanita",
            interestedIn = "Semua",
            bio = "Kolektor piringan hitam & pencari kafe estetik tersembunyi. Mari mengorbit bersama! 🎧🌸",
            avatarId = 4, // Galaxy
            tags = "Musik,Kopi,Traveling,Kuliner",
            distanceKm = 15,
            isMe = false
        ),
        ProfileEntity(
            uid = "user_draco",
            displayName = "Draco Star",
            age = 29,
            birthDate = "1997-10-23",
            gender = "Pria",
            interestedIn = "Wanita",
            bio = "Peneliti astrofisika yang suka masak di waktu luang. Aku bisa meramal zodiakmu (bohong deng). 🪐🍳",
            avatarId = 5, // Comet
            tags = "Membaca,Sains,Kuliner,Film",
            distanceKm = 21,
            isMe = false
        ),
        ProfileEntity(
            uid = "user_cassie",
            displayName = "Cassiopeia",
            age = 20,
            birthDate = "2006-02-14",
            gender = "Wanita",
            interestedIn = "Pria",
            bio = "Gemar melukis fantasi luar angkasa & yoga di bawah sinar bulan. Suka kucing hitam. 🐱🎨",
            avatarId = 6, // Rocket
            tags = "Seni,Game,Kopi,Olahraga",
            distanceKm = 25,
            isMe = false
        ),
        ProfileEntity(
            uid = "user_sirius",
            displayName = "Sirius Alpha",
            age = 23,
            birthDate = "2003-04-09",
            gender = "Pria",
            interestedIn = "Wanita",
            bio = "Gamer garis keras & tech enthusiast. Mencari co-pilot untuk menjelajah galaksi kehidupan. 🎮🚀",
            avatarId = 7, // Planet Rings
            tags = "Game,Tech,Musik,Film",
            distanceKm = 34,
            isMe = false
        )
    )

    suspend fun initialize(repository: AstroRepository) {
        val existing = repository.getAllOtherProfiles()
        if (existing.isEmpty()) {
            repository.recreateMockProfiles(mockProfiles)
        }
    }
}
