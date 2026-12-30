package com.example.ui

import com.example.ui.components.touchFeedback

import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.CropDiseaseScan
import com.example.viewmodel.AgriViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// High-quality crop disease data with dual-language fields and specific treatment specs
data class LocalizedDiseaseInfo(
    val cropKey: String,
    val cropNameEn: String,
    val cropNameHi: String,
    val diseaseNameEn: String,
    val diseaseNameHi: String,
    val scientificName: String,
    val severityEn: String,
    val severityHi: String,
    val severityColor: Color,
    val affectedAreaPct: Int,
    val confidence: String,
    val symptomsEn: List<String>,
    val symptomsHi: List<String>,
    val organicCureEn: List<String>,
    val organicCureHi: List<String>,
    val chemicalCureEn: List<String>,
    val chemicalCureHi: List<String>,
    val chemicalProduct: String,
    val chemicalDosage: String,
    val preventionEn: List<String>,
    val preventionHi: List<String>
)

val localizedCatalog = listOf(
    LocalizedDiseaseInfo(
        cropKey = "tomato",
        cropNameEn = "Tomato",
        cropNameHi = "टमाटर",
        diseaseNameEn = "Early Blight",
        diseaseNameHi = "अगेती झुलसा",
        scientificName = "Alternaria solani",
        severityEn = "MODERATE",
        severityHi = "मध्यम",
        severityColor = Color(0xFFFF9800),
        affectedAreaPct = 35,
        confidence = "94%",
        symptomsEn = listOf(
            "Dark spots with concentric rings (target bullseye pattern) on older leaves.",
            "Leaves turn yellow and drop prematurely.",
            "Dark, sunken lesions near the stem end of fruits."
        ),
        symptomsHi = listOf(
            "पुरानी पत्तियों पर गाढ़े गोल छल्लेदार धब्बे (बुल्सआई पैटर्न) बनना।",
            "पत्तियां पीली पड़कर समय से पहले गिरने लगती हैं।",
            "फलों के डंठल के पास गहरे, धंसे हुए घाव दिखाई देना।"
        ),
        organicCureEn = listOf(
            "Spray copper hydroxide organic mixture or neem oil (5ml/L of water).",
            "Prune lower infected foliage to reduce fungal spore splash from soil."
        ),
        organicCureHi = listOf(
            "तांबे आधारित जैविक कवकनाशी या नीम के तेल (5ml/लीटर) का छिड़काव करें।",
            "संक्रमित निचली पत्तियों को काटकर अलग करें ताकि मिट्टी से कवक न फैले।"
        ),
        chemicalCureEn = listOf(
            "Spray Mancozeb 75% WP @ 2g per Litre of water.",
            "Apply Chlorothalonil according to standard recommended rates."
        ),
        chemicalCureHi = listOf(
            "मैंकोज़ेब 75% WP कवकनाशी @ 2 ग्राम प्रति लीटर पानी का छिड़काव करें।",
            "लेबल के निर्देशों के अनुसार क्लोरोथैलोनिल फफूंदनाशक का छिड़काव करें।"
        ),
        chemicalProduct = "Mancozeb 75% WP",
        chemicalDosage = "2g/L of water",
        preventionEn = listOf(
            "Follow 3-year crop rotation (avoid potato/eggplant in same plot).",
            "Water at the base of plants; avoid overhead sprinkling."
        ),
        preventionHi = listOf(
            "3 साल का फसल चक्र अपनाएं (टमाटर और आलू साथ-साथ न उगाएं)।",
            "पौधों की जड़ों में पानी दें; पत्तियों को गीला रखने से बचें।"
        )
    ),
    LocalizedDiseaseInfo(
        cropKey = "wheat",
        cropNameEn = "Wheat",
        cropNameHi = "गेहूं",
        diseaseNameEn = "Yellow Rust",
        diseaseNameHi = "पीला रतुआ",
        scientificName = "Puccinia striiformis",
        severityEn = "SEVERE",
        severityHi = "गंभीर",
        severityColor = Color(0xFFF44336),
        affectedAreaPct = 68,
        confidence = "97%",
        symptomsEn = listOf(
            "Bright yellow stripes of pustules parallel to leaf veins.",
            "Yellow powder easily rubs off on fingers upon contact.",
            "Weakened stems and shriveled grains causing major yield drop."
        ),
        symptomsHi = listOf(
            "पत्तियों की नसों के समानांतर पीले रंग की चमकदार धारियां बनना।",
            "पत्तियों को छूने पर पीला पाउडर उंगलियों पर आसानी से लग जाता है।",
            "तने का कमजोर होना और अनाज सिकुड़ना, जिससे पैदावार गिरती है।"
        ),
        organicCureEn = listOf(
            "Spray bio-fungicide containing Bacillus subtilis formulation.",
            "Apply diluted fermented cow urine solution (1:10 dilution)."
        ),
        organicCureHi = listOf(
            "बैसिलस सबटिलिस युक्त जैविक कवकनाशी का छिड़काव करें।",
            "किण्वित गोमूत्र के जैविक घोल (1:10 अनुपात) का नियमित स्प्रे करें।"
        ),
        chemicalCureEn = listOf(
            "Spray Propiconazole 25% EC (Tilt) @ 1ml per Litre of water instantly.",
            "Apply systemic Tebuconazole fungicide on early identification."
        ),
        chemicalCureHi = listOf(
            "प्रोपिकोनाज़ोल 25% EC (टिल्ट) @ 1 मिली प्रति लीटर पानी की दर से तुरंत स्प्रे करें।",
            "प्रारंभिक पहचान होने पर प्रणालीगत टेबुकोनाज़ोल का छिड़काव करें।"
        ),
        chemicalProduct = "Propiconazole 25% EC",
        chemicalDosage = "1ml/L of water",
        preventionEn = listOf(
            "Sow yellow-rust resistant wheat varieties recommended for your region.",
            "Avoid late sowing (complete by mid-November) and excess urea."
        ),
        preventionHi = listOf(
            "पीला रतुआ रोधी अनुशंसित उन्नत गेहूं किस्मों की बुआई करें।",
            "देर से बुआई से बचें (नवंबर मध्य तक पूरी करें) और यूरिया अधिक न दें।"
        )
    ),
    LocalizedDiseaseInfo(
        cropKey = "potato",
        cropNameEn = "Potato",
        cropNameHi = "आलू",
        diseaseNameEn = "Late Blight",
        diseaseNameHi = "पछेती झुलसा",
        scientificName = "Phytophthora infestans",
        severityEn = "SEVERE",
        severityHi = "गंभीर",
        severityColor = Color(0xFFF44336),
        affectedAreaPct = 78,
        confidence = "98%",
        symptomsEn = listOf(
            "Water-soaked dark lesions starting on leaf tips, turning dry and black.",
            "White velvety fungal growth on the underside of leaves during wet periods.",
            "Tubers turn purplish-brown, rot, and emit a distinct foul odor."
        ),
        symptomsHi = listOf(
            "पत्तियों के सिरों पर पानीदार गहरे रंग के धब्बे बनना जो बाद में काले पड़ते हैं।",
            "आर्द्र व गीले मौसम में पत्तियों की निचली सतह पर सफेद मखमली कवक उगना।",
            "आलू कंद बैंगनी-भूरे होकर सड़ने लगते हैं और तीखी दुर्गंध आती है।"
        ),
        organicCureEn = listOf(
            "Spray copper hydroxide organic mixture at first forecast of damp weather.",
            "Sprinkle dry wood ash over damp foliage to reduce leaf-surface moisture."
        ),
        organicCureHi = listOf(
            "मौसम में नमी बढ़ते ही जैविक कॉपर हाइड्रोक्साइड मिश्रण का छिड़काव करें।",
            "पत्तियों की नमी घटाने के लिए गीली पत्तियों पर सूखी लकड़ी की राख छिड़कें।"
        ),
        chemicalCureEn = listOf(
            "Apply Metalaxyl 8% + Mancozeb 64% WP @ 2.5g per Litre of water.",
            "Spray Cymoxanil combination protective fungicides weekly."
        ),
        chemicalCureHi = listOf(
            "मेटलैक्सिल 8% + मैंकोज़ेब 64% WP (रिडोमिल गोल्ड) @ 2.5 ग्राम प्रति लीटर छिड़कें।",
            "प्रति सप्ताह साइमोक्सानिल संयोजन वाले कवकनाशी का छिड़काव करें।"
        ),
        chemicalProduct = "Metalaxyl 8% + Mancozeb 64% WP",
        chemicalDosage = "2.5g/L of water",
        preventionEn = listOf(
            "Use certified disease-free seed tubers only.",
            "Earthing up soil high around plants to barrier developing tubers from spores."
        ),
        preventionHi = listOf(
            "केवल प्रमाणित रोग-मुक्त बीज कंदों का ही रोपण करें।",
            "कंदों को फंगल बीजाणुओं से बचाने के लिए पौधों पर मिट्टी अधिक चढ़ाएं।"
        )
    ),
    LocalizedDiseaseInfo(
        cropKey = "cotton",
        cropNameEn = "Cotton",
        cropNameHi = "कपास",
        diseaseNameEn = "Leaf Curl Virus",
        diseaseNameHi = "पत्ता मरोड़ वायरस",
        scientificName = "CLCuV (Whitefly Transmitted)",
        severityEn = "MODERATE",
        severityHi = "मध्यम",
        severityColor = Color(0xFFFF9800),
        affectedAreaPct = 45,
        confidence = "91%",
        symptomsEn = listOf(
            "Leaf margins curl upwards or downwards with visible thickening of veins.",
            "Infected plants show severe stunting and reduced cotton bolls."
        ),
        symptomsHi = listOf(
            "पत्तियों के किनारे ऊपर या नीचे मुड़ जाना और नसें स्पष्ट रूप से मोटी होना।",
            "प्रभावित पौधे बहुत बौने रह जाते हैं और उनमें गूलर कम लगते हैं।"
        ),
        organicCureEn = listOf(
            "Spray organic neem oil (5ml/L of water) mixed with mild soap emulsifier.",
            "Install 15 Yellow Sticky Traps per acre to control Whiteflies."
        ),
        organicCureHi = listOf(
            "साबुन के पानी के साथ मिलाकर जैविक नीम का तेल (5ml/लीटर) छिड़कें।",
            "सफेद मक्खियों को पकड़ने हेतु प्रति एकड़ 15 पीले चिपचिपे जाल लगाएं।"
        ),
        chemicalCureEn = listOf(
            "Spray Acetamiprid 20% SP @ 0.5g per Litre of water to kill vectors.",
            "Spray systemic insecticide Imidacloprid on heavy infestation."
        ),
        chemicalCureHi = listOf(
            "सफेद मक्खी वाहक को नष्ट करने हेतु एसिटामिप्रिड 20% SP @ 0.5 ग्राम/लीटर स्प्रे करें।",
            "गंभीर प्रकोप होने पर प्रणालीगत कीटनाशक इमिडाक्लोप्रिड का छिड़काव करें।"
        ),
        chemicalProduct = "Acetamiprid 20% SP",
        chemicalDosage = "0.5g/L of water",
        preventionEn = listOf(
            "Sow leaf-curl resistant hybrids approved for cotton belt.",
            "Remove alternate weed hosts near field boundary."
        ),
        preventionHi = listOf(
            "कपास बेल्ट के लिए स्वीकृत पत्ता-मरोड़ प्रतिरोधी संकर किस्मों की बुआई करें।",
            "खेत की सीमाओं के पास से खरपतवार व वैकल्पिक जंगली पौधों को हटा दें।"
        )
    ),
    LocalizedDiseaseInfo(
        cropKey = "rice",
        cropNameEn = "Rice",
        cropNameHi = "धान",
        diseaseNameEn = "Bacterial Leaf Blight",
        diseaseNameHi = "जीवाणु झुलसा",
        scientificName = "Xanthomonas oryzae",
        severityEn = "HIGH",
        severityHi = "उच्च",
        severityColor = Color(0xFFF44336),
        affectedAreaPct = 60,
        confidence = "93%",
        symptomsEn = listOf(
            "Wavy yellow-to-white stripe lesions starting from leaf tips along margins.",
            "Infected leaves turn brown, dry up quickly starting from margins."
        ),
        symptomsHi = listOf(
            "पत्तियों के सिरों से किनारों की ओर पीली-सफेद लहरदार लंबी धारियां बनना।",
            "संक्रमित पत्तियां भूरी होकर किनारों से तेजी से सूखने लगती हैं।"
        ),
        organicCureEn = listOf(
            "Drain standing water immediately from infected plots.",
            "Avoid heavy nitrogen doses; apply organic neem cake manure."
        ),
        organicCureHi = listOf(
            "संक्रमित खेतों से तुरंत रुका हुआ अतिरिक्त पानी बाहर निकाल दें।",
            "नाइट्रोजन/यूरिया के भारी प्रयोग से बचें; जैविक नीम खली खाद डालें।"
        ),
        chemicalCureEn = listOf(
            "Spray Streptocycline @ 1g combined with Copper Oxychloride @ 2.5g per 10L.",
            "Spray valid agricultural bactericides on symptom appearance."
        ),
        chemicalCureHi = listOf(
            "स्ट्रेप्टोसाइक्लिन @ 1 ग्राम + कॉपर ऑक्सीक्लोराइड @ 2.5 ग्राम प्रति 10 लीटर पानी मिलाकर स्प्रे करें।"
        ),
        chemicalProduct = "Streptocycline + Copper Oxychloride",
        chemicalDosage = "1g + 2.5g per 10 Liters water",
        preventionEn = listOf(
            "Grow bacterial blight resistant rice varieties.",
            "Maintain clean field irrigation channels."
        ),
        preventionHi = listOf(
            "जीवाणु झुलसा प्रतिरोधी उन्नत धान की किस्मों का चयन करें।",
            "सिंचाई की नालियों को पूरी तरह साफ-सुथरा रखें।"
        )
    )
)

