package com.example.data.repository

import com.example.data.model.CropTrendData30Days
import com.example.data.model.GovtSchemeInfo
import com.example.data.model.PricePoint30Days
import com.example.data.model.SowingHarvestScheduleItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object CropAdvisoryDataProvider {

    val INDIAN_STATES = listOf(
        "Madhya Pradesh",
        "Uttar Pradesh",
        "Rajasthan",
        "Maharashtra",
        "Punjab",
        "Haryana",
        "Bihar",
        "Gujarat",
        "Karnataka",
        "Andhra Pradesh",
        "Chhattisgarh"
    )

    val MONTH_NAMES_EN = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    val MONTH_NAMES_HI = listOf(
        "जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून",
        "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर"
    )

    // Sowing & Harvesting Comprehensive Catalog
    val SOWING_HARVEST_CATALOG = listOf(
        SowingHarvestScheduleItem(
            id = "soybean",
            cropNameEn = "Soybean",
            cropNameHi = "सोयाबीन",
            category = "Kharif",
            sowingMonths = listOf(6, 7), // June, July
            harvestingMonths = listOf(9, 10), // Sept, Oct
            sowingPeriodTextEn = "15 June - 15 July (Monsoon onset)",
            sowingPeriodTextHi = "15 जून - 15 जुलाई (मानसून आगमन)",
            harvestPeriodTextEn = "25 September - 20 October",
            harvestPeriodTextHi = "25 सितंबर - 20 अक्टूबर",
            durationDays = "90 - 105 Days",
            seedRateEn = "30 - 35 kg / acre",
            seedRateHi = "30 - 35 किग्रा / एकड़",
            fertilizerScheduleEn = "NPK 20:60:40 kg/ha + Sulfur 20 kg/ha (Basal)",
            fertilizerScheduleHi = "एनपीके 20:60:40 किग्रा/हेक्टेयर + सल्फर 20 किग्रा/हेक्टेयर",
            suitableStates = listOf("Madhya Pradesh", "Maharashtra", "Rajasthan", "Chhattisgarh", "Gujarat"),
            keyAdviceEn = "Treat seeds with Rhizobium culture and Trichoderma before sowing. Maintain seed depth at 3-4 cm.",
            keyAdviceHi = "बुआई से पूर्व बीजों को राइजोबियम कल्चर एवं ट्राइकोडर्मा से उपचारित करें। गहराई 3-4 सेमी रखें।",
            targetMarketPriceEstimate = "₹4,500 - ₹5,200 / Qtl"
        ),
        SowingHarvestScheduleItem(
            id = "rice_paddy",
            cropNameEn = "Paddy / Rice",
            cropNameHi = "धान / चावल",
            category = "Kharif",
            sowingMonths = listOf(6, 7), // Nursery / Transplanting
            harvestingMonths = listOf(10, 11), // Oct, Nov
            sowingPeriodTextEn = "Nursery: May-June | Transplant: July",
            sowingPeriodTextHi = "नर्सरी: मई-जून | रोपाई: जुलाई",
            harvestPeriodTextEn = "15 October - 25 November",
            harvestPeriodTextHi = "15 अक्टूबर - 25 नवंबर",
            durationDays = "115 - 135 Days",
            seedRateEn = "8 - 10 kg / acre (Transplanted)",
            seedRateHi = "8 - 10 किग्रा / एकड़ (रोपाई हेतु)",
            fertilizerScheduleEn = "100 kg Urea + 50 kg DAP + 30 kg Potash + 10 kg Zinc",
            fertilizerScheduleHi = "100 किग्रा यूरिया + 50 किग्रा डीएपी + 30 किग्रा पोटाश + 10 किग्रा जिंक",
            suitableStates = listOf("Punjab", "Haryana", "Uttar Pradesh", "Bihar", "Chhattisgarh", "Madhya Pradesh", "Andhra Pradesh"),
            keyAdviceEn = "Maintain 2-3 cm standing water during initial 15 days after transplanting. Apply Zinc to prevent Khaira disease.",
            keyAdviceHi = "रोपाई के शुरुआती 15 दिनों तक खेत में 2-3 सेमी पानी रखें। खैरा रोग से बचाव के लिए जिंक सल्फेट डालें।",
            targetMarketPriceEstimate = "₹2,300 - ₹3,100 / Qtl"
        ),
        SowingHarvestScheduleItem(
            id = "cotton",
            cropNameEn = "Cotton (Bt)",
            cropNameHi = "कपास (बीटी)",
            category = "Kharif",
            sowingMonths = listOf(5, 6, 7), // May, June, July
            harvestingMonths = listOf(10, 11, 12, 1), // Oct to Jan
            sowingPeriodTextEn = "May 15 - July 10",
            sowingPeriodTextHi = "15 मई - 10 जुलाई",
            harvestPeriodTextEn = "October - January (3-4 Pickings)",
            harvestPeriodTextHi = "अक्टूबर - जनवरी (3-4 तुड़ाई)",
            durationDays = "150 - 180 Days",
            seedRateEn = "1.5 - 2 packets (900g) / acre",
            seedRateHi = "1.5 - 2 पैकेट (900 ग्राम) / एकड़",
            fertilizerScheduleEn = "NPK 120:60:60 kg/ha split in 3 doses",
            fertilizerScheduleHi = "एनपीके 120:60:60 किग्रा/हेक्टेयर (3 खुराकों में विभाजन)",
            suitableStates = listOf("Maharashtra", "Gujarat", "Rajasthan", "Punjab", "Haryana", "Madhya Pradesh", "Karnataka"),
            keyAdviceEn = "Install yellow sticky traps for whitefly vectors. Avoid heavy nitrogen excess to prevent rank vegetative growth.",
            keyAdviceHi = "सफेद मक्खी नियंत्रण के लिए पीले चिपचिपे कार्ड लगाएं। पौधों की अत्यधिक शाखाएं बढ़ने से रोकने हेतु यूरिया नियंत्रित रखें।",
            targetMarketPriceEstimate = "₹6,800 - ₹7,600 / Qtl"
        ),
        SowingHarvestScheduleItem(
            id = "wheat",
            cropNameEn = "Wheat",
            cropNameHi = "गेहूं",
            category = "Rabi",
            sowingMonths = listOf(10, 11, 12), // Oct, Nov, Dec
            harvestingMonths = listOf(3, 4), // March, April
            sowingPeriodTextEn = "01 November - 25 November (Ideal)",
            sowingPeriodTextHi = "01 नवंबर - 25 नवंबर (उत्कृष्ट समय)",
            harvestPeriodTextEn = "15 March - 20 April",
            harvestPeriodTextHi = "15 मार्च - 20 अप्रैल",
            durationDays = "120 - 135 Days",
            seedRateEn = "40 - 45 kg / acre",
            seedRateHi = "40 - 45 किग्रा / एकड़",
            fertilizerScheduleEn = "NPK 120:60:40 kg/ha (DAP at sowing, Urea at 1st & 2nd irrigation)",
            fertilizerScheduleHi = "एनपीके 120:60:40 किग्रा/हेक्टेयर (बोवनी पर डीएपी, पहली व दूसरी सिंचाई पर यूरिया)",
            suitableStates = listOf("Madhya Pradesh", "Uttar Pradesh", "Punjab", "Haryana", "Rajasthan", "Bihar"),
            keyAdviceEn = "First crown root initiation (CRI) irrigation at 21 days after sowing is critical for high tillering.",
            keyAdviceHi = "बोवनी के 21 दिन बाद पहली कल्ले निकलने की अवस्था (CRI stage) में सिंचाई अत्यंत आवश्यक है।",
            targetMarketPriceEstimate = "₹2,275 - ₹2,600 / Qtl"
        ),
        SowingHarvestScheduleItem(
            id = "mustard",
            cropNameEn = "Mustard / Rapeseed",
            cropNameHi = "सरसों / राई",
            category = "Rabi",
            sowingMonths = listOf(9, 10, 11), // Sept, Oct, Nov
            harvestingMonths = listOf(2, 3), // Feb, March
            sowingPeriodTextEn = "25 September - 31 October",
            sowingPeriodTextHi = "25 सितंबर - 31 अक्टूबर",
            harvestPeriodTextEn = "15 February - 25 March",
            harvestPeriodTextHi = "15 फरवरी - 25 मार्च",
            durationDays = "105 - 125 Days",
            seedRateEn = "1.5 - 2 kg / acre",
            seedRateHi = "1.5 - 2 किग्रा / एकड़",
            fertilizerScheduleEn = "NPK 80:40:40 kg/ha + Bentonite Sulfur 25 kg/ha",
            fertilizerScheduleHi = "एनपीके 80:40:40 किग्रा/हेक्टेयर + बेंटोनाइट सल्फर 25 किग्रा/हेक्टेयर",
            suitableStates = listOf("Rajasthan", "Madhya Pradesh", "Haryana", "Uttar Pradesh", "Gujarat"),
            keyAdviceEn = "Sulfur application increases oil percentage by 2-3%. Monitor for aphids (Mahu) during flowering.",
            keyAdviceHi = "सल्फर के प्रयोग से तेल की मात्रा 2-3% बढ़ती है। फूल आने के समय माहू (Aphid) कीट का ध्यान रखें।",
            targetMarketPriceEstimate = "₹5,400 - ₹6,200 / Qtl"
        ),
        SowingHarvestScheduleItem(
            id = "chana_gram",
            cropNameEn = "Bengal Gram / Chana",
            cropNameHi = "चना / छोला",
            category = "Rabi",
            sowingMonths = listOf(10, 11), // Oct, Nov
            harvestingMonths = listOf(2, 3, 4), // Feb, Mar, Apr
            sowingPeriodTextEn = "15 October - 15 November",
            sowingPeriodTextHi = "15 अक्टूबर - 15 नवंबर",
            harvestPeriodTextEn = "20 February - 10 April",
            harvestPeriodTextHi = "20 फरवरी - 10 अप्रैल",
            durationDays = "110 - 125 Days",
            seedRateEn = "30 - 35 kg / acre",
            seedRateHi = "30 - 35 किग्रा / एकड़",
            fertilizerScheduleEn = "DAP 50 kg/acre + Trichoderma seed treatment",
            fertilizerScheduleHi = "डीएपी 50 किग्रा/एकड़ + ट्राइकोडर्मा बीज उपचार",
            suitableStates = listOf("Madhya Pradesh", "Rajasthan", "Maharashtra", "Uttar Pradesh", "Karnataka"),
            keyAdviceEn = "Perform 'Nipping' (top pruning) at 35-40 days to encourage profuse branching.",
            keyAdviceHi = "बोवनी के 35-40 दिन बाद पौधों के ऊपरी सिरे तोड़ें (Nipping) ताकि अधिक शाखाएं और घेंटिया आएं।",
            targetMarketPriceEstimate = "₹5,200 - ₹6,000 / Qtl"
        ),
        SowingHarvestScheduleItem(
            id = "moong_zaid",
            cropNameEn = "Summer Moong (Green Gram)",
            cropNameHi = "ग्रीष्मकालीन मूंग",
            category = "Zaid",
            sowingMonths = listOf(3, 4), // March, April
            harvestingMonths = listOf(5, 6), // May, June
            sowingPeriodTextEn = "10 March - 15 April (After Wheat)",
            sowingPeriodTextHi = "10 मार्च - 15 अप्रैल (गेहूं कटाई के तुरंत बाद)",
            harvestPeriodTextEn = "20 May - 25 June",
            harvestPeriodTextHi = "20 मई - 25 जून",
            durationDays = "60 - 65 Days",
            seedRateEn = "10 - 12 kg / acre",
            seedRateHi = "10 - 12 किग्रा / एकड़",
            fertilizerScheduleEn = "DAP 35 kg/acre + Rhizobium culture",
            fertilizerScheduleHi = "डीएपी 35 किग्रा/एकड़ + राइज़ोबियम कल्चर",
            suitableStates = listOf("Madhya Pradesh", "Uttar Pradesh", "Punjab", "Haryana", "Rajasthan", "Bihar"),
            keyAdviceEn = "Ultra short duration crop. Restores soil nitrogen for the upcoming monsoon crop.",
            keyAdviceHi = "कम अवधि की फसल जो मिट्टी में नाइट्रोजन की पूर्ति करके आगामी खरीफ फसल की पैदावार बढ़ाती है।",
            targetMarketPriceEstimate = "₹7,200 - ₹8,500 / Qtl"
        ),
        SowingHarvestScheduleItem(
            id = "onion",
            cropNameEn = "Onion",
            cropNameHi = "प्याज़",
            category = "Kharif / Rabi",
            sowingMonths = listOf(6, 7, 10, 11), // June/July (Kharif) or Oct/Nov (Rabi)
            harvestingMonths = listOf(10, 11, 3, 4, 5), // Oct/Nov or Mar/Apr/May
            sowingPeriodTextEn = "Kharif: July | Rabi: Oct-Nov",
            sowingPeriodTextHi = "खरीफ: जुलाई | रबी: अक्टूबर-नवंबर",
            harvestPeriodTextEn = "Kharif: Nov | Rabi: April-May",
            harvestPeriodTextHi = "खरीफ: नवंबर | रबी: अप्रैल-मई",
            durationDays = "110 - 130 Days",
            seedRateEn = "4 - 5 kg / acre (Nursery)",
            seedRateHi = "4 - 5 किग्रा / एकड़ (नर्सरी)",
            fertilizerScheduleEn = "NPK 100:50:50 + Sulfur 30 kg/ha",
            fertilizerScheduleHi = "एनपीके 100:50:50 + सल्फर 30 किग्रा/हेक्टेयर",
            suitableStates = listOf("Maharashtra", "Madhya Pradesh", "Karnataka", "Gujarat", "Rajasthan", "Uttar Pradesh"),
            keyAdviceEn = "Spray Tebuconazole fungicide @ 1ml/L for purple blotch prevention. Stop irrigation 15 days before harvest.",
            keyAdviceHi = "बैंगनी धब्बा रोग से बचाव हेतु टेबुकोनाज़ोल का छिड़काव करें। उखाड़ने से 15 दिन पहले पानी देना बंद करें।",
            targetMarketPriceEstimate = "₹1,800 - ₹3,200 / Qtl"
        ),
        SowingHarvestScheduleItem(
            id = "tomato",
            cropNameEn = "Tomato",
            cropNameHi = "टमाटर",
            category = "Vegetable / All Seasons",
            sowingMonths = listOf(1, 2, 6, 7, 10, 11),
            harvestingMonths = listOf(3, 4, 9, 10, 1, 2),
            sowingPeriodTextEn = "Year-round in batches (June-July main)",
            sowingPeriodTextHi = "वर्षभर चरणबद्ध (मुख्य: जून-जुलाई)",
            harvestPeriodTextEn = "60 days after transplanting (Multi-picking)",
            harvestPeriodTextHi = "रोपाई के 60 दिन बाद (बहु-तुड़ाई)",
            durationDays = "120 - 150 Days",
            seedRateEn = "80 - 100 g / acre (Hybrids)",
            seedRateHi = "80 - 100 ग्राम / एकड़ (हाइब्रिड)",
            fertilizerScheduleEn = "NPK 150:100:100 kg/ha fertigation",
            fertilizerScheduleHi = "एनपीके 150:100:100 किग्रा/हेक्टेयर ड्रिप फर्टिगेशन",
            suitableStates = listOf("Madhya Pradesh", "Karnataka", "Andhra Pradesh", "Maharashtra", "Uttar Pradesh", "Himachal Pradesh"),
            keyAdviceEn = "Use staking/trellising for upright growth and higher fruit quality. Monitor early blight.",
            keyAdviceHi = "फलों की गुणवत्ता और सड़न से बचाव के लिए पौधों को बांस-तार की बंधाई (Staking) दें।",
            targetMarketPriceEstimate = "₹1,500 - ₹4,000 / Qtl"
        ),
        SowingHarvestScheduleItem(
            id = "potato",
            cropNameEn = "Potato",
            cropNameHi = "आलू",
            category = "Rabi",
            sowingMonths = listOf(10, 11), // Oct, Nov
            harvestingMonths = listOf(1, 2, 3), // Jan, Feb, Mar
            sowingPeriodTextEn = "15 October - 10 November",
            sowingPeriodTextHi = "15 अक्टूबर - 10 नवंबर",
            harvestPeriodTextEn = "25 January - 15 March",
            harvestPeriodTextHi = "25 जनवरी - 15 मार्च",
            durationDays = "90 - 110 Days",
            seedRateEn = "12 - 15 Quintals / acre (Seed tubers)",
            seedRateHi = "12 - 15 कुंतल / एकड़ (आलू बीज)",
            fertilizerScheduleEn = "NPK 150:100:120 kg/ha + Neem cake 200 kg/ha",
            fertilizerScheduleHi = "एनपीके 150:100:120 किग्रा/हेक्टेयर + नीम खली 200 किग्रा",
            suitableStates = listOf("Uttar Pradesh", "West Bengal", "Bihar", "Punjab", "Madhya Pradesh", "Gujarat"),
            keyAdviceEn = "Apply Mancozeb preventive spray @ 2g/L before cloudy humid weather to stop late blight outbreak.",
            keyAdviceHi = "पछेती झुलसा से बचाव हेतु बादल व नमी वाले मौसम से पहले मैंकोज़ेब का सुरक्षात्मक छिड़काव करें।",
            targetMarketPriceEstimate = "₹1,200 - ₹2,100 / Qtl"
        )
    )

    // Helper to filter advisory items based on user's location state and selected month (1..12)
    fun getPersonalizedAdvisory(stateName: String, monthInt: Int): List<Pair<SowingHarvestScheduleItem, String>> {
        val filteredByState = SOWING_HARVEST_CATALOG.filter { item ->
            item.suitableStates.any { it.contains(stateName, ignoreCase = true) } || stateName.contains("APMC", ignoreCase = true) || stateName.contains("All", ignoreCase = true)
        }.ifEmpty { SOWING_HARVEST_CATALOG }

        return filteredByState.map { crop ->
            val isSowingNow = crop.sowingMonths.contains(monthInt)
            val isHarvestingNow = crop.harvestingMonths.contains(monthInt)

            val statusTag = when {
                isSowingNow -> "SOWING_NOW" // Ideal Sowing Window
                isHarvestingNow -> "HARVEST_NOW" // Ideal Harvest Window
                else -> "CARE_GROWTH" // Vegetative Growth / Field Prep
            }
            Pair(crop, statusTag)
        }
    }

    // 30-Day Mandi Price Trend Datasets Generator
    fun get30DayPriceTrends(): List<CropTrendData30Days> {
        val dateFormat = SimpleDateFormat("dd MMM", Locale.ENGLISH)
        val cal = Calendar.getInstance()

        // Commodity 1: Soybean (Indore Mandi)
        val soyBase = 4450.0
        val soyPrices = listOf(
            4420.0, 4400.0, 4430.0, 4460.0, 4480.0, 4450.0, 4490.0, 4520.0, 4500.0, 4530.0,
            4560.0, 4540.0, 4580.0, 4600.0, 4590.0, 4620.0, 4650.0, 4610.0, 4640.0, 4680.0,
            4710.0, 4690.0, 4720.0, 4750.0, 4730.0, 4760.0, 4780.0, 4800.0, 4820.0, 4850.0
        )
        val soyPoints = soyPrices.mapIndexed { index, price ->
            val dayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, - (29 - index)) }
            PricePoint30Days(
                dayIndex = index + 1,
                dateLabel = dateFormat.format(dayCal.time),
                price = price,
                volumeQuintals = 850 + (index * 15)
            )
        }

        val soyObj = CropTrendData30Days(
            cropKey = "soybean",
            cropNameEn = "Soybean (सोयाबीन)",
            cropNameHi = "सोयाबीन",
            mandiNameEn = "Indore Mandi (MP)",
            mandiNameHi = "इन्दौर मंडी (म.प्र.)",
            currentPrice = soyPrices.last(),
            price30DaysAgo = soyPrices.first(),
            highestPrice = soyPrices.maxOrNull() ?: 4850.0,
            lowestPrice = soyPrices.minOrNull() ?: 4400.0,
            avgPrice = soyPrices.average(),
            percentChange = ((soyPrices.last() - soyPrices.first()) / soyPrices.first()) * 100,
            aiOutlookEn = "Bullish (+3.5% Expected) due to tight oilseed crushing inventory and active export demand.",
            aiOutlookHi = "तेजी का रुख (+3.5% अनुमान)। तेल मिलों की मजबूत मांग व सीमित आवक से भाव तेज रहने के आसार।",
            points = soyPoints,
            predictedPoints = (1..7).map { i ->
                val dayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, i) }
                // Dynamic trend calculation: continue the upward momentum with slight volatility
                val lastPrice = soyPrices.last()
                val trend = (soyPrices.last() - soyPrices[soyPrices.size - 5]) / 5.0
                PricePoint30Days(
                    dayIndex = 30 + i,
                    dateLabel = dateFormat.format(dayCal.time),
                    price = lastPrice + (trend * i) + (Math.random() * 20 - 10),
                    volumeQuintals = 1300 + (i * 5)
                )
            }
        )

        // Commodity 2: Wheat (Kota Mandi)
        val wheatPrices = listOf(
            2380.0, 2370.0, 2390.0, 2400.0, 2410.0, 2405.0, 2420.0, 2430.0, 2425.0, 2440.0,
            2450.0, 2445.0, 2460.0, 2470.0, 2465.0, 2480.0, 2490.0, 2485.0, 2500.0, 2510.0,
            2505.0, 2520.0, 2530.0, 2525.0, 2540.0, 2550.0, 2545.0, 2560.0, 2570.0, 2580.0
        )
        val wheatPoints = wheatPrices.mapIndexed { index, price ->
            val dayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, - (29 - index)) }
            PricePoint30Days(
                dayIndex = index + 1,
                dateLabel = dateFormat.format(dayCal.time),
                price = price,
                volumeQuintals = 1400 + (index * 20)
            )
        }

        val wheatObj = CropTrendData30Days(
            cropKey = "wheat",
            cropNameEn = "Wheat (गेहूं)",
            cropNameHi = "गेहूं",
            mandiNameEn = "Kota Mandi (Rajasthan)",
            mandiNameHi = "कोटा मंडी (राजस्थान)",
            currentPrice = wheatPrices.last(),
            price30DaysAgo = wheatPrices.first(),
            highestPrice = wheatPrices.maxOrNull() ?: 2580.0,
            lowestPrice = wheatPrices.minOrNull() ?: 2370.0,
            avgPrice = wheatPrices.average(),
            percentChange = ((wheatPrices.last() - wheatPrices.first()) / wheatPrices.first()) * 100,
            aiOutlookEn = "Steady & Upward (+2.1% Expected) driven by flour mill buying and stable government procurement.",
            aiOutlookHi = "मजबूत व स्थिर (+2.1% अनुमान)। आटा मिलों की सतत खरीदारी से दामों में स्थिरता बनी रहेगी।",
            points = wheatPoints,
            predictedPoints = (1..7).map { i ->
                val dayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, i) }
                val lastPrice = wheatPrices.last()
                val trend = (wheatPrices.last() - wheatPrices[wheatPrices.size - 5]) / 5.0
                PricePoint30Days(
                    dayIndex = 30 + i,
                    dateLabel = dateFormat.format(dayCal.time),
                    price = lastPrice + (trend * i) + (Math.random() * 5),
                    volumeQuintals = 2000 + (i * 8)
                )
            }
        )

        // Commodity 3: Tomato (Kolar Mandi)
        val tomatoPrices = listOf(
            1800.0, 1950.0, 2100.0, 2400.0, 2800.0, 3100.0, 3500.0, 3200.0, 2900.0, 2700.0,
            2500.0, 2300.0, 2600.0, 2900.0, 3200.0, 3600.0, 3800.0, 3500.0, 3100.0, 2800.0,
            2600.0, 2900.0, 3300.0, 3700.0, 4100.0, 4300.0, 3900.0, 3600.0, 3400.0, 3200.0
        )
        val tomatoPoints = tomatoPrices.mapIndexed { index, price ->
            val dayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, - (29 - index)) }
            PricePoint30Days(
                dayIndex = index + 1,
                dateLabel = dateFormat.format(dayCal.time),
                price = price,
                volumeQuintals = 600 + (index * 10)
            )
        }

        val tomatoObj = CropTrendData30Days(
            cropKey = "tomato",
            cropNameEn = "Tomato (टमाटर)",
            cropNameHi = "टमाटर",
            mandiNameEn = "Kolar Mandi (Karnataka)",
            mandiNameHi = "कोलार मंडी (कर्नाटक)",
            currentPrice = tomatoPrices.last(),
            price30DaysAgo = tomatoPrices.first(),
            highestPrice = tomatoPrices.maxOrNull() ?: 4300.0,
            lowestPrice = tomatoPrices.minOrNull() ?: 1800.0,
            avgPrice = tomatoPrices.average(),
            percentChange = ((tomatoPrices.last() - tomatoPrices.first()) / tomatoPrices.first()) * 100,
            aiOutlookEn = "Highly Volatile. Monsoon rainfall supply disruptions create sudden price spikes.",
            aiOutlookHi = "अत्यधिक उतार-चढ़ाव। भारी वर्षा के कारण आवक प्रभावित होने से दामों में अकस्मात उछाल।",
            points = tomatoPoints,
            predictedPoints = (1..7).map { i ->
                val dayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, i) }
                val lastPrice = tomatoPrices.last()
                // Volatile: spikes and dips
                PricePoint30Days(
                    dayIndex = 30 + i,
                    dateLabel = dateFormat.format(dayCal.time),
                    price = lastPrice + (if(i < 4) i * 120.0 else (6-i) * 80.0) + (Math.random() * 50),
                    volumeQuintals = 900 + (i * 12)
                )
            }
        )

        // Commodity 4: Onion (Nashik Lasalgaon)
        val onionPrices = listOf(
            1900.0, 1920.0, 1950.0, 1980.0, 2020.0, 2050.0, 2100.0, 2080.0, 2120.0, 2150.0,
            2180.0, 2220.0, 2250.0, 2300.0, 2280.0, 2350.0, 2400.0, 2380.0, 2450.0, 2500.0,
            2480.0, 2550.0, 2600.0, 2650.0, 2700.0, 2680.0, 2750.0, 2800.0, 2850.0, 2900.0
        )
        val onionPoints = onionPrices.mapIndexed { index, price ->
            val dayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, - (29 - index)) }
            PricePoint30Days(
                dayIndex = index + 1,
                dateLabel = dateFormat.format(dayCal.time),
                price = price,
                volumeQuintals = 2200 + (index * 30)
            )
        }

        val onionObj = CropTrendData30Days(
            cropKey = "onion",
            cropNameEn = "Onion (प्याज़)",
            cropNameHi = "प्याज़",
            mandiNameEn = "Lasalgaon Mandi (Nashik)",
            mandiNameHi = "लासलगांव मंडी (नासिक)",
            currentPrice = onionPrices.last(),
            price30DaysAgo = onionPrices.first(),
            highestPrice = onionPrices.maxOrNull() ?: 2900.0,
            lowestPrice = onionPrices.minOrNull() ?: 1900.0,
            avgPrice = onionPrices.average(),
            percentChange = ((onionPrices.last() - onionPrices.first()) / onionPrices.first()) * 100,
            aiOutlookEn = "Strong Uptrend (+52% in 30 days). Festival season stock accumulation in progress.",
            aiOutlookHi = "तीव्र तेजी का दौर (30 दिनों में +52%)। आगामी त्यौहारों हेतु स्टॉकिस्टों की जबर्दस्त मांग।",
            points = onionPoints,
            predictedPoints = (1..7).map { i ->
                val dayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, i) }
                val lastPrice = onionPrices.last()
                val trend = (onionPrices.last() - onionPrices[onionPrices.size - 5]) / 5.0
                PricePoint30Days(
                    dayIndex = 30 + i,
                    dateLabel = dateFormat.format(dayCal.time),
                    price = lastPrice + (trend * i * 1.2) + (Math.random() * 30),
                    volumeQuintals = 3100 + (i * 20)
                )
            }
        )

        // Commodity 5: Cotton (Rajkot Mandi)
        val cottonPrices = listOf(
            6700.0, 6720.0, 6750.0, 6780.0, 6800.0, 6830.0, 6860.0, 6890.0, 6920.0, 6950.0,
            6980.0, 7010.0, 7040.0, 7070.0, 7100.0, 7130.0, 7160.0, 7190.0, 7220.0, 7250.0,
            7280.0, 7310.0, 7340.0, 7370.0, 7400.0, 7430.0, 7460.0, 7490.0, 7520.0, 7550.0
        )
        val cottonPoints = cottonPrices.mapIndexed { index, price ->
            val dayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, - (29 - index)) }
            PricePoint30Days(
                dayIndex = index + 1,
                dateLabel = dateFormat.format(dayCal.time),
                price = price,
                volumeQuintals = 950 + (index * 12)
            )
        }

        val cottonObj = CropTrendData30Days(
            cropKey = "cotton",
            cropNameEn = "Cotton (कपास)",
            cropNameHi = "कपास",
            mandiNameEn = "Rajkot Mandi (Gujarat)",
            mandiNameHi = "राजकोट मंडी (गुजरात)",
            currentPrice = cottonPrices.last(),
            price30DaysAgo = cottonPrices.first(),
            highestPrice = cottonPrices.maxOrNull() ?: 7550.0,
            lowestPrice = cottonPrices.minOrNull() ?: 6700.0,
            avgPrice = cottonPrices.average(),
            percentChange = ((cottonPrices.last() - cottonPrices.first()) / cottonPrices.first()) * 100,
            aiOutlookEn = "Bullish (+12.6% Growth). Global textile yarn demand encouraging firm Mandi bids.",
            aiOutlookHi = "उत्साहजनक तेजी (+12.6%)। टेक्सटाइल मिलों से कॉटन धागे की मजबूत वैश्विक मांग।",
            points = cottonPoints,
            predictedPoints = (1..7).map { i ->
                val dayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, i) }
                val lastPrice = cottonPrices.last()
                val trend = (cottonPrices.last() - cottonPrices[cottonPrices.size - 5]) / 5.0
                PricePoint30Days(
                    dayIndex = 30 + i,
                    dateLabel = dateFormat.format(dayCal.time),
                    price = lastPrice + (trend * i) + (Math.random() * 15),
                    volumeQuintals = 1310 + (i * 10)
                )
            }
        )

        return listOf(soyObj, wheatObj, tomatoObj, onionObj, cottonObj)
    }

    // Govt Schemes & Yuva Yojana Catalog
    val GOVT_SCHEMES_LIST = listOf(
        // YOUTH & STARTUP SCHEMES (युवा कृषि योजनाएं)
        GovtSchemeInfo(
            id = "agri_infrastructure_fund",
            titleEn = "Agri Infrastructure Fund (AIF - Youth Entrepreneurship)",
            titleHi = "कृषि इंफ्रास्ट्रक्चर फंड (युवा एग्री उद्यमी योजना)",
            badgeEn = "₹2 Crore Loan @ 3% Interest Subvention",
            badgeHi = "₹2 करोड़ लोन पर 3% ब्याज छूट",
            benefitEn = "Financial support for young agri-entrepreneurs to build Polyhouses, Cold Storage, Warehouses & Custom Hiring Centers.",
            benefitHi = "युवा कृषि उद्यमियों को पॉलीहाउस, कोल्ड स्टोरेज, वेयरहाउस व कस्टम हायरिंग सेंटर खोलने हेतु ₹2 करोड़ तक 3% ब्याज छूट के साथ लोन।",
            eligibilityEn = "Agri Graduates, Rural Youth, FPOs, Agri Startups & Self-Help Groups (Age 18-40 years preferred).",
            eligibilityHi = "कृषि स्नातक, ग्रामीण युवा, एफपीओ (FPO), एग्री स्टार्टअप व सहायता समूह (आयु 18-40 वर्ष विशेष प्राथमिकता)।",
            portalName = "agriinfra.dac.gov.in",
            category = "Yuva & Startup",
            stepsEn = listOf(
                "Register profile on AIF portal (agriinfra.dac.gov.in)",
                "Upload Detailed Project Report (DPR) for Cold Storage / Custom Center",
                "Select preferred Scheduled Commercial Bank for automatic loan routing",
                "Receive Bank Approval & 3% Interest Subvention credit directly"
            ),
            stepsHi = listOf(
                "AIF पोर्टल (agriinfra.dac.gov.in) पर अपना प्रोफाइल पंजीकृत करें",
                "कोल्ड स्टोरेज/प्रोसेसिंग प्लांट हेतु डीपीआर (DPR) अपलोड करें",
                "ऋण स्वीकृति के लिए बैंक शाखा चुनें",
                "बैंक से 3% ब्याज अनुदान का सीधा क्रेडिट प्राप्त करें"
            ),
            requiredDocsEn = listOf("Aadhaar Card & PAN", "Agri Qualification Degree / Training Cert", "Project DPR", "Land Registry / Lease Document"),
            requiredDocsHi = listOf("आधार कार्ड एवं पैन कार्ड", "कृषि डिग्री / प्रशिक्षण प्रमाण पत्र", "प्रोजेक्ट रिपोर्ट (DPR)", "खसरा-खतौनी / लीज दस्तावेज"),
            pressNewsSource = "The Hindu BusinessLine • Agri Youth Feature",
            newsDate = "01 Aug 2026",
            polishedNewsSummaryEn = "Government releases ₹1,500 Crore top-up fund for Agri-Youth Startups under AIF with simplified single-window bank sanction.",
            polishedNewsSummaryHi = "द हिंदू रिपोर्ट: सरकार ने एग्री-युवा स्टार्टअप्स हेतु AIF के तहत ₹1,500 करोड़ का अतिरिक्त फंड जारी किया। बैंक स्वीकृति हुई आसान।"
        ),
        GovtSchemeInfo(
            id = "rkvy_raftaar",
            titleEn = "RKVY-RAFTAAR Agri-Startup Grant",
            titleHi = "आरकेवीवाई-रफ़्तार युवा एग्री-स्टार्टअप अनुदान",
            badgeEn = "Up to ₹25 Lakh Seed Grant",
            badgeHi = "₹25 लाख तक 100% अनुदान (Grant)",
            benefitEn = "Pre-incubated seed funding up to ₹25 Lakhs for young innovators developing Agri-Tech, Drones, IoT & Organic solutions.",
            benefitHi = "ड्रोन, एग्री-टेक, आईओटी व जैविक खाद तकनीक विकसित करने वाले युवाओं को ₹25 लाख तक का 100% गैर-वापसी अनुदान।",
            eligibilityEn = "Young innovators & incubatees registered with Knowledge Partners / ICAR institutes.",
            eligibilityHi = "भाकृअनुप (ICAR) व कृषि विश्वविद्यालयों से संबद्ध युवा नवाचारी एवं स्टार्टअप संचालक।",
            portalName = "rkvy.nic.in",
            category = "Yuva & Startup",
            stepsEn = listOf(
                "Apply to nearest RKVY Incubator Center (e.g. CIAE Bhopal, IARI Pusa)",
                "Complete 2-Month Agri Entrepreneurship Orientation Training",
                "Present Business Prototype before Innovation Pitch Panel",
                "Receive 1st Tranche of Seed Funding directly"
            ),
            stepsHi = listOf(
                "निकटतम RKVY इन्क्यूबेशन सेंटर (जैसे CIAE भोपाल/इफको) में आवेदन करें",
                "2 महीने की एग्री-उद्यमिता प्रशिक्षण प्रक्रिया पूर्ण करें",
                "इनोवेशन समिति के समक्ष अपने प्रोडक्ट प्रोटोटाइप का प्रेजेंटेशन दें",
                "प्रथम किस्त की ग्रांट राशि सीधे खाते में प्राप्त करें"
            ),
            requiredDocsEn = listOf("Agri Prototype Proposal", "Aadhaar & Bank Details", "Company / Partnership Regn", "Educational Certificate"),
            requiredDocsHi = listOf("कृषि नवाचार प्रस्ताव", "आधार व बैंक पासबुक", "कंपनी / फर्म पंजीकरण", "शैक्षणिक योग्यता दस्तावेज"),
            pressNewsSource = "The Hindu Innovation Desk",
            newsDate = "28 July 2026",
            polishedNewsSummaryEn = "The Hindu Special Report: ICAR awards grants to 120 young farmers for AI-driven precision irrigation and drone spraying.",
            polishedNewsSummaryHi = "द हिंदू रिपोर्ट: भाकृअनुप ने ड्रोन स्प्रे व एआई सिंचाई विकसित करने वाले 120 युवा किसानों को ₹25-25 लाख की सहायता प्रदान की।"
        ),
        GovtSchemeInfo(
            id = "pm_kisan",
            titleEn = "PM-Kisan Samman Nidhi",
            titleHi = "पीएम-किसान सम्मान निधि योजना",
            badgeEn = "₹6,000 / Year Cash",
            badgeHi = "₹6,000 / वर्ष नकद",
            benefitEn = "Direct income support of ₹6,000 annually in 3 equal installments of ₹2,000 directly into farmer bank accounts.",
            benefitHi = "सभी पात्र किसान परिवारों को ₹2,000 की 3 समान किस्तों में सीधे बैंक खाते में ₹6,000 प्रतिवर्ष सहायता।",
            eligibilityEn = "Landholding farmer families with cultivable land record (e-KYC mandatory).",
            eligibilityHi = "कृषि योग्य भूमि वाले सभी किसान परिवार (e-KYC करवाना अनिवार्य है)।",
            portalName = "pmkisan.gov.in",
            category = "Cash & Insurance",
            stepsEn = listOf("Visit pmkisan.gov.in or CSC Center", "Complete e-KYC via OTP / Face Authentication", "Link Land Details (Khatauni)", "Track Installment Status"),
            stepsHi = listOf("pmkisan.gov.in या CSC केंद्र पर जाएं", "ओटीपी या बायोमेट्रिक से e-KYC पूर्ण करें", "अपनी भूमि (खसरा) लिंक करें", "किस्त स्थिति जांचें"),
            requiredDocsEn = listOf("Aadhaar Card", "Bank Account linked with Aadhaar", "Land Records (Khatauni)"),
            requiredDocsHi = listOf("आधार कार्ड", "आधार से लिंक बैंक खाता", "खसरा-खतौनी नकल"),
            pressNewsSource = "The Hindu National Bureau",
            newsDate = "30 July 2026",
            polishedNewsSummaryEn = "The Hindu Update: PM-Kisan 18th Installment release date announced. Face-auth eKYC feature launched on mobile app.",
            polishedNewsSummaryHi = "द हिंदू अपडेट: पीएम-किसान की अगली किस्त की घोषणा। मोबाइल ऐप पर फेस-ऑथेंटिकेशन से e-KYC की सुविधा शुरू।"
        ),
        GovtSchemeInfo(
            id = "fasal_bima",
            titleEn = "PM Fasal Bima Yojana (PMFBY)",
            titleHi = "प्रधानमंत्री फसल बीमा योजना",
            badgeEn = "Low 1.5-2% Premium",
            badgeHi = "मात्र 1.5-2% प्रीमियम",
            benefitEn = "Comprehensive crop insurance against natural calamities, droughts, floods, pest attack & unseasonal rain.",
            benefitHi = "प्राकृतिक आपदा, सूखा, बाढ़, कीट प्रकोप व बेमौसम बारिश से फसल नुकसान की शत-प्रतिशत भरपाई।",
            eligibilityEn = "All farmers growing notified Kharif, Rabi or Horticultural crops.",
            eligibilityHi = "अधिसूचित खरीफ, रबी व बागवानी फसलें उगाने वाले सभी किसान।",
            portalName = "pmfby.gov.in",
            category = "Cash & Insurance",
            stepsEn = listOf("Enroll via Bank / CSC / Crop Insurance App", "Pay nominal premium (1.5% Rabi / 2% Kharif)", "Inform Insurance Toll-Free (1800-180-1551) within 72 hrs of loss", "Receive direct claim settlement in Bank"),
            stepsHi = listOf("बैंक, सीएससी या क्रॉप इंश्योरेंस ऐप से बीमा कराएं", "मात्र 1.5% रबी व 2% खरीफ प्रीमियम जमा करें", "फसल क्षति पर 72 घंटे में टोल-फ्री 1800-180-1551 पर सूचना दें", "सीधे खाते में क्षतिपूर्ति राशि प्राप्त करें"),
            requiredDocsEn = listOf("Land Record", "Sowing Certificate / Patwari Report", "Aadhaar Card", "Bank Passbook"),
            requiredDocsHi = listOf("भूमि खसरा नकल", "बुआई प्रमाण पत्र / पटवारी रिपोर्ट", "आधार कार्ड", "बैंक पासबुक प्रथम पृष्ठ"),
            pressNewsSource = "The Hindu Agri & Weather Bureau",
            newsDate = "29 July 2026",
            polishedNewsSummaryEn = "The Hindu Analysis: Satellite-based instant crop damage assessment implemented in PMFBY to process claims in 14 days.",
            polishedNewsSummaryHi = "द हिंदू विश्लेषण: फसल नुकसान के त्वरित आकलन हेतु सैटेलाइट मैपिंग लागू। अब 14 दिनों में मिलेगा बीमा क्लेम।"
        ),
        GovtSchemeInfo(
            id = "pm_kusum",
            titleEn = "PM-KUSUM Solar Irrigation Pump Scheme",
            titleHi = "पीएम-कुसुम सोलर पंप योजना",
            badgeEn = "60% Subsidy (Central + State)",
            badgeHi = "60% शासकीय अनुदान (सब्सिडी)",
            benefitEn = "60% subsidy for installing 3HP to 7.5HP standalone Off-grid Solar Water Pumps for uninterrupted daylight irrigation.",
            benefitHi = "दिन में मुफ्त सिंचाई हेतु 3एचपी से 7.5एचपी सोलर वाटर पंप पर 60% केंद्र व राज्य सरकार सब्सिडी।",
            eligibilityEn = "Farmers having tubewell or open well with valid electricity / water connection.",
            eligibilityHi = "कुआं, ट्यूबवेल या जल स्रोत वाले सभी किसान जिनके पास बिजली कनेक्शन न हो या सौर ऊर्जा अपनाना चाहते हों।",
            portalName = "pmkusum.mnre.gov.in",
            category = "Machinery & Solar",
            stepsEn = listOf("Apply on State Renewable Energy Portal", "Deposit 10% farmer share amount", "Site verification by Nodal Officer", "Solar Pump Installation & Grid Connection"),
            stepsHi = listOf("राज्य अक्षय ऊर्जा पोर्टल पर आवेदन करें", "10% किसान अंशदान जमा करें", "नोडल अधिकारी द्वारा भौतिक सत्यापन", "सोलर पंप स्थापना व चालू स्थिति"),
            requiredDocsEn = listOf("Aadhaar Card", "Land Khatauni", "Bank Details", "Electricity NOC / Water Certificate"),
            requiredDocsHi = listOf("आधार कार्ड", "खसरा-खतौनी नकल", "बैंक पासबुक", "बिजली विभाग अनापत्ति प्रमाण पत्र"),
            pressNewsSource = "The Hindu Energy & Climate Bureau",
            newsDate = "02 Aug 2026",
            polishedNewsSummaryEn = "The Hindu Press Release: Ministry expands PM-KUSUM target with 5 Lakh additional solar pump subsidies for young farmers.",
            polishedNewsSummaryHi = "द हिंदू प्रेस रिलीज: सरकार ने कुसुम योजना के तहत 5 लाख नए सोलर पंपों को मंजूरी दी। युवा किसानों को मिलेगी प्राथमिकता।"
        ),
        GovtSchemeInfo(
            id = "krishi_yantra",
            titleEn = "Krishi Yantra Subsidy (SMAM Mechanization)",
            titleHi = "कृषि यंत्र अनुदान व सब्सिडी योजना",
            badgeEn = "40% - 80% Subsidy",
            badgeHi = "40% - 80% सब्सिडी",
            benefitEn = "Financial subsidy up to 50-80% on purchasing Tractor, Rotavator, Seed Drill, Drone & Harvesters.",
            benefitHi = "ट्रैक्टर, रोटावेटर, सीड ड्रिल, ड्रोन व हार्वेस्टर उपकरण खरीदने पर 50% से 80% तक शासकीय अनुदान।",
            eligibilityEn = "Individual farmers, Farmer Producer Organizations (FPOs) and Self-Help Groups.",
            eligibilityHi = "व्यक्तिगत किसान, एफपीओ (FPO) एवं स्वयं सहायता समूह।",
            portalName = "agrimachinery.nic.in",
            category = "Machinery & Solar",
            stepsEn = listOf("Register on agrimachinery.nic.in portal", "Select required agricultural machinery & authorized dealer", "Submit application during Online e-Lottery window", "Purchase machine & receive direct subsidy rebate"),
            stepsHi = listOf("agrimachinery.nic.in पर रजिस्ट्रेशन करें", "वांछित कृषि यंत्र व डीलर चुनें", "ई-लॉटरी पोर्टल खुलने पर ऑनलाइन आवेदन दें", "यंत्र खरीदकर सीधी सब्सिडी खाते में पाएं"),
            requiredDocsEn = listOf("Aadhaar Card", "Tractor RC (if applying for heavy implement)", "Bank Passbook", "Caste Certificate (if applicable)"),
            requiredDocsHi = listOf("आधार कार्ड", "ट्रैक्टर आरसी (यदि भारी यंत्र हेतु आवेदन हो)", "बैंक पासबुक", "जाति प्रमाण पत्र (यदि लागू हो)"),
            pressNewsSource = "The Hindu Mechanization Report",
            newsDate = "27 July 2026",
            polishedNewsSummaryEn = "The Hindu Report: Drones & Smart Harvesters get 80% subsidy approval for Youth Custom Hiring Centers.",
            polishedNewsSummaryHi = "द हिंदू रिपोर्ट: युवा कस्टम हायरिंग सेंटरों हेतु ड्रोन व स्मार्ट हार्वेस्टर पर 80% सब्सिडी को केंद्र की हरी झंडी।"
        ),
        GovtSchemeInfo(
            id = "soil_health",
            titleEn = "Soil Health Card Scheme",
            titleHi = "मृदा स्वास्थ्य कार्ड योजना",
            badgeEn = "Free Soil Testing",
            badgeHi = "मुफ्त मिट्टी परीक्षण",
            benefitEn = "Free soil test report detailing NPK, Micronutrients, pH & customized fertilizer dosage recommendations.",
            benefitHi = "मिट्टी की मुफ्त जांच रिपोर्ट, जिसमें एनपीके, सूक्ष्म पोषक तत्व, पीएच मान व खाद की सही मात्रा का मार्गदर्शन।",
            eligibilityEn = "All farmers having agricultural land holdings.",
            eligibilityHi = "सभी कृषि भूमि धारक किसान सखा।",
            portalName = "soilhealth.dac.gov.in",
            category = "Press News",
            stepsEn = listOf("Collect soil sample (V-shape 15cm depth)", "Submit sample to nearby Krishi Vigyan Kendra (KVK)", "Receive Soil Health Card Report on Mobile / Portal", "Apply recommended balanced fertilizer dose"),
            stepsHi = listOf("खेत से V-आकार में 15 सेमी गहराई से मिट्टी का नमूना लें", "निकटतम कृषि विज्ञान केंद्र (KVK) में जमा करें", "मोबाइल पर मृदा रिपोर्ट प्राप्त करें", "अनुशंसित संतुलित उर्वरक की मात्रा का छिड़काव करें"),
            requiredDocsEn = listOf("Aadhaar Card", "Khasra Number / Field Details"),
            requiredDocsHi = listOf("आधार कार्ड", "खसरा नंबर व खेत का विवरण"),
            pressNewsSource = "The Hindu ICAR Special",
            newsDate = "25 July 2026",
            polishedNewsSummaryEn = "The Hindu Agriculture Desk: Mobile Soil Testing Labs deployed in rural centers for instant 10-minute soil nutrient cards.",
            polishedNewsSummaryHi = "द हिंदू रिपोर्ट: गांवों में पहुंचीं मोबाइल स्वाइल टेस्टिंग लैब। अब मात्र 10 मिनट में मिलेगी मिट्टी जांच की डिजिटल रिपोर्ट।"
        )
    )
}
