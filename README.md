# CarShop

საფინალო გამოცდის პროექტი — მანქანების მაღაზიის Android აპლიკაცია. დაწერილია Kotlin-ში Jetpack Compose-ის გამოყენებით.

## რას აკეთებს

მომხმარებელი ხედავს ხელმისაწვდომი მანქანების სიას, ირჩევს ერთს, ირჩევს მიწოდების ვარიანტს და აკეთებს შეკვეთას. ყველა გაკეთებული შეკვეთა ინახება ლოკალურ ბაზაში და მისი ნახვა ნებისმიერ დროს შესაძლებელია — აპის გადატვირთვის შემდეგაც.

აპლიკაციას აქვს 3 მთავარი ეკრანი (bottom navigation-ით):

- **Shop** — მანქანების სია
- **Orders** — გაკეთებული შეკვეთების ისტორია
- **About** — აპლიკაციის შესახებ

## ბიზნეს ლოგიკა

- მანქანის ფასს ავტომატურად აკლდება 5% (აქცია)
- მიწოდების ორი ვარიანტი: **Standard** (უფასო) ან **Express** (+$1,700)
- ფინალური ფასი დინამიურად იცვლება მიწოდების ცვლილებაზე

## ტექნოლოგიები

| რა | რისთვის |
|---|---|
| **Kotlin** | მთავარი ენა |
| **Jetpack Compose** | UI — XML არ არის გამოყენებული საერთოდ |
| **Material 3** | დიზაინ სისტემა |
| **Room** | ლოკალური SQLite ბაზა |
| **Navigation Compose** | ეკრანებს შორის გადასვლა |
| **ViewModel + StateFlow** | state management |
| **Coroutines + Flow** | async ოპერაციები |
| **KSP** | Room-ის კოდის გენერაცია |

## არქიტექტურა

MVVM პატერნი:

```
Composable (View)
      ↕  
ViewModel (StateFlow)
      ↕
Repository
      ↕
DAO ↔ Room Database
```

თითოეული ფენა მხოლოდ მის უშუალო მეზობელ ფენას ეცნობა:

- **View** არ ცნობს ბაზის არსებობას — ის მხოლოდ ViewModel-ის state-ს უსმენს
- **ViewModel** არ ცნობს როგორ გამოიყურება UI — ის მხოლოდ მონაცემებს და მოვლენებს მართავს
- **Repository** არის მონაცემთა ცენტრალური წყარო — თუ ხვალ Room-ის ნაცვლად Firebase დამჭირდება, მხოლოდ აქ შევცვლი კოდს

## პროექტის სტრუქტურა

```
com.andria.carshop/
├── data/
│   ├── Car.kt                ← Room entity
│   ├── Order.kt              ← Room entity
│   ├── CarDao.kt             ← cars-ის DAO
│   ├── OrderDao.kt           ← orders-ის DAO
│   └── CarShopDatabase.kt    ← Room DB კონფიგი
├── repository/
│   └── CarShopRepository.kt  ← ერთადერთი წყარო DB-სთან კომუნიკაციისთვის
├── ui/
│   ├── theme/                ← ფერები, შრიფტი
│   ├── navigation/
│   │   └── CarShopNavigation.kt   ← bottom nav + routes
│   └── screens/
│       ├── shop/             ← ShopScreen + ShopViewModel
│       ├── payment/          ← PaymentScreen + PaymentViewModel + PaymentUiState
│       ├── confirmation/     ← ConfirmationScreen
│       ├── orders/           ← OrdersScreen + OrdersViewModel
│       └── about/            ← AboutScreen
├── CarShopApp.kt             ← Application class, Room singleton-ისთვის
└── MainActivity.kt           ← entry point
```

## ბაზის სქემა

ორი ცხრილი:

**`cars`** — მანქანების კატალოგი
- `id` (Int, primary key)
- `name` (String)
- `price` (Double)
- `imageName` (String — drawable-ის სახელი)

**`orders`** — გაკეთებული შეკვეთები
- `id` (Int, primary key)
- `carName` (String)
- `originalPrice` (Double)
- `finalPrice` (Double — ფასდაკლების და მიწოდების შემდეგ)
- `deliveryType` (String — "Standard" ან "Express")
- `timestamp` (Long — შეკვეთის დრო, millis since epoch)

პირველი გაშვებისას ბაზაში ავტომატურად ჩაიწერება 4 მანქანა: BMW M3, Mercedes CLA, Porsche 911 GT3 RS, Ferrari 488 Spider.

## ფუნქცია, რომელიც აქამდე არ გვქონია

**შეკვეთის ისტორია მონაცემთა ბაზაში შენახვით.**

წინა დავალებაში მონაცემები მხოლოდ `Bundle`-ით გადადიოდა ფრაგმენტებს შორის და აპის დახურვისთანავე იკარგებოდა. ამ პროექტში:

- ყველა გადახდილი შეკვეთა იწერება Room-ის `orders` ცხრილში
- Orders ტაბი ცოცხლად აპდეითდება (Flow-ით) რომელ ცვლილებაზეც ბაზაში
- შეკვეთები რჩება მაშინაც კი, თუ აპლიკაცია სრულად დაიხურება

## გამოცდის მოთხოვნებთან შესაბამისობა

| მოთხოვნა | სად |
|---|---|
| მენიუ | Bottom Navigation Bar (`CarShopNavigation.kt`) |
| List | `LazyColumn` Shop-სა და Orders-ში |
| MVVM | მთლიანი არქიტექტურა — `data/`, `repository/`, `ui/screens/<feature>/<Name>ViewModel.kt` |
| ბაზა | Room (`data/CarShopDatabase.kt`) |
| ახალი ფუნქცია | Order history persistence (იხ. ზემოთ) |
| არ findViewById | Compose-ი ხელითაც აღმოაჩენდა XML-ის შემთხვევაში — საერთოდ არ არის გამოყენებული |

## როგორ გავუშვა

1. გახსენი პროექტი Android Studio-ში (Hedgehog ან უფრო ახალი ვერსია)
2. დაელოდე Gradle sync-ს
3. დააჭირე Run ▶

**Min SDK:** 24
**Target SDK:** 37

## ავტორი

ანდრია გვენეტაძე