data class PlantInfo(
    val cropKey: String,
    val cropNameEn: String,
    val cropNameHi: String,
    val botanicalName: String,
    val foundWhereEn: String,
    val foundWhereHi: String,
    val bannerResId: Int,
    val waterReqEn: String,
    val waterReqHi: String,
    val howItGrowsEn: String,
    val howItGrowsHi: String
)

val plantInfoCatalog = mapOf(
    "tomato" to PlantInfo(
        cropKey = "tomato",
        cropNameEn = "Tomato Plant",
        cropNameHi = "टमाटर का पौधा",
        botanicalName = "Solanum lycopersicum",
        foundWhereEn = "Grown across India, primarily in Maharashtra, Karnataka, Andhra Pradesh, Madhya Pradesh, and Uttar Pradesh.",
        foundWhereHi = "संपूर्ण भारत में, मुख्य रूप से महाराष्ट्र, कर्नाटक, आंध्र प्रदेश, मध्य प्रदेश और उत्तर प्रदेश के गर्म मैदानी व पहाड़ी भागों में पाया जाता है।",
        bannerResId = com.example.R.drawable.img_tomato_plant,
        waterReqEn = "Moderate water required. Irrigate every 3-4 days via drip to keep soil moist. Avoid overhead watering.",
        waterReqHi = "मध्यम पानी। मिट्टी में नमी बनाए रखने के लिए हर 3-4 दिनों में सिंचाई आवश्यक है। पत्तियों पर सीधे पानी डालने से बचें।",
        howItGrowsEn = "Grown from seeds. Seedlings are transplanted into well-drained, organic-rich soil beds. Takes 70-90 days to yield succulent fruits.",
        howItGrowsHi = "नर्सरी में बीजों से पौधे तैयार कर खेतों में रोपे जाते हैं। जल-निकास वाली उपजाऊ दोमट मिट्टी उपयुक्त है। 70-90 दिनों में फल कटाई के लिए तैयार होते हैं।"
    ),
    "wheat" to PlantInfo(
        cropKey = "wheat",
        cropNameEn = "Wheat Crop",
        cropNameHi = "गेहूं की फसल",
        botanicalName = "Triticum aestivum",
        foundWhereEn = "Flourishes in northern and central plains, majorly in Uttar Pradesh, Punjab, Haryana, Madhya Pradesh, and Rajasthan.",
        foundWhereHi = "उत्तर और मध्य भारत के उपजाऊ मैदानी भागों में; मुख्य रूप से उत्तर प्रदेश, पंजाब, हरियाणा, मध्य प्रदेश और राजस्थान में प्रचुरता से पाया जाता है।",
        bannerResId = com.example.R.drawable.img_wheat_plant,
        waterReqEn = "Requires 4 to 6 timed irrigations at critical growth stages, especially during Crown Root Initiation (CRI) and flowering.",
        waterReqHi = "महत्वपूर्ण विकास चरणों (जैसे शिखर जड़ निकलने व फूल आने पर) कुल 4 से 6 बार समयबद्ध सिंचाई की आवश्यकता होती है।",
        howItGrowsEn = "Sown during winter (Rabi season). Thrives in cool weather and matures under bright dry sunshine. Harvested after 120-140 days.",
        howItGrowsHi = "सर्दियों (रबी सीजन) में नवंबर के दौरान सीधे खेतों में बुआई की जाती है। ठंडी जलवायु में बढ़ता है और खिली धूप में पकता है। 120-140 दिनों में फसल तैयार होती है।"
    ),
    "potato" to PlantInfo(
        cropKey = "potato",
        cropNameEn = "Potato Plant",
        cropNameHi = "आलू का पौधा",
        botanicalName = "Solanum tuberosum",
        foundWhereEn = "Grown in well-drained fertile soils, extensively in Uttar Pradesh, West Bengal, Bihar, Gujarat, and Punjab.",
        foundWhereHi = "अच्छी जल निकासी वाली रेतीली दोमट मिट्टी में; बड़े पैमाने पर उत्तर प्रदेश, पश्चिम बंगाल, बिहार, गुजरात और पंजाब में उगाया जाता है।",
        bannerResId = com.example.R.drawable.img_potato_plant,
        waterReqEn = "High moisture required but sensitive to waterlogging. Light irrigation every 7-10 days. Stop watering 10 days before harvest.",
        waterReqHi = "आलू कंद विकास के लिए अधिक नमी आवश्यक है। हर 7-10 दिनों में सिंचाई करें। जलभराव से बचें और खुदाई से 10 दिन पहले पानी देना बंद कर दें।",
        howItGrowsEn = "Grown underground from high-quality seed tubers in ridges. Requires earthing up to protect tubers from sunlight. Harvested in 90-120 days.",
        howItGrowsHi = "आलू के कंदों (Seed Tubers) से मेड़ों (ridges) पर उगाया जाता है। कंदों को धूप से बचाने के लिए उन पर मिट्टी चढ़ाई जाती है। 90-120 दिनों में तैयार होता है।"
    ),
    "cotton" to PlantInfo(
        cropKey = "cotton",
        cropNameEn = "Cotton Shrub",
        cropNameHi = "कपास का पौधा (रूई)",
        botanicalName = "Gossypium hirsutum",
        foundWhereEn = "Deep black clay soils (Regur) of the Deccan plateau, majorly in Gujarat, Maharashtra, Telangana, and Rajasthan.",
        foundWhereHi = "दक्कन के पठार की गहरी काली मिट्टी (रेगुर मिट्टी) में; मुख्य रूप से गुजरात, महाराष्ट्र, तेलंगाना, आंध्र प्रदेश और राजस्थान में पाया जाता है।",
        bannerResId = com.example.R.drawable.img_cotton_plant,
        waterReqEn = "Drought-resistant crop with low to moderate water needs. Crucial watering needed during flowering and boll formation.",
        waterReqHi = "कम से मध्यम पानी की आवश्यकता वाला सूखा-सहनशील पौधा। फूल आने और डोडे (bolls) बनने के दौरान समय पर पानी देना आवश्यक है।",
        howItGrowsEn = "Kharif crop sown in summer (May-June). Needs a warm climate, at least 180 frost-free days, and plenty of sunshine. Matures in 150-180 days.",
        howItGrowsHi = "खरीफ फसल के रूप में गर्मी (मई-जून) में बुआई होती है। इसके लिए गर्म जलवायु, पाला-मुक्त दिन और तेज धूप आवश्यक है। 150-180 दिनों में रूई के गूलर तैयार होते हैं।"
    ),
    "rice" to PlantInfo(
        cropKey = "rice",
        cropNameEn = "Rice Paddy",
        cropNameHi = "धान का पौधा",
        botanicalName = "Oryza sativa",
        foundWhereEn = "Grown in heavy clay soils across river basins, majorly in West Bengal, Uttar Pradesh, Punjab, Andhra Pradesh, and Bihar.",
        foundWhereHi = "न नदी घाटियों की चिकनी जलोढ़ मिट्टी में; मुख्य रूप से पश्चिम बंगाल, उत्तर प्रदेश, पंजाब, आंध्र प्रदेश, तमिलनाडु और बिहार में पाया जाता है।",
        bannerResId = com.example.R.drawable.img_rice_plant,
        waterReqEn = "Very high water requirement. Needs continuous standing water of 5-10 cm during vegetative phase. Average 1200-1500mm water.",
        waterReqHi = "अत्यधिक पानी की आवश्यकता। पौधे की प्रारंभिक वृद्धि के समय खेतों में 5-10 सेमी पानी हमेशा भरा रहना चाहिए। कुल 1200-1500 मिमी पानी की खपत होती है।",
        howItGrowsEn = "Seeds are sown in dense nurseries first. Young saplings are manually transplanted into puddled fields. Harvested in 110-150 days.",
        howItGrowsHi = "पहले नर्सरी में सघन पौधे उगाए जाते हैं। फिर इन पौधों को उखाड़कर पानी भरे कीचड़दार खेतों में रोपा जाता है। कटाई 110-150 दिनों में की जाती है।"
    )
)

