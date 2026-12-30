package com.example.data

object MapData {
    // Simplified SVG Path Data for Indian States (Approximate for Visualization)
    // In a real app, these would be precise, but here we use a simplified set for weight/clarity.
    // Viewport: 0 to 400 (W) x 0 to 450 (H)
    
    val STATE_PATHS = mapOf(
        "RJ" to "M91,123 L134,121 L145,152 L121,192 L78,190 L67,154 Z", // Rajasthan
        "MP" to "M136,183 L185,178 L212,212 L198,245 L145,251 L124,220 Z", // Madhya Pradesh
        "UP" to "M151,122 L212,134 L234,178 L213,205 L165,185 L145,154 Z", // Uttar Pradesh
        "GJ" to "M32,192 L76,192 L88,220 L76,251 L32,251 L20,220 Z", // Gujarat
        "MH" to "M81,255 L142,255 L165,294 L142,333 L81,333 L58,294 Z", // Maharashtra
        "PB" to "M112,65 L142,65 L151,89 L142,114 L112,114 L103,89 Z", // Punjab
        "HR" to "M145,89 L165,89 L174,114 L165,138 L145,138 L136,114 Z", // Haryana
        "KA" to "M85,340 L121,340 L134,380 L121,421 L85,421 L72,380 Z", // Karnataka
        "AP" to "M145,314 L185,314 L205,354 L185,395 L145,395 L125,354 Z", // Andhra Pradesh
        "TN" to "M124,425 L165,425 L178,460 L165,496 L124,496 L111,460 Z", // Tamil Nadu
        "WB" to "M265,192 L294,192 L306,234 L294,275 L265,275 L253,234 Z", // West Bengal
        "BR" to "M216,165 L265,165 L278,205 L265,246 L216,246 L203,205 Z", // Bihar
        "OD" to "M205,255 L251,255 L267,302 L251,350 L205,350 L189,302 Z", // Odisha
        "AS" to "M314,165 L365,165 L382,205 L365,246 L314,246 L297,205 Z"  // Assam
    )
    
    // Bounding Box / Viewport Info
    val VIEWPORT_WIDTH = 400f
    val VIEWPORT_HEIGHT = 500f
}
