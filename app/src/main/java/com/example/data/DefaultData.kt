package com.example.data

import com.example.model.*

object DefaultData {

    val CATEGORIES = listOf(
        CategoryInfo("milk", "الألبان", "https://images.unsplash.com/photo-1550583724-b2692b85b150?w=500&auto=format&fit=crop"),
        CategoryInfo("cheese", "الأجبان", "https://images.unsplash.com/photo-1486297678162-eb2a19b0a32d?w=500&auto=format&fit=crop"),
        CategoryInfo("yogurt", "الزبادي", "https://images.unsplash.com/photo-1571212515416-fef01fc43637?w=500&auto=format&fit=crop"),
        CategoryInfo("cream", "الكريمة والقشطة", "https://images.unsplash.com/photo-1528751014936-863e6e7a319c?w=500&auto=format&fit=crop"),
        CategoryInfo("drinks", "المشروبات", "https://images.unsplash.com/photo-1621506289937-a8e4df240d0b?w=500&auto=format&fit=crop"),
        CategoryInfo("market", "ماركت وبقالة", "https://images.unsplash.com/photo-1578916171728-46686eac8d58?w=500&auto=format&fit=crop"),
        CategoryInfo("frozen", "المجمدات", "https://images.unsplash.com/photo-1585325701165-351af916e581?w=500&auto=format&fit=crop"),
        CategoryInfo("butter", "الزبدة والسنن", "https://images.unsplash.com/photo-1589985270826-4b7bb135bc9d?w=500&auto=format&fit=crop")
    )