fun getPlantInfoForCrop(cropName: String): PlantInfo? {
    val nameLower = cropName.lowercase()
    return when {
        nameLower.contains("tomato") || nameLower.contains("टमाटर") -> plantInfoCatalog["tomato"]
        nameLower.contains("wheat") || nameLower.contains("गेहूं") -> plantInfoCatalog["wheat"]
        nameLower.contains("potato") || nameLower.contains("आलू") -> plantInfoCatalog["potato"]
        nameLower.contains("cotton") || nameLower.contains("कपास") -> plantInfoCatalog["cotton"]
        nameLower.contains("rice") || nameLower.contains("धान") -> plantInfoCatalog["rice"]
        nameLower.contains("mustard") || nameLower.contains("सरसों") -> PlantInfo(
            cropKey = "mustard",
            cropNameEn = "Mustard Plant",
            cropNameHi = "सरसों का पौधा",
            botanicalName = "Brassica juncea",
            foundWhereEn = "Extensively cultivated in Northern & Western plains, primarily Rajasthan, Haryana, UP, and MP.",
            foundWhereHi = "उत्तरी और पश्चिमी मैदानी क्षेत्रों में; मुख्य रूप से राजस्थान, हरियाणा, उत्तर प्रदेश और मध्य प्रदेश में बड़े पैमाने पर उगाया जाता है।",
            bannerResId = com.example.R.drawable.img_tomato_plant,
            waterReqEn = "Low water requirement. Needs 2-3 irrigations during critical growth stages (pre-flowering & pod formation).",
            waterReqHi = "कम पानी। फूल आने से पहले और फली बनने के समय कुल 2-3 सिंचाई की आवश्यकता होती है।",
            howItGrowsEn = "Rabi crop sown in October-November. Grows rapidly in cold climates and bright dry weather. Matures in 110-140 days.",
            howItGrowsHi = "अक्टूबर-नवंबर के दौरान सीधे बोई जाने वाली रबी फसल। ठंडी जलवायु में तेजी से बढ़ती है। 110-140 दिनों में पककर तैयार होती है।"
        )
        nameLower.contains("sugarcane") || nameLower.contains("गन्ना") -> PlantInfo(
            cropKey = "sugarcane",
            cropNameEn = "Sugarcane Grass",
            cropNameHi = "गन्ने की फसल",
            botanicalName = "Saccharum officinarum",
            foundWhereEn = "Grown across Uttar Pradesh, Maharashtra, Karnataka, Tamil Nadu, and Gujarat.",
            foundWhereHi = "प्रमुख रूप से उत्तर प्रदेश, महाराष्ट्र, कर्नाटक, तमिलनाडु, आंध्र प्रदेश और गुजरात के सिंचित मैदानी इलाकों में पाया जाता है।",
            bannerResId = com.example.R.drawable.img_rice_plant,
            waterReqEn = "Very high irrigation needed. Requires frequent watering throughout the year, especially during vegetative growth.",
            waterReqHi = "अत्यधिक पानी की आवश्यकता। वर्षभर नियमित अंतराल पर सिंचाई आवश्यक है, विशेषकर वानस्पतिक वृद्धि के समय।",
            howItGrowsEn = "Propagated via seed cane setts. Long-duration crop taking 10-18 months to fully mature depending on the region.",
            howItGrowsHi = "गन्ने के टुकड़ों (setts) को जमीन में दबाकर बोया जाता है। यह लंबी अवधि की फसल है जो पकने में 10-18 महीने लेती है।"
        )
        nameLower.contains("chilli") || nameLower.contains("मिर्च") || nameLower.contains("pepper") -> PlantInfo(
            cropKey = "chilli",
            cropNameEn = "Chilli Shrub",
            cropNameHi = "मिर्च का पौधा",
            botanicalName = "Capsicum annuum",
            foundWhereEn = "Grown in warm climates, primarily Andhra Pradesh, Karnataka, Maharashtra, and Madhya Pradesh.",
            foundWhereHi = "गर्म जलवायु में; मुख्य रूप से आंध्र प्रदेश, कर्नाटक, महाराष्ट्र, ओडिशा और मध्य प्रदेश में बहुतायत से उगाया जाता है।",
            bannerResId = com.example.R.drawable.img_tomato_plant,
            waterReqEn = "Moderate moisture needed. Sensitive to waterlogging. Water when topsoil feels dry.",
            waterReqHi = "मध्यम पानी। जलभराव के प्रति संवेदनशील। केवल तभी सिंचाई करें जब ऊपरी मिट्टी सूखी महसूस हो।",
            howItGrowsEn = "Transplanted from nursery beds to ridges. Demands sunny warm conditions and fertile well-aerated sandy loam soil. Yields in 60-90 days.",
            howItGrowsHi = "नर्सरी में पौधे तैयार कर खेतों में मेड़ों पर रोपा जाता है। भरपूर धूप और दोमट मिट्टी उपयुक्त है। रोपाई के 60-90 दिनों में मिर्च फलने लगती है।"
        )
        nameLower.contains("maize") || nameLower.contains("मक्का") || nameLower.contains("corn") -> PlantInfo(
            cropKey = "maize",
            cropNameEn = "Maize / Corn",
            cropNameHi = "मक्के की फसल",
            botanicalName = "Zea mays",
            foundWhereEn = "Cultivated majorly in Karnataka, Madhya Pradesh, Bihar, Rajasthan, and Uttar Pradesh.",
            foundWhereHi = "मुख्य रूप से कर्नाटक, मध्य प्रदेश, बिहार, राजस्थान, उत्तर प्रदेश और आंध्र प्रदेश के मैदानी व पहाड़ी भागों में उगाया जाता है।",
            bannerResId = com.example.R.drawable.img_wheat_plant,
            waterReqEn = "Moderate water requirement but highly sensitive to water logging. Proper drain out during heavy rain is critical.",
            waterReqHi = "मध्यम पानी। फसल जलभराव के प्रति अत्यधिक संवेदनशील है, इसलिए बरसात में जल निकासी अत्यंत महत्वपूर्ण है।",
            howItGrowsEn = "Sown directly from seed. Thrives in warm weather with adequate rains. Matures within 90-110 days.",
            howItGrowsHi = "बीजों को सीधे खेतों में बोया जाता है। गर्म व मध्यम आर्द्र जलवायु में अच्छी वृद्धि होती है। 90-110 दिनों में दाने पक जाते हैं।"
        )
        nameLower.contains("mango") || nameLower.contains("आम") -> PlantInfo(
            cropKey = "mango",
            cropNameEn = "Mango Tree",
            cropNameHi = "आम का पेड़",
            botanicalName = "Mangifera indica",
            foundWhereEn = "Grown across India, majorly Uttar Pradesh, Andhra Pradesh, Bihar, Karnataka, and Maharashtra.",
            foundWhereHi = "भारत भर के बागों में; मुख्य रूप से उत्तर प्रदेश, आंध्र प्रदेश, बिहार, कर्नाटक, पश्चिम बंगाल और महाराष्ट्र (अल्फांज़ो) में मिलता है।",
            bannerResId = com.example.R.drawable.img_cotton_plant,
            waterReqEn = "Requires moderate watering for young grafts. Mature trees require water during fruit development but dry period during flowering.",
            waterReqHi = "छोटे पौधों को नियमित सिंचाई की आवश्यकता होती है। बड़े पेड़ों को फल बनने के समय पानी दें, बौर आते समय शुष्क मौसम आवश्यक है।",
            howItGrowsEn = "Propagated via grafting for commercial cultivars. Grows into a large perennial tree, bearing delicious fruits every summer.",
            howItGrowsHi = "व्यावसायिक स्तर पर ग्राफ्टिंग (कलम) द्वारा नए पौधे लगाए जाते हैं। यह एक विशाल बहुवर्षीय वृक्ष बनता है जिसमें हर गर्मी में स्वादिष्ट फल आते हैं।"
        )
        nameLower.contains("rose") || nameLower.contains("गुलाब") -> PlantInfo(
            cropKey = "rose",
            cropNameEn = "Rose Shrub",
            cropNameHi = "गुलाब का पौधा",
            botanicalName = "Rosa rubiginosa / Rosa indica",
            foundWhereEn = "Cultivated across India, extensively in Pushkar (Rajasthan), Maharashtra, Karnataka, and Tamil Nadu.",
            foundWhereHi = "पुष्कर (राजस्थान), महाराष्ट्र, कर्नाटक, पश्चिम बंगाल एवं उत्तर प्रदेश में व्यावसायिक व बागवानी हेतु व्यापक रूप से उगाया जाता है।",
            bannerResId = com.example.R.drawable.img_tomato_plant,
            waterReqEn = "Requires moderate deep watering 2-3 times a week. Avoid waterlogging and wetting leaves during late evenings.",
            waterReqHi = "सप्ताह में 2-3 बार मध्यम व गहरी सिंचाई। जलभराव से बचें और शाम के समय पत्तियों को गीला न करें ताकि फफूंद न लगे।",
            howItGrowsEn = "Propagated by stem cuttings or budding onto rootstocks. Thrives in full sun (6+ hours daily) with well-drained loamy soil rich in organic matter.",
            howItGrowsHi = "कलम (stem cutting) या बडिंग तकनीक द्वारा तैयार किया जाता है। प्रतिदिन 6 घंटे से अधिक की धूप तथा जैविक खाद युक्त अच्छी जल निकासी वाली दोमट मिट्टी जरूरी है।"
        )
        nameLower.contains("papaya") || nameLower.contains("पपीता") -> PlantInfo(
            cropKey = "papaya",
            cropNameEn = "Papaya Tree",
            cropNameHi = "पपीते का पेड़",
            botanicalName = "Carica papaya",
            foundWhereEn = "Widely grown in Gujarat, Maharashtra, Karnataka, Madhya Pradesh, and Andhra Pradesh.",
            foundWhereHi = "गुजरात, महाराष्ट्र, कर्नाटक, मध्य प्रदेश और आंध्र प्रदेश के उष्णकटिबंधीय इलाकों में प्रचुर मात्रा में उगाया जाता है।",
            bannerResId = com.example.R.drawable.img_tomato_plant,
            waterReqEn = "High water demand but extremely sensitive to water stagnancy. Light frequent irrigation or drip system is ideal.",
            waterReqHi = "नियमित पानी चाहिए लेकिन जड़ में पानी जमा होते ही तना सड़ने लगता है। ड्रिप सिंचाई सबसे उत्तम रहती है।",
            howItGrowsEn = "Fast-growing herbaceous plant propagated from seeds. Begins flowering in 4-5 months and bears fruit harvest within 8-10 months.",
            howItGrowsHi = "बीज से तेजी से बढ़ने वाला पौधा है। रोपाई के 4-5 माह बाद फूल आते हैं और 8-10 माह में पके फल मिलने शुरू हो जाते हैं।"
        )
        nameLower.contains("neem") || nameLower.contains("नीम") -> PlantInfo(
            cropKey = "neem",
            cropNameEn = "Neem Tree",
            cropNameHi = "नीम का वृक्ष",
            botanicalName = "Azadirachta indica",
            foundWhereEn = "Grown naturally across all states of India, drought-hardy and resilient in arid/semi-arid soils.",
            foundWhereHi = "पूरे भारतवर्ष में स्वाभाविक रूप से पाया जाता है; शुष्क व अर्ध-शुष्क मिट्टी में अत्यंत सहनशील है।",
            bannerResId = com.example.R.drawable.img_cotton_plant,
            waterReqEn = "Low water requirement. Drought resistant once established; only saplings require initial watering.",
            waterReqHi = "अति न्यून पानी। जड़ें गहरी होने के बाद सूखे को आसानी से झेलता है; केवल नन्हे पौधों को आरंभ में सिंचाई चाहिए।",
            howItGrowsEn = "Propagated from neem fruits (nimboli) seeds. Grows into a hardy, evergreen shade tree with powerful natural pesticide and medicinal virtues.",
            howItGrowsHi = "पकी निंबोली के बीजों से अंकुरण होता है। यह एक विशाल सदाबहार छायादार वृक्ष बनता है जो प्राकृतिक कीटनाशक और औषधि गुणों से भरपूर है।"
        )
        nameLower.isNotBlank() -> {
            val cropTitle = cropName.replace(Regex("\\(.*\\)"), "").trim()
            PlantInfo(
                cropKey = "custom",
                cropNameEn = "$cropTitle Crop Profile",
                cropNameHi = "$cropTitle फसल प्रोफ़ाइल",
                botanicalName = "$cropTitle sp.",
                foundWhereEn = "Grown in suitable agro-climatic regions across various states of India.",
                foundWhereHi = "भारत के विभिन्न राज्यों में अनुकूल कृषि-जलवायु परिस्थितियों के अनुसार उगाया जाता है।",
                bannerResId = com.example.R.drawable.img_tomato_plant,
                waterReqEn = "Moderate water. Maintain consistent soil moisture levels based on local evapotranspiration conditions.",
                waterReqHi = "मध्यम पानी। स्थानीय तापमान और धूप के आधार पर मिट्टी में उचित नमी बनाए रखना आवश्यक है।",
                howItGrowsEn = "Cultivated from high-grade seeds or saplings in prepared fertile soil beds. Responds well to balanced fertilization.",
                howItGrowsHi = "तैयार उपजाऊ क्यारियों में उन्नत किस्म के बीजों या पौधों द्वारा उगाया जाता है। संतुलित जैविक और रासायनिक पोषण से अच्छी वृद्धि होती।"
            )
        }
        else -> null
    }
}

