const API = '/api';

// Comprehensive Internet Hotel Image Datasets & Metadata for each Suite
const ROOM_DATASETS = {
  "101": {
    "name": "SALA Samui Choengmon Beach Resort · Garden Pavilion Retreat",
    "hotelName": "SALA Samui Choengmon Beach Resort",
    "suiteName": "Garden Pavilion Retreat",
    "location": "Choengmon Beach, Koh Samui",
    "badge": "TROPICAL SANCTUARY",
    "rating": "9.3",
    "scoreText": "Wonderful",
    "reviews": 2820,
    "sqft": "340 sq ft",
    "floor": "Floor 1",
    "bed": "Simmons Plush Queen",
    "view": "Courtyard & Zen Garden",
    "comment": "The breakfast is excellent, the pools are really nice, the beach is beautiful, the staff attentive, the gym well equipped.",
    "amenities": [
      "☕ Nespresso Bar",
      "📶 1Gbps Fiber Wi-Fi",
      "🚿 Rainfall Shower",
      "🍳 Artisan Breakfast Included",
      "❄ Dual Climate Control"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1595526114035-0d45ed16cfbf?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1512918728675-ed5a9ecdebfd?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1598928506311-c55ded91a20c?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "102": {
    "name": "Krabi La Playa Resort · Superior Emerald Double",
    "hotelName": "Krabi La Playa Resort",
    "suiteName": "Superior Emerald Double",
    "location": "Ao Nang Beach, Krabi",
    "badge": "EMERALD GARDEN",
    "rating": "8.2",
    "scoreText": "Very Good",
    "reviews": 141,
    "sqft": "420 sq ft",
    "floor": "Floor 1",
    "bed": "1 double bed",
    "view": "Serene Water Fountain & Pool",
    "comment": "Convenient location near the beach, serene pool view with lush palm surroundings.",
    "amenities": [
      "☕ Nespresso Bar",
      "📶 High-Speed Wi-Fi",
      "🛁 Marble Soak Tub",
      "📺 55\" 4K OLED TV",
      "🍷 Curated Minibar"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1590490360182-c33d57733427?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1578683010236-d716f9a3f461?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "103": {
    "name": "The Leaf Oceanside · Heritage Twin Cottage",
    "hotelName": "The Leaf Oceanside",
    "suiteName": "Heritage Twin Cottage",
    "location": "Nang Thong Beach, Khao Lak",
    "badge": "OCEANSIDE COTTAGE",
    "rating": "8.6",
    "scoreText": "Excellent",
    "reviews": 372,
    "sqft": "460 sq ft",
    "floor": "Floor 1",
    "bed": "Dual Bespoke Beds",
    "view": "Private Sunlit Patio & Garden",
    "comment": "Peaceful atmosphere nestled under coconut trees with warm ocean breezes and lovely garden.",
    "amenities": [
      "🌿 Private Sun Patio",
      "☕ Espresso Station",
      "📶 1Gbps Wi-Fi",
      "🚿 Walk-in Rain Shower",
      "🧴 Molton Brown Toiletries"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1566665797739-1674de7a421a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1591088398332-8a7791972843?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1512918728675-ed5a9ecdebfd?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "104": {
    "name": "Melia Koh Samui · Authentic Thai \"Boat Suite\"",
    "hotelName": "Melia Koh Samui",
    "suiteName": "Authentic Thai \"Boat Suite\"",
    "location": "Choeng Mon, Koh Samui",
    "badge": "AUTHENTIC BOAT SUITE",
    "rating": "9.2",
    "scoreText": "Wonderful",
    "reviews": 884,
    "sqft": "520 sq ft",
    "floor": "Ground Terrace",
    "bed": "1 King Bed",
    "view": "Lagoon Pool Access",
    "comment": "Our room \"Boat Suite\" was so spectacular with unique design transformed the old authentic thai boat!",
    "amenities": [
      "🏊 Direct Pool Terrace",
      "🍸 In-Suite Bar",
      "🛁 Double Vanity Marble Bath",
      "☕ Nespresso Vertuo",
      "🔊 Bose Soundbar"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1571896349842-33c89424de2d?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1618773928121-c32242e63f39?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "105": {
    "name": "Bandara Suites Silom · Botanical Studio King",
    "hotelName": "Bandara Suites Silom",
    "suiteName": "Botanical Studio King",
    "location": "Bang Rak, Bangkok",
    "badge": "BOTANICAL STUDIO",
    "rating": "8.3",
    "scoreText": "Very Good",
    "reviews": 1045,
    "sqft": "480 sq ft",
    "floor": "Floor 1",
    "bed": "1 Double Bed",
    "view": "City Garden Panorama",
    "comment": "Spacious studio with great city skyline views and tranquil Japanese style soaking tub.",
    "amenities": [
      "☕ Espresso Bar",
      "📶 1Gbps Fiber Wi-Fi",
      "🛁 Soaking Tub",
      "❄ Climate Control",
      "🍳 Hot Breakfast Buffet"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1595526114035-0d45ed16cfbf?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "106": {
    "name": "Napasai, A Belmond Hotel · Seaside Casita Room",
    "hotelName": "Napasai, A Belmond Hotel",
    "suiteName": "Seaside Casita Room",
    "location": "Mae Nam Beach, Koh Samui",
    "badge": "BELMOND SEASIDE CASITA",
    "rating": "9.4",
    "scoreText": "Wonderful",
    "reviews": 1191,
    "sqft": "510 sq ft",
    "floor": "Floor 1",
    "bed": "1 King Bed",
    "view": "Coconut Grove & Beachfront",
    "comment": "We had perfect view at the beach, private and peaceful always clean thank you to everyone!",
    "amenities": [
      "🏖 Direct Beach Path",
      "☕ Nespresso Station",
      "🚿 Rain Shower",
      "🧴 Luxury Spa Toiletries",
      "📶 High-Speed Wi-Fi"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1566665797739-1674de7a421a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "107": {
    "name": "Hotel Verdigris · Heritage Twin Salon",
    "hotelName": "Hotel Verdigris",
    "suiteName": "Heritage Twin Salon",
    "location": "Old Town, Phuket",
    "badge": "HERITAGE VINTAGE TWIN",
    "rating": "9.4",
    "scoreText": "Wonderful",
    "reviews": 60,
    "sqft": "440 sq ft",
    "floor": "Floor 1",
    "bed": "2 Twin Beds",
    "view": "Historic Courtyard & Fountain",
    "comment": "Exceptional design and vintage charm, curated cocktails and quiet courtyard.",
    "amenities": [
      "🍸 Artisanal Mini-Bar",
      "☕ Pour-Over Coffee",
      "📶 Fast Fiber Wi-Fi",
      "🚿 Marble Rain Shower",
      "📚 Curated Library"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1586023492125-27b2c045efd7?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1590490360182-c33d57733427?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1512918728675-ed5a9ecdebfd?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "108": {
    "name": "Haad Salad Resort · Lagoon Beachfront Queen",
    "hotelName": "Haad Salad Resort",
    "suiteName": "Lagoon Beachfront Queen",
    "location": "Salad Beach, Koh Phangan",
    "badge": "LAGOON BUNGALOW",
    "rating": "8.6",
    "scoreText": "Excellent",
    "reviews": 217,
    "sqft": "430 sq ft",
    "floor": "Floor 1",
    "bed": "1 Queen Bed",
    "view": "Turquoise Bay & White Sand",
    "comment": "Gentle shallow turquoise water, footsteps from the sand, very relaxing ambiance.",
    "amenities": [
      "🏖 Beachfront Deck",
      "☕ Coffee & Tea Bar",
      "📶 Free Wi-Fi",
      "🚿 Outdoor Tropical Shower",
      "🍹 Beach Club Discount"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1561501900-3701fa6a0864?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1595526114035-0d45ed16cfbf?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "109": {
    "name": "KC Beach Club · Chaweng Breeze Double",
    "hotelName": "KC Beach Club",
    "suiteName": "Chaweng Breeze Double",
    "location": "Chaweng Beach, Koh Samui",
    "badge": "BEACH CLUB CHIC",
    "rating": "7.1",
    "scoreText": "Good",
    "reviews": 193,
    "sqft": "450 sq ft",
    "floor": "Floor 1",
    "bed": "1 Queen Bed",
    "view": "Beach Club Pool & Palms",
    "comment": "Lively atmosphere, right in front of the ocean with beach parties and friendly staff.",
    "amenities": [
      "🏊 Pool Deck Access",
      "🍹 Sunset Cocktail Pass",
      "📶 High-Speed Wi-Fi",
      "🚿 Rain Shower",
      "❄ In-Room Climate"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1571003123894-1f0594d2b5d9?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1590490360182-c33d57733427?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1618773928121-c32242e63f39?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "110": {
    "name": "Art Mai Gallery Hotel · Premier Artist Studio",
    "hotelName": "Art Mai Gallery Hotel",
    "suiteName": "Premier Artist Studio",
    "location": "Nimman, Chiang Mai",
    "badge": "MODERNIST ART STUDIO",
    "rating": "8.3",
    "scoreText": "Very Good",
    "reviews": 357,
    "sqft": "470 sq ft",
    "floor": "Floor 1",
    "bed": "1 Double Bed",
    "view": "Nimman Art Street & Hills",
    "comment": "Unique artistic interior design, right in the heart of hip coffee and gallery district.",
    "amenities": [
      "🎨 Curated Art Collection",
      "☕ Drip Coffee Kit",
      "📶 1Gbps Fiber",
      "🚿 Deep Soak Tub",
      "🧴 Organic Bath Essentials"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1513694203232-719a280e022f?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1566665797739-1674de7a421a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1595526114035-0d45ed16cfbf?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "201": {
    "name": "Buri Sriping Riverside Resort · Riverside Colonial Deluxe",
    "hotelName": "Buri Sriping Riverside Resort",
    "suiteName": "Riverside Colonial Deluxe",
    "location": "Wat Ket, Chiang Mai",
    "badge": "RIVERSIDE COLONIAL",
    "rating": "9.1",
    "scoreText": "Wonderful",
    "reviews": 88,
    "sqft": "580 sq ft",
    "floor": "Floor 2",
    "bed": "1 King Bed",
    "view": "Panoramic Ping River & Mountain",
    "comment": "Pros Hotel is gorgeous and the river flowing through the middle is a nice touch We loved our room, a huge swim pool!",
    "amenities": [
      "🌆 Floor-to-Ceiling Windows",
      "🛁 Deep Soaking Tub",
      "☕ Espresso & Tea Bar",
      "👔 Valet Trouser Press",
      "📶 1Gbps Fiber Wi-Fi"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1618773928121-c32242e63f39?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1507652313519-d4e9174996dd?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "202": {
    "name": "SALA Samui Chaweng Beach · Oceanfront Balcony Double",
    "hotelName": "SALA Samui Chaweng Beach",
    "suiteName": "Oceanfront Balcony Double",
    "location": "Chaweng Beach, Koh Samui",
    "badge": "OCEANFRONT BALCONY",
    "rating": "8.8",
    "scoreText": "Excellent",
    "reviews": 968,
    "sqft": "510 sq ft",
    "floor": "Floor 2",
    "bed": "1 King Bed",
    "view": "Ocean Sunset & Waterfront",
    "comment": "If you prefer private room with nice view go with the Oceanfront Balcony, moon pool was sublime.",
    "amenities": [
      "🌅 Teak Sun Lounger Balcony",
      "🍷 Wine Chiller",
      "🛁 Marble Rain Shower",
      "☕ Nespresso Machine",
      "📶 High-Speed Wi-Fi"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1591088398332-8a7791972843?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1611892440504-42a792e24d32?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "203": {
    "name": "Sheraton Samui Resort · Mediterranean Cove Studio",
    "hotelName": "Sheraton Samui Resort",
    "suiteName": "Mediterranean Cove Studio",
    "location": "Chaweng Noi Beach, Koh Samui",
    "badge": "COVE STUDIO DELUXE",
    "rating": "8.7",
    "scoreText": "Excellent",
    "reviews": 1006,
    "sqft": "680 sq ft",
    "floor": "Floor 2",
    "bed": "King Bed + Convertible Daybed",
    "view": "Chaweng Bay Coastline",
    "comment": "Me & my wife stayed there for 3 Nights and we really enjoyed every bit of our stay though our Room was smaller.",
    "amenities": [
      "🍳 Kitchenette & Microwave",
      "📺 Dual Smart TVs",
      "🛁 Bathtub & Shower",
      "👶 Family Amenities",
      "☕ Artisan Coffee Bar"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1578683010236-d716f9a3f461?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1590490360182-c33d57733427?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "204": {
    "name": "W Koh Samui · Jungle Oasis Pool Villa",
    "hotelName": "W Koh Samui",
    "suiteName": "Jungle Oasis Pool Villa",
    "location": "Mae Nam Beach, Koh Samui",
    "badge": "SIGNATURE POOL OASIS",
    "rating": "9.3",
    "scoreText": "Wonderful",
    "reviews": 1606,
    "sqft": "720 sq ft",
    "floor": "Floor 2 Wellness Wing",
    "bed": "1 King Bed",
    "view": "Botanical Garden & Zen Stream",
    "comment": "The room are very beautiful and comfortable, they have big pool with outdoor daybeds.",
    "amenities": [
      "🧖 Private In-Room Cedar Sauna",
      "🛁 Freestanding Whirlpool Bath",
      "🌿 Aromatherapy Diffuser",
      "☕ Organic Herbal Bar",
      "💆 Spa Priority Booking"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1616046229478-9901c5536a45?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1540555700478-4be289fbecef?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1618773928121-c32242e63f39?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "205": {
    "name": "Explorar Koh Samui · Tranquil Sea View Deluxe",
    "hotelName": "Explorar Koh Samui",
    "suiteName": "Tranquil Sea View Deluxe",
    "location": "Mae Nam, Koh Samui",
    "badge": "ADULTS-ONLY DELUXE",
    "rating": "9.1",
    "scoreText": "Wonderful",
    "reviews": 198,
    "sqft": "590 sq ft",
    "floor": "Floor 2",
    "bed": "1 King Bed",
    "view": "Gulf of Thailand Sea Panorama",
    "comment": "Facilities is perfect. Staff they are very friendly and gently with us. Aieng i love the way he show his coconut!",
    "amenities": [
      "🌊 Sunset Balcony",
      "☕ Espresso Station",
      "🛁 Deep Soaking Tub",
      "🍹 Beach Club Pass",
      "📶 High-Speed Wi-Fi"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1507038772120-7fff76f79d74?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1590490360182-c33d57733427?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1618773928121-c32242e63f39?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "206": {
    "name": "The Siamese Hotel · Executive Panorama Deluxe",
    "hotelName": "The Siamese Hotel",
    "suiteName": "Executive Panorama Deluxe",
    "location": "North Pattaya",
    "badge": "EXECUTIVE DELUXE",
    "rating": "8.7",
    "scoreText": "Excellent",
    "reviews": 394,
    "sqft": "560 sq ft",
    "floor": "Floor 2",
    "bed": "1 King Bed",
    "view": "City & Coastal Skyline",
    "comment": "Spacious layout, spotless rain shower, fantastic breakfast and polite reception staff.",
    "amenities": [
      "🏙 City Skyline Balcony",
      "☕ Nespresso Vertuo",
      "🛁 Rainfall Shower",
      "👔 Executive Trouser Press",
      "📶 1Gbps Fiber"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1578683010236-d716f9a3f461?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "207": {
    "name": "Assava Dive Resort · Coral Reef Balcony Deluxe",
    "hotelName": "Assava Dive Resort",
    "suiteName": "Coral Reef Balcony Deluxe",
    "location": "Chalok Baan Kao, Koh Tao",
    "badge": "CORAL REEF DELUXE",
    "rating": "8.5",
    "scoreText": "Very Good",
    "reviews": 278,
    "sqft": "530 sq ft",
    "floor": "Floor 2",
    "bed": "1 King Bed",
    "view": "Chalok Bay Coral Reef",
    "comment": "Stunning sunsets over the bay, right on the water, ideal diving access.",
    "amenities": [
      "🤿 Snorkeling Gear Included",
      "🌅 Sunset Teak Balcony",
      "☕ Espresso Station",
      "🛁 Soaking Tub",
      "📶 Fast Wi-Fi"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1594563703937-fdc640497dcd?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1566665797739-1674de7a421a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1591088398332-8a7791972843?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "208": {
    "name": "Maven Stylish Hotel · Chic Urban Deluxe",
    "hotelName": "Maven Stylish Hotel",
    "suiteName": "Chic Urban Deluxe",
    "location": "Hua Hin",
    "badge": "CHIC BOUTIQUE DELUXE",
    "rating": "8.6",
    "scoreText": "Excellent",
    "reviews": 142,
    "sqft": "550 sq ft",
    "floor": "Floor 2",
    "bed": "2 Twin Beds",
    "view": "Hua Hin Coast & City Lights",
    "comment": "Top notch bedding, designer bathrooms, rooftop infinity pool with great cocktails.",
    "amenities": [
      "🏊 Rooftop Pool Access",
      "🍸 Cocktail Welcome",
      "🛁 Designer Bath",
      "☕ Nespresso Bar",
      "📶 1Gbps Wi-Fi"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1568495248636-6432b97bd949?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1618773928121-c32242e63f39?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "209": {
    "name": "Casa De Mar · Frangipani Garden Deluxe",
    "hotelName": "Casa De Mar",
    "suiteName": "Frangipani Garden Deluxe",
    "location": "Chaweng Beach, Koh Samui",
    "badge": "SEASIDE HIDEAWAY",
    "rating": "8.4",
    "scoreText": "Very Good",
    "reviews": 781,
    "sqft": "600 sq ft",
    "floor": "Floor 2",
    "bed": "1 King Bed",
    "view": "Frangipani Garden & Sea",
    "comment": "Direct beach access, peaceful surroundings, private sun patio surrounded by flowering frangipani.",
    "amenities": [
      "🌿 Private Terrace",
      "☕ Nespresso Station",
      "🛁 Freestanding Bathtub",
      "🏖 Beach Towels & Bag",
      "📶 High-Speed Wi-Fi"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1582719508461-905c673771fd?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1590490360182-c33d57733427?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "210": {
    "name": "Tharaburi Resort · River Kwai Botanical Deluxe",
    "hotelName": "Tharaburi Resort",
    "suiteName": "River Kwai Botanical Deluxe",
    "location": "River Kwai, Kanchanaburi",
    "badge": "BOTANICAL RIVER LODGE",
    "rating": "8.4",
    "scoreText": "Very Good",
    "reviews": 163,
    "sqft": "570 sq ft",
    "floor": "Floor 2",
    "bed": "1 King Bed",
    "view": "River Kwai & Mountain Peak",
    "comment": "Lush botanical setting, peaceful river breezes, and very friendly team.",
    "amenities": [
      "🌿 Riverfront Balcony",
      "☕ Artisan Tea Bar",
      "🚿 Rain Shower",
      "🛶 River Excursions",
      "📶 Free Wi-Fi"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1566665797739-1674de7a421a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1618773928121-c32242e63f39?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "301": {
    "name": "Phulay Bay, A Ritz-Carlton Reserve · Reserve Master Pavilion",
    "hotelName": "Phulay Bay, A Ritz-Carlton Reserve",
    "suiteName": "Reserve Master Pavilion",
    "location": "Tubkaek Beach, Krabi",
    "badge": "RITZ-CARLTON RESERVE",
    "rating": "9.6",
    "scoreText": "Wonderful",
    "reviews": 1210,
    "sqft": "980 sq ft",
    "floor": "Floor 3",
    "bed": "Master California King",
    "view": "Hong Islands & Andaman Horizon",
    "comment": "Hong Island, amazing view from the pool, good food, and amazing service from all the staffs with always big smile!",
    "amenities": [
      "🍸 Formal Salon & Bar",
      "🍽 6-Seat Dining Table",
      "🤵 Dedicated Butler Contact",
      "🛁 Jacuzzi Spa Tub",
      "👔 Walk-In Dressing Room"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1507652313519-d4e9174996dd?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "302": {
    "name": "JW Marriott Khao Lak Resort · Lagoon Pool Access Suite",
    "hotelName": "JW Marriott Khao Lak Resort",
    "suiteName": "Lagoon Pool Access Suite",
    "location": "Khuk Khak Beach, Khao Lak",
    "badge": "LAGOON POOL SUITE",
    "rating": "9.4",
    "scoreText": "Wonderful",
    "reviews": 4878,
    "sqft": "1120 sq ft",
    "floor": "Floor 3 Corner",
    "bed": "Opulent King Bed",
    "view": "Lagoon Pool & Sunset Beach",
    "comment": "Grateful for the staff for putting together the wonderful welcome amenities.",
    "amenities": [
      "💼 Executive Conference Salon",
      "🥂 Champagne Welcome Service",
      "🛁 Calacatta Marble Bath",
      "🚗 Airport Maybach Transfer",
      "📶 Gigabit Fiber"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1618773928121-c32242e63f39?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "303": {
    "name": "Pimalai Resort & Spa · Hillside Ocean Reserve Villa",
    "hotelName": "Pimalai Resort & Spa",
    "suiteName": "Hillside Ocean Reserve Villa",
    "location": "Ba Kan Tiang Beach, Koh Lanta",
    "badge": "HILLSIDE OCEAN RESERVE",
    "rating": "9.5",
    "scoreText": "Exceptional",
    "reviews": 3287,
    "sqft": "1250 sq ft",
    "floor": "Floor 3",
    "bed": "1 King Bed",
    "view": "Panoramic Bay & Rainforest",
    "comment": "It has everything. Perched in the rainforest overlooking crystal clear Andaman Sea.",
    "amenities": [
      "🏊 Private Plunge Pool",
      "🍾 Champagne On Arrival",
      "🛁 Outdoor Stone Bath",
      "🤵 Private Concierge",
      "🛥 Speedboat Transfers"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1571003123894-1f0594d2b5d9?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1507652313519-d4e9174996dd?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "304": {
    "name": "Sofitel Krabi Phokeethra · Colonial Opera Suite",
    "hotelName": "Sofitel Krabi Phokeethra",
    "suiteName": "Colonial Opera Suite",
    "location": "Klong Muang Beach, Krabi",
    "badge": "COLONIAL OPERA SUITE",
    "rating": "9.1",
    "scoreText": "Wonderful",
    "reviews": 3736,
    "sqft": "1180 sq ft",
    "floor": "Floor 3",
    "bed": "1 King Bed + Salon",
    "view": "Lagoon Pool & Andaman Sea",
    "comment": "One of the greatest moments of our lives! Exceptional golf grounds, enormous lagoon pool.",
    "amenities": [
      "🏌 Golf Course Access",
      "🛁 Marble Jacuzzi",
      "☕ Nespresso Vertuo",
      "🤵 24/7 Butler Service",
      "🍾 Moët & Chandon Mini-Bar"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1507652313519-d4e9174996dd?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "305": {
    "name": "Anantara Riverside Bangkok Resort · Chao Phraya Premier Suite",
    "hotelName": "Anantara Riverside Bangkok Resort",
    "suiteName": "Chao Phraya Premier Suite",
    "location": "Chao Phraya River, Bangkok",
    "badge": "CHAO PHRAYA RIVER SUITE",
    "rating": "9.3",
    "scoreText": "Wonderful",
    "reviews": 9835,
    "sqft": "1050 sq ft",
    "floor": "Floor 3",
    "bed": "1 King Bed",
    "view": "Chao Phraya River & Skyline",
    "comment": "Anantara riverside is amazing, true oriental hotel, brilliant staff, everything at the hotel is just perfect!",
    "amenities": [
      "🛥 Private River Shuttle Boat",
      "🍸 Kasara Executive Lounge Access",
      "🛁 Deep Soaking Tub",
      "☕ Espresso Station",
      "👔 Trouser Press"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1590381105924-c72589b9ef3f?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "306": {
    "name": "The Ritz-Carlton, Koh Samui · Exclusive Cove Terrace Suite",
    "hotelName": "The Ritz-Carlton, Koh Samui",
    "suiteName": "Exclusive Cove Terrace Suite",
    "location": "Choeng Mon, Koh Samui",
    "badge": "COVE PANORAMA SUITE",
    "rating": "9.4",
    "scoreText": "Wonderful",
    "reviews": 772,
    "sqft": "1300 sq ft",
    "floor": "Floor 3",
    "bed": "1 King Bed",
    "view": "Private Cove & Gulf of Thailand",
    "comment": "With one of the most comfortable mattresses I've ever slept on!; to the scrumptious breakfast buffet spread.",
    "amenities": [
      "🏊 Private Plunge Pool",
      "🤿 Swim Reef Access",
      "🛁 Asprey Purple Water Amenities",
      "🤵 Dedicated Butler",
      "🍾 Welcome Champagne"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1507652313519-d4e9174996dd?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "307": {
    "name": "Amari Koh Samui · Grand Beachfront Horizon Suite",
    "hotelName": "Amari Koh Samui",
    "suiteName": "Grand Beachfront Horizon Suite",
    "location": "Chaweng Beach, Koh Samui",
    "badge": "BEACHFRONT HORIZON",
    "rating": "9.2",
    "scoreText": "Wonderful",
    "reviews": 9771,
    "sqft": "1100 sq ft",
    "floor": "Floor 3",
    "bed": "1 King Bed",
    "view": "Chaweng Turquoise Shore",
    "comment": "It's such an amazing place! Step right off your deck into powdered sand.",
    "amenities": [
      "🏖 Direct Beachfront",
      "☕ Nespresso Vertuo",
      "🛁 Freestanding Whirlpool",
      "🍷 Wine Chiller",
      "📶 1Gbps Fiber"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1563911302283-d2bc129e7570?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "308": {
    "name": "Bo Phut Resort & Spa · Thai Heritage Garden Villa",
    "hotelName": "Bo Phut Resort & Spa",
    "suiteName": "Thai Heritage Garden Villa",
    "location": "Bophut, Koh Samui",
    "badge": "HERITAGE GARDEN VILLA",
    "rating": "9.3",
    "scoreText": "Wonderful",
    "reviews": 294,
    "sqft": "1200 sq ft",
    "floor": "Floor 3",
    "bed": "1 Double Bed",
    "view": "Lotus Ponds & Private Courtyard",
    "comment": "Traditional Thai architecture surrounded by lotus ponds and gentle water fountains.",
    "amenities": [
      "🌿 Lotus Courtyard Pavilion",
      "🛁 Outdoor Terrazzo Tub",
      "☕ Espresso Machine",
      "💆 Spa Priority Pass",
      "📶 Free Wi-Fi"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1512917774080-9991f1c4c750?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "309": {
    "name": "Twin Lotus Resort · Adults Garden Pavilion Suite",
    "hotelName": "Twin Lotus Resort",
    "suiteName": "Adults Garden Pavilion Suite",
    "location": "Klong Dao Beach, Koh Lanta",
    "badge": "ADULTS WELLNESS RETREAT",
    "rating": "8.9",
    "scoreText": "Excellent",
    "reviews": 348,
    "sqft": "1080 sq ft",
    "floor": "Floor 3",
    "bed": "1 King Bed",
    "view": "Tropical Forest & Ocean Sunset",
    "comment": "Serene, quiet, long stretching white beach, pristine open air spa bath.",
    "amenities": [
      "🧘 Yoga Deck Access",
      "🛁 Open-Air Spa Tub",
      "☕ Nespresso Station",
      "🧴 Botanical Toiletries",
      "📶 High-Speed Wi-Fi"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1580587771525-78b9dba3b914?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1507652313519-d4e9174996dd?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "310": {
    "name": "V20 Boutique Hotel · Modernist Jacuzzi Master Suite",
    "hotelName": "V20 Boutique Hotel",
    "suiteName": "Modernist Jacuzzi Master Suite",
    "location": "Chatuchak, Bangkok",
    "badge": "MODERNIST JACUZZI SUITE",
    "rating": "9.0",
    "scoreText": "Wonderful",
    "reviews": 596,
    "sqft": "1020 sq ft",
    "floor": "Floor 3",
    "bed": "1 King Bed",
    "view": "Chatuchak Skyline & Private Terrace",
    "comment": "Stunning interior design, private in-room whirlpool and attentive butler staff.",
    "amenities": [
      "🛁 In-Suite Whirlpool Jacuzzi",
      "🍸 Cocktail Lounge Access",
      "☕ Espresso Bar",
      "📺 75\" 4K Smart TV",
      "📶 1Gbps Fiber"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1613490493576-7fde63acd811?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "401": {
    "name": "Four Seasons Resort Koh Samui · Hillcrest Ocean Pool Residence",
    "hotelName": "Four Seasons Resort Koh Samui",
    "suiteName": "Hillcrest Ocean Pool Residence",
    "location": "Laem Yai Bay, Koh Samui",
    "badge": "FOUR SEASONS RESIDENCE",
    "rating": "9.8",
    "scoreText": "Exceptional",
    "reviews": 1573,
    "sqft": "1450 sq ft",
    "floor": "Penthouse Level 4",
    "bed": "Bespoke Silk-Lined King",
    "view": "Private Rooftop Skyline & Bay",
    "comment": "Recommend to anybody wanting to escape daily stresses of life. Staff could not do enough for you, always went the extra mile!",
    "amenities": [
      "🏊 Private Heated Rooftop Plunge Pool",
      "🔥 Open-Air Fire Pit Terrace",
      "🍾 Private Sommelier Cellar",
      "🤵 24/7 Personal Butler",
      "🏎 Valet Chauffeur Service"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1507652313519-d4e9174996dd?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1571896349842-33c89424de2d?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "402": {
    "name": "Samujana Luxury Villas · Presidential Clifftop Residence",
    "hotelName": "Samujana Luxury Villas",
    "suiteName": "Presidential Clifftop Residence",
    "location": "Plai Laem, Koh Samui",
    "badge": "PRESIDENTIAL RESIDENCE",
    "rating": "9.9",
    "scoreText": "Exceptional",
    "reviews": 207,
    "sqft": "2200 sq ft",
    "floor": "Top Floor Private Wing",
    "bed": "Dual Master King Bedroom Wings",
    "view": "360° Unobstructed Ocean Front",
    "comment": "Close to all sights and very safe. Our hosts and private chefs (Rada and Kai) are fantastic, tailored five-star dining.",
    "amenities": [
      "🛗 Direct Private Keycard Elevator",
      "👨‍🍳 In-Suite Private Chef Dining",
      "🤵 Two Dedicated 24/7 Butlers",
      "🛁 Two Master Spa Bathrooms",
      "🛥 Sunset Yacht Charter Included"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1590381105924-c72589b9ef3f?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1507652313519-d4e9174996dd?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "403": {
    "name": "Rawai VIP Villas · Private Pool Two-Bedroom Villa",
    "hotelName": "Rawai VIP Villas",
    "suiteName": "Private Pool Two-Bedroom Villa",
    "location": "Rawai Beach, Phuket",
    "badge": "PRIVATE POOL VILLA",
    "rating": "8.9",
    "scoreText": "Excellent",
    "reviews": 63,
    "sqft": "1800 sq ft",
    "floor": "Floor 4 Penthouse Wing",
    "bed": "2 Queen Beds",
    "view": "Rawai Coastal Vista & Pool",
    "comment": "Huge private pool, full gourmet kitchen, enclosed private compound for complete peace and security.",
    "amenities": [
      "🏊 10-Meter Private Pool",
      "🍳 Full Chef Kitchen",
      "🍸 In-Villa Barbecue Grill",
      "🚗 Private Carport",
      "📶 1Gbps Fiber"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1507652313519-d4e9174996dd?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "404": {
    "name": "Kimpton Kitalay Samui · Oceanfront Sunset Pool Villa",
    "hotelName": "Kimpton Kitalay Samui",
    "suiteName": "Oceanfront Sunset Pool Villa",
    "location": "Choeng Mon Beach, Koh Samui",
    "badge": "KIMPTON OCEAN VILLA",
    "rating": "9.5",
    "scoreText": "Wonderful",
    "reviews": 223,
    "sqft": "1600 sq ft",
    "floor": "Floor 4 Sky Wing",
    "bed": "1 King Bed",
    "view": "Oceanfront Sunset Horizon",
    "comment": "Kimpton the new resort at Samui! Incredible pet-friendly hospitality, beachfront fire pits.",
    "amenities": [
      "🏊 Infinity Edge Plunge Pool",
      "🔥 Beachfront Fire Pit Access",
      "🛁 Deep Soaking Terrazzo Tub",
      "☕ Espresso & Tea Bar",
      "🤵 24/7 Concierge"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1576013551627-0cc20b96c2a7?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "405": {
    "name": "Anantara Mai Khao Phuket Villas · Bill Bensley Design Lagoon Villa",
    "hotelName": "Anantara Mai Khao Phuket Villas",
    "suiteName": "Bill Bensley Design Lagoon Villa",
    "location": "Mai Khao Beach, Phuket",
    "badge": "BENSLEY LAGOON VILLA",
    "rating": "9.4",
    "scoreText": "Wonderful",
    "reviews": 2872,
    "sqft": "1750 sq ft",
    "floor": "Floor 4 Penthouse Wing",
    "bed": "1 King Bed",
    "view": "Tranquil Lagoon & Lily Pond",
    "comment": "Calm and relaxing atmosphere, nice beach area, sunken terrazzo tub inside private pool.",
    "amenities": [
      "🏊 Sunken Terrazzo Pool Bath",
      "🥂 Champagne Welcome",
      "🛁 Open-Air Rain Shower",
      "☕ Nespresso Vertuo",
      "📶 1Gbps Wi-Fi"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1507652313519-d4e9174996dd?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "406": {
    "name": "The Vijitt Resort Phuket · Andaman Sunrise Prime Villa",
    "hotelName": "The Vijitt Resort Phuket",
    "suiteName": "Andaman Sunrise Prime Villa",
    "location": "Friendship Beach, Phuket",
    "badge": "PRIME SEA VIEW VILLA",
    "rating": "9.1",
    "scoreText": "Wonderful",
    "reviews": 1733,
    "sqft": "1500 sq ft",
    "floor": "Floor 4",
    "bed": "1 King Bed",
    "view": "Chalong Bay & Coral Islands",
    "comment": "Genuine hospitality... airport transfer was arranged and on time, check-in was professional.",
    "amenities": [
      "🏊 Private Horizon Pool",
      "🚗 Airport Maybach Transfer",
      "🛁 Jacuzzi Bath",
      "☕ Artisan Coffee",
      "📶 High-Speed Fiber"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1594563703937-fdc640497dcd?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1571003123894-1f0594d2b5d9?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "407": {
    "name": "Santhiya Koh Yao Yai · Grand Carved Teak Pool Villa",
    "hotelName": "Santhiya Koh Yao Yai",
    "suiteName": "Grand Carved Teak Pool Villa",
    "location": "Koh Yao Yai, Phang Nga Bay",
    "badge": "ROYAL CARVED TEAK VILLA",
    "rating": "8.9",
    "scoreText": "Excellent",
    "reviews": 1083,
    "sqft": "1650 sq ft",
    "floor": "Floor 4 Sky Wing",
    "bed": "1 Queen Bed",
    "view": "Phang Nga Bay Limestone Karsts",
    "comment": "Handcrafted intricate teak wood carving, panoramic view of Phang Nga Bay, waterfall pool.",
    "amenities": [
      "🏊 Waterfall Edge Pool",
      "🛁 Handcrafted Teak Tub",
      "🛥 Speedboat Transfers",
      "☕ Nespresso Station",
      "📶 Fast Wi-Fi"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1512917774080-9991f1c4c750?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "408": {
    "name": "Kupu Kupu Phangan Beach Villas · Sunset Ocean Pool Villa",
    "hotelName": "Kupu Kupu Phangan Beach Villas",
    "suiteName": "Sunset Ocean Pool Villa",
    "location": "Nai Wok Beach, Koh Phangan",
    "badge": "L'OCCITANE SPA VILLA",
    "rating": "9.1",
    "scoreText": "Wonderful",
    "reviews": 1627,
    "sqft": "1400 sq ft",
    "floor": "Floor 4",
    "bed": "1 King Bed",
    "view": "Sunset Gulf of Thailand Horizon",
    "comment": "The view and the food were amazing and the pool villa was very private.",
    "amenities": [
      "🧴 L'Occitane Bath Line",
      "🏊 Private Infinity Pool",
      "🌅 Unobstructed Sunset Deck",
      "☕ Espresso Machine",
      "📶 1Gbps Fiber"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1571896349842-33c89424de2d?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1507652313519-d4e9174996dd?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "409": {
    "name": "Nikki Beach Resort & Spa · White Glamour Beach Penthouse",
    "hotelName": "Nikki Beach Resort & Spa",
    "suiteName": "White Glamour Beach Penthouse",
    "location": "Lipa Noi, Koh Samui",
    "badge": "CELEBRITY PENTHOUSE",
    "rating": "8.8",
    "scoreText": "Excellent",
    "reviews": 780,
    "sqft": "1550 sq ft",
    "floor": "Penthouse Floor 4",
    "bed": "1 King Bed",
    "view": "Lipa Noi White Sand Sunset",
    "comment": "Pool \"the only one in Koh Samui\", lively DJ sunset sessions, chic white cabanas.",
    "amenities": [
      "🥂 VIP Beach Club Cabana Pass",
      "🛁 Circular Soaking Tub",
      "🔊 Bang & Olufsen Sound",
      "☕ Nespresso Bar",
      "🤵 Private Valet"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1507652313519-d4e9174996dd?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=1200&q=85"
    ]
  },
  "410": {
    "name": "Koh Tao Cabana Resort · Canopy Clifftop Treehouse Villa",
    "hotelName": "Koh Tao Cabana Resort",
    "suiteName": "Canopy Clifftop Treehouse Villa",
    "location": "Sairee Beach, Koh Tao",
    "badge": "CANOPY TREEHOUSE VILLA",
    "rating": "9.1",
    "scoreText": "Wonderful",
    "reviews": 244,
    "sqft": "1350 sq ft",
    "floor": "Floor 4 Canopy Wing",
    "bed": "1 King Bed",
    "view": "Sairee Bay Panoramic Ocean",
    "comment": "Perched high in the coastal canopy with private wooden observation deck and outdoor garden shower.",
    "amenities": [
      "🌿 Observation Sky Deck",
      "🛁 Outdoor Clifftop Bath",
      "☕ Espresso Machine",
      "🤿 Snorkeling Gear",
      "📶 High-Speed Wi-Fi"
    ],
    "photos": [
      "https://images.unsplash.com/photo-1580587771525-78b9dba3b914?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=85",
      "https://images.unsplash.com/photo-1571003123894-1f0594d2b5d9?auto=format&fit=crop&w=1200&q=85"
    ]
  }
};

// Fallback generator for custom rooms added via Admin
function getRoomDataset(room) {
  if (ROOM_DATASETS[room.roomNumber]) {
    return ROOM_DATASETS[room.roomNumber];
  }
  const defaultsByType = {
    SINGLE: {
      badge: 'BOUTIQUE RETREAT',
      rating: '4.88',
      reviews: 45,
      sqft: '320 sq ft',
      floor: 'Level 1',
      bed: 'Single Plush Bed',
      view: 'Garden Courtyard',
      amenities: ['☕ Nespresso Station', '📶 1Gbps Wi-Fi', '🚿 Rain Shower', '🍳 Breakfast Included'],
      photos: [
        'https://images.unsplash.com/photo-1595526114035-0d45ed16cfbf?auto=format&fit=crop&w=1000&q=80',
        'https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1000&q=80'
      ]
    },
    DOUBLE: {
      badge: 'SUPERIOR RETREAT',
      rating: '4.91',
      reviews: 78,
      sqft: '440 sq ft',
      floor: 'Level 2',
      bed: 'Queen Bed',
      view: 'Waterfront Ocean View',
      amenities: ['☕ Nespresso Bar', '📶 High-Speed Wi-Fi', '🛁 Soaking Tub', '📺 55" 4K TV'],
      photos: [
        'https://images.unsplash.com/photo-1590490360182-c33d57733427?auto=format&fit=crop&w=1000&q=80',
        'https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1000&q=80'
      ]
    },
    DELUXE: {
      badge: 'EXECUTIVE DELUXE',
      rating: '4.95',
      reviews: 104,
      sqft: '560 sq ft',
      floor: 'Level 3',
      bed: 'King Bed',
      view: 'Panoramic Bay Horizon',
      amenities: ['☕ Nespresso Machine', '🛁 Marble Soak Tub', '🌅 Private Balcony', '📶 1Gbps Fiber'],
      photos: [
        'https://images.unsplash.com/photo-1618773928121-c32242e63f39?auto=format&fit=crop&w=1000&q=80',
        'https://images.unsplash.com/photo-1507652313519-d4e9174996dd?auto=format&fit=crop&w=1000&q=80'
      ]
    },
    SUITE: {
      badge: 'SIGNATURE SUITE',
      rating: '4.99',
      reviews: 130,
      sqft: '890 sq ft',
      floor: 'Level 4',
      bed: 'Master California King',
      view: 'Panoramic Skyline & Ocean',
      amenities: ['🤵 Butler Service', '🍸 Living Salon & Bar', '🛁 Jacuzzi Spa', '🏊 Pool Access'],
      photos: [
        'https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1000&q=80',
        'https://images.unsplash.com/photo-1507652313519-d4e9174996dd?auto=format&fit=crop&w=1000&q=80'
      ]
    }
  };
  return defaultsByType[room.type] || defaultsByType.DOUBLE;
}

let roomsCache = [];
let displayedRooms = [];
let reservationsCache = [];
let selectedRoom = null;
let availabilitySearch = null;
let currentCategory = 'ALL';
let currentSort = 'RECOMMENDED';
let toastTimer;
let currentUser = null; // Stored exclusively in JavaScript memory

const $ = id => document.getElementById(id);

const money = n => new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  maximumFractionDigits: 0
}).format(Number(n || 0));

const dateText = s => s ? new Date(s + 'T00:00:00').toLocaleDateString('en-IN', {
  day: 'numeric',
  month: 'short',
  year: 'numeric'
}) : '—';

const dateTimeText = s => s ? new Date(s).toLocaleString('en-IN', {
  day: 'numeric',
  month: 'short',
  year: 'numeric',
  hour: '2-digit',
  minute: '2-digit'
}) : '—';

function showToast(message) {
  const t = $('toast');
  t.textContent = message;
  t.classList.add('show');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => t.classList.remove('show'), 3600);
}

function escapeHtml(v) {
  return String(v ?? '').replace(/[&<>"']/g, c => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;'
  }[c]));
}

function pretty(s) {
  return String(s || '').toLowerCase().replace(/_/g, ' ').replace(/^./, c => c.toUpperCase());
}

// -------------------------------------------------------------
// Centralized API Helper with Session & Error Handling
// -------------------------------------------------------------
async function api(path, options = {}) {
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
  const response = await fetch(API + path, {
    credentials: 'same-origin',
    headers,
    ...options
  });

  if (response.status === 204) {
    return null;
  }

  let data = {};
  try {
    data = await response.json();
  } catch {}

  if (!response.ok) {
    if (response.status === 401 && currentUser) {
      currentUser = null;
      updateAuthUI(null);
      showToast('Your session has expired. Please sign in again.');
    }

    const safeMessage = data.message || data.error || (
      response.status === 403 ? 'You do not have permission to perform this action.' :
      response.status === 404 ? 'The requested resource was not found.' :
      response.status === 409 ? 'A reservation date conflict occurred. Please select alternate dates.' :
      `Request failed (${response.status})`
    );

    throw new Error(safeMessage);
  }

  return data;
}

// -------------------------------------------------------------
// Authentication & Role-Aware Navigation
// -------------------------------------------------------------
function updateAuthUI(user) {
  currentUser = user;
  const userDisplay = $('user-display');
  const loginNav = $('login-nav');
  const logoutBtn = $('logout-btn');
  const adminNav = $('admin-nav');
  const adminPanel = $('admin-panel');
  const customerBanner = $('customer-session-banner');
  const customerBannerUser = $('customer-banner-user');
  const lookupEmail = $('lookup-email');

  if (user) {
    userDisplay.textContent = `${user.username} (${user.role})`;
    userDisplay.classList.remove('hidden');
    loginNav.classList.add('hidden');
    logoutBtn.classList.remove('hidden');

    const isStaff = ['ADMIN', 'MANAGER', 'RECEPTIONIST'].includes(user.role);
    if (isStaff) {
      adminNav.classList.remove('hidden');
    } else {
      adminNav.classList.add('hidden');
      adminPanel.classList.add('hidden');
    }

    const tabReports = $('tab-btn-reports');
    const tabAudit = $('tab-btn-audit');
    const tabUsers = $('tab-btn-users');
    const addRoomCard = $('add-room-card');

    if (['ADMIN', 'MANAGER'].includes(user.role)) {
      if (tabReports) tabReports.classList.remove('hidden');
      if (tabAudit) tabAudit.classList.remove('hidden');
      if (tabUsers) tabUsers.classList.remove('hidden');
      if (addRoomCard) addRoomCard.classList.remove('hidden');

      const adminRoleOption = $('new-user-role') ? $('new-user-role').querySelector('option[value=ADMIN]') : null;
      if (adminRoleOption) {
        adminRoleOption.style.display = user.role === 'ADMIN' ? '' : 'none';
        if (user.role === 'MANAGER' && $('new-user-role').value === 'ADMIN') {
          $('new-user-role').value = 'RECEPTIONIST';
        }
      }
    } else {
      if (tabReports) tabReports.classList.add('hidden');
      if (tabAudit) tabAudit.classList.add('hidden');
      if (tabUsers) tabUsers.classList.add('hidden');
      if (addRoomCard) addRoomCard.classList.add('hidden');
    }

    if (user.role === 'CUSTOMER') {
      if (customerBanner && customerBannerUser) {
        customerBannerUser.textContent = `${user.username} (${user.email})`;
        customerBanner.classList.remove('hidden');
      }
      if ($('lookup-email-field')) {
        $('lookup-email-field').classList.add('hidden');
      }
      if (lookupEmail) {
        lookupEmail.value = user.email;
        lookupEmail.readOnly = true;
      }
      loadMyCustomerBookings();
    } else {
      if (customerBanner) customerBanner.classList.add('hidden');
      if ($('lookup-email-field')) $('lookup-email-field').classList.remove('hidden');
      if (lookupEmail) lookupEmail.readOnly = false;
    }
  } else {
    userDisplay.textContent = '';
    userDisplay.classList.add('hidden');
    loginNav.classList.remove('hidden');
    logoutBtn.classList.add('hidden');
    adminNav.classList.add('hidden');
    adminPanel.classList.add('hidden');

    if (customerBanner) customerBanner.classList.add('hidden');
    if ($('lookup-email-field')) $('lookup-email-field').classList.remove('hidden');
    if (lookupEmail) {
      lookupEmail.value = '';
      lookupEmail.readOnly = false;
    }
    if ($('lookup-results')) $('lookup-results').innerHTML = '';
  }
}

async function checkAuth() {
  try {
    const user = await api('/auth/me');
    updateAuthUI(user);
  } catch {
    updateAuthUI(null);
  }
}

window.switchAuthTab = function(mode) {
  const isSignIn = mode === 'signin';
  const tabSignIn = $('auth-tab-signin');
  const tabRegister = $('auth-tab-register');
  const panelSignIn = $('auth-panel-signin');
  const panelRegister = $('auth-panel-register');

  if (tabSignIn) tabSignIn.classList.toggle('active', isSignIn);
  if (tabRegister) tabRegister.classList.toggle('active', !isSignIn);
  if (panelSignIn) panelSignIn.classList.toggle('hidden', !isSignIn);
  if (panelRegister) panelRegister.classList.toggle('hidden', isSignIn);

  if ($('login-error')) {
    $('login-error').classList.add('hidden');
    $('login-error').textContent = '';
  }
  if ($('reg-error')) {
    $('reg-error').classList.add('hidden');
    $('reg-error').textContent = '';
  }

  if (isSignIn) {
    if ($('login-username')) $('login-username').focus();
  } else {
    if ($('reg-name')) $('reg-name').focus();
  }
};

function openLogin(mode = 'signin') {
  switchAuthTab(mode);
  $('login-modal').classList.remove('hidden');
}

function closeLogin() {
  $('login-modal').classList.add('hidden');
}

$('login-nav').addEventListener('click', () => openLogin('signin'));
$('login-modal-close').addEventListener('click', closeLogin);
$('login-modal').addEventListener('click', e => {
  if (e.target === $('login-modal')) closeLogin();
});

$('login-form').addEventListener('submit', async e => {
  e.preventDefault();
  const username = $('login-username').value.trim();
  const password = $('login-password').value;
  const errBox = $('login-error');
  const submitBtn = $('login-form').querySelector('button[type=submit]');
  errBox.classList.add('hidden');
  submitBtn.disabled = true;

  try {
    const user = await api('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password })
    });
    closeLogin();
    $('login-password').value = '';
    updateAuthUI(user);
    showToast(`Signed in as ${user.username} (${user.role}).`);
  } catch (err) {
    errBox.textContent = err.message || 'Invalid username or password.';
    errBox.classList.remove('hidden');
  } finally {
    submitBtn.disabled = false;
  }
});

if ($('register-form')) {
  $('register-form').addEventListener('submit', async e => {
    e.preventDefault();
    const fullName = $('reg-name').value.trim();
    const email = $('reg-email').value.trim();
    const username = $('reg-username') ? $('reg-username').value.trim() : '';
    const phone = $('reg-phone') ? $('reg-phone').value.trim() : '';
    const password = $('reg-password').value;
    const errBox = $('reg-error');
    const submitBtn = $('register-form').querySelector('button[type=submit]');

    errBox.classList.add('hidden');
    submitBtn.disabled = true;

    try {
      const payload = { fullName, email, password };
      if (username) payload.username = username;
      if (phone) payload.phone = phone;

      const user = await api('/auth/register', {
        method: 'POST',
        body: JSON.stringify(payload)
      });

      closeLogin();
      $('register-form').reset();
      updateAuthUI(user);
      showToast(`Welcome, ${user.username}! Your account has been registered.`);
    } catch (err) {
      errBox.textContent = err.message || 'Registration failed. Please check your details.';
      errBox.classList.remove('hidden');
    } finally {
      submitBtn.disabled = false;
    }
  });
}

$('logout-btn').addEventListener('click', async () => {
  try {
    await api('/auth/logout', { method: 'POST' });
  } catch {}
  updateAuthUI(null);
  showToast('Signed out successfully.');
});

// -------------------------------------------------------------
// Date Setup & Availability Search
// -------------------------------------------------------------
function setDateMinimums() {
  const today = new Date();
  const local = new Date(today.getTime() - today.getTimezoneOffset() * 60000).toISOString().slice(0, 10);
  ['search-in', 'booking-in'].forEach(id => $(id).min = local);
  ['search-out', 'booking-out'].forEach(id => $(id).min = local);
  $('search-in').value = local;

  const tomorrow = new Date(today);
  tomorrow.setDate(tomorrow.getDate() + 2);
  const tLocal = new Date(tomorrow.getTime() - tomorrow.getTimezoneOffset() * 60000).toISOString().slice(0, 10);
  $('search-out').value = tLocal;

  if ($('report-date-input')) {
    $('report-date-input').value = local;
  }
}

async function loadRooms() {
  try {
    roomsCache = await api('/rooms');
    displayedRooms = [...roomsCache];
    updateCategoryCounts(roomsCache);
    applyFiltersAndSort();
  } catch (e) {
    $('room-grid').innerHTML = `<div class="empty-state">Could not load suites. Ensure the Spring Boot backend is active.<br><small>${escapeHtml(e.message)}</small></div>`;
  }
}

function updateCategoryCounts(list) {
  $('count-all').textContent = list.length;
  $('count-single').textContent = list.filter(r => r.type === 'SINGLE').length;
  $('count-double').textContent = list.filter(r => r.type === 'DOUBLE').length;
  $('count-deluxe').textContent = list.filter(r => r.type === 'DELUXE').length;
  $('count-suite').textContent = list.filter(r => r.type === 'SUITE').length;
}

window.filterRoomCategory = (category, btn) => {
  currentCategory = category;
  document.querySelectorAll('.filter-pill').forEach(b => b.classList.remove('active'));
  if (btn) btn.classList.add('active');
  applyFiltersAndSort();
};

window.sortRooms = sortMode => {
  currentSort = sortMode;
  applyFiltersAndSort();
};

function applyFiltersAndSort() {
  let filtered = [...displayedRooms];

  if (currentCategory !== 'ALL') {
    filtered = filtered.filter(r => r.type === currentCategory);
  }

  if (currentSort === 'PRICE_ASC') {
    filtered.sort((a, b) => Number(a.pricePerNight) - Number(b.pricePerNight));
  } else if (currentSort === 'PRICE_DESC') {
    filtered.sort((a, b) => Number(b.pricePerNight) - Number(a.pricePerNight));
  } else if (currentSort === 'CAPACITY_DESC') {
    filtered.sort((a, b) => Number(b.capacity) - Number(a.capacity));
  } else {
    // Curated: higher room numbers / suites first
    filtered.sort((a, b) => a.roomNumber - b.roomNumber);
  }

  renderRooms(filtered);
}

function renderRooms(rooms) {
  const grid = $('room-grid');
  if (!rooms.length) {
    grid.innerHTML = '<div class="empty-state">No suites match the selected filters or date criteria. Try adjusting your guest count or dates.</div>';
    return;
  }

  // Calculate stay nights if dates are currently active in search
  let stayNights = 1;
  let hasDateContext = false;
  if (availabilitySearch && availabilitySearch.checkIn && availabilitySearch.checkOut) {
    const d1 = new Date(availabilitySearch.checkIn);
    const d2 = new Date(availabilitySearch.checkOut);
    stayNights = Math.max(1, Math.round((d2 - d1) / 86400000));
    hasDateContext = true;
  }

  grid.innerHTML = rooms.map(room => {
    const ds = getRoomDataset(room);
    const photoUrl = ds.photos[0];
    const isMaintenance = room.status === 'MAINTENANCE' || room.status === 'OUT_OF_ORDER';
    const subtotal = stayNights * Number(room.pricePerNight);
    const displayName = ds.name || `${pretty(room.type)} Suite`;

    return `
      <article class="room-card">
        <div class="room-photo" style="background-image:url('${photoUrl}')" onclick="openGalleryModal(${room.roomNumber})">
          <span class="room-tag">${escapeHtml(room.type)} SUITE</span>
          <span class="room-badge-gold">${escapeHtml(ds.badge)}</span>
        </div>
        <div class="room-body">
          <div class="room-rating">
            <span>★</span> <strong>${ds.rating} ${escapeHtml(ds.scoreText || '')}</strong> <span class="muted">(${Number(ds.reviews || 0).toLocaleString()} reviews)</span>
          </div>
          <div class="room-top">
            <div>
              <h3 style="font-size:18px;line-height:1.25;margin:0 0 4px">${escapeHtml(displayName)} · Room ${room.roomNumber}</h3>
              <div class="room-specs">
                <span class="room-location-pin">📍 ${escapeHtml(ds.location || ds.floor)}</span>
                <span>📐 ${escapeHtml(ds.sqft)}</span>
                <span>🛏 ${escapeHtml(ds.bed)}</span>
                <span>🌅 ${escapeHtml(ds.view)}</span>
              </div>
            </div>
            <div class="room-rate">
              ${money(room.pricePerNight)}<small>per night</small>
            </div>
          </div>
          <p class="room-desc">${escapeHtml(room.description || 'A bespoke, thoughtfully appointed suite with luxury finishes and tranquil views.')}</p>
          ${ds.comment ? `
            <div class="guest-review-bubble">
              “${escapeHtml(ds.comment)}”
            </div>
          ` : ''}
          <div class="amenity-chips">
            ${ds.amenities.slice(0, 4).map(a => `<span class="amenity-chip">${escapeHtml(a)}</span>`).join('')}
          </div>
          ${hasDateContext ? `
            <div style="font-size:11.5px;color:var(--gold-dark);font-weight:700;margin-bottom:12px;background:#faf7f0;padding:8px 12px;border:1px solid rgba(197,160,89,0.25);border-left:3px solid var(--gold);border-radius:2px">
              Stay Cost (${stayNights} night${stayNights > 1 ? 's' : ''}): ${money(subtotal)}
            </div>
          ` : ''}
          <div class="room-actions">
            <button class="btn btn-outline" type="button" onclick="openGalleryModal(${room.roomNumber})">Photos & Specs ↗</button>
            <button class="btn btn-dark" type="button" ${isMaintenance ? 'disabled' : ''} onclick="openBooking(${room.roomNumber})">${isMaintenance ? 'Under Service' : 'Book Suite →'}</button>
          </div>
        </div>
      </article>
    `;
  }).join('');
}

// -------------------------------------------------------------
// Interactive Availability Search on Specific Dates
// -------------------------------------------------------------
$('availability-form').addEventListener('submit', async e => {
  e.preventDefault();
  const checkIn = $('search-in').value;
  const checkOut = $('search-out').value;
  const guests = $('search-guests').value;

  if (checkOut <= checkIn) {
    showToast('Check-out date must be after check-in.');
    return;
  }

  const submitBtn = $('search-submit-btn');
  submitBtn.disabled = true;
  submitBtn.textContent = 'Searching…';

  try {
    availabilitySearch = { checkIn, checkOut, guests };
    const data = await api(`/rooms/available?checkIn=${encodeURIComponent(checkIn)}&checkOut=${encodeURIComponent(checkOut)}&guests=${guests}`);

    displayedRooms = data;
    updateCategoryCounts(data);

    // Show active search banner with night calculation
    const d1 = new Date(checkIn);
    const d2 = new Date(checkOut);
    const nights = Math.max(1, Math.round((d2 - d1) / 86400000));

    $('banner-dates').textContent = `${dateText(checkIn)} – ${dateText(checkOut)}`;
    $('banner-nights').textContent = `${nights} night${nights > 1 ? 's' : ''}, ${guests} guest${guests > 1 ? 's' : ''}`;
    $('active-search-banner').classList.remove('hidden');

    applyFiltersAndSort();
    $('rooms').scrollIntoView({ behavior: 'smooth' });
    showToast(`${data.length} luxury suite(s) available for your dates.`);
  } catch (err) {
    showToast(err.message);
  } finally {
    submitBtn.disabled = false;
    submitBtn.innerHTML = 'Find a room <span>→</span>';
  }
});

window.resetSearchDates = () => {
  availabilitySearch = null;
  displayedRooms = [...roomsCache];
  $('active-search-banner').classList.add('hidden');
  updateCategoryCounts(roomsCache);
  applyFiltersAndSort();
  showToast('Showing all suites in our collection.');
};

// -------------------------------------------------------------
// Interactive Photo Gallery & Room Specs Modal
// -------------------------------------------------------------
window.openGalleryModal = roomNumber => {
  const room = roomsCache.find(r => r.roomNumber === roomNumber);
  if (!room) return;

  const ds = getRoomDataset(room);
  const hotelTag = ds.hotelName ? `${ds.hotelName.toUpperCase()} · ` : '';
  $('gallery-room-eyebrow').textContent = `${hotelTag}${room.type} SUITE · ROOM ${room.roomNumber}`;
  $('gallery-room-title').textContent = `${ds.suiteName || pretty(room.type) + ' Suite'} · ${ds.badge}`;
  $('gallery-room-subtitle').textContent = `${money(room.pricePerNight)} / night · Up to ${room.capacity} guest(s) · Rated ${ds.rating} ★ ${ds.scoreText || ''} (${Number(ds.reviews || 0).toLocaleString()} verified reviews)`;

  // Main Preview Image
  const mainView = $('gallery-main-view');
  mainView.style.backgroundImage = `url('${ds.photos[0]}')`;

  // Thumbnails
  const thumbsView = $('gallery-thumbs-view');
  thumbsView.innerHTML = ds.photos.map((url, i) => `
    <div class="gallery-thumb ${i === 0 ? 'active' : ''}" style="background-image:url('${url}')" onclick="switchGalleryPhoto('${url}', this)"></div>
  `).join('');

  // Specs Grid
  const specsView = $('gallery-specs-view');
  specsView.innerHTML = `
    <div><span class="muted">Property / Location</span><strong>📍 ${escapeHtml(ds.location || 'Waterfront')}</strong></div>
    <div><span class="muted">Floor Level</span><strong>${escapeHtml(ds.floor)}</strong></div>
    <div><span class="muted">Room Size</span><strong>${escapeHtml(ds.sqft)}</strong></div>
    <div><span class="muted">Bed Configuration</span><strong>${escapeHtml(ds.bed)}</strong></div>
    <div><span class="muted">Window Aspect</span><strong>${escapeHtml(ds.view)}</strong></div>
    <div><span class="muted">Max Capacity</span><strong>Up to ${room.capacity} Guests</strong></div>
  `;

  // Description & Guest Review Quote
  let descText = room.description || 'Experience total serenity and thoughtful architecture with private bath, dedicated workspace, and ambient environmental controls.';
  if (ds.comment) {
    descText += `\n\nVerified Guest Review: “${ds.comment}”`;
  }
  $('gallery-desc-view').textContent = descText;
  $('gallery-amenities-view').innerHTML = ds.amenities.map(a => `<span class="amenity-chip">${escapeHtml(a)}</span>`).join('');

  // Reserve Button inside Gallery
  const bookBtn = $('gallery-book-btn');
  bookBtn.onclick = () => {
    $('gallery-modal').classList.add('hidden');
    openBooking(room.roomNumber);
  };

  $('gallery-modal').classList.remove('hidden');
};

window.switchGalleryPhoto = (url, thumbEl) => {
  $('gallery-main-view').style.backgroundImage = `url('${url}')`;
  document.querySelectorAll('.gallery-thumb').forEach(t => t.classList.remove('active'));
  if (thumbEl) thumbEl.classList.add('active');
};

$('gallery-modal-close').addEventListener('click', () => $('gallery-modal').classList.add('hidden'));
$('gallery-modal').addEventListener('click', e => {
  if (e.target === $('gallery-modal')) $('gallery-modal').classList.add('hidden');
});

// -------------------------------------------------------------
// Booking Modal & Creation
// -------------------------------------------------------------
window.openBooking = number => {
  if (!currentUser) {
    showToast('Please sign in with your account to reserve a suite.');
    openLogin();
    return;
  }

  selectedRoom = roomsCache.find(r => r.roomNumber === number);
  if (!selectedRoom) return;

  const ds = getRoomDataset(selectedRoom);
  $('booking-room-number').value = number;
  $('modal-room-title').textContent = `${pretty(selectedRoom.type)} Suite · Room ${number}`;
  $('modal-room-subtitle').textContent = `${money(selectedRoom.pricePerNight)} per night · ${ds.sqft} · up to ${selectedRoom.capacity} guest(s)`;
  $('booking-guests').innerHTML = Array.from({ length: selectedRoom.capacity }, (_, i) =>
    `<option value="${i + 1}" ${i === Math.min(1, selectedRoom.capacity - 1) ? 'selected' : ''}>${i + 1} guest${i ? 's' : ''}</option>`
  ).join('');

  const d = availabilitySearch || { checkIn: $('search-in').value, checkOut: $('search-out').value, guests: $('search-guests').value };
  $('booking-in').value = d.checkIn;
  $('booking-out').value = d.checkOut;
  $('booking-in').min = $('search-in').min;
  $('booking-out').min = d.checkIn;

  // Enforce customer account email ownership
  const guestEmailInput = $('guest-email');
  const emailHint = $('guest-email-hint');

  if (currentUser.role === 'CUSTOMER') {
    guestEmailInput.value = currentUser.email;
    guestEmailInput.readOnly = true;
    if (emailHint) emailHint.classList.remove('hidden');
    if (!$('guest-name').value && currentUser.username) $('guest-name').value = currentUser.username;
    if ($('card-holder') && currentUser.username) $('card-holder').value = currentUser.username;
  } else {
    guestEmailInput.readOnly = false;
    if (emailHint) emailHint.classList.add('hidden');
  }

  $('booking-estimate').textContent = 'Choose dates to calculate total.';
  updateEstimate();
  toggleBookingPaymentMethod('CARD');
  $('booking-modal').classList.remove('hidden');
};

function closeModal() {
  $('booking-modal').classList.add('hidden');
}

$('modal-close').addEventListener('click', closeModal);
$('booking-modal').addEventListener('click', e => {
  if (e.target === $('booking-modal')) closeModal();
});

window.toggleBookingPaymentMethod = function(method) {
  const cardOpt = $('pay-opt-card');
  const upiOpt = $('pay-opt-upi');
  const hotelOpt = $('pay-opt-hotel');
  const cardFields = $('booking-card-fields');
  const upiFields = $('booking-upi-fields');
  const hotelFields = $('booking-hotel-fields');
  const submitBtn = $('booking-submit-btn');

  if (cardOpt) cardOpt.classList.toggle('active', method === 'CARD');
  if (upiOpt) upiOpt.classList.toggle('active', method === 'UPI');
  if (hotelOpt) hotelOpt.classList.toggle('active', method === 'HOTEL');

  if (cardFields) cardFields.classList.toggle('hidden', method !== 'CARD');
  if (upiFields) upiFields.classList.toggle('hidden', method !== 'UPI');
  if (hotelFields) hotelFields.classList.toggle('hidden', method !== 'HOTEL');

  const radio = document.querySelector(`input[name="booking-payment-type"][value="${method}"]`);
  if (radio) radio.checked = true;

  if (submitBtn) {
    if (method === 'CARD') {
      submitBtn.textContent = 'Confirm & Pay with Card →';
    } else if (method === 'UPI') {
      submitBtn.textContent = 'Confirm & Pay via UPI →';
    } else {
      submitBtn.textContent = 'Confirm & Pay at Hotel →';
    }
  }
};

['booking-in', 'booking-out'].forEach(id => $(id).addEventListener('change', () => {
  $('booking-out').min = $('booking-in').value;
  updateEstimate();
}));

function updateEstimate() {
  if (!selectedRoom) return;
  const a = $('booking-in').value;
  const b = $('booking-out').value;
  if (!a || !b || b <= a) {
    $('booking-estimate').textContent = 'Check-out date must be after check-in.';
    return;
  }
  const nights = Math.round((new Date(b) - new Date(a)) / 86400000);
  const subtotal = nights * Number(selectedRoom.pricePerNight);
  const estTax = subtotal * 0.12; // 12% GST luxury standard
  const estTotal = subtotal + estTax;
  $('booking-estimate').innerHTML = `
    <div>${nights} night${nights === 1 ? '' : 's'} × ${money(selectedRoom.pricePerNight)} = ${money(subtotal)}</div>
    <div style="font-size:11px;color:var(--muted)">Luxury Hotel GST (12%): ${money(estTax)}</div>
    <strong>Estimated Total: ${money(estTotal)}</strong>
  `;
}

$('booking-form').addEventListener('submit', async e => {
  e.preventDefault();
  if (!currentUser) {
    showToast('Please sign in to complete your reservation.');
    openLogin();
    return;
  }

  const payload = {
    name: $('guest-name').value.trim(),
    phone: $('guest-phone').value.trim(),
    email: $('guest-email').value.trim(),
    roomNumber: Number($('booking-room-number').value),
    checkIn: $('booking-in').value,
    checkOut: $('booking-out').value,
    guests: Number($('booking-guests').value)
  };

  if (payload.checkOut <= payload.checkIn) {
    showToast('Check-out date must be after check-in.');
    return;
  }

  const btn = $('booking-submit-btn') || $('booking-form').querySelector('button[type=submit]');
  btn.disabled = true;
  btn.textContent = 'Securing suite & processing…';

  try {
    const r = await api('/reservations', {
      method: 'POST',
      body: JSON.stringify(payload)
    });
    closeModal();

    const paymentRadio = document.querySelector('input[name="booking-payment-type"]:checked');
    const paymentType = paymentRadio ? paymentRadio.value : 'CARD';

    // If online payment (Card or UPI) was chosen, immediately process payment for the reservation
    if (currentUser.role === 'CUSTOMER' && (paymentType === 'CARD' || paymentType === 'UPI')) {
      try {
        const payMethod = paymentType === 'CARD' ? 'CREDIT_CARD' : 'UPI';
        await api(`/me/reservations/${r.reservationId}/pay`, {
          method: 'POST',
          body: JSON.stringify({
            amount: r.totalAmount || r.amount,
            paymentMethod: payMethod
          })
        });
        showToast(`Reservation #${r.reservationId} confirmed and paid in full (${payMethod})!`);
      } catch (payErr) {
        showToast(`Reservation #${r.reservationId} created, but online payment could not be finalized: ${payErr.message}`);
      }
    } else {
      showToast(`Reservation confirmed! Your booking reference is #${r.reservationId}. Pay upon arrival.`);
    }

    await loadRooms();
    if (currentUser.role === 'CUSTOMER') {
      await loadMyCustomerBookings();
    }
    if (!$('admin-panel').classList.contains('hidden')) {
      await loadAdmin();
    }

    viewInvoice(r.reservationId, currentUser.role === 'CUSTOMER');
  } catch (err) {
    showToast(err.message);
  } finally {
    btn.disabled = false;
    btn.textContent = 'Confirm reservation →';
  }
});

// -------------------------------------------------------------
// Customer Self-Service & Booking History
// -------------------------------------------------------------
async function loadMyCustomerBookings() {
  const out = $('lookup-results');
  if (!out) return;
  out.innerHTML = '<div class="loading" style="color:white">Loading your reservations…</div>';

  try {
    const list = await api('/me/reservations');
    renderCustomerReservations(list);
  } catch (err) {
    out.innerHTML = `<div class="lookup-card" style="color:#ffd3cc">Could not load reservations: ${escapeHtml(err.message)}</div>`;
  }
}

function renderCustomerReservations(data) {
  const out = $('lookup-results');
  if (!out) return;

  if (!data || !data.length) {
    out.innerHTML = `
      <div class="lookup-card" style="text-align:center;padding:26px 16px">
        <div style="font-size:24px;margin-bottom:8px">🏨</div>
        <strong>No reservations found on your account.</strong>
        <p class="muted" style="margin:6px 0 16px;color:#cbd4ce;font-size:12px">Explore our collection of 40 luxury suites above to plan your upcoming stay.</p>
        <a href="#rooms" class="btn btn-light btn-small">Explore Available Suites →</a>
      </div>
    `;
    return;
  }

  // Get current local date string YYYY-MM-DD
  const today = new Date();
  const todayStr = new Date(today.getTime() - today.getTimezoneOffset() * 60000).toISOString().slice(0, 10);

  // Partition into Upcoming vs Past
  // Upcoming: checkOut >= todayStr && status !== 'CANCELLED' && status !== 'COMPLETED' && status !== 'NO_SHOW'
  const upcoming = [];
  const past = [];

  data.forEach(r => {
    const isCancelledOrDone = ['CANCELLED', 'COMPLETED', 'NO_SHOW'].includes(r.status);
    const isPastDate = r.checkOut && r.checkOut < todayStr;
    if (!isCancelledOrDone && !isPastDate) {
      upcoming.push(r);
    } else {
      past.push(r);
    }
  });

  // Sort upcoming by checkIn ASC (nearest upcoming first)
  upcoming.sort((a, b) => (a.checkIn || '').localeCompare(b.checkIn || ''));
  // Sort past by checkOut DESC (most recent stay first)
  past.sort((a, b) => (b.checkOut || '').localeCompare(a.checkOut || ''));

  function renderCard(r, isUpcoming) {
    const ds = ROOM_DATASETS[r.roomNumber] || {};
    const photoUrl = ds.photos && ds.photos[0] ? ds.photos[0] : 'https://images.unsplash.com/photo-1590490360182-c33d57733427?auto=format&fit=crop&w=600&q=80';
    const canCancel = (r.status === 'CONFIRMED' || r.status === 'PENDING') && isUpcoming;
    const statusClass = (r.status || '').toLowerCase().replace(/_/g, '-');
    const paymentClass = (r.paymentStatus || '').toLowerCase().replace(/_/g, '-');
    const suiteName = ds.suiteName || `${pretty(r.roomType)} Suite`;
    const hotelName = ds.hotelName || 'Haven House Hotel';

    return `
      <div class="lookup-card-rich">
        <div class="lookup-card-photo" style="background-image:url('${photoUrl}')">
          <span class="status-pill ${statusClass}">${escapeHtml(pretty(r.status))}</span>
        </div>
        <div class="lookup-card-content">
          <div class="lookup-card-header">
            <div>
              <span class="lookup-booking-id">BOOKING #${r.reservationId}</span>
              <h4 class="lookup-room-title">${escapeHtml(suiteName)} · Room ${r.roomNumber}</h4>
              <p class="lookup-hotel-name">${escapeHtml(hotelName)} · ${escapeHtml(ds.location || 'Waterfront')}</p>
            </div>
            <div class="lookup-price-tag">
              ${money(r.amount || r.totalAmount)}
              <small>${r.nights || 1} night${(r.nights || 1) === 1 ? '' : 's'}</small>
            </div>
          </div>

          <div class="lookup-meta-grid">
            <div class="lookup-meta-item">
              <span class="meta-label">CHECK-IN</span>
              <strong class="meta-value">${dateText(r.checkIn)}</strong>
            </div>
            <div class="lookup-meta-item">
              <span class="meta-label">CHECK-OUT</span>
              <strong class="meta-value">${dateText(r.checkOut)}</strong>
            </div>
            <div class="lookup-meta-item">
              <span class="meta-label">BALANCE DUE</span>
              <strong class="meta-value ${r.balanceDue > 0 ? 'due-alert' : ''}">${money(r.balanceDue)}</strong>
            </div>
            <div class="lookup-meta-item">
              <span class="meta-label">PAYMENT</span>
              <strong class="meta-value status-text-${paymentClass}">${escapeHtml(pretty(r.paymentStatus))}</strong>
            </div>
          </div>

          <div class="lookup-actions">
            ${r.balanceDue > 0 && r.status !== 'CANCELLED' ? `<button type="button" class="btn btn-dark btn-small btn-pay-now" onclick="openCustomerPaymentModal(${r.reservationId}, ${r.balanceDue})">💳 Pay Balance (${money(r.balanceDue)})</button>` : ''}
            <button type="button" class="btn btn-light btn-small" onclick="viewInvoice(${r.reservationId}, true)">Download Invoice ↗</button>
            ${canCancel ? `<button type="button" class="btn btn-outline btn-small btn-cancel-stay" onclick="cancelCustomerBooking(${r.reservationId})">Cancel Stay</button>` : ''}
          </div>
        </div>
      </div>
    `;
  }

  let html = '';

  // Upcoming Section
  html += `
    <div class="booking-category-header">
      <div class="booking-category-title">
        <span class="category-icon">📅</span>
        <h3>Upcoming Bookings</h3>
        <span class="category-count">${upcoming.length}</span>
      </div>
      <span class="category-hint">Current & upcoming scheduled stays</span>
    </div>
  `;

  if (upcoming.length > 0) {
    html += upcoming.map(r => renderCard(r, true)).join('');
  } else {
    html += `
      <div class="lookup-card empty-category-card">
        <p style="margin:0;color:#cbd4ce;font-size:12px">No upcoming bookings scheduled at this time. Ready for your next getaway?</p>
        <a href="#rooms" class="btn btn-outline btn-small" style="margin-top:10px;color:white;border-color:rgba(255,255,255,0.4)">Book a Suite →</a>
      </div>
    `;
  }

  // Past Section
  html += `
    <div class="booking-category-header" style="margin-top:28px">
      <div class="booking-category-title">
        <span class="category-icon">📜</span>
        <h3>Past Bookings</h3>
        <span class="category-count">${past.length}</span>
      </div>
      <span class="category-hint">Completed, past, or cancelled reservations</span>
    </div>
  `;

  if (past.length > 0) {
    html += past.map(r => renderCard(r, false)).join('');
  } else {
    html += `
      <div class="lookup-card empty-category-card">
        <p style="margin:0;color:#cbd4ce;font-size:12px">No past reservations recorded yet.</p>
      </div>
    `;
  }

  out.innerHTML = html;
}

if ($('refresh-my-bookings-btn')) {
  $('refresh-my-bookings-btn').addEventListener('click', () => {
    loadMyCustomerBookings();
    showToast('Refreshed reservations.');
  });
}

// -------------------------------------------------------------
// Customer Self-Service Online Payment
// -------------------------------------------------------------
window.openCustomerPaymentModal = function(reservationId, balanceDue) {
  $('cust-pay-res-id').value = reservationId;
  $('cust-pay-balance').textContent = money(balanceDue);
  if ($('cust-pay-name') && currentUser) {
    $('cust-pay-name').value = currentUser.username || '';
  }
  $('cust-payment-modal').classList.remove('hidden');
};

function closeCustomerPaymentModal() {
  $('cust-payment-modal').classList.add('hidden');
}

if ($('cust-payment-modal-close')) {
  $('cust-payment-modal-close').addEventListener('click', closeCustomerPaymentModal);
}
if ($('cust-payment-modal')) {
  $('cust-payment-modal').addEventListener('click', e => {
    if (e.target === $('cust-payment-modal')) closeCustomerPaymentModal();
  });
}

if ($('cust-payment-form')) {
  $('cust-payment-form').addEventListener('submit', async e => {
    e.preventDefault();
    const id = $('cust-pay-res-id').value;
    const method = $('cust-pay-method').value;
    const btn = $('cust-pay-submit-btn');
    btn.disabled = true;
    btn.textContent = 'Processing online payment…';

    try {
      await api(`/me/reservations/${id}/pay`, {
        method: 'POST',
        body: JSON.stringify({ paymentMethod: method })
      });
      closeCustomerPaymentModal();
      showToast(`Payment successful! Reservation #${id} is now paid in full.`);
      await loadMyCustomerBookings();
      viewInvoice(id, true);
    } catch (err) {
      showToast('Payment failed: ' + err.message);
    } finally {
      btn.disabled = false;
      btn.textContent = 'Pay balance now →';
    }
  });
}

window.cancelCustomerBooking = async id => {
  if (!confirm(`Cancel reservation #${id}? Room inventory will be returned to the hotel availability pool.`)) return;
  try {
    await api(`/me/reservations/${id}/cancel`, { method: 'PATCH' });
    showToast(`Reservation #${id} has been cancelled.`);
    loadMyCustomerBookings();
    loadRooms();
    if (!$('admin-panel').classList.contains('hidden')) loadAdmin();
  } catch (err) {
    showToast(err.message);
  }
};

$('lookup-form').addEventListener('submit', async e => {
  e.preventDefault();
  if (currentUser && currentUser.role === 'CUSTOMER') {
    loadMyCustomerBookings();
    return;
  }

  if (!currentUser) {
    showToast('Please sign in to access your reservations securely.');
    openLogin();
    return;
  }

  const out = $('lookup-results');
  out.textContent = 'Searching reservations…';
  try {
    const emailToSearch = $('lookup-email').value.trim();
    const data = await api('/reservations/by-email?email=' + encodeURIComponent(emailToSearch));
    renderCustomerReservations(data);
  } catch (err) {
    out.textContent = err.message;
  }
});

// -------------------------------------------------------------
// Admin Operations Portal & Tab Navigation
// -------------------------------------------------------------
$('admin-nav').addEventListener('click', () => {
  $('admin-panel').classList.remove('hidden');
  $('admin-panel').scrollIntoView({ behavior: 'smooth' });
  loadAdmin();
});

$('close-admin').addEventListener('click', () => {
  $('admin-panel').classList.add('hidden');
  $('rooms').scrollIntoView({ behavior: 'smooth' });
});

$('refresh-admin').addEventListener('click', loadAdmin);

window.switchAdminTab = tabName => {
  ['reservations', 'rooms', 'reports', 'audit', 'users'].forEach(t => {
    const btn = $(`tab-btn-${t}`);
    const panel = $(`tab-panel-${t}`);
    if (btn) btn.classList.toggle('active', t === tabName);
    if (panel) panel.classList.toggle('hidden', t !== tabName);
  });

  if (tabName === 'reports') fetchSummaryReport();
  if (tabName === 'audit') {
    loadAuditLogs();
    loadNotifications();
  }
  if (tabName === 'users') loadUsers();
};

async function loadAdmin() {
  try {
    const [rs, rooms] = await Promise.all([api('/reservations'), api('/rooms')]);
    reservationsCache = rs;
    roomsCache = rooms;

    const active = rs.filter(r => r.status === 'CONFIRMED' || r.status === 'CHECKED_IN').length;
    const paidRevenue = rs.reduce((sum, r) => sum + Number(r.paidAmount || (r.paymentStatus === 'PAID' ? r.amount : 0) || 0), 0);
    const balanceDue = rs.reduce((sum, r) => sum + Number(r.balanceDue || 0), 0);

    $('stats-grid').innerHTML = [
      ['Total reservations', rs.length],
      ['Active stays', active],
      ['Rooms in inventory', rooms.length],
      ['Revenue collected', money(paidRevenue)],
      ['Outstanding balance', money(balanceDue)]
    ].map(([label, value]) => `<div class="stat-card"><span>${label}</span><strong>${value}</strong></div>`).join('');

    filterReservations();
    filterRoomsTable();

    if (['ADMIN', 'MANAGER'].includes(currentUser?.role)) {
      if (!$('tab-panel-users').classList.contains('hidden')) loadUsers();
      if (!$('tab-panel-audit').classList.contains('hidden')) {
        loadAuditLogs();
        loadNotifications();
      }
    }
  } catch (e) {
    showToast('Admin data could not load: ' + e.message);
  }
}

// -------------------------------------------------------------
// Staff Reservation Lifecycle Operations
// -------------------------------------------------------------
window.filterReservations = () => {
  const statusFilter = $('res-status-filter') ? $('res-status-filter').value : '';
  const search = $('res-search-input') ? $('res-search-input').value.trim().toLowerCase() : '';

  let filtered = reservationsCache;
  if (statusFilter) {
    filtered = filtered.filter(r => r.status === statusFilter);
  }
  if (search) {
    filtered = filtered.filter(r =>
      String(r.reservationId).includes(search) ||
      (r.customerName && r.customerName.toLowerCase().includes(search)) ||
      (r.email && r.email.toLowerCase().includes(search)) ||
      String(r.roomNumber).includes(search)
    );
  }

  renderReservationsTable(filtered);
};

function renderReservationsTable(rs) {
  const tbody = $('reservation-table');
  if (!rs.length) {
    tbody.innerHTML = '<tr><td colspan="7">No matching reservations found.</td></tr>';
    return;
  }

  tbody.innerHTML = rs.map(r => {
    const statusClass = (r.status || '').toLowerCase().replace(/_/g, '-');
    const paymentClass = (r.paymentStatus || '').toLowerCase().replace(/_/g, '-');
    const isManagerOrAdmin = ['ADMIN', 'MANAGER'].includes(currentUser?.role);

    let actionButtons = [];
    if (r.status === 'CONFIRMED') {
      actionButtons.push(`<button class="table-action" onclick="staffCheckIn(${r.reservationId})">Check in</button>`);
      if (r.balanceDue > 0 || r.paymentStatus !== 'PAID') {
        actionButtons.push(`<button class="table-action" onclick="openPaymentModal(${r.reservationId}, ${r.balanceDue || r.amount})">Record payment</button>`);
      }
      actionButtons.push(`<button class="table-action" onclick="staffCancel(${r.reservationId})">Cancel</button>`);
      actionButtons.push(`<button class="table-action" onclick="staffNoShow(${r.reservationId})">Mark no-show</button>`);
    } else if (r.status === 'CHECKED_IN') {
      actionButtons.push(`<button class="table-action" onclick="staffCheckOut(${r.reservationId})">Check out</button>`);
      if (r.balanceDue > 0 || r.paymentStatus !== 'PAID') {
        actionButtons.push(`<button class="table-action" onclick="openPaymentModal(${r.reservationId}, ${r.balanceDue || r.amount})">Record payment</button>`);
      }
      if (isManagerOrAdmin) {
        actionButtons.push(`<button class="table-action" onclick="openChargeModal(${r.reservationId})">+ Charge</button>`);
        actionButtons.push(`<button class="table-action" onclick="openDiscountModal(${r.reservationId})">- Discount</button>`);
      }
    } else if (r.status === 'CHECKED_OUT') {
      actionButtons.push(`<button class="table-action" onclick="staffComplete(${r.reservationId})">Complete stay</button>`);
      if (r.balanceDue > 0 || r.paymentStatus !== 'PAID') {
        actionButtons.push(`<button class="table-action" onclick="openPaymentModal(${r.reservationId}, ${r.balanceDue || r.amount})">Record payment</button>`);
      }
    }

    actionButtons.push(`<button class="table-action" onclick="viewInvoice(${r.reservationId}, false)">Invoice ↗</button>`);

    return `
      <tr>
        <td><strong>#${r.reservationId}</strong></td>
        <td>${escapeHtml(r.customerName)}<br><span class="muted">${escapeHtml(r.email)}</span></td>
        <td>Room ${r.roomNumber}<br><span class="muted">${escapeHtml(pretty(r.roomType))}</span></td>
        <td>${dateText(r.checkIn)} – ${dateText(r.checkOut)}<br><span class="muted">${r.nights || 1} night(s)</span></td>
        <td>${money(r.amount || r.totalAmount)}<br><span class="muted">Due: ${money(r.balanceDue)}</span></td>
        <td>
          <span class="status-pill ${statusClass}">${escapeHtml(pretty(r.status))}</span><br>
          <span class="status-pill ${paymentClass}" style="margin-top:3px">${escapeHtml(pretty(r.paymentStatus))}</span>
        </td>
        <td>${actionButtons.join('<br>')}</td>
      </tr>
    `;
  }).join('');
}

window.staffCheckIn = async id => {
  try {
    await api(`/reservations/${id}/check-in`, { method: 'PATCH' });
    showToast(`Reservation #${id} checked in successfully.`);
    loadAdmin();
  } catch (e) {
    showToast(e.message);
  }
};

window.staffCheckOut = async id => {
  try {
    await api(`/reservations/${id}/check-out`, { method: 'PATCH' });
    showToast(`Reservation #${id} checked out.`);
    loadAdmin();
  } catch (e) {
    showToast(e.message);
  }
};

window.staffComplete = async id => {
  try {
    await api(`/reservations/${id}/complete`, { method: 'PATCH' });
    showToast(`Reservation #${id} marked as completed.`);
    loadAdmin();
  } catch (e) {
    showToast(e.message);
  }
};

window.staffNoShow = async id => {
  if (!confirm(`Mark reservation #${id} as NO-SHOW? Room inventory will be released.`)) return;
  try {
    await api(`/reservations/${id}/no-show`, { method: 'PATCH' });
    showToast(`Reservation #${id} recorded as no-show.`);
    loadAdmin();
  } catch (e) {
    showToast(e.message);
  }
};

window.staffCancel = async id => {
  if (!confirm(`Cancel reservation #${id}?`)) return;
  try {
    await api(`/reservations/${id}/cancel`, { method: 'PATCH' });
    showToast(`Reservation #${id} cancelled.`);
    loadAdmin();
  } catch (e) {
    showToast(e.message);
  }
};

// -------------------------------------------------------------
// Housekeeping & Room Management
// -------------------------------------------------------------
window.filterRoomsTable = () => {
  const statusFilter = $('room-status-filter') ? $('room-status-filter').value : '';
  let filtered = roomsCache;
  if (statusFilter) {
    filtered = filtered.filter(r => r.status === statusFilter);
  }
  renderRoomsTable(filtered);
};

function renderRoomsTable(rooms) {
  const tbody = $('room-table');
  if (!rooms.length) {
    tbody.innerHTML = '<tr><td colspan="6">No rooms found.</td></tr>';
    return;
  }

  const isManagerOrAdmin = ['ADMIN', 'MANAGER'].includes(currentUser?.role);

  tbody.innerHTML = rooms.map(r => {
    const statusClass = (r.status || '').toLowerCase().replace(/_/g, '-');
    let housekeepingActions = [];

    if (r.status === 'DIRTY') {
      housekeepingActions.push(`<button class="table-action" onclick="housekeepingClean(${r.roomNumber})">Start cleaning</button>`);
    } else if (r.status === 'CLEANING') {
      housekeepingActions.push(`<button class="table-action" onclick="housekeepingInspect(${r.roomNumber})">Inspect room</button>`);
    } else if (r.status === 'INSPECTION') {
      housekeepingActions.push(`<button class="table-action" onclick="housekeepingReady(${r.roomNumber})">Mark available</button>`);
    } else if (r.status === 'AVAILABLE') {
      housekeepingActions.push(`<button class="table-action" onclick="housekeepingMaintenance(${r.roomNumber})">Maintenance</button>`);
    } else if (r.status === 'MAINTENANCE' || r.status === 'OUT_OF_ORDER') {
      housekeepingActions.push(`<button class="table-action" onclick="housekeepingReadyDirect(${r.roomNumber})">Mark available</button>`);
    }

    if (isManagerOrAdmin) {
      housekeepingActions.push(`<button class="table-action" onclick="editRoom(${r.roomNumber})">Edit room</button>`);
      housekeepingActions.push(`<button class="table-action" onclick="deleteRoom(${r.roomNumber})">Delete room</button>`);
    }

    return `
      <tr>
        <td><strong>${r.roomNumber}</strong></td>
        <td>${escapeHtml(pretty(r.type))}</td>
        <td>${money(r.pricePerNight)}</td>
        <td>${r.capacity}</td>
        <td><span class="status-pill ${statusClass}">${escapeHtml(pretty(r.status))}</span></td>
        <td>${housekeepingActions.join('<br>') || '—'}</td>
      </tr>
    `;
  }).join('');
}

window.housekeepingClean = async roomNum => {
  try {
    await api(`/rooms/${roomNum}/clean`, { method: 'PATCH' });
    showToast(`Room ${roomNum} marked as CLEANING.`);
    loadAdmin();
  } catch (e) {
    showToast(e.message);
  }
};

window.housekeepingInspect = async roomNum => {
  try {
    await api(`/rooms/${roomNum}/inspect`, { method: 'PATCH' });
    showToast(`Room ${roomNum} marked as INSPECTION.`);
    loadAdmin();
  } catch (e) {
    showToast(e.message);
  }
};

window.housekeepingReady = async roomNum => {
  try {
    await api(`/rooms/${roomNum}/ready`, { method: 'PATCH' });
    showToast(`Room ${roomNum} marked as AVAILABLE.`);
    loadAdmin();
  } catch (e) {
    showToast(e.message);
  }
};

window.housekeepingMaintenance = async roomNum => {
  try {
    await api(`/rooms/${roomNum}/maintenance`, { method: 'PATCH' });
    showToast(`Room ${roomNum} moved to MAINTENANCE.`);
    loadAdmin();
  } catch (e) {
    showToast(e.message);
  }
};

window.housekeepingReadyDirect = async roomNum => {
  try {
    await api(`/rooms/${roomNum}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status: 'AVAILABLE' })
    });
    showToast(`Room ${roomNum} marked as AVAILABLE.`);
    loadAdmin();
  } catch (e) {
    showToast(e.message);
  }
};

$('add-room-form').addEventListener('submit', async e => {
  e.preventDefault();
  const submitBtn = $('add-room-form').querySelector('button[type=submit]');
  submitBtn.disabled = true;

  const room = {
    roomNumber: Number($('new-room-number').value),
    type: $('new-room-type').value,
    pricePerNight: Number($('new-room-price').value),
    capacity: Number($('new-room-capacity').value),
    description: $('new-room-description').value.trim(),
    status: 'AVAILABLE'
  };

  try {
    await api('/rooms', { method: 'POST', body: JSON.stringify(room) });
    showToast(`Room ${room.roomNumber} created successfully.`);
    e.target.reset();
    $('new-room-capacity').value = 2;
    await loadRooms();
    await loadAdmin();
  } catch (err) {
    showToast(err.message);
  } finally {
    submitBtn.disabled = false;
  }
});

window.editRoom = async number => {
  const room = roomsCache.find(r => r.roomNumber === number);
  if (!room) return;
  const price = prompt(`New price per night for room ${number}:`, room.pricePerNight);
  if (price === null) return;
  const capacity = prompt('Guest capacity:', room.capacity);
  if (capacity === null) return;
  const status = prompt('Status (AVAILABLE, DIRTY, CLEANING, INSPECTION, MAINTENANCE):', room.status);
  if (status === null) return;
  const description = prompt('Room description:', room.description || '');
  if (description === null) return;

  const payload = {
    roomNumber: number,
    type: room.type,
    pricePerNight: Number(price),
    capacity: Number(capacity),
    status: status.trim().toUpperCase(),
    description
  };

  try {
    await api(`/rooms/${number}`, { method: 'PUT', body: JSON.stringify(payload) });
    showToast(`Room ${number} updated.`);
    await loadRooms();
    await loadAdmin();
  } catch (e) {
    showToast(e.message);
  }
};

window.deleteRoom = async number => {
  if (!confirm(`Delete room ${number}? Rooms with active reservations cannot be deleted.`)) return;
  try {
    await api(`/rooms/${number}`, { method: 'DELETE' });
    showToast(`Room ${number} deleted.`);
    await loadRooms();
    await loadAdmin();
  } catch (e) {
    showToast(e.message);
  }
};

// -------------------------------------------------------------
// Billing, Invoices & Adjustments
// -------------------------------------------------------------
window.viewInvoice = async (resId, isCustomer = false) => {
  const modal = $('invoice-modal');
  const body = $('invoice-modal-body');
  body.innerHTML = '<div class="loading">Loading invoice details…</div>';
  modal.classList.remove('hidden');

  try {
    const endpoint = isCustomer ? `/me/reservations/${resId}/bill` : `/reservations/${resId}/bill`;
    const b = await api(endpoint);

    const isStaff = ['ADMIN', 'MANAGER', 'RECEPTIONIST'].includes(currentUser?.role);
    const isManagerOrAdmin = ['ADMIN', 'MANAGER'].includes(currentUser?.role);

    body.innerHTML = `
      <div class="invoice-container">
        <div class="invoice-header">
          <div>
            <h3>Invoice #${escapeHtml(b.invoiceNumber || 'INV-' + b.reservationId)}</h3>
            <span class="muted">Reservation Reference #${b.reservationId}</span>
          </div>
          <div style="text-align:right">
            <span class="status-pill ${(b.paymentStatus || '').toLowerCase()}">${escapeHtml(pretty(b.paymentStatus))}</span><br>
            <span class="muted" style="font-size:10px">Issued: ${dateText(b.createdAt ? b.createdAt.slice(0, 10) : null)}</span>
          </div>
        </div>

        <div class="invoice-grid">
          <div>
            <strong style="display:block;margin-bottom:4px">Guest Details</strong>
            <span>${escapeHtml(b.customerName)}</span><br>
            <span>${escapeHtml(b.email)}</span><br>
            <span>${escapeHtml(b.phone || '—')}</span>
          </div>
          <div>
            <strong style="display:block;margin-bottom:4px">Stay Details</strong>
            <span>Room ${b.roomNumber} (${escapeHtml(pretty(b.roomType))})</span><br>
            <span>${dateText(b.checkIn)} – ${dateText(b.checkOut)} (${b.nights} night${b.nights === 1 ? '' : 's'})</span><br>
            <span>Rate: ${money(b.pricePerNight)} / night</span>
          </div>
        </div>

        <table class="invoice-table">
          <thead>
            <tr>
              <th>Description</th>
              <th class="num">Amount (₹)</th>
            </tr>
          </thead>
          <tbody>
            <tr>
              <td>Room Charge (${b.nights} night${b.nights === 1 ? '' : 's'} × ${money(b.pricePerNight)})</td>
              <td class="num">${money(b.subtotal)}</td>
            </tr>
            <tr>
              <td>Taxes (GST 12%)</td>
              <td class="num">${money(b.taxAmount)}</td>
            </tr>
            ${Number(b.additionalCharges || 0) > 0 ? `
              <tr>
                <td>Additional Charges / Incidental</td>
                <td class="num">${money(b.additionalCharges)}</td>
              </tr>
            ` : ''}
            ${Number(b.discountAmount || 0) > 0 ? `
              <tr style="color:#215436">
                <td>Promotional / Courtesy Discount</td>
                <td class="num">- ${money(b.discountAmount)}</td>
              </tr>
            ` : ''}
          </tbody>
        </table>

        <div class="invoice-summary">
          <div>Total Bill: <strong>${money(b.amount || b.totalAmount)}</strong></div>
          <div>Amount Paid: <span style="color:#294a3e">${money(b.paidAmount)}</span></div>
          ${Number(b.refundAmount || 0) > 0 ? `<div>Refunded: <span style="color:#9c271d">${money(b.refundAmount)}</span></div>` : ''}
          <div class="total-row">Balance Due: ${money(b.balanceDue)}</div>
          <div style="font-size:11px;color:var(--muted);margin-top:4px">
            Method: ${escapeHtml(b.paymentMethod || 'Unsettled')} ${b.paidAt ? `· Paid on ${dateTimeText(b.paidAt)}` : ''}
          </div>
        </div>

        ${isStaff ? `
          <div style="display:flex;gap:8px;margin-top:20px;border-top:1px solid var(--line);padding-top:16px;flex-wrap:wrap">
            ${b.balanceDue > 0 ? `<button class="btn btn-dark btn-small" onclick="openPaymentModal(${b.reservationId}, ${b.balanceDue})">Record payment</button>` : ''}
            ${isManagerOrAdmin ? `<button class="btn btn-outline btn-small" onclick="openChargeModal(${b.reservationId})">+ Add charge</button>` : ''}
            ${isManagerOrAdmin ? `<button class="btn btn-outline btn-small" onclick="openDiscountModal(${b.reservationId})">- Apply discount</button>` : ''}
          </div>
        ` : ''}
      </div>
    `;
  } catch (err) {
    body.innerHTML = `<div class="empty-state" style="color:#873f2d">Could not load invoice: ${escapeHtml(err.message)}</div>`;
  }
};

$('invoice-modal-close').addEventListener('click', () => $('invoice-modal').classList.add('hidden'));
$('invoice-modal').addEventListener('click', e => {
  if (e.target === $('invoice-modal')) $('invoice-modal').classList.add('hidden');
});

// Front Desk Payment Modal
window.openPaymentModal = (resId, balanceDue) => {
  $('payment-res-id').value = resId;
  $('payment-amount').value = balanceDue || 0;
  $('payment-modal-desc').textContent = `Recording payment for Reservation #${resId}. Full balance due is ${money(balanceDue)}.`;
  $('payment-modal').classList.remove('hidden');
};

$('payment-modal-close').addEventListener('click', () => $('payment-modal').classList.add('hidden'));
$('payment-modal').addEventListener('click', e => {
  if (e.target === $('payment-modal')) $('payment-modal').classList.add('hidden');
});

$('payment-form').addEventListener('submit', async e => {
  e.preventDefault();
  const id = $('payment-res-id').value;
  const amount = Number($('payment-amount').value);
  const paymentMethod = $('payment-method').value;
  const submitBtn = $('payment-form').querySelector('button[type=submit]');
  submitBtn.disabled = true;

  try {
    await api(`/reservations/${id}/paid`, {
      method: 'PATCH',
      body: JSON.stringify({ amount, paymentMethod })
    });
    showToast(`Payment of ${money(amount)} recorded successfully.`);
    $('payment-modal').classList.add('hidden');
    loadAdmin();
    viewInvoice(id, false);
  } catch (err) {
    showToast(err.message);
  } finally {
    submitBtn.disabled = false;
  }
});

// Manager/Admin Charge Modal
window.openChargeModal = resId => {
  $('charge-res-id').value = resId;
  $('charge-amount').value = '';
  $('charge-description').value = '';
  $('charge-modal').classList.remove('hidden');
};

$('charge-modal-close').addEventListener('click', () => $('charge-modal').classList.add('hidden'));
$('charge-modal').addEventListener('click', e => {
  if (e.target === $('charge-modal')) $('charge-modal').classList.add('hidden');
});

$('charge-form').addEventListener('submit', async e => {
  e.preventDefault();
  const id = $('charge-res-id').value;
  const amount = Number($('charge-amount').value);
  const description = $('charge-description').value.trim();
  const submitBtn = $('charge-form').querySelector('button[type=submit]');
  submitBtn.disabled = true;

  try {
    await api(`/reservations/${id}/charges`, {
      method: 'POST',
      body: JSON.stringify({ amount, description })
    });
    showToast(`Added charge of ${money(amount)}.`);
    $('charge-modal').classList.add('hidden');
    loadAdmin();
    viewInvoice(id, false);
  } catch (err) {
    showToast(err.message);
  } finally {
    submitBtn.disabled = false;
  }
});

// Manager/Admin Discount Modal
window.openDiscountModal = resId => {
  $('discount-res-id').value = resId;
  $('discount-amount').value = '';
  $('discount-reason').value = '';
  $('discount-modal').classList.remove('hidden');
};

$('discount-modal-close').addEventListener('click', () => $('discount-modal').classList.add('hidden'));
$('discount-modal').addEventListener('click', e => {
  if (e.target === $('discount-modal')) $('discount-modal').classList.add('hidden');
});

$('discount-form').addEventListener('submit', async e => {
  e.preventDefault();
  const id = $('discount-res-id').value;
  const amount = Number($('discount-amount').value);
  const reason = $('discount-reason').value.trim();
  const submitBtn = $('discount-form').querySelector('button[type=submit]');
  submitBtn.disabled = true;

  try {
    await api(`/reservations/${id}/discounts`, {
      method: 'POST',
      body: JSON.stringify({ amount, reason })
    });
    showToast(`Applied discount of ${money(amount)}.`);
    $('discount-modal').classList.add('hidden');
    loadAdmin();
    viewInvoice(id, false);
  } catch (err) {
    showToast(err.message);
  } finally {
    submitBtn.disabled = false;
  }
});

// -------------------------------------------------------------
// Operational Reports
// -------------------------------------------------------------
window.fetchSummaryReport = async () => {
  const content = $('report-content');
  if (!content) return;
  content.innerHTML = '<div class="loading">Generating operational report…</div>';

  const dateVal = $('report-date-input') ? $('report-date-input').value : '';
  const url = dateVal ? `/reports/summary?date=${encodeURIComponent(dateVal)}` : '/reports/summary';

  try {
    const report = await api(url);
    const rm = report.rooms || {};
    const res = report.reservations || {};
    const fin = report.financial || {};
    const hk = report.housekeeping || {};

    content.innerHTML = `
      <div class="report-section">
        <h4>Room Occupancy & Operational Utilization (${report.reportDate || 'Today'})</h4>
        <div class="mini-stats">
          <div class="mini-stat"><span>Occupancy Rate</span><strong>${rm.occupancyRatePercent || 0}%</strong></div>
          <div class="mini-stat"><span>Total Rooms</span><strong>${rm.totalRooms || 0}</strong></div>
          <div class="mini-stat"><span>Occupied Rooms</span><strong>${rm.occupiedRooms || 0}</strong></div>
          <div class="mini-stat"><span>Available Rooms</span><strong>${rm.availableRooms || 0}</strong></div>
          <div class="mini-stat"><span>Maintenance</span><strong>${rm.maintenanceRooms || 0}</strong></div>
        </div>
      </div>

      <div class="report-section">
        <h4>Financial & Billing Overview</h4>
        <div class="mini-stats">
          <div class="mini-stat"><span>Total Invoices</span><strong>${fin.totalInvoices || 0}</strong></div>
          <div class="mini-stat"><span>Total Billed</span><strong>${money(fin.totalBilled)}</strong></div>
          <div class="mini-stat"><span>Total Collected</span><strong>${money(fin.totalCollected)}</strong></div>
          <div class="mini-stat"><span>Net Revenue</span><strong>${money(fin.netRevenue)}</strong></div>
          <div class="mini-stat"><span>Outstanding Balance</span><strong>${money(fin.totalOutstanding)}</strong></div>
        </div>
      </div>

      <div class="report-section">
        <h4>Reservation Lifecycle & Front Desk Movements</h4>
        <div class="mini-stats">
          <div class="mini-stat"><span>Total Reservations</span><strong>${res.totalReservations || 0}</strong></div>
          <div class="mini-stat"><span>Active Stays</span><strong>${res.activeReservations || 0}</strong></div>
          <div class="mini-stat"><span>Confirmed</span><strong>${res.confirmedReservations || 0}</strong></div>
          <div class="mini-stat"><span>Checked In</span><strong>${res.checkedInReservations || 0}</strong></div>
          <div class="mini-stat"><span>Expected Arrivals</span><strong>${res.todayExpectedArrivals || 0}</strong></div>
          <div class="mini-stat"><span>Expected Departures</span><strong>${res.todayExpectedDepartures || 0}</strong></div>
          <div class="mini-stat"><span>Cancelled</span><strong>${res.cancelledReservations || 0}</strong></div>
          <div class="mini-stat"><span>No-Show</span><strong>${res.noShowReservations || 0}</strong></div>
        </div>
      </div>

      <div class="report-section">
        <h4>Housekeeping Readiness & Sanitation Flow</h4>
        <div class="mini-stats">
          <div class="mini-stat"><span>Ready for Check-in</span><strong>${hk.readyForCheckIn || 0}</strong></div>
          <div class="mini-stat"><span>Dirty / Turnover</span><strong>${hk.dirtyRooms || 0}</strong></div>
          <div class="mini-stat"><span>Cleaning in Progress</span><strong>${hk.cleaningRooms || 0}</strong></div>
          <div class="mini-stat"><span>Inspection Pending</span><strong>${hk.inspectionRooms || 0}</strong></div>
          <div class="mini-stat"><span>Action Required</span><strong>${hk.actionRequired || 0}</strong></div>
        </div>
      </div>
    `;
  } catch (err) {
    content.innerHTML = `<div class="empty-state" style="color:#873f2d">Could not load report: ${escapeHtml(err.message)}</div>`;
  }
};

// -------------------------------------------------------------
// System Audit Trail & Notifications
// -------------------------------------------------------------
async function loadAuditLogs() {
  const container = $('audit-logs-container');
  if (!container) return;
  container.innerHTML = '<div class="loading">Loading audit logs…</div>';

  try {
    const logs = await api('/audit');
    if (!logs.length) {
      container.innerHTML = '<div class="empty-state">No audit logs recorded yet.</div>';
      return;
    }

    container.innerHTML = logs.slice(0, 50).map(log => `
      <div class="audit-item">
        <div class="audit-item-top">
          <span class="audit-badge">${escapeHtml(log.actionType)}</span>
          <span class="muted">${dateTimeText(log.timestamp)}</span>
        </div>
        <div>
          <strong>${escapeHtml(log.performedByUsername || 'SYSTEM')}</strong> (${escapeHtml(log.performedByRole || 'SYS')}):
          ${escapeHtml(log.description || 'Action performed')}
        </div>
        ${log.entityType ? `<span class="muted" style="font-size:10px">Target: ${escapeHtml(log.entityType)} #${escapeHtml(log.entityId || '—')}</span>` : ''}
      </div>
    `).join('');
  } catch (err) {
    container.innerHTML = `<div class="empty-state" style="color:#873f2d">Could not load audit logs: ${escapeHtml(err.message)}</div>`;
  }
}

async function loadNotifications() {
  const container = $('notifications-container');
  if (!container) return;
  container.innerHTML = '<div class="loading">Loading notifications…</div>';

  try {
    const notifs = await api('/notifications');
    if (!notifs.length) {
      container.innerHTML = '<div class="empty-state">No simulated notifications recorded yet.</div>';
      return;
    }

    container.innerHTML = notifs.slice(0, 50).map(n => `
      <div class="notif-item">
        <div class="notif-item-top">
          <span class="audit-badge">${escapeHtml(n.type)}</span>
          <span class="status-pill ${n.status === 'SENT' ? 'active' : 'disabled'}">${escapeHtml(n.status)}</span>
        </div>
        <div>
          <strong>${escapeHtml(n.subject || 'Notification')}</strong><br>
          <span class="muted">To: ${escapeHtml(n.recipientEmail || 'Guest')} · ${dateTimeText(n.createdAt)}</span>
        </div>
        <p style="margin:4px 0 0;font-size:11px;color:#4c5751">${escapeHtml(n.message)}</p>
      </div>
    `).join('');
  } catch (err) {
    container.innerHTML = `<div class="empty-state" style="color:#873f2d">Could not load notifications: ${escapeHtml(err.message)}</div>`;
  }
}

// -------------------------------------------------------------
// Admin User Management
// -------------------------------------------------------------
async function loadUsers() {
  const userTable = $('user-table');
  if (!userTable) return;
  try {
    const users = await api('/admin/users');
    userTable.innerHTML = users.length ? users.map(u => `
      <tr>
        <td><strong>${escapeHtml(u.username)}</strong></td>
        <td><span class="muted">${escapeHtml(u.email)}</span></td>
        <td>${escapeHtml(u.role)}</td>
        <td>
          <span class="status-pill ${u.enabled ? 'active' : 'disabled'}">${u.enabled ? 'Active' : 'Disabled'}</span>
        </td>
        <td>
          <button class="table-action" onclick="toggleUserStatus(${u.id}, ${u.enabled})">${u.enabled ? 'Disable' : 'Enable'}</button><br>
          <button class="table-action" onclick="changeUserRole(${u.id}, '${u.role}')">Change role</button><br>
          <button class="table-action" onclick="resetUserPassword(${u.id}, '${escapeHtml(u.username)}')">Reset password</button>
        </td>
      </tr>
    `).join('') : '<tr><td colspan="5">No users found.</td></tr>';
  } catch (err) {
    userTable.innerHTML = `<tr><td colspan="5" class="muted">Could not load users: ${escapeHtml(err.message)}</td></tr>`;
  }
}

window.toggleUserStatus = async (id, currentlyEnabled) => {
  const action = currentlyEnabled ? 'disable' : 'enable';
  if (currentlyEnabled && !confirm('Disable this user account? The user will be barred from signing in.')) return;
  try {
    await api(`/admin/users/${id}/${action}`, { method: 'PATCH' });
    showToast(`User account ${action}d successfully.`);
    loadUsers();
  } catch (err) {
    showToast(err.message);
  }
};

window.changeUserRole = async (id, currentRole) => {
  const allowed = currentUser?.role === 'ADMIN' ? 'CUSTOMER, RECEPTIONIST, MANAGER, ADMIN' : 'CUSTOMER, RECEPTIONIST, MANAGER';
  const newRole = prompt(`Enter new role (${allowed}):`, currentRole);
  if (!newRole || newRole.trim().toUpperCase() === currentRole.toUpperCase()) return;
  const roleUpper = newRole.trim().toUpperCase();
  try {
    await api(`/admin/users/${id}/role`, {
      method: 'PATCH',
      body: JSON.stringify({ role: roleUpper })
    });
    showToast(`User role updated to ${roleUpper}.`);
    loadUsers();
  } catch (err) {
    showToast(err.message);
  }
};

window.resetUserPassword = async (id, username) => {
  const newPassword = prompt(`Enter new password for ${username} (minimum 6 characters):`);
  if (!newPassword) return;
  if (newPassword.trim().length < 6) {
    showToast('Password must be at least 6 characters.');
    return;
  }
  try {
    await api(`/admin/users/${id}/reset-password`, {
      method: 'POST',
      body: JSON.stringify({ newPassword: newPassword.trim() })
    });
    showToast(`Password for ${username} has been reset.`);
  } catch (err) {
    showToast(err.message);
  }
};

if ($('refresh-users-btn')) {
  $('refresh-users-btn').addEventListener('click', loadUsers);
}

if ($('create-user-form')) {
  $('create-user-form').addEventListener('submit', async e => {
    e.preventDefault();
    const submitBtn = $('create-user-form').querySelector('button[type=submit]');
    submitBtn.disabled = true;

    const payload = {
      username: $('new-user-username').value.trim(),
      email: $('new-user-email').value.trim(),
      password: $('new-user-password').value,
      role: $('new-user-role').value,
      enabled: true
    };

    try {
      const created = await api('/admin/users', {
        method: 'POST',
        body: JSON.stringify(payload)
      });
      showToast(`User ${created.username} created successfully.`);
      e.target.reset();
      loadUsers();
    } catch (err) {
      showToast(err.message);
    } finally {
      submitBtn.disabled = false;
    }
  });
}

// -------------------------------------------------------------
// Initialization
// -------------------------------------------------------------
setDateMinimums();
loadRooms();
checkAuth();