    val PRODUCTS = listOf(
        Product(
            id = 1,
            name = "حليب بقر طازج نقي 100%",
            catKey = "milk",
            catName = "الألبان",
            desc = "حليب طبيعي طازج مبستر بدون أي ألوان أو مواد حافظة، غني بالكالسيوم والفيتامينات.",
            images = listOf(
                "https://images.unsplash.com/photo-1550583724-b2692b85b150?w=600&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1563636619-e9143da7973b?w=600&auto=format&fit=crop"
            ),
            weights = listOf("1 لتر", "2 لتر", "5 لتر"),
            flavors = listOf(
                Flavor("سادة طبيعي", "#E2E7F2"),
                Flavor("كامل الدسم", "#0E3A72")
            ),
            basePrices = mapOf("1 لتر" to 35.0, "2 لتر" to 68.0, "5 لتر" to 160.0),
            discount = "خصم 10%",
            badgeText = "الأكثر مبيعاً",
            badgeColor = "#1A9B5C",
            featured = true,
            ourProducts = true,
            selected = true,
            wholesaleTiers = listOf(WholesaleTier(5, 30.0), WholesaleTier(10, 28.0))
        ),
        Product(
            id = 2,
            name = "جبنة بيضاء بلدي ممتازة",
            catKey = "cheese",
            catName = "الأجبان",
            desc = "جبنة بيضاء طازجة مصنوعة من أنقى أنواع ألبان الدوار، طعم غني ومثالي للإفطار والعشاء.",
            images = listOf(
                "https://images.unsplash.com/photo-1486297678162-eb2a19b0a32d?w=600&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1552767059-ce182ead8c1b?w=600&auto=format&fit=crop"
            ),
            weights = listOf("250 جرام", "500 جرام", "1 كيلو"),
            flavors = listOf(
                Flavor("قليلة الملح", "#FFFFFF"),
                Flavor("مع حبة البركة", "#24364F"),
                Flavor("مع الفلفل الأخضر", "#1A9B5C")
            ),
            basePrices = mapOf("250 جرام" to 40.0, "500 جرام" to 75.0, "1 كيلو" to 140.0),
            extraPrice = mapOf("مع حبة البركة" to 5.0, "مع الفلفل الأخضر" to 5.0),
            badgeText = "طازج اليوم",
            badgeColor = "#00C2B8",
            featured = true,
            ourProducts = true,
            selected = true
        ),
        Product(
            id = 3,
            name = "زبادي بلدي طازج بالفخار",
            catKey = "yogurt",
            catName = "الزبادي",
            desc = "زبادي بلدي متخمر بالطريقة التقليدية في أواني الفخار، بقوام متماسك ووش قشطة طبيعي غني.",
            images = listOf(
                "https://images.unsplash.com/photo-1571212515416-fef01fc43637?w=600&auto=format&fit=crop"
            ),
            weights = listOf("عبوة صغيرة 150ج", "عبوة عائلية 500ج"),
            flavors = listOf(
                Flavor("سادة", "#FFFFFF"),
                Flavor("بالعسل الجبلي", "#C9972E"),
                Flavor("بالتوت الطازج", "#E63946")
            ),
            basePrices = mapOf("عبوة صغيرة 150ج" to 12.0, "عبوة عائلية 500ج" to 35.0),
            extraPrice = mapOf("بالعسل الجبلي" to 4.0, "بالتوت الطازج" to 5.0),
            badgeText = "مميز",
            badgeColor = "#C9972E",
            featured = true,
            ourProducts = true
        ),
        Product(
            id = 4,
            name = "قشطة بلدي طبيعية 100%",
            catKey = "cream",
            catName = "الكريمة والقشطة",
            desc = "قشطة طبيعية مستخرجة من وجه حليب الدوار الطازج، مثالية مع الحلويات والعسل والإفطار.",
            images = listOf(
                "https://images.unsplash.com/photo-1528751014936-863e6e7a319c?w=600&auto=format&fit=crop"
            ),
            weights = listOf("250 جرام", "500 جرام"),
            flavors = listOf(Flavor("طبيعي", "#FFF3E0")),
            basePrices = mapOf("250 جرام" to 60.0, "500 جرام" to 115.0),
            discount = "عرض خاص",
            badgeText = "عرض السلة",
            badgeColor = "#E63946",
            featured = false,
            ourProducts = true,
            selected = true
        ),
        Product(
            id = 5,
            name = "عصير مانجو طبيعي مع قطع المانجو",
            catKey = "drinks",
            catName = "المشروبات",
            desc = "عصير طازج معصور يومياً من ثمار المانجو الفاخرة بدون سكر مضاف أو ألوان صناعية.",
            images = listOf(
                "https://images.unsplash.com/photo-1621506289937-a8e4df240d0b?w=600&auto=format&fit=crop"
            ),
            weights = listOf("500 مل", "1 لتر"),
            flavors = listOf(
                Flavor("مانجو فص", "#C9972E"),
                Flavor("مانجو مع كوكتيل فواكه", "#E63946")
            ),
            basePrices = mapOf("500 مل" to 25.0, "1 لتر" to 45.0),
            badgeText = "منعش",
            badgeColor = "#00C2B8",
            featured = true,
            ourProducts = false,
            selected = true
        ),
        Product(
            id = 6,
            name = "زبدة بلدي صفراء ممتازة",
            catKey = "butter",
            catName = "الزبدة والسنن",
            desc = "زبدة طبيعية نقية خالية من الشحوم المهدرجة، تضفي نكهة أصلية لا تقاوم لطهيك ومخبوزاتك.",
            images = listOf(
                "https://images.unsplash.com/photo-1589985270826-4b7bb135bc9d?w=600&auto=format&fit=crop"
            ),
            weights = listOf("500 جرام", "1 كيلو"),
            flavors = listOf(
                Flavor("زبدة بقرية", "#F4E3BB"),
                Flavor("زبدة جاموسية بيضاء", "#FFFFFF")
            ),
            basePrices = mapOf("500 جرام" to 120.0, "1 كيلو" to 230.0),
            badgeText = "فاخر",
            badgeColor = "#C9972E",
            featured = true,
            ourProducts = true,
            selected = true
        ),
        Product(
            id = 7,
            name = "عسل نحل سدر جبلي فاخر",
            catKey = "market",
            catName = "ماركت وبقالة",
            desc = "عسل طبيعي خالص خالي من الإضافات ومفحوص معملياً، مفيد للمناعة والطاقة اليومية.",
            images = listOf(
                "https://images.unsplash.com/photo-1587049352847-81a56d773cae?w=600&auto=format&fit=crop"
            ),
            weights = listOf("500 جرام", "1 كيلو"),
            flavors = listOf(Flavor("سدر جبلي", "#C9972E")),
            basePrices = mapOf("500 جرام" to 150.0, "1 كيلو" to 280.0),
            discount = "خصm 15%",
            badgeText = "عضوي",
            badgeColor = "#1A9B5C",
            featured = true,
            ourProducts = false
        ),
        Product(
            id = 8,
            name = "برجر لحم بلدي طازج مجمد",
            catKey = "frozen",
            catName = "المجمدات",
            desc = "شرائح برجر مصنوعة من أنقى أجزاء اللحم البلدي مع بهارات الدوار الخاصة جاهزة للشواء والتحمير.",
            images = listOf(
                "https://images.unsplash.com/photo-1585325701165-351af916e581?w=600&auto=format&fit=crop"
            ),
            weights = listOf("8 قطع (500ج)", "16 قطعة (1ك)"),
            flavors = listOf(
                Flavor("عادي متبل", "#0E3A72"),
                Flavor("حار بالسبايسي", "#E63946")
            ),
            basePrices = mapOf("8 قطع (500ج)" to 95.0, "16 قطعة (1ك)" to 180.0),
            badgeText = "سريع التحضير",
            badgeColor = "#2F6FD6",
            featured = false,
            ourProducts = false,
            selected = true
        )
    )

    val PROMO_CODES = mapOf(
        "WELCOME10" to PromoCode("WELCOME10", "percent", 10.0),
        "DAWAAR20" to PromoCode("DAWAAR20", "fixed", 20.0)
    )

    val DEFAULT_NOTIFICATIONS = listOf(
        StoreNotification(
            id = "n_1",
            title = "أهلاً بك في تطبيق البان الدوار 🥛",
            message = "استمتع بخصم 10% على أول طلب باستخدام كود الخصم WELCOME10 عند إتمام الشراء.",
            type = "offer",
            isRead = false,
            createdAtMillis = System.currentTimeMillis() - 3600000,
            linkType = "category",
            linkTargetId = "milk"
        ),
        StoreNotification(
            id = "n_2",
            title = "وصول منتجات طازجة اليوم 🧀",
            message = "تم توفير دفعة جديدة من القشطة البلدي والجبنة البيضاء الممتازة طازجة اليوم.",
            type = "info",
            isRead = false,
            createdAtMillis = System.currentTimeMillis() - 86400000,
            linkType = "category",
            linkTargetId = "cheese"
        )
    )
}