fun generateDynamicDiseaseInfo(cropName: String): LocalizedDiseaseInfo {
    val cleanName = cropName.trim().lowercase()
    
    val nameEn: String
    val nameHi: String
    val diseaseEn: String
    val diseaseHi: String
    val sciName: String
    val symptomsEn: List<String>
    val symptomsHi: List<String>
    val organicEn: List<String>
    val organicHi: List<String>
    val chemicalEn: List<String>
    val chemicalHi: List<String>
    val chemProd: String
    val chemDose: String
    val prevEn: List<String>
    val prevHi: List<String>

    when {
        cleanName.contains("mustard") || cleanName.contains("सरसों") -> {
            nameEn = "Mustard"
            nameHi = "सरसों"
            diseaseEn = "White Rust Disease"
            diseaseHi = "सफेद रतुआ रोग"
            sciName = "Albugo candida"
            symptomsEn = listOf(
                "White pustules or powdery spots on the lower leaf surface.",
                "Deformation of flowers and pods with swollen stems."
            )
            symptomsHi = listOf(
                "पत्तियों की निचली सतह पर सफेद रंग के उभरे हुए पाउडर जैसे धब्बे बनना।",
                "फूलों और फलियों का टेढ़ा-मेढ़ा होना और तने का सूज जाना।"
            )
            organicEn = listOf(
                "Spray neem oil formulation @ 5ml/liter of water.",
                "Remove and destroy infected weeds and leaves from the soil."
            )
            organicHi = listOf(
                "नीम के तेल (5 मिली/लीटर) और साबुन के घोल का छिड़काव करें।",
                "खेत से संक्रमित पत्तियों और खरपतवारों को उखाड़कर नष्ट करें।"
            )
            chemicalEn = listOf(
                "Spray Mancozeb 75% WP @ 2g per Litre of water."
            )
            chemicalHi = listOf(
                "मैंकोज़ेब 75% WP कवकनाशी @ 2 ग्राम प्रति लीटर पानी का छिड़काव करें।"
            )
            chemProd = "Mancozeb 75% WP"
            chemDose = "2g/L"
            prevEn = listOf("Ensure balanced use of potash.", "Follow proper crop rotation.")
            prevHi = listOf("पोटाश का संतुलित प्रयोग करें।", "उचित फसल चक्र का पालन करें।")
        }
        cleanName.contains("sugarcane") || cleanName.contains("गन्ना") -> {
            nameEn = "Sugarcane"
            nameHi = "गन्ना"
            diseaseEn = "Red Rot"
            diseaseHi = "लाल सड़न रोग"
            sciName = "Colletotrichum falcatum"
            symptomsEn = listOf(
                "Reddish discoloration in the internal pith of infected canes.",
                "Whittish cross bands on reddish pith with acidic sour smell."
            )
            symptomsHi = listOf(
                "गन्ने को बीच से फाड़ने पर अंदर का गूदा लाल दिखाई देना।",
                "लाल गूदे पर आड़ी सफेद धारियां बनना और खट्टी गंध आना।"
            )
            organicEn = listOf(
                "Ensure clean cultivation and uproot diseased clumps.",
                "Treat seed setts with Trichoderma viride culture before sowing."
            )
            organicHi = listOf(
                "खेत की साफ़-सफ़ाई रखें और रोगग्रस्त गन्ने के थानों को तुरंत उखाड़ें।",
                "बुआई से पहले गन्ने के टुकड़ों को ट्राइकोडर्मा विरिडी से उपचारित करें।"
            )
            chemicalEn = listOf(
                "Spray Carbendazim 50% WP @ 1g per Litre of water."
            )
            chemicalHi = listOf(
                "कार्बेन्डाजिम 50% WP कवकनाशी @ 1 ग्राम प्रति लीटर पानी का छिड़काव करें।"
            )
            chemProd = "Carbendazim 50% WP"
            chemDose = "1g/L"
            prevEn = listOf("Use certified healthy seed setts.", "Avoid ratoon cropping in infected fields.")
            prevHi = listOf("प्रमाणित स्वस्थ बीजों का प्रयोग करें।", "संक्रमित खेत में पेड़ी की फसल न लें।")
        }
        cleanName.contains("chilli") || cleanName.contains("मिर्च") || cleanName.contains("pepper") -> {
            nameEn = "Chilli"
            nameHi = "मिर्च"
            diseaseEn = "Anthracnose / Dieback"
            diseaseHi = "एंथ्रेक्नोज / डाईबैक रोग"
            sciName = "Colletotrichum capsici"
            symptomsEn = listOf(
                "Necrosis or drying of twigs from the top downwards (Dieback).",
                "Circular, sunken, dark spots on ripe pods or fruits."
            )
            symptomsHi = listOf(
                "टहनियों का ऊपर से नीचे की तरफ सूखना (डाईबैक)।",
                "पके हुए फलों पर गोल, धंसे हुए काले धब्बे बनना।"
            )
            organicEn = listOf(
                "Spray organic copper formulation or neem seed kernel extract (5%).",
                "Prune dry branches during early hours and apply organic paste."
            )
            organicHi = listOf(
                "जैविक तांबा कवकनाशी या नीम बीज गिरी अर्क (5%) का छिड़काव करें।",
                "सूखी टहनियों को काटकर अलग करें और उन पर बोर्डो पेस्ट लगाएं।"
            )
            chemicalEn = listOf(
                "Spray Copper Oxychloride @ 2.5g per Litre of water."
            )
            chemicalHi = listOf(
                "कॉपर ऑक्सीक्लोराइड कवकनाशी @ 2.5 ग्राम प्रति लीटर पानी का छिड़काव करें।"
            )
            chemProd = "Copper Oxychloride"
            chemDose = "2.5g/L"
            prevEn = listOf("Use clean disease-free seed source.", "Ensure optimal plant spacing.")
            prevHi = listOf("रोगमुक्त बीजों का ही प्रयोग करें।", "पौधों के बीच उचित दूरी बनाए रखें।")
        }
        cleanName.contains("maize") || cleanName.contains("मक्का") || cleanName.contains("corn") -> {
            nameEn = "Maize"
            nameHi = "मक्का"
            diseaseEn = "Turcicum Leaf Blight"
            diseaseHi = "तुर्सिकम पत्ती झुलसा"
            sciName = "Exserohilum turcicum"
            symptomsEn = listOf(
                "Long, elliptical gray-green or tan lesions on leaves.",
                "Extensive leaf drying under high humidity leading to yield loss."
            )
            symptomsHi = listOf(
                "पत्तियों पर लंबे, मूंज जैसे या नाव के आकार के भूरे रंग के धब्बे बनना।",
                "अधिक नमी में पत्तियां पूरी तरह सूख जाती हैं जिससे पैदावार घटती है।"
            )
            organicEn = listOf(
                "Apply leaf compost tea or pseudomonas bio-sprays.",
                "Bury crop residues deep in the soil via deep summer plowing."
            )
            organicHi = listOf(
                "पत्तियों की खाद की चाय या स्यूडोमोनास बायो-स्प्रे का छिड़काव करें।",
                "गहरी जुताई द्वारा फसल के अवशेषों को मिट्टी में दबाएं।"
            )
            chemicalEn = listOf(
                "Spray Mancozeb @ 2g per Litre of water."
            )
            chemicalHi = listOf(
                "मैंकोज़ेब कवकनाशी @ 2 ग्राम प्रति लीटर पानी का छिड़काव करें।"
            )
            chemProd = "Mancozeb"
            chemDose = "2g/L"
            prevEn = listOf("Grow blight-resistant hybrids.", "Maintain proper plant nutrition.")
            prevHi = listOf("झुलसा-प्रतिरोधी संकर किस्मों को उगाएं।", "संतुलित उर्वरकों का प्रयोग करें।")
        }
        cleanName.contains("mango") || cleanName.contains("आम") -> {
            nameEn = "Mango"
            nameHi = "आम"
            diseaseEn = "Powdery Mildew"
            diseaseHi = "चूर्णिल आसिता (लाही रोग)"
            sciName = "Oidium mangiferae"
            symptomsEn = listOf(
                "White powdery fungal growth on inflorescence, flower stalks, and young fruits.",
                "Severe shedding of flowers and premature fruit drop."
            )
            symptomsHi = listOf(
                "बौर (फूलों), डंठल और छोटे फलों पर सफेद रंग का पाउडर जैसा कवक जमा होना।",
                "फूलों का भारी संख्या में झड़ना और छोटे फलों का गिर जाना।"
            )
            organicEn = listOf(
                "Spray herbal decoctions or neem oil @ 4ml/liter.",
                "Ensure proper canopy pruning to allow sunlight inside the tree."
            )
            organicHi = listOf(
                "नीम का तेल (4 मिली/लीटर) या हर्बल काढ़े का स्प्रे करें।",
                "पेड़ों की टहनियों की छंटाई करें ताकि सूर्य का प्रकाश अंदर तक पहुंचे।"
            )
            chemicalEn = listOf(
                "Spray Hexaconazole @ 1ml or Wettable Sulfur @ 3g per Litre."
            )
            chemicalHi = listOf(
                "हेक्साकोनाजोल @ 1 मिली या घुलनशील गंधक @ 3 ग्राम प्रति लीटर का छिड़काव करें।"
            )
            chemProd = "Hexaconazole / Sulfur"
            chemDose = "1ml / 3g per L"
            prevEn = listOf("Prune dense orchards regularly.", "Keep orchards clean during flowering.")
            prevHi = listOf("सघन बागों की नियमित कटाई-छंटाई करें।", "बौर आने के समय बाग को साफ रखें।")
        }
        else -> {
            val cropTitle = if (cropName.isNotBlank()) cropName.trim() else "Selected Crop"
            nameEn = cropTitle
            nameHi = cropTitle
            diseaseEn = "Leaf Spot Infection"
            diseaseHi = "पत्ती धब्बा रोग"
            sciName = "Cercospora sp."
            symptomsEn = listOf(
                "Small, brownish spots appearing randomly on mature leaves.",
                "Yellow borders surrounding leaf lesions."
            )
            symptomsHi = listOf(
                "पत्तियों पर भूरे या काले रंग के छोटे-छोटे धब्बे बनना।",
                "धब्बों के चारों ओर पीले रंग का घेरा (हेलो) दिखाई देना।"
            )
            organicEn = listOf(
                "Apply organic neem oil solution @ 5ml/liter.",
                "Remove heavily affected leaves immediately to restrict spread."
            )
            organicHi = listOf(
                "नीम के तेल के घोल (5 मिली/लीटर) का पत्तियों पर छिड़काव करें।",
                "संक्रमण को रोकने के लिए अत्यधिक प्रभावित पत्तियों को तोड़कर नष्ट करें।"
            )
            chemicalEn = listOf(
                "Spray Mancozeb or Copper Oxychloride @ 2g/L."
            )
            chemicalHi = listOf(
                "मैंकोज़ेब या कॉपर ऑक्सीक्लोराइड @ 2 ग्राम प्रति लीटर पानी का स्प्रे करें।"
            )
            chemProd = "Mancozeb Fungicide"
            chemDose = "2g/L"
            prevEn = listOf("Keep the field free of crop debris.", "Ensure adequate plant aeration.")
            prevHi = listOf("खेत को पुरानी फसल के अवशेषों से मुक्त रखें।", "पौधों में हवा का संचार सुगम बनाएं।")
        }
    }

    return LocalizedDiseaseInfo(
        cropKey = "custom",
        cropNameEn = nameEn,
        cropNameHi = nameHi,
        diseaseNameEn = diseaseEn,
        diseaseNameHi = diseaseHi,
        scientificName = sciName,
        severityEn = "MODERATE",
        severityHi = "मध्यम",
        severityColor = Color(0xFFFF9800),
        affectedAreaPct = 25,
        confidence = "89%",
        symptomsEn = symptomsEn,
        symptomsHi = symptomsHi,
        organicCureEn = organicEn,
        organicCureHi = organicHi,
        chemicalCureEn = chemicalEn,
        chemicalCureHi = chemicalHi,
        chemicalProduct = chemProd,
        chemicalDosage = chemDose,
        preventionEn = prevEn,
        preventionHi = prevHi
    )
}

