package com.example.data.model

data class District(
    val id: String,
    val nameEnglish: String,
    val nameBengali: String,
    val latitude: Double,
    val longitude: Double
)

object BangladeshDistricts {
    val allDistricts: List<District> = listOf(
        District("dhaka", "Dhaka", "ঢাকা", 23.8103, 90.4125),
        District("chattogram", "Chattogram", "চট্টগ্রাম", 22.3569, 91.7832),
        District("sylhet", "Sylhet", "সিলেট", 24.8949, 91.8687),
        District("rajshahi", "Rajshahi", "রাজশাহী", 24.3745, 88.6042),
        District("khulna", "Khulna", "খুলনা", 22.8456, 89.5403),
        District("barishal", "Barishal", "বরিশাল", 22.7010, 90.3535),
        District("rangpur", "Rangpur", "রংপুর", 25.7439, 89.2752),
        District("mymensingh", "Mymensingh", "ময়মনসিংহ", 24.7471, 90.4203),
        District("bagerhat", "Bagerhat", "বাগেরহাট", 22.6516, 89.7859),
        District("bandarban", "Bandarban", "বান্দরবান", 22.1953, 92.2184),
        District("barguna", "Barguna", "বরগুনা", 22.1590, 90.1257),
        District("bhola", "Bhola", "ভোলা", 22.6859, 90.6482),
        District("bogura", "Bogura", "বগুড়া", 24.8465, 89.3776),
        District("brahmanbaria", "Brahmanbaria", "ব্রাহ্মণবাড়িয়া", 23.9571, 91.1119),
        District("chandpur", "Chandpur", "চাঁদপুর", 23.2333, 90.6713),
        District("chapainawabganj", "Chapainawabganj", "চাঁপাইনবাবগঞ্জ", 24.5965, 88.2775),
        District("chuadanga", "Chuadanga", "চুয়াডাঙ্গা", 23.6402, 88.8418),
        District("coxsbazar", "Cox's Bazar", "কক্সবাজার", 21.4272, 92.0058),
        District("cumilla", "Cumilla", "কুমিল্লা", 23.4607, 91.1809),
        District("dinajpur", "Dinajpur", "দিনাজপুর", 25.6217, 88.6355),
        District("faridpur", "Faridpur", "ফরিদপুর", 23.6071, 89.8429),
        District("feni", "Feni", "ফেনী", 23.0159, 91.3976),
        District("gaibandha", "Gaibandha", "গাইবান্ধা", 25.3288, 89.5281),
        District("gazipur", "Gazipur", "গাজীপুর", 23.9999, 90.4203),
        District("gopalganj", "Gopalganj", "গোপালগঞ্জ", 23.0051, 89.8266),
        District("habiganj", "Habiganj", "হবিগঞ্জ", 24.3749, 91.4155),
        District("jamalpur", "Jamalpur", "জামালপুর", 24.9375, 89.9378),
        District("jashore", "Jashore", "যশোর", 23.1634, 89.2182),
        District("jhalokathi", "Jhalokathi", "ঝালকাঠি", 22.6406, 90.1987),
        District("jhenaidah", "Jhenaidah", "ঝিনাইদহ", 23.5448, 89.1539),
        District("joypurhat", "Joypurhat", "জয়পুরহাট", 25.0968, 89.0227),
        District("khagrachhari", "Khagrachhari", "খাগড়াছড়ি", 23.1193, 91.9847),
        District("kishoreganj", "Kishoreganj", "কিশোরগঞ্জ", 24.4449, 90.7766),
        District("kurigram", "Kurigram", "কুড়িগ্রাম", 25.8054, 89.6362),
        District("kushtia", "Kushtia", "কুষ্টিয়া", 23.9013, 89.1205),
        District("lakshmipur", "Lakshmipur", "লক্ষ্মীপুর", 22.9425, 90.8412),
        District("lalmonirhat", "Lalmonirhat", "লালমনিরহাট", 25.9923, 89.2847),
        District("madaripur", "Madaripur", "মাদারীপুর", 23.1641, 90.1897),
        District("magura", "Magura", "মাগুরা", 23.4873, 89.4199),
        District("manikganj", "Manikganj", "মানিকগঞ্জ", 23.8617, 90.0003),
        District("meherpur", "Meherpur", "মেহেরপুর", 23.7622, 88.6318),
        District("moulvibazar", "Moulvibazar", "মৌলভীবাজার", 24.4829, 91.7774),
        District("munshiganj", "Munshiganj", "মুন্সীগঞ্জ", 23.5422, 90.5305),
        District("naogaon", "Naogaon", "নওগাঁ", 24.7936, 88.9318),
        District("narail", "Narail", "নড়াইল", 23.1725, 89.5127),
        District("narayanganj", "Narayanganj", "নারায়ণগঞ্জ", 23.6238, 90.5000),
        District("narsingdi", "Narsingdi", "নরসিংদী", 23.9322, 90.7154),
        District("natore", "Natore", "নাটোর", 24.4206, 89.0003),
        District("netrokona", "Netrokona", "নেত্রকোনা", 24.8710, 90.7279),
        District("nilphamari", "Nilphamari", "নীলফামারী", 25.9318, 88.8560),
        District("noakhali", "Noakhali", "নোয়াখালী", 22.8696, 91.0994),
        District("pabna", "Pabna", "পাবনা", 24.0064, 89.2372),
        District("panchagarh", "Panchagarh", "পঞ্চগড়", 26.3411, 88.5542),
        District("patuakhali", "Patuakhali", "পটুয়াখালী", 22.3596, 90.3299),
        District("pirojpur", "Pirojpur", "পিরোজপুর", 22.5841, 89.9720),
        District("rajbari", "Rajbari", "রাজবাড়ী", 23.7574, 89.6445),
        District("rangamati", "Rangamati", "রাঙ্গামাটি", 22.6533, 92.1789),
        District("satkhira", "Satkhira", "সাতক্ষীরা", 22.7185, 89.0705),
        District("shariatpur", "Shariatpur", "শরীয়তপুর", 23.2423, 90.4348),
        District("sherpur", "Sherpur", "শেরপুর", 25.0205, 90.0153),
        District("sirajganj", "Sirajganj", "সিরাজগঞ্জ", 24.4534, 89.7007),
        District("sunamganj", "Sunamganj", "সুনামগঞ্জ", 25.0658, 91.3950),
        District("tangail", "Tangail", "টাঙ্গাইল", 24.2513, 89.9167),
        District("thakurgaon", "Thakurgaon", "ঠাকুরগাঁও", 26.0337, 88.4617)
    )

    val defaultDistrict: District = allDistricts.first()

    fun findById(id: String): District {
        return allDistricts.firstOrNull { it.id == id } ?: defaultDistrict
    }
}