@Composable
fun PlantProfileCard(plantInfo: PlantInfo, isHindi: Boolean) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                Image(
                    painter = painterResource(id = plantInfo.bannerResId),
                    contentDescription = plantInfo.cropNameEn,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f)),
                                startY = 120f
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = if (isHindi) plantInfo.cropNameHi else plantInfo.cropNameEn,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "Botanical Name: ${plantInfo.botanicalName}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isHindi) "🌱 पौधे/पेड़ की विशेषताएँ (Plant Profile)" else "🌱 Plant & Cultivation Profile",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "📍 कहाँ पाया जाता है (Distribution)" else "📍 Geographical Distribution",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHindi) plantInfo.foundWhereHi else plantInfo.foundWhereEn,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 15.sp
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Opacity,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "💧 पानी की आवश्यकता (Watering Guide)" else "💧 Water Requirements",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHindi) plantInfo.waterReqHi else plantInfo.waterReqEn,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 15.sp
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Spa,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "🚜 कैसे उगता है (Cultivation Method)" else "🚜 Sowing & Cultivation Method",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHindi) plantInfo.howItGrowsHi else plantInfo.howItGrowsEn,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

enum class DiseaseScanState {
    IDLE,
    IMAGE_SELECTED,
    CLOUD_SCANNING,
    SUCCESS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiseaseAiScreen(viewModel: AgriViewModel, modifier: Modifier = Modifier) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    
    // Core state management
    var scanState by remember { mutableStateOf(DiseaseScanState.IDLE) }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    
    // Disease search/selection
    var selectedCropKey by remember { mutableStateOf("auto") }
    var customCropName by remember { mutableStateOf("") }
    val isHindi by viewModel.isHindi.collectAsState()
    
    // Loaded scan from history
    var viewedHistoryScan by remember { mutableStateOf<CropDiseaseScan?>(null) }
    var resultTabIndex by remember { mutableIntStateOf(0) }

    // Live Flow updates from DB
    val dbScanHistory by viewModel.diseaseScans.collectAsState()
    val apiScanning by viewModel.isScanning.collectAsState()
    val cloudScanResult by viewModel.activeScanResult.collectAsState()

    // Sync cloud AI result with screen state
    LaunchedEffect(cloudScanResult) {
        if (cloudScanResult != null) {
            scanState = DiseaseScanState.SUCCESS
            viewedHistoryScan = cloudScanResult
        }
    }

    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            selectedBitmap = bitmap
            selectedUri = null
            scanState = DiseaseScanState.IMAGE_SELECTED
            viewedHistoryScan = null
        }
    }

    // Permission launcher for Camera
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            try {
                cameraLauncher.launch(null)
            } catch (e: Exception) {
                Toast.makeText(context, if (isHindi) "कैमरा शुरू करने में त्रुटि: ${e.localizedMessage}" else "Error opening camera: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        } else {
            Toast.makeText(
                context,
                if (isHindi) "कैमरे की अनुमति आवश्यक है" else "Camera permission is required to scan plants",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Gallery launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            selectedBitmap = null
            scanState = DiseaseScanState.IMAGE_SELECTED
            viewedHistoryScan = null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Mode & Language Switcher Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Language Switch Chip
            InputChip(
                selected = isHindi,
                onClick = { viewModel.setHindi(!isHindi) },
                label = { 
                    Text(
                        text = if (isHindi) "🇮🇳 हिन्दी" else "🇬🇧 English",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ) 
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                modifier = Modifier.testTag("language_toggle_chip")
            )

            // Universal Indicator
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Eco,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isHindi) "फसल स्वास्थ्य एवं कीट जांच" else "Crop Health & Leaf Scanner",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
        }

        // Title Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column {
                    Text(
                        text = if (isHindi) "रोग व कीट जांच" else "Plant Pathology",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Scans Saved : ${dbScanHistory.size}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Default.Eco,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Universal Plant Selection Banner
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = if (isHindi) "पौधा चुनें" else "Choose Plant Type",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val cropOptions = listOf(
                Pair("auto", if (isHindi) "✨ ऑटो-डिटेक्ट (कोई भी पौधा)" else "✨ Auto-Detect Any Plant"),
                Pair("rose", if (isHindi) "🌹 गुलाब (Rose)" else "🌹 Rose"),
                Pair("neem", if (isHindi) "🌿 नीम (Neem)" else "🌿 Neem"),
                Pair("papaya", if (isHindi) "🌴 पपीता (Papaya)" else "🌴 Papaya"),
                Pair("mango", if (isHindi) "🥭 आम (Mango)" else "🥭 Mango"),
                Pair("tomato", if (isHindi) "🍅 टमाटर (Tomato)" else "🍅 Tomato"),
                Pair("wheat", if (isHindi) "🌾 गेहूं (Wheat)" else "🌾 Wheat"),
                Pair("chilli", if (isHindi) "🌶️ मिर्च (Chilli)" else "🌶️ Chilli"),
                Pair("custom", if (isHindi) "✍️ अन्य पौधे का नाम दर्ज करें" else "✍️ Type Custom Plant Name")
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(cropOptions) { opt ->
                    val isSelected = selectedCropKey == opt.first
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                            .border(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                RoundedCornerShape(12.dp)
                            )
                            .touchFeedback(scaleDown = 0.92f) { selectedCropKey = opt.first }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("crop_select_${opt.first}")
                    ) {
                        Text(
                            text = opt.second,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Custom Plant/Tree Text Box (Progressive Disclosure)
        AnimatedVisibility(visible = selectedCropKey == "custom" || customCropName.isNotBlank()) {
            OutlinedTextField(
                value = customCropName,
                onValueChange = { customCropName = it },
                label = { Text(if (isHindi) "किसी भी पौधे का नाम (उदा. बरगद, मनी प्लांट, मक्का)" else "Plant / Tree Name (e.g. Banyan, Money Plant, Orchid)") },
                placeholder = { Text(if (isHindi) "पौधे या फसल का नाम लिखें..." else "Type custom plant or crop name...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
                    .testTag("custom_crop_input"),
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Yard,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Apple-style Viewfinder Card
        val launchCameraAction = {
            val hasCameraPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED

            if (hasCameraPermission) {
                try {
                    cameraLauncher.launch(null)
                } catch (e: Exception) {
                    Toast.makeText(context, if (isHindi) "कैमरा खोलने में त्रुटि: ${e.localizedMessage}" else "Error launching camera: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                .testTag("disease_image_container"),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (selectedBitmap != null) {
                    Image(
                        bitmap = selectedBitmap!!.asImageBitmap(),
                        contentDescription = "Leaf Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else if (selectedUri != null) {
                    AsyncImage(
                        model = selectedUri,
                        contentDescription = "Leaf Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // Viewfinder Guide Overlay with 4 Corner Brackets
                    androidx.compose.foundation.Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        val stroke = 3.dp.toPx()
                        val len = 22.dp.toPx()
                        val color = Color(0xFF2E7D32).copy(alpha = 0.65f)
                        
                        // Top-Left Bracket
                        drawLine(color, androidx.compose.ui.geometry.Offset(0f, 0f), androidx.compose.ui.geometry.Offset(len, 0f), stroke)
                        drawLine(color, androidx.compose.ui.geometry.Offset(0f, 0f), androidx.compose.ui.geometry.Offset(0f, len), stroke)
                        // Top-Right Bracket
                        drawLine(color, androidx.compose.ui.geometry.Offset(size.width, 0f), androidx.compose.ui.geometry.Offset(size.width - len, 0f), stroke)
                        drawLine(color, androidx.compose.ui.geometry.Offset(size.width, 0f), androidx.compose.ui.geometry.Offset(size.width, len), stroke)
                        // Bottom-Left Bracket
                        drawLine(color, androidx.compose.ui.geometry.Offset(0f, size.height), androidx.compose.ui.geometry.Offset(len, size.height), stroke)
                        drawLine(color, androidx.compose.ui.geometry.Offset(0f, size.height), androidx.compose.ui.geometry.Offset(0f, size.height - len), stroke)
                        // Bottom-Right Bracket
                        drawLine(color, androidx.compose.ui.geometry.Offset(size.width, size.height), androidx.compose.ui.geometry.Offset(size.width - len, size.height), stroke)
                        drawLine(color, androidx.compose.ui.geometry.Offset(size.width, size.height), androidx.compose.ui.geometry.Offset(size.width, size.height - len), stroke)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { launchCameraAction() }
                            .padding(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = "Camera",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isHindi) "पत्ती का फोटो लें" else "Tap Frame to Capture Leaf",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHindi) "रोशनी में पत्ती के धब्बों या छेद पर फ्रेम रखें" else "Frame leaf spots, chlorosis or insect holes",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // In-Card Change Button when photo is loaded
                if (selectedBitmap != null || selectedUri != null) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                selectedBitmap = null
                                selectedUri = null
                                scanState = DiseaseScanState.IDLE
                            },
                        color = Color.Black.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (isHindi) "फोटो बदलें ✕" else "Change ✕",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // IN-CARD ACTION PILLS (Camera & Gallery)
                if (selectedBitmap == null && selectedUri == null) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .touchFeedback { launchCameraAction() },
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Text(if (isHindi) "कैमरा" else "Camera", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .touchFeedback { galleryLauncher.launch("image/*") },
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Text(if (isHindi) "गैलरी" else "Gallery", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        // Trigger Analysis Button
        if (scanState == DiseaseScanState.IMAGE_SELECTED) {
            Button(
                onClick = {
                    val base64 = convertImageToBase64(context, selectedBitmap, selectedUri)
                    val cropHint = if (customCropName.isNotBlank()) customCropName else selectedCropKey

                    scanState = DiseaseScanState.CLOUD_SCANNING
                    if (base64 != null) {
                        viewModel.scanCrop(base64, cropHint)
                    } else {
                        viewModel.scanCrop("mock_${cropHint}", cropHint)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("run_analysis_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Biotech, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isHindi) "पत्ती व फसल रोग की जांच करें" else "Inspect Leaf & Diagnose Crop Condition", 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 14.sp
                )
            }
        }

        // Pathology Inspection Loading
        if (scanState == DiseaseScanState.CLOUD_SCANNING) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(60.dp)
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.tertiary,
                            strokeWidth = 4.dp,
                            modifier = Modifier.fillMaxSize()
                        )
                        Icon(
                            imageVector = Icons.Default.Biotech,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isHindi) "पत्ती के धब्बों, नसों और कीट क्षति की जांच हो रही है..." else "Inspecting Leaf Lesions, Veins & Pest Damage...",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isHindi) "पादप रोग विज्ञान एवं स्प्रे खुराक इंजन" else "Plant Pathology & Spray Dosage Engine",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                    }
                    
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                    
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val steps = if (isHindi) listOf(
                            "🌿 पत्ती की सतह, पीलेपन और कीट छिद्रों की जांच...",
                            "🔬 वानस्पतिक प्रजाति और क्लोरोफिल स्वास्थ्य स्कोर का आकलन...",
                            "🐛 फफूंद झुलसा, जीवाणु धब्बे व रसचूसक कीट लक्षणों का मिलान...",
                            "💧 15L स्प्रे पंप और प्रति एकड़ दवा की सटीक मात्रा की गणना..."
                        ) else listOf(
                            "🌿 Inspecting leaf surface, chlorosis & insect perforations...",
                            "🔬 Evaluating botanical species & chlorophyll health index...",
                            "🐛 Matching fungal blight, bacterial lesions & pest vectors...",
                            "💧 Calculating exact 15L knapsack pump & per-acre spray dosage..."
                        )
                        
                        steps.forEach { step ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f))
                                )
                                Text(
                                    text = step,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Analysis Result Card
        if (scanState == DiseaseScanState.SUCCESS && viewedHistoryScan != null) {
            val scan = viewedHistoryScan!!
            val isNonPlant = !scan.isPlant || 
                             scan.severity.contains("Non-Plant", ignoreCase = true) || 
                             scan.diseaseName.contains("Non-Plant", ignoreCase = true) || 
                             scan.diseaseName.contains("अमान्य", ignoreCase = true) ||
                             scan.cropName.contains("Non-Plant", ignoreCase = true) ||
                             scan.cropName.contains("Unknown", ignoreCase = true) ||
                             scan.cropName.contains("अज्ञात", ignoreCase = true)

            if (isNonPlant) {
                // Non-Plant Warning Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, Color(0xFFFFB74D)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("non_plant_warning_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color(0xFFE65100),
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Text(
                                    text = if (isHindi) "⚠️ फोटो में कोई पौधा/पत्ती नहीं मिली" else "⚠️ No Plant or Leaf Detected",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color(0xFFE65100)
                                )
                                Text(
                                    text = if (isHindi) "केवल कृषि फसल, पौधे या पत्ती की फोटो लें" else "Please scan a crop, leaf or plant photo",
                                    fontSize = 11.sp,
                                    color = Color(0xFF8D6E63)
                                )
                            }
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (isHindi) "निदान विवरण:" else "Scanner Observation:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFFD84315)
                                )
                                Text(
                                    text = if (isHindi) scan.hindiExplanation else scan.englishExplanation,
                                    fontSize = 11.sp,
                                    color = Color(0xFF3E2723),
                                    lineHeight = 15.sp
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    selectedBitmap = null
                                    selectedUri = null
                                    scanState = DiseaseScanState.IDLE
                                    viewedHistoryScan = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isHindi) "पुनः स्कैन करें" else "Rescan Leaf",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }

                            Button(
                                onClick = {
                                    if (scan.id != 0L) {
                                        viewModel.deleteScan(scan.id)
                                    }
                                    selectedBitmap = null
                                    selectedUri = null
                                    scanState = DiseaseScanState.IDLE
                                    viewedHistoryScan = null
                                    Toast.makeText(context, if (isHindi) "स्कैन मिटा दिया गया" else "Scan deleted", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isHindi) "स्कैन हटाएं" else "Delete Scan",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            } else {
                val isSevere = scan.severity.contains("Severe", ignoreCase = true) || scan.severity.contains("गंभीर", ignoreCase = true)
                val isHighRisk = scan.severity.contains("High", ignoreCase = true) || scan.severity.contains("उच्च", ignoreCase = true)
                val badgeColor = if (isSevere || isHighRisk) Color(0xFFF44336) else Color(0xFFFF9800)

                // Dynamic Plant Profile Card based on scanned plant name
                val plantInfo = getPlantInfoForCrop(scan.cropName)
                if (plantInfo != null) {
                    PlantProfileCard(plantInfo = plantInfo, isHindi = isHindi)
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                        .testTag("scan_result_details")
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        
                        // Botanical Identity & Universal Species Name
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = scan.cropName,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (scan.botanicalName.isNotBlank()) {
                                    Text(
                                        text = "Botanical: ${scan.botanicalName}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                    )
                                }
                            }

                            // Plant Health Score Badge
                            val scoreInt = scan.healthScore.replace("%", "").trim().toIntOrNull() ?: 80
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (scoreInt >= 75) Color(0xFFE8F5E9) else if (scoreInt >= 50) Color(0xFFFFF3E0) else Color(0xFFFFEBEE)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (scan.healthScore.contains("%")) scan.healthScore else "${scan.healthScore}%",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (scoreInt >= 75) Color(0xFF2E7D32) else if (scoreInt >= 50) Color(0xFFE65100) else Color(0xFFC62828)
                                    )
                                    Text(
                                        text = if (isHindi) "स्वास्थ्य स्कोर" else "Health Index",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (scoreInt >= 75) Color(0xFF2E7D32) else if (scoreInt >= 50) Color(0xFFE65100) else Color(0xFFC62828)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                        // Crop Mismatch Alert (Kahin dusre crop ka results na show karein bina warning ke)
                        if (selectedCropKey != "auto" && selectedCropKey != "custom") {
                            val selectedName = when (selectedCropKey) {
                                "rose" -> if (isHindi) "गुलाब" else "Rose"
                                "neem" -> if (isHindi) "नीम" else "Neem"
                                "papaya" -> if (isHindi) "पपीता" else "Papaya"
                                "mango" -> if (isHindi) "आम" else "Mango"
                                "tomato" -> if (isHindi) "टमाटर" else "Tomato"
                                "wheat" -> if (isHindi) "गेहूं" else "Wheat"
                                "chilli" -> if (isHindi) "मिर्च" else "Chilli"
                                else -> selectedCropKey
                            }
                            val isMatched = scan.cropName.contains(selectedCropKey, ignoreCase = true) ||
                                            scan.cropName.contains(selectedName, ignoreCase = true)

                            if (!isMatched) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color(0xFFFFB300)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null,
                                            tint = Color(0xFFF57F17),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text(
                                                text = if (isHindi) "⚠️ चुनी गई फसल से अलग पहचान (${scan.cropName})" else "⚠️ Detected Plant (${scan.cropName}) Differs from Selected ($selectedName)",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color(0xFFE65100)
                                            )
                                            Text(
                                                text = if (isHindi) "आपने '$selectedName' चुना था, लेकिन पत्ती जांच में '${scan.cropName}' पहचाना गया है। नीचे '${scan.cropName}' का उपचार दिया गया है।"
                                                else "You selected '$selectedName', but leaf inspection identified '${scan.cropName}'. The treatment below is for '${scan.cropName}'.",
                                                fontSize = 11.sp,
                                                color = Color(0xFF5D4037),
                                                lineHeight = 15.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Apple-style 2-Tab Segmented Switcher (Rx Treatment vs Leaf Pathology)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val tabTitles = if (isHindi) {
                                    listOf("🧪 तुरंत इलाज (15L डोज़)", "🔍 पत्ती लक्षण व जांच")
                                } else {
                                    listOf("🧪 Treatment Rx (15L Dose)", "🔍 Leaf Pathology & Symptoms")
                                }

                                tabTitles.forEachIndexed { idx, title ->
                                    val isSelected = resultTabIndex == idx
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { resultTabIndex = idx },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                                        shadowElevation = if (isSelected) 1.5.dp else 0.dp
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = title,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        val matchedCatalog = localizedCatalog.firstOrNull { 
                            scan.cropName.contains(it.cropKey, ignoreCase = true) || 
                            scan.cropName.contains(it.cropNameEn, ignoreCase = true) ||
                            scan.cropName.contains(it.cropNameHi, ignoreCase = true)
                        }

                        if (resultTabIndex == 0) {
                            // TAB 0: IMMEDIATE TREATMENT & 15L PUMP PRESCRIPTION
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (matchedCatalog != null) {
                                    // Chemical / Scientific Care Card
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, Color(0xFFFFCC80)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Science,
                                                    contentDescription = null,
                                                    tint = Color(0xFFE65100),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (isHindi) "🧪 वैज्ञानिक दवा उपचार व 15L पंप खुराक" else "🧪 Chemical Treatment & 15L Pump Dosage",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = Color(0xFFBF360C)
                                                )
                                            }
                                            val chemCures = if (isHindi) matchedCatalog.chemicalCureHi else matchedCatalog.chemicalCureEn
                                            chemCures.forEach { chem ->
                                                Text(text = "• $chem", fontSize = 11.sp, color = Color(0xFF4E342E))
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = Color(0xFFFFE0B2)
                                            ) {
                                                Text(
                                                    text = "${if (isHindi) "दवा" else "Product"}: ${matchedCatalog.chemicalProduct} | ${if (isHindi) "15L पंप खुराक" else "15L Pump Dose"}: ${matchedCatalog.chemicalDosage}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color(0xFFD84315),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Organic Care Card
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, Color(0xFFA5D6A7)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Eco,
                                                    contentDescription = null,
                                                    tint = Color(0xFF2E7D32),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (isHindi) "🌿 देशी/जैविक उपचार (Organic Remedy)" else "🌿 Organic Remedy",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF1B5E20)
                                                )
                                            }
                                            val cures = if (isHindi) matchedCatalog.organicCureHi else matchedCatalog.organicCureEn
                                            cures.forEach { cure ->
                                                Text(text = "• $cure", fontSize = 11.sp, color = Color(0xFF2E7D32))
                                            }
                                        }
                                    }
                                }

                                // Field Spray Prescription Card
                                val treatmentText = if (isHindi) scan.treatmentHindi else scan.treatmentEnglish
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.06f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.MedicalServices,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.tertiary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isHindi) "🔬 खेत छिड़काव योजना (Field Prescription)" else "🔬 Field Spray Prescription",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.tertiary
                                            )
                                        }
                                        Text(
                                            text = treatmentText,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }

                                // 1-Tap Save to Field Diary Button
                                Button(
                                    onClick = {
                                        viewModel.addCropDiaryNote(
                                            title = if (isHindi) "${scan.cropName} — उपचार सलाह" else "${scan.cropName} — Treatment Advice",
                                            content = treatmentText,
                                            cropName = scan.cropName,
                                            fieldName = "Pathology Scan",
                                            activityType = if (isHindi) "उपचार" else "Treatment",
                                            isImportant = true
                                        )
                                        Toast.makeText(
                                            context, 
                                            if (isHindi) "उपचार 'खेत डायरी' में सेव हो गया!" 
                                            else "Treatment saved to Field Diary!", 
                                            Toast.LENGTH_LONG
                                        ).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("save_to_diary_from_scan_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.BookmarkAdded,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isHindi) "खेत डायरी में सेव करें" else "Save to Field Diary",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        } else {
                            // TAB 1: LEAF PATHOLOGY, SYMPTOMS & STRUCTURAL DAMAGE
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                // Leaf Quality & Characteristics Card
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color(0xFFA5D6A7)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = Color(0xFF2E7D32),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isHindi) "🌿 पत्ती की गुणवत्ता एवं विशेषताएं" else "🌿 Leaf Quality & Characteristics",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color(0xFF1B5E20)
                                            )
                                        }
                                        Text(
                                            text = if (scan.leafQualityDetails.isNotBlank()) scan.leafQualityDetails else if (isHindi) "क्लोरोफिल इंडेक्स: सामान्य, हरियाली कवरेज: उत्तम, सिरा (Vein) स्वास्थ्य: अच्छा" else "Chlorophyll Index: Normal, Foliage Greenness: High, Vein Structure: Healthy",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF2E7D32),
                                            lineHeight = 15.sp
                                        )
                                    }
                                }

                                // Physical Leaf Structure & Damage Analysis Box
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Search,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isHindi) "🍃 पत्ती संरचना व कीट/छेद क्षति निरीक्षण" else "🍃 Leaf Structural & Damage Inspection",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(
                                            text = if (isHindi) 
                                                "पत्ती के ऊतकों, छिद्रों (holes), इल्लियों द्वारा खाए गए किनारों और कवक/जीवाणु धब्बों का बारीक निरीक्षण किया गया है।" 
                                                else "Detailed pathology inspection of leaf perforations, insect chewing margins, necrotic tissue, and fungal lesions.",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 15.sp
                                        )
                                    }
                                }

                                // Symptoms and Details
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = if (isHindi) "रोग व क्षति के विस्तृत लक्षण (Symptoms):" else "Symptoms & Pathology Observations:",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = if (isHindi) scan.hindiExplanation else scan.englishExplanation,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Reset button
                            Button(
                                onClick = {
                                    selectedBitmap = null
                                    selectedUri = null
                                    scanState = DiseaseScanState.IDLE
                                    viewedHistoryScan = null
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isHindi) "नया स्कैन करें" else "Scan Another", 
                                    fontWeight = FontWeight.Bold, 
                                    fontSize = 11.sp
                                )
                            }

                            // Delete Scan button
                            Button(
                                onClick = {
                                    if (scan.id != 0L) {
                                        viewModel.deleteScan(scan.id)
                                    }
                                    selectedBitmap = null
                                    selectedUri = null
                                    scanState = DiseaseScanState.IDLE
                                    viewedHistoryScan = null
                                    Toast.makeText(context, if (isHindi) "स्कैन इतिहास से हटाया गया" else "Scan deleted from history", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isHindi) "स्कैन हटाएं" else "Delete Scan", 
                                    fontWeight = FontWeight.Bold, 
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun convertImageToBase64(context: android.content.Context, bitmap: Bitmap?, uri: Uri?): String? {
    val finalBitmap = when {
        bitmap != null -> bitmap
        uri != null -> {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                android.graphics.BitmapFactory.decodeStream(inputStream)
            } catch (e: Exception) {
                null
            }
        }
        else -> null
    } ?: return null

    return try {
        val byteArrayOutputStream = java.io.ByteArrayOutputStream()
        finalBitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        android.util.Base64.encodeToString(byteArray, android.util.Base64.NO_WRAP)
    } catch (e: Exception) {
        null
    }
}
